# 每日挑战服务端 v7 更新（2026-12-05）

v7 = **v6（周榜性能 + 作者 v3 分数修正）** + **UUID 封禁 / 管理接口 / 命令行客户端**。

本次是安全更新：被封禁的 UUID 不能进入每日挑战（新客户端），也不能提交每日/重玩成绩
（所有客户端）。历史成绩保留，不自动删除。
封禁原因会随 `1003` 响应返回（`data.reason`，`message` 也带「封禁原因：...」），
新客户端进入每日挑战时显示「封禁原因：<原因>」。

## 一、相对 v6 的改动

| 文件 | 改动 |
| --- | --- |
| `db.js` | 新增 `banned_players` 表；新增 `isPlayerBanned` / `banPlayer` / `unbanPlayer` / `listBannedPlayers`。 |
| `routes/daily.js` | `/today?playerId=` 封禁检查；`/submit` 封禁检查；新增错误码 `1003`。 |
| `routes/admin.js` | **新增**：`/admin/ban`、`/admin/remove`、`/admin/list`、`/admin/check`，全部需要管理令牌。 |
| `utils/adminAuth.js` | **新增**：读取/自动生成 `admin-token.txt`，校验 Bearer / X-Admin-Token。 |
| `app.js` | 挂载管理路由；启动时初始化令牌；终端下支持 `/ban`、`/remove`、`/bans` 控制台命令。 |
| `admin.js` | **新增**：独立命令行客户端（ban/remove/list/check）。 |
| `.gitignore` | 忽略 `admin-token.txt`。 |
| `test-ban.js` | **新增**：封禁名单数据库回归测试。 |
| `test-admin-routes.js` | **新增**：管理接口 + `/today` 封禁端到端测试。 |
| `README.md` | 增加封禁、管理接口、命令行客户端说明。 |

### 兼容性

- 旧客户端不带 `playerId` 请求 `/today`：行为不变，仍能获取种子并进入。
- 旧客户端提交时 `playerId` 已存在（提交接口原本就带），所以 `/submit` 封禁对所有版本生效。
- 新客户端 `/today` 带 `playerId`：封禁者会在进入阶段收到 `1003` 并显示封禁提示。
- 没有数据库结构迁移脚本；`banned_players` 由 `CREATE TABLE IF NOT EXISTS` 自动建立。
- 历史成绩保持不变（按用户选择：封禁只禁止以后）。

## 二、部署步骤

1. 备份服务器上的旧文件：
   ```powershell
   $d = "C:\path\to\daily"
   Copy-Item "$d\db.js" "$d\db.js.bak-20261205-v7"
   Copy-Item "$d\app.js" "$d\app.js.bak-20261205-v7"
   Copy-Item "$d\routes\daily.js" "$d\routes\daily.js.bak-20261205-v7"
   Copy-Item "$d\daily.db" "$d\daily.db.bak-20261205-v7"
   Copy-Item "$d\README.md" "$d\README.md.bak-20261205-v7"
   ```
2. 用本包覆盖/新增：
   - `db.js`
   - `app.js`
   - `routes\daily.js`
   - `routes\admin.js`（新增）
   - `utils\adminAuth.js`（新增）
   - `admin.js`（新增）
   - `README.md` / `DEPLOY-v7.md`
   - `test-ban.js` / `test-admin-routes.js`（仅测试用）
3. 用原先启动每日服务的方式重启 Node（计划任务 / pm2 / 手动窗口）。
   **不要重启整台服务器，不要动 Apache/MySQL 等其他程序。**

   先在服务器上确认每日 Node 服务的启动方式（只读命令）：

   ```powershell
   Get-CimInstance Win32_Process -Filter "Name='node.exe'" | Select-Object ProcessId, CommandLine
   Get-ScheduledTask | Where-Object { $_.Actions.Arguments -match 'app\.js' } |
       Select-Object TaskName, State
   ```

   然后按实际方式重启：

   - **手动窗口**：在运行 `node app.js` 的窗口按 Ctrl+C，再重新执行 `node app.js`（或 `npm start`）。
   - **计划任务**：`Stop-ScheduledTask -TaskName "<任务名>"`，再 `Start-ScheduledTask -TaskName "<任务名>"`。
   - **pm2**：`pm2 list` 找到名字后 `pm2 restart <name>`。
   - **NSSM/Windows 服务**：`Restart-Service "<服务名>"`。

4. 管理令牌：
   - 推荐设置环境变量 `MLPD_ADMIN_TOKEN`（强随机字符串）；或
   - 让服务端首次启动自动生成 `admin-token.txt`，启动日志会打印该文件路径。
   - 如果服务由计划任务/服务启动，环境变量要写在启动脚本里（在 `node app.js` 之前）：
     ```powershell
     $env:MLPD_ADMIN_TOKEN = "替换为强随机字符串"
     ```
   - `admin-token.txt` 与 `daily.db` 同级，不在 `public/` 静态目录内。
5. 启动日志应出现：
   ```
   [ADMIN] 管理接口已启用: /MLPD/api/v1/daily/admin
   [ADMIN] 命令：/ban <uuid> [原因] | /remove <uuid> | /bans | /help
   ```

## 三、验证

本地（服务器 daily 目录）：

```powershell
node test-ban.js
node test-admin-routes.js
```

远程（把 `<TOKEN>` 换成管理令牌；证书正常时不要加 `-k`）：

```powershell
# 1) 未封禁玩家能拿到配置
curl.exe -s "https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily/today?playerId=test-uuid-1"

# 2) 封禁
curl.exe -s -X POST "https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily/admin/ban" -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d "{\"uuid\":\"test-uuid-1\",\"reason\":\"test\"}"

# 3) 再取配置，应返回 code=1003，data.reason 和 message 带 "test"
curl.exe -s "https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily/today?playerId=test-uuid-1"

# 4) 查看/解除
curl.exe -s "https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily/admin/list" -H "Authorization: Bearer <TOKEN>"
curl.exe -s -X POST "https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily/admin/remove" -H "Authorization: Bearer <TOKEN>" -H "Content-Type: application/json" -d "{\"uuid\":\"test-uuid-1\"}"
```

命令行客户端：

```powershell
node admin.js ban <uuid> "修改存档刷分"
node admin.js list
node admin.js remove <uuid>
```

服务端控制台（直接运行 `node app.js` 时）：

```
/ban <uuid> [原因]
/remove <uuid>
/bans
/help
```

例如管理员输入 `/ban 7e324949-... 123`，该玩家进入每日挑战时会看到
「封禁原因：123」；旧客户端在提交成绩时会看到同样的原因。

## 四、回滚

把备份的 `db.js`、`app.js`、`routes\daily.js` 覆盖回去，删除/保留新增文件均可，
重启 Node。`banned_players` 表留在数据库中无害；如需恢复历史成绩也无需回滚数据库。
本次没有修改已有表结构或已有分数。

## 五、已知限制

- UUID 由客户端本地生成（`mp_daily_uuid.txt`）；删除文件会得到新 UUID。
  封禁只能阻止已知 UUID，不能阻止换新身份。这是客户端身份机制的固有限制。
- 旧客户端不向 `/today` 发送 `playerId`，因此仍能进入每日挑战；但 `/submit` 会被拒绝，
  成绩不会进入日榜/重玩榜。
- 封禁不会自动清理历史排行榜记录（按用户选择保留）。如需清理，后续可另行提供工具。
- 管理令牌通过 HTTPS 传输；请使用强随机值，不要提交到仓库。
