# 魔绫联机版：Boss / NPC 多人适配 API

版本：协议 146 / 开发线 1.0.0-INDEV  
入口：`com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpPartyApi`

作者写新 Boss、特殊层脚本、NPC 时，把“唯一英雄”的写法换成下面几个方法即可。

## 1. 最常用

```java
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpPartyApi;

// 原来只锁房主
Char target = Dungeon.hero;

// 多人适配：返回当前视野内最近的存活玩家（房主 Hero 或访客代理）
Char target = MpPartyApi.nearestTarget(this);
if (target == null) {
    // 没有可见玩家：等待 / 换目标 / 回房主，由 Boss 自行决定
    return false;
}
```

```java
// 原来
if (ch == Dungeon.hero) { ... }

// 多人适配
if (MpPartyApi.isPartyPlayer(ch)) { ... }
```

## 2. 全部 API

| 方法 | 说明 |
| --- | --- |
| `MpPartyApi.isActive()` | 是否处于多人联机战斗 |
| `MpPartyApi.targets()` | `List<Char>`，当前权威端全部存活玩家 |
| `MpPartyApi.nearestTarget(source)` | 当前视野内最近的存活玩家；没有返回 `null` |
| `MpPartyApi.nearestTargetPos(source, fallback)` | 最近可见玩家所在格；没有返回 `fallback` |
| `MpPartyApi.isPartyPlayer(c)` | 是否是玩家目标（房主 Hero 或访客代理） |
| `MpPartyApi.interrupt(c)` | 打断玩家当前动作（代理安全忽略） |
| `MpPartyApi.teleportPartyTo(cell)` | 把全队传送到该格附近的安全空格 |

## 3. 常见改法

### 单体技能 / 瞄准 / 击退

```java
Char target = MpPartyApi.nearestTarget(this);
if (target != null) {
    // 以 target.pos 为目标
}
```

### 范围技能

```java
for (Char c : MpPartyApi.targets()) {
    // 对每个玩家结算
}
```

### 阶段切换 / 安全层 / 全队传送

```java
MpPartyApi.teleportPartyTo(anchorCell);
```

### 打断

```java
if (MpPartyApi.isPartyPlayer(ch)) {
    MpPartyApi.interrupt(ch);
}
```

## 4. 注意

- API 返回 **`Char`**，不是 `Hero`。  
  **不要强转 `Hero`**；访客在权威端是 `GuestHeroProxy extends Mob`，没有背包/天赋字段。
- 如果 Boss 必须读取 Hero 专属字段（`belongings`、`talents`、`subClass`、职业资源等），
  仅靠目标 API 不够，需要额外的“访客 Hero 权威镜像”；请先和联机侧确认。
- `nearestTarget` 会跳过隐身和不可见玩家；睡眠/追击状态由 Boss 自己按现有 AI 规则判断。
- `targets()` 只包含当前权威端（房主或楼层主控）同层的存活玩家。
- 单机/没有访客时，这些 API 仍然可用：
  - `targets()` 返回房主英雄；
  - `nearestTarget()` 等价于原来锁 `Dungeon.hero`；
  - 行为与旧代码一致。

## 5. 建议作者采用的约定

1. Boss 内需要目标时，**统一先取一个 `Char target`**，不要在方法各处直接读 `Dungeon.hero`；
2. 判断“是不是玩家”用 `MpPartyApi.isPartyPlayer(c)`，不要用 `c == Dungeon.hero`；
3. 需要“玩家数量/全队”时用 `targets()`，不要假设只有 1 个；
4. 需要“只有房主”的旧逻辑（例如只有房主能触发的全局剧情）时，保留 `Dungeon.hero` 并注明；
5. 新增 Boss 若大量使用 Hero 专属逻辑，提前和联机侧沟通，可能需要补充代理能力或改为 `Char` 实现。
