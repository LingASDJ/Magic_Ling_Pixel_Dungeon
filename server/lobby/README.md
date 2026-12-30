# LobbyRelay —— A 模式大厅 / 转发服务器

独立 Java 17 程序，做「房间配对 + 双向字节转发」，**不保存存档、不记录聊天**。
游戏世界仍由房主模拟，现有联机协议完全不变；为关闭 1.0 测试内容，服务器会
**只读镜像**房主→访客的版本/房间状态帧并原样转发，不做任何修改。

## 目录

```
server/
├── src/LobbyRelay.java       服务器源码
├── test/LobbyRelayTest.java  本地集成测试（不依赖游戏客户端）
├── build.sh                  编译 + 测试 + 打包
├── lobby-server.jar          构建产物
├── config.properties         运行配置
├── start-server.ps1          Windows 前台启动
├── start-server.bat          Windows 双击启动（CRLF）
├── run-server.ps1            计划任务用（日志写 logs/）
├── install-task.ps1          创建开机自启计划任务（需管理员 + 作者许可）
└── check-server.ps1          只读服务器状态检查（不改任何东西）
```

## 构建

在开发机（项目根目录）执行：

```bash
bash server/build.sh
```

会重新生成 `server/lobby-server.jar` 并跑全部集成测试（含 CREATE/JOIN/LIST/转发）。

## 本地运行

```bash
java -jar server/lobby-server.jar --config server/config.properties
```

默认监听：

- `28771`：大厅（CREATE / JOIN / 控制心跳）
- `28772`：数据（配对后原样转发）

## 部署到 Windows 服务器（只新增，不改现有程序）

以下步骤需要服务器管理员执行；**不要改动/停止服务器上已有的程序和服务**。

