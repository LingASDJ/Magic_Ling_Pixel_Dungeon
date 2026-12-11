# LobbyRelay 部署说明（47.109.62.104）

服务器：Alibaba Cloud ECS / Windows Server 2022 Datacenter / 2 核 / 3950 MB RAM
检查时间：2026-11-03

## 检查结论

- 已安装 Java 17：`C:\Program Files\Microsoft\jdk-17.0.14.7-hotspot`
- 28771 / 28772 当前空闲
- Windows 防火墙三个配置全部关闭（不需要加本机入站规则）
- C: 剩余 7.6 GB，足够
- 空闲内存只有约 303 MB → 本包用 `-Xms32m -Xmx128m -XX:+UseSerialGC`
- 现有程序：Apache(80/443)、MySQL(3306/3307)、PostgreSQL(5432)、FileZilla(1145)、Node(3000/3100/3200)、HFS(200/51999) 等
- **不要修改、停止或重启这些现有程序**

## 需要复制到服务器的文件

把本目录（`server\deploy`）整个复制到服务器的 `C:\mlpd-server\`：

```
C:\mlpd-server\
├── lobby-server.jar
├── config.properties
├── start-server.ps1
├── start-server.bat
├── run-server.ps1
├── install-task.ps1
├── check-server.ps1
└── README.md
```

可以用 RDP 剪贴板直接复制，或把 `server\mlpd-lobby-deploy.zip` 复制过去后解压：

```powershell
Expand-Archive -Path C:\mlpd-lobby-deploy.zip -DestinationPath C:\mlpd-server -Force
```

`C:\mlpd-server\` 是新建目录，不会覆盖任何现有程序。

## 第一步：先手动启动验证（不装服务）

在服务器上用**管理员 PowerShell**：

```powershell
powershell -ExecutionPolicy Bypass -File C:\mlpd-server\start-server.ps1
```

看到类似输出即成功：

```
[2026-11-03 ...] [INFO] LobbyRelay started: lobby=28771 data=28772 maxRooms=200 maxPlayers=4 heartbeat=15s
```

保持这个窗口开着。注意 `start-server.ps1` 会自动寻找 `java`（PATH 或 `C:\Program Files\Microsoft\jdk-*\bin\java.exe`）。

## 第二步：阿里云安全组放行端口

在阿里云 ECS 控制台：

1. 实例 → 安全组 → 配置规则 → 入方向 → 手动添加
2. 添加两条规则：
   - 协议类型：自定义 TCP；端口范围：`28771/28771`；授权对象：`0.0.0.0/0`
   - 协议类型：自定义 TCP；端口范围：`28772/28772`；授权对象：`0.0.0.0/0`

Windows 防火墙已关闭，不需要额外加规则。

> 如果安全组不是你能改的，需要作者在控制台添加；没有这两条规则，外网无法连接。

## 第三步：从外部验证

在开发机 PowerShell 执行：

```powershell
Test-NetConnection 47.109.62.104 -Port 28771
Test-NetConnection 47.109.62.104 -Port 28772
```

两项都返回 `TcpTestSucceeded : True` 才继续。

## 第四步：游戏实测

双方使用**正式版** `mp\lines\stable\dist\`（新界面/协议 10）：

1. 房主：联机 → 大厅「开房」→ 进入房间界面 → 「选择存档」（已有档或空档新建）→ 「选择英雄」→「开始游戏」。
2. 访客：联机 → 大厅房间列表点击房间（或「加入房间」手输 6 位房间号）→ 房间界面选英雄 → 等房主开始。
3. 验证：大厅房间列表刷新、房间号/玩家列表、存档广播、访客已有存档时锁定、开始游戏、房主「返回房间」后双方回房间并可「继续对局」。

> 新服务器同时支持旧客户端 `CREATE/JOIN`；但**桌面客户端协议已升级**，双方必须使用同一新包（正式版 10 / 开发版 11），旧 APK（协议 6）不能与新桌面端联机。开发版 `dist-dev`（协议 11）与正式版不能混连。

## 第五步：验证通过后再设开机自启

**先停止手动启动的服务器窗口**（在该窗口按 `Ctrl+C`），否则计划任务启动时会和手动实例抢 28771/28772 端口。

然后在管理员 PowerShell 执行：

```powershell
powershell -ExecutionPolicy Bypass -File C:\mlpd-server\install-task.ps1
Start-ScheduledTask -TaskName MLPD-Lobby
```

检查任务状态、端口和日志：

```powershell
Get-ScheduledTask -TaskName MLPD-Lobby | Format-List TaskName,State
Get-ScheduledTaskInfo -TaskName MLPD-Lobby
Get-NetTCPConnection -State Listen -LocalPort 28771,28772
Get-Content C:\mlpd-server\logs\lobby-*.log -Tail 20
```

任务说明：

- 任务名 `MLPD-Lobby`，触发器 `AtStartup`，以 `SYSTEM` 身份运行，开机不需要登录。
- `run-server.ps1` 会把控制台输出写到 `C:\mlpd-server\logs\lobby-YYYYMMDD.log`。
- 任务失败时 Windows 会按脚本设置重试（最多 3 次，间隔 1 分钟）。
- 以后升级 jar：先 `Stop-ScheduledTask -TaskName MLPD-Lobby`，替换 `lobby-server.jar`，再 `Start-ScheduledTask -TaskName MLPD-Lobby`。
- 卸载：`Unregister-ScheduledTask -TaskName MLPD-Lobby -Confirm:$false`。

> 不需要重启整台服务器来测试自启；先 `Stop-ScheduledTask` / `Start-ScheduledTask` 验证即可。如确实要验证开机自启，请先与作者确认可以重启服务器。

## 资源监控

服务器空闲内存只有约 300 MB，启动后请检查：

```powershell
Get-Process java | Select-Object Id, @{n='WorkingSetMB';e={[math]::Round($_.WorkingSet64/1MB)}}, @{n='PrivateMB';e={[math]::Round($_.PrivateMemorySize64/1MB)}}
```

如果 Java 进程占用过大或系统明显变慢，先停止我们的服务（不影响现有程序），把 `start-server.ps1`/`start-server.bat` 里的 `-Xmx128m` 改为 `-Xmx96m` 或 `-Xmx64m` 再试。

## 更新到「房间列表」版本（2026-11-07）

新客户端需要服务器支持 `LIST` 房间列表查询；**只替换 lobby-server.jar 并重启 MLPD-Lobby 任务即可**，不需要重启整台服务器。

```powershell
Stop-ScheduledTask -TaskName MLPD-Lobby
Copy-Item C:\mlpd-lobby-deploy\lobby-server.jar C:\mlpd-server\lobby-server.jar -Force
Copy-Item C:\mlpd-lobby-deploy\config.properties C:\mlpd-server\config.properties -Force
Start-ScheduledTask -TaskName MLPD-Lobby
Get-Content C:\mlpd-server\logs\lobby-$(Get-Date -Format yyyyMMdd).log -Tail 20
```

注意：
- 重启会清空当前所有房间；已有对局需要重新开房。
- 旧客户端仍可 CREATE/JOIN；新客户端的房间列表需要新服务器。
- 回滚：替换回旧 `lobby-server.jar` 后重启任务。

## 停止 / 回滚

仅停止我们的服务：

```powershell
Stop-ScheduledTask -TaskName MLPD-Lobby
# 如果是手动窗口启动：在该窗口按 Ctrl+C
```

彻底移除：

```powershell
Unregister-ScheduledTask -TaskName MLPD-Lobby -Confirm:$false
Remove-Item -Recurse -Force C:\mlpd-server
```

如需撤销安全组规则，在阿里云控制台删除 28771/28772 两条入站规则。

## 禁止事项

- 不要修改、停止、重启 Apache / MySQL / PostgreSQL / FileZilla / Node / HFS 等现有程序。
- 不要修改 Windows 防火墙（当前为关闭状态，保持原样）。
- 不要重启整台服务器；只允许停止/启动 `MLPD-Lobby` 这个新增任务。

## 2026-11-08 更新：房间密码

- 新 jar 支持房主 `PASSWORD` 控制命令、访客 `JOIN <code> [password]` 与
  `LIST` 的 `locked` 字段；旧 jar 不支持密码。
- 升级：`Stop-ScheduledTask -TaskName MLPD-Lobby` → 覆盖 `lobby-server.jar` →
  `Start-ScheduledTask -TaskName MLPD-Lobby`；重启会清空现有房间。

## 2026-11-08 更新：后台重连 / RESUME

- 新 jar 支持房主 `RESUME <code> <token>`、90 秒宽限（`host_grace_seconds`），
  并保留房间密码/LIST locked。
- 客户端对应版本：稳定/开发/APK v0.2.0（§78）。

## 2026-11-19 更新：房间人数上限（MAXPLAYERS）

- 新 jar 保留 2026-11-08 的 `PASSWORD` / `LIST locked` / `RESUME` /
  `host_grace_seconds=90`，新增房主控制命令 `MAXPLAYERS <n>`，
  服务器回 `MAXPLAYERS_OK <实际值>`；`LIST` 的 `<上限>` 字段变为真实值。
- 新 jar SHA-256：
  `9e29a57d5b4eb95c8b674900e829e2824c7f2892e0bc28d2dfc9d3dfd83fa860`。
- 客户端只在人数不是 4 时发送 `MAXPLAYERS 2/3`；旧服务器会忽略该命令，
  客户端仍按房主设置拒绝超员，只是大厅列表仍显示 4 人上限。

### 升级步骤（在服务器 RDP 内，管理员 PowerShell）

推荐用更新包里的脚本（会校验 SHA-256、备份旧 jar、停止/启动任务）：

```powershell
# 1) 把 mlpd-lobby-update-20261119.zip 复制到服务器并解压
Expand-Archive -Path C:\mlpd-lobby-update-20261119.zip -DestinationPath C:\mlpd-lobby-update -Force

