#!/usr/bin/env bash
# 把 DesktopMaster 的最新核心代码 + Multiplayer-Dev 的联机改动，同步到 MDP-Android。
# 由 .github/workflows/Auto Sync Desktop to MDP-Android.yml 调用。
#
# 设计要点：
#   1. 先整体铺 DesktopMaster 的 core/src/main；
#   2. 只处理 Multiplayer-Dev 自 merge-base 以来真正改过的文件，其余不动；
#   3. 两边都改过的文件走 git merge-file 三方合并，不整文件覆盖；
#   4. 最后恢复 Android 专有路径。
# 本文件是纯 bash，缩进不影响执行，复制粘贴时即使丢了缩进也能跑。

set -euo pipefail

ORIGIN="${ORIGIN-origin}"
BR_DESKTOP="${BR_DESKTOP-DesktopMaster}"
BR_MP="${BR_MP-Multiplayer-Dev}"
BR_TARGET="${BR_TARGET-MDP-Android}"
BASE_TREE="${BASE_TREE-core/src/main}"
BASE_PKG="$BASE_TREE/java/com/shatteredpixel/shatteredpixeldungeon"
CONFLICT_STRATEGY="${CONFLICT_STRATEGY-ours}"
DELETE_REMOVED_FILES="${DELETE_REMOVED_FILES-false}"

ANDROID_PATHS=(
  "android/"
  "custom/seedfinder/"
  "custom/utils/CrashHandler.java"
  "scenes/TexturePackScene.java"
  "scenes/BackupSaveScene.java"
  "scenes/PackBuilderScene.java"
  "editor/NativeTexturePackEditor.java"
  "utils/DesktopFilePicker.java"
)

ref() {
  if [ -n "$ORIGIN" ]; then printf '%s/%s' "$ORIGIN" "$1"; else printf '%s' "$1"; fi
}

D_REF=$(ref "$BR_DESKTOP")
M_REF=$(ref "$BR_MP")
T_REF=$(ref "$BR_TARGET")

note() {
  echo "$*"
  if [ -n "${GITHUB_STEP_SUMMARY-}" ]; then printf '%s\n' "$*" >> "$GITHUB_STEP_SUMMARY"; fi
}

# ---------- 0) nosync 检查 ----------
COMMIT_MSG=$(git log -1 --pretty=%B)
COMMIT_SHA=$(git rev-parse HEAD)
COMMIT_AUTHOR=$(git log -1 --pretty=%an)
echo "Triggered by: $COMMIT_SHA ($COMMIT_AUTHOR)"
if printf '%s' "$COMMIT_MSG" | grep -qi "nosync"; then
  echo "::warning::Skipping sync due to 'nosync' in commit message"
  exit 0
fi

git config user.name "GitHub Actions"
git config user.email "actions@github.com"

# ---------- 1) 取分支并切到目标分支 ----------
if [ -n "$ORIGIN" ]; then
  git fetch origin "$BR_DESKTOP" "$BR_MP" "$BR_TARGET"
  git checkout -B "$BR_TARGET" "$T_REF"
fi
echo "DesktopMaster:   $(git rev-parse "$D_REF")"
echo "Multiplayer-Dev: $(git rev-parse "$M_REF")"

WORK=$(mktemp -d)

# ---------- 2) 备份 Android 专有代码 ----------
for p in "${ANDROID_PATHS[@]}"; do
  src="$BASE_PKG/$p"
  if [ -d "$src" ]; then
    mkdir -p "$WORK/$(dirname "$p")"
    cp -r "$src" "$WORK/$p"
    echo "backup dir:  $p"
  elif [ -f "$src" ]; then
    mkdir -p "$WORK/$(dirname "$p")"
    cp "$src" "$WORK/$p"
    echo "backup file: $p"
  else
    echo "backup skip: $p"
  fi
done

# ---------- 3) 铺 DesktopMaster 的最新核心代码 ----------
git checkout "$D_REF" -- "$BASE_TREE"
echo "DesktopMaster $BASE_TREE merged"

# ---------- 4) 叠加 Multiplayer-Dev 自 merge-base 以来的真实改动 ----------
MB=$(git merge-base "$D_REF" "$M_REF" || true)
if [ -z "$MB" ]; then
  echo "::warning::no merge-base between $BR_DESKTOP and $BR_MP, skip multiplayer overlay"
  MB=""
fi
echo "merge-base: ${MB:-<none>}"

APPLIED=0
MERGED=0
SKIPPED=0
CONFLICTS=""