1. 新建独立目录，例如 `C:\mlpd-server\`。
2. 复制以下文件过去：
   - `lobby-server.jar`
   - `config.properties`
   - `start-server.ps1`
   - `run-server.ps1`
   - `install-task.ps1`（可选，仅用于开机自启）
3. 服务器上安装 Java 17（或把精简 JRE 放到 `C:\mlpd-server\jre\`，脚本会优先使用自带的 `jre\bin\java.exe`）。
4. 放行入站 TCP 28771 / 28772：
   - 云平台安全组（阿里云/腾讯云控制台）添加规则；
   - Windows 防火墙（管理员 PowerShell）：
     ```powershell
     netsh advfirewall firewall add rule name="MLPD Lobby 28771" dir=in action=allow protocol=TCP localport=28771
     netsh advfirewall firewall add rule name="MLPD Data 28772" dir=in action=allow protocol=TCP localport=28772
     ```
5. 手动测试启动：
   ```powershell
   powershell -ExecutionPolicy Bypass -File C:\mlpd-server\start-server.ps1
   ```
   看到 `LobbyRelay started: lobby=28771 data=28772` 即成功。
6. 开机自启（需作者/管理员许可）：
   ```powershell
   powershell -ExecutionPolicy Bypass -File C:\mlpd-server\install-task.ps1
   Start-ScheduledTask -TaskName "MLPD-Lobby"
   ```
7. 卸载：`Unregister-ScheduledTask -TaskName "MLPD-Lobby" -Confirm:$false`，然后删除 `C:\mlpd-server\`。

## 服务器状态检查（只读）

把 `check-server.ps1` 复制到服务器，管理员 PowerShell 运行：

```powershell
powershell -ExecutionPolicy Bypass -File check-server.ps1
```

脚本只读取：系统版本/资源/磁盘、Java、监听端口、防火墙、进程、计划任务、目录。
不会修改任何文件、服务、防火墙或进程。

## 配置项

| 键 | 默认 | 说明 |
|---|---|---|
| `lobby_port` | 28771 | 大厅端口 |
| `data_port` | 28772 | 数据端口 |
| `max_rooms` | 200 | 最大房间数 |
| `max_players_per_room` | 4 | 每房间总人数（含房主） |
| `room_idle_minutes` | 720 | 房间最长存活时间 |
| `handshake_timeout_seconds` | 10 | 文本握手超时 |
| `control_heartbeat_seconds` | 15 | 控制心跳间隔（记录用） |
| `control_timeout_seconds` | 45 | 控制连接空闲超时 |
| `host_grace_seconds` | 90 | 房主控制连接断开后保留房间、允许 `RESUME` 的宽限时间 |
| `data_idle_minutes` | 10 | 数据连接空闲超时 |
| `guest_wait_seconds` | 30 | 访客等待房主建数据连接的超时 |
| `rate_limit_per_minute` | 10 | 每 IP 每分钟 CREATE/JOIN 上限 |
| `list_rate_limit_per_minute` | 120 | 每 IP 每分钟 LIST（房间列表）上限 |
| `reject_notice_seconds` | 15 | 版本不符关闭房间后，保留房主控制连接展示反馈的秒数（0=立即断开） |
| `log_level` | INFO | INFO / FINE / WARNING / SEVERE |

## 协议（与游戏客户端约定）

### 房主控制连接（28771）

```
房主 -> 服务器：CREATE <房主名字>\n
服务器 -> 房主：ROOM <6位房间号> <数据端口> <RESUME令牌>\n
服务器 -> 房主：GUEST <访客编号> <一次性令牌>\n     （有访客加入时）
房主 -> 服务器：PING\n
服务器 -> 房主：PONG\n
房主 -> 服务器：MAXPLAYERS <2~4>\n              （可选；房间人数上限）
服务器 -> 房主：MAXPLAYERS_OK <实际上限>\n
房主 -> 服务器：PASSWORD <密码>\n               （可选；空=取消密码）
服务器 -> 房主：PASSWORD_OK\n
房主 -> 服务器：RESUME <房间号> <RESUME令牌>\n   （宽限期内恢复房间）
服务器 -> 房主：ROOM <房间号> <数据端口> <RESUME令牌>\n
```

### 客户端版本校验（只关闭联合对抗 / 异界同战，放行各自为战）

- 客户端建房控制协议不变（仍然只发 `CREATE <房主名>`），无需客户端配合上报。
- 服务器在转发房主→访客的数据时，只读解析两种游戏帧：
  - `VERSION`（帧类型 25）：载荷前 8 字节为 int 联机协议、int 客户端版本代码；
  - `ROOM_STATE`（帧类型 40）：格式 v5 起，模式位于载荷偏移 28
    （0=各自为战 SOLO，1=联合对抗 COOP，2=异界同战 CROSS）；压缩帧会先解压。
- 判定规则：房主联机协议 **低于 160**，或客户端版本代码为 **2026122700** 时，
  只开放各自为战；联合对抗、异界同战会在识别到模式后立即关闭房间。
- 关闭时房主会收到 `ERR 1.0测试内容，由于先前错误发行才可游玩，目前已经关闭。`
  （旧客户端会以“服务器响应异常：...”展示该行）。房间随即从房间列表移除，
  访客被断开且无法再加入；房主控制连接按 `reject_notice_seconds` 短暂保留
  展示反馈后断开。
- 因为 `CREATE` 阶段拿不到模式，为避免误伤各自为战，创建房间本身不会按版本关闭。
  若命中版本条件的房主选择联合对抗/异界同战，要到有访客完成握手、
  房主广播首个 `ROOM_STATE` 时才会被关闭；房主在没有任何访客时玩单人本地模式
  （无数据流经过服务器）无法被大厅识别。

### 访客连接（28771）

```
访客 -> 服务器：JOIN <6位房间号>\n
服务器 -> 访客：WAIT\n
服务器 -> 访客：PAIRED\n                    （之后是原始游戏字节）
服务器 -> 访客：ERR NOT_FOUND|FULL|ROOM_CLOSED|TIMEOUT|RATE_LIMIT\n
```

### 房间列表查询（28771，一次性连接）

```
客户端 -> 服务器：LIST\n
服务器 -> 客户端：ROOMS <房间数>\n
服务器 -> 客户端：ROOM <6位房间号> <当前人数> <上限> <locked> <房主名字>\n   （每个房间一行；locked=1 表示有密码，房主离线宽限期的房间不列出）
服务器 -> 客户端：END\n
```

- 房主名字放在行末，允许包含空格；客户端按前 4 个 token 切分。
- 房间数包含房主（最少 1）；已满/等待中的访客都计入人数。
- LIST 使用独立限流桶，不影响 CREATE/JOIN；客户端约每 2 秒查询一次。

### 数据连接（28772）

```
房主 -> 服务器：DATA <房间号> <访客编号> <令牌>\n
服务器 -> 房主：OK\n
服务器 -> 访客：PAIRED\n
（之后两个 socket 原样双向转发，不解析内容）
```

## 安全说明

- 明文 TCP，不保存玩家存档/聊天；只保存内存中的房间状态。
- 6 位房间号 + 每 IP 限速；房间号可被猜测，后续可加房间密码/TLS。
- 服务器进程建议以非管理员专用账号运行；只监听 28771/28772。
- 不要把它和服务器上现有程序的端口混用；`check-server.ps1` 会列出当前监听端口。

## 限制（v1）

- 观战视频暂不走服务器（游戏内视频通道使用 28772，与数据口冲突）；服务器模式下观战会被明确拒绝。
- 服务器重启后所有房间消失，玩家需重新开房/加入。
- B 模式（服务器权威、所有玩家连同一存档）尚未实现。