# 2) 一键更新（只操作 MLPD-Lobby 任务和 C:\mlpd-server\lobby-server.jar）
powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\update-lobby.ps1
```

如果服务器没有计划任务、是前台窗口手动运行：

```powershell
# 先在运行服务器的窗口按 Ctrl+C 停止，然后：
Copy-Item C:\mlpd-lobby-update\lobby-server.jar C:\mlpd-server\lobby-server.jar -Force
powershell -ExecutionPolicy Bypass -File C:\mlpd-server\start-server.ps1
```

更新会重启大厅服务，**当前所有房间会被清空**；玩家需要重新开房/加入。
不要重启整台服务器，不要修改/停止 Apache、MySQL、PostgreSQL、FileZilla、
Node、HFS 等现有程序。

### 验证

服务器本机或开发机：

```powershell
powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\verify-lobby.ps1 [-Target 47.109.62.104]
```

期望看到：

- `CREATE -> ROOM <code> <dataPort> <resumeToken>`（4 段）
- `PASSWORD -> PASSWORD_OK`
- `MAXPLAYERS -> MAXPLAYERS_OK 2`
- `LIST row -> ROOM <code> ... 2 1 <host>`（第 4 段上限=2，第 5 段 locked=1）
- `VERIFY OK`

回滚：

```powershell
powershell -ExecutionPolicy Bypass -File C:\mlpd-lobby-update\update-lobby.ps1 -Rollback
```

回滚会使用 `C:\mlpd-server\lobby-server.jar.bak-*` 中最近的一份备份。
