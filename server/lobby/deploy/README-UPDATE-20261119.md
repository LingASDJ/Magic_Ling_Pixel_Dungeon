# LobbyRelay 更新包（2026-11-19）

本包用于把 **47.109.62.104** 上的大厅服务器更新到支持以下功能的新版：

- 保留 2026-11-08 的全部能力：
  - 房间密码：`PASSWORD <密码>` / `JOIN <房间号> [密码]` / `LIST` 的 `locked` 字段；
  - 房主控制断线后保留房间 90 秒（`host_grace_seconds`），可用 `RESUME <code> <token>` 恢复。
- 新增房主控制命令 **`MAXPLAYERS <2~4>`**，服务器回 `MAXPLAYERS_OK <实际值>`；
  `LIST` 行的 `<上限>` 字段变为该房间的真实人数上限。
- 新 jar SHA-256：
  `9e29a57d5b4eb95c8b674900e829e2824c7f2892e0bc28d2dfc9d3dfd83fa860`。

## 文件

| 文件 | 说明 |
| --- | --- |
| `lobby-server.jar` | 新服务器 |
| `update-lobby.ps1` | 一键更新脚本（校验 SHA-256、停止任务、备份、替换、启动、检查、可回滚） |
| `verify-lobby.ps1` | 协议验证（CREATE 4 字段 / PASSWORD_OK / MAXPLAYERS_OK / LIST 上限与 locked） |
| `config.properties` | 仅在服务器缺少配置时复制；已有配置不会被覆盖 |
| `start-server.ps1` / `run-server.ps1` / `install-task.ps1` | 仅在服务器缺少对应脚本时复制 |

## 一键更新（服务器 RDP 内，管理员 PowerShell）

1. 把 `mlpd-lobby-update-20261119.zip` 复制到服务器，例如 `C:\mlpd-lobby-update.zip`，解压：

   ```powershell
   Expand-Archive -Path C:\mlpd-lobby-update.zip -DestinationPath C:\mlpd-lobby-update -Force
   ```

2. 执行更新：

   ```powershell
   powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\update-lobby.ps1
   ```

3. 期望输出包含 `VERIFY OK` / `Update finished.`，端口 28771、28772 为 LISTENING。

脚本只操作：

- 计划任务 `MLPD-Lobby`（停止 / 启动）
- `C:\mlpd-server\lobby-server.jar`（先备份为 `lobby-server.jar.bak-<时间>` 再替换）

**不会**修改或停止 Apache / MySQL / PostgreSQL / FileZilla / Node / HFS，
也不会重启整台服务器。

## 注意

- 更新会重启大厅服务，**当前所有房间会被清空**；玩家需要重新开房/加入。
- 如果服务器不是用计划任务、而是在前台窗口手动运行：先在窗口按 `Ctrl+C` 停止，
  再手动替换 jar 并用 `start-server.ps1` 启动。
- 已有 `C:\mlpd-server\config.properties` 不会被覆盖；如需写入
  `host_grace_seconds=90`，可手动添加（默认值已是 90）。
- 旧客户端仍可 `CREATE/JOIN`；不发送 `MAXPLAYERS` 时房间仍是默认 4 人上限。

## 回滚

```powershell
powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\update-lobby.ps1 -Rollback
```

使用 `C:\mlpd-server\lobby-server.jar.bak-*` 中最近的一份备份恢复并重启任务。

## 验证

服务器本机：

```powershell
powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\verify-lobby.ps1
```

开发机（需能访问 28771）：

```powershell
powershell -ExecutionPolicy Bypass -File .\verify-lobby.ps1 -Target 47.109.62.104 -Port 28771
```

期望输出含：

- `CREATE -> ROOM <code> <dataPort> <resumeToken>`（4 段）
- `PASSWORD -> PASSWORD_OK`
- `MAXPLAYERS -> MAXPLAYERS_OK 2`
- `LIST row -> ROOM <code> ... 2 1 <host>`（上限=2，locked=1）
- `VERIFY OK`

验证脚本会创建一个临时房间（名称 `verify-*`），关闭控制连接后房间在宽限期结束后自动消失。
