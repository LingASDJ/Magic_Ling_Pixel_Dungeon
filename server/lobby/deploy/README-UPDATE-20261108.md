# LobbyRelay 更新包（2026-11-08）

本包用于把 **47.109.62.104** 上的大厅服务器更新到支持以下功能的新版：

- 房间密码：房主 `PASSWORD <密码>`（空 = 清除），服务器回 `PASSWORD_OK`
- 访客 `JOIN <房间号> [密码]`，密码错误返回 `ERR PASSWORD`
- `LIST` 行新增 `locked` 字段：`ROOM <code> <players> <max> <locked> <hostName>`
- 房主控制断线后保留房间 90 秒（`host_grace_seconds`），可用 `RESUME <code> <token>` 恢复

## 文件

| 文件 | 说明 |
| --- | --- |
| `lobby-server.jar` | 新服务器（SHA-256 `1025e6a920c806d15207189aa3997dd996377104706cb9dac99ac8007b201722`） |
| `update-lobby.ps1` | 一键更新脚本（校验、停止任务、备份、替换、启动、检查） |
| `verify-lobby.ps1` | 协议验证（CREATE 4 字段 / PASSWORD_OK / LIST locked） |
| `config.properties` | 仅在服务器缺少配置时复制；已有配置不会被覆盖 |
| `start-server.ps1` / `run-server.ps1` / `install-task.ps1` | 仅在服务器缺少对应脚本时复制 |

## 一键更新（在服务器 RDP 内，管理员 PowerShell）

1. 将 `mlpd-lobby-update-20261108.zip` 复制到服务器，例如 `C:\mlpd-lobby-update.zip`，然后解压：

   ```powershell
   Expand-Archive -Path C:\mlpd-lobby-update.zip -DestinationPath C:\mlpd-lobby-update -Force
   ```

2. 执行更新：

   ```powershell
   powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\update-lobby.ps1
   ```

3. 成功时会看到：

   ```
   === Status ===
     port 28771: LISTENING (PID ...)
     port 28772: LISTENING (PID ...)
   ...
   VERIFY OK
   Update finished.
   ```

脚本只会操作：

- 计划任务 `MLPD-Lobby`（停止 / 启动）
- `C:\mlpd-server\lobby-server.jar`（先备份为 `lobby-server.jar.bak-<时间>` 再替换）

**不会**修改或停止 Apache / MySQL / PostgreSQL / FileZilla / Node / HFS，也不会重启整台服务器。

## 注意

- 更新会重启大厅服务，**当前所有房间会被清空**；玩家需要重新开房/加入。
- 如果服务器不是用计划任务、而是在前台窗口手动运行：先在窗口按 `Ctrl+C` 停止，再运行脚本；脚本找不到计划任务时会提示手动启动命令。
- 如果 28771/28772 被其他非 `lobby-server.jar` 进程占用，脚本会报错并退出，不会杀未知进程。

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

- `CREATE -> ROOM <code> <dataPort> <resumeToken>`（4 段，旧版只有 3 段）
- `PASSWORD -> PASSWORD_OK`
- `LIST row -> ROOM <code> ... 1 <host>`（第 5 段 `locked=1`）
- `VERIFY OK`

验证脚本会创建一个临时房间（名称 `verify-*`），关闭控制连接后房间在宽限期结束后自动消失。
