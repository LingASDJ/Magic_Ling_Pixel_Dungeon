const express = require('express');
const cors = require('cors');
const https = require('https');
const fs = require('fs');
const path = require('path');
const readline = require('readline');
const {
  initDatabase,
  banPlayer,
  unbanPlayer,
  listBannedPlayers
} = require('./db');
const dailyRouter = require('./routes/daily');
const adminRouter = require('./routes/admin');
const { getAdminToken, TOKEN_FILE } = require('./utils/adminAuth');

const app = express();
// Matches the port used by the game client's DailyServiceImpl.
const PORT = process.env.PORT || 28773;

// 中间件
app.use(cors());
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));

// 静态文件
app.use(express.static(path.join(__dirname, 'public')));

// API 路由（管理接口先挂载，二者路径不冲突）
app.use('/MLPD/api/v1/daily/admin', adminRouter);
app.use('/MLPD/api/v1/daily', dailyRouter);

// 根路径重定向到排行榜页面
app.get('/', (req, res) => {
  res.redirect('/index.html');
});

function printAdminHelp() {
  console.log('[ADMIN] 命令：/ban <uuid> <原因> | /remove <uuid> | /bans | /help（控制台封禁默认永久）');
}

/** 在直接运行 node app.js 的终端里提供本地封禁命令。 */
function initAdminConsole() {
  if (!process.stdin || !process.stdin.isTTY) {
    return;
  }
  const rl = readline.createInterface({ input: process.stdin, output: process.stdout });
  rl.on('line', (line) => {
    const text = String(line || '').trim();
    if (!text) return;
    const parts = text.split(/\s+/);
    const cmd = parts[0].toLowerCase();
    try {
      if (cmd === '/ban') {
        const uuid = parts[1] || '';
        const reason = parts.slice(2).join(' ').trim();
        if (!uuid || !reason) {
          console.log('[ADMIN] 用法：/ban <uuid> <原因>');
          return;
        }
        const result = banPlayer(uuid, reason, 0);
        console.log(`[ADMIN] 已封禁 ${result.playerId}（${result.reason}）`);
      } else if (cmd === '/remove') {
        const uuid = parts[1] || '';
        if (!uuid) {
          console.log('[ADMIN] 用法：/remove <uuid>');
          return;
        }
        const removed = unbanPlayer(uuid);
        console.log(removed
            ? `[ADMIN] 已解除封禁 ${uuid.trim().toLowerCase()}`
            : `[ADMIN] ${uuid} 不在封禁名单中`);
      } else if (cmd === '/bans' || cmd === '/list') {
        const bans = listBannedPlayers();
        if (bans.length === 0) {
          console.log('[ADMIN] 封禁名单为空');
        } else {
          console.log(`[ADMIN] 封禁名单（${bans.length}）：`);
          for (const b of bans) {
            console.log(`  ${b.playerId}  ${b.createdAt || ''}  ${b.reason || ''}`);
          }
        }
      } else if (cmd === '/help') {
        printAdminHelp();
      } else {
        console.log('[ADMIN] 未知命令');
        printAdminHelp();
      }
    } catch (e) {
      console.error('[ADMIN] 命令执行失败:', e.message);
    }
  });
  printAdminHelp();
}

// 等待数据库初始化完成后再启动服务
async function startServer() {
  try {
    await initDatabase();

    const adminToken = getAdminToken();
    if (adminToken) {
      console.log(`[ADMIN] 管理接口已启用: /MLPD/api/v1/daily/admin（令牌文件 ${TOKEN_FILE} 或 MLPD_ADMIN_TOKEN）`);
    } else {
      console.log('[ADMIN] 管理接口未启用：未能生成或读取管理令牌');
    }
    initAdminConsole();

    // HTTPS is required by the Android client. Default: self-signed cert in tls/.
    // Set DAILY_TLS=false only for local HTTP testing.
    const useTls = process.env.DAILY_TLS !== 'false';
    const scheme = useTls ? 'https' : 'http';
    // Behind Apache, keep the Node port on loopback only.
    const host = process.env.DAILY_HOST || (useTls ? '0.0.0.0' : '127.0.0.1');
    const onListening = () => {
      console.log(`========================================`);
      console.log(`  MLPD Daily Challenge Server`);
      console.log(`========================================`);
      console.log(`  服务已启动: ${scheme}://${host}:${PORT}`);
      console.log(`  API 路径:   /MLPD/api/v1/daily`);
      console.log(`========================================`);
    };

    if (useTls) {
      const keyPath = process.env.DAILY_TLS_KEY || path.join(__dirname, 'tls', 'key.pem');
      const certPath = process.env.DAILY_TLS_CERT || path.join(__dirname, 'tls', 'cert.pem');
      https.createServer({
        key: fs.readFileSync(keyPath),
        cert: fs.readFileSync(certPath)
      }, app).listen(PORT, host, onListening);
    } else {
      app.listen(PORT, host, onListening);
    }
  } catch (e) {
    console.error('启动失败:', e);
    process.exit(1);
  }
}

startServer();

module.exports = app;