if [ -n "$MB" ]; then
  git diff --name-only -z "$MB" "$M_REF" -- "$BASE_TREE" > "$WORK/mp_changed.z" || true
  CHANGED=$(tr -cd '\0' < "$WORK/mp_changed.z" | wc -c)
  echo "Multiplayer-Dev changed $CHANGED file(s) since merge-base"

  while IFS= read -r -d '' f; do
    if ! git cat-file -e "$M_REF:$f" 2>/dev/null; then
      SKIPPED=$((SKIPPED + 1))
      continue
    fi

    # DesktopMaster 自 merge-base 以来没动过 → 直接采用 Multiplayer-Dev 版本
    if git diff --quiet "$MB" "$D_REF" -- "$f"; then
      git checkout "$M_REF" -- "$f"
      APPLIED=$((APPLIED + 1))
      continue
    fi

    # 两边都改过 → 三方合并
    if [ "$CONFLICT_STRATEGY" = "skip" ]; then
      echo "::warning::both sides changed, keep DesktopMaster: $f"
      CONFLICTS="$CONFLICTS"$'\n'"- \`$f\` kept DesktopMaster"
      MERGED=$((MERGED + 1))
      continue
    fi

    if [ ! -f "$f" ]; then git show "$D_REF:$f" > "$f"; fi
    git show "$MB:$f" > "$WORK/base" 2>/dev/null || : > "$WORK/base"
    git show "$M_REF:$f" > "$WORK/theirs"
    cp "$f" "$WORK/ours"

    set +e
    git merge-file -p "$WORK/ours" "$WORK/base" "$WORK/theirs" > "$WORK/merged"
    RC=$?
    set -e

    if [ "$RC" -eq 0 ]; then
      cp "$WORK/merged" "$f"
      MERGED=$((MERGED + 1))
    else
      if [ "$CONFLICT_STRATEGY" = "theirs" ]; then
        cp "$WORK/theirs" "$f"
        KEPT="Multiplayer-Dev"
      else
        cp "$WORK/ours" "$f"
        KEPT="DesktopMaster"
      fi
      echo "::warning::conflict in $f ($RC hunk(s)) - kept $KEPT, please merge by hand"
      CONFLICTS="$CONFLICTS"$'\n'"- \`$f\` $RC conflicting hunk(s), kept $KEPT"
      MERGED=$((MERGED + 1))
    fi
  done < "$WORK/mp_changed.z"
fi

echo "overlaid=$APPLIED merged=$MERGED skipped=$SKIPPED"

# ---------- 5) DesktopMaster 已删除的文件：默认只报告 ----------
REMOVED=""
while IFS= read -r f; do
  if git cat-file -e "$D_REF:$f" 2>/dev/null; then
    continue
  fi
  rel="${f#"$BASE_PKG/"}"
  protected=false
  for p in "${ANDROID_PATHS[@]}"; do
    case "$rel" in
      "$p"*) protected=true ;;
      "${p%/}"/*) protected=true ;;
    esac
  done
  if [ "$protected" = true ]; then
    continue
  fi
  REMOVED="$REMOVED"$'\n'"- \`$f\`"
  if [ "$DELETE_REMOVED_FILES" = "true" ]; then
    rm -f "$f"
  fi
done < <(git ls-files "$BASE_TREE")
if [ -n "$REMOVED" ]; then
  echo "Files absent from DesktopMaster (DELETE_REMOVED_FILES=$DELETE_REMOVED_FILES):$REMOVED"
fi

# ---------- 6) 恢复 Android 专有代码 ----------
for p in "${ANDROID_PATHS[@]}"; do
  rm -rf "$BASE_PKG/$p"
done
for p in "${ANDROID_PATHS[@]}"; do
  if [ -e "$WORK/$p" ]; then
    mkdir -p "$BASE_PKG/$(dirname "$p")"
    cp -r "$WORK/$p" "$BASE_PKG/$p"
    echo "restore: $p"
  fi
done

# ---------- 7) 提交并推送 ----------
git add -A "$BASE_TREE"

if git diff --staged --quiet; then
  echo "No changes to commit"
  note "- 结果：无改动，MDP-Android 已是最新"
  exit 0
fi

{
  echo "Sync DesktopMaster + Multiplayer-Dev to MDP-Android (triggered by $COMMIT_SHA)"
  echo
  echo "Original commit by $COMMIT_AUTHOR:"
  printf '%s\n' "$COMMIT_MSG"
} > "$WORK/commit_msg.txt"
git commit -F "$WORK/commit_msg.txt"

if [ -n "$ORIGIN" ]; then
  PUSHED=false
  for i in 1 2 3; do
    git fetch origin "$BR_TARGET"
    if ! git pull --rebase --autostash origin "$BR_TARGET"; then
      echo "::warning::pull --rebase failed on attempt $i"
      sleep 5
      continue
    fi
    if git push origin "HEAD:$BR_TARGET"; then
      PUSHED=true
      break
    fi
    echo "::warning::push failed on attempt $i"
    sleep 5
  done
  if [ "$PUSHED" != true ]; then
    echo "::error::failed to push $BR_TARGET after 3 attempts"
    exit 1
  fi
fi

note "- merge-base: \`${MB:-none}\`"
note "- Multiplayer-Dev overlaid as-is: **$APPLIED**"
note "- three-way merged: **$MERGED**"
note "- skipped: **$SKIPPED**"
if [ -n "$CONFLICTS" ]; then
  note ""
  note "#### 需要人工复核的文件"
  note "$CONFLICTS"
fi
if [ -n "$REMOVED" ]; then
  note ""
  if [ "$DELETE_REMOVED_FILES" = "true" ]; then
    note "#### DesktopMaster 中已不存在，本次已删除的文件"
  else
    note "#### DesktopMaster 中已不存在、MDP-Android 仍保留的文件（未删除）"
  fi
  note "$REMOVED"
fi
note ""
note "- 结果：已推送 $(git rev-parse --short HEAD)"

rm -rf "$WORK"
