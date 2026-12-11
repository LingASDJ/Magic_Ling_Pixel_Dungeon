# 魔棱地牢 联机开发线

本目录对应 `official-dev` / `android-dev` 开发线，联机协议 **152**，游戏版本
**1.0.0-INDEV**（Android `1.0.0`，versionCode `2147483000`）。

> 开发线以 `f3738a371`（V0.9.8.1 部分 UI 大修）为基线；已通过 merge commit
> 合并上游 `91ef1280b`（V0.9.9.0）的新武器、新主界面、LibGDX Shader 与修复，
> 并在 `GameScene`、`Hero`、`Dungeon`、`Level`、`Mob`、`ItemSprite` 等
> 文件上保留联机钩子。

## 模式

- **各自为战（SOLO）**：共享地图布局，各端独立模拟；同步位置/血量/聊天/幽灵。
- **联合对抗（COOP）**：房主权威共享世界，怪物、物品、地形、战斗、回合全同步。
- **异界同战（CROSS）**：同一规则各自随机世界；每 5 层 Boss 前集合，共享 Boss 血量。

## 主要功能

### 大厅 / 房间
- 大厅服务器 A 模式：6 位房间号、房间列表、密码、房间名、人数上限、断线恢复。
- 开房设置：模式、2~100 人、房间名/密码、选档/新建档、世界详情、其他设置。
- 个人资料：UUID、徽章、历史最高分；玩家列表、英雄详情。
- 聊天/联机日志；指令 `/list`、`/kick`、`/kickid`、`/op`、`/dop`、`/auto`、`/title`。
- 房主/管理员踢人与管理员授予；房主开局、返回房间、重生；访客重连/持久世界。
- 多人缓存管理；Android 前后台保活/重连桥接。

### 联合对抗同步
- `BigSync` 楼层快照、层档请求/哈希、离层物品堆缓存。
- 物品拾取申请/授权/拒绝、丢弃登记、开箱最终堆、商店库存、金币汇款。
- 怪物代理/镜像、所有权、伤害请求与回传、AI 状态、表现事件、经验归属。
- 楼层主控：离层模拟、层档交接 ACK/重试、FLOOR_RELAY。
- 共享回合：严格按“同一怪被至少两名玩家自然视野看到，或同一怪同时看到/
  追击至少两人”触发；Boss 层全层共享；死亡/退出立即移交回合。
- 地形/陷阱/植物/范围效果/羊群/NPC 同步；陷阱状态只减不增。
- Boss 楼梯等待、副本 Boss 投票与整层复制、CROSS 共享 Boss 血量、Boss 战利品份额。

### 联机玩法
- 联机菜单（两列）：踢人、设置管理员、观战、标点。
- 观战：同层/跨层、极短平滑跟随、隐藏 HUD 并禁用隐藏按钮、被观战者视野同步
  （不写入 visited/不解锁探索）、双方文字提示。
- PvP：房间开关；法杖/弓/投掷武器伤害；仅交战双方 8 秒共享回合；PvP 关闭时
  屏蔽队友主动伤害（范围药水/陷阱例外）。
- 模式投票：普通/金蝶/染血金币；到达第 0 层楼梯点击加入等待队伍，全员到齐通过；
  仅发起者可取消；未到达者仅聊天提示。
- 标点：地图标点、屏幕外边缘箭头。
- `/title` 全屏大字；第 0 层 NPC/掉落不共享；直面灾厄访客同样获得藏品。
- 动画同步：法杖 MagicMissile/Beam、投掷物/弓箭、雷杖闪电、物品落地、攻击动画。

## 协议帧

- 核心帧沿用 1-131；开发线新增（均 <128，避免与 0x80 gzip 标志冲突）：
  - `SPECTATE_FOV_REQ=10`、`SPECTATE_FOV=59`
  - `MODE_VOTE_REQ/START/ANSWER/RESULT/CANCEL/JOIN/STATE=33~39`
  - `SPECTATE_REQ/STATE/STOP/FLOOR/SNAPSHOT_REQ/SNAPSHOT=49~54`
  - `PVP_HIT_REQ/DAMAGE/STATE/ACTION_DONE=55~58`
  - `SHOP_CLOSED/BOSS_STAIRS_REQ/STATE/CANCEL=84~87`
  - `TITLE=88`、`MARK_EVENT=89`

## 构建

- 桌面：`bash mp/dev.sh`（`official-dev` → `dist-dev/game.jar` → 15 秒冒烟）
- Android：`cd android-dev && ./gradlew :core:assembleDebug`，再 zipalign +
  testkey 签名。
- 大厅服务器：`server/lobby/`，`bash build.sh` 生成 `lobby-server.jar`。

## Android

Android 构建树 `android-dev` 与桌面共用 core。`Mp.java` 的看门狗已改为
只使用 `Thread.getAllStackTraces()` 与 `FileOutputStream`，不再依赖
`java.lang.management`，可直接被 Android CI 同步。Android APK 包名
`.indev`、testkey 签名、versionCode `2147483000`，与桌面共用协议 152。

## 验证状态

- 桌面编译/15 秒冒烟、Android 编译/打包/签名、协议无头测试通过。
- 全部联机玩法仍未真机/双端实测；大厅服务器房间名功能需要把
  `server/lobby/deploy/lobby-server.jar` 部署到公共服务器。
