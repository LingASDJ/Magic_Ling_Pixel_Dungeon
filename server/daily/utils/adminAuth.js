const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

// 管理令牌优先级：
//   1. 环境变量 MLPD_ADMIN_TOKEN
//   2. 同目录上一级的 admin-token.txt
//   3. 首次启动自动生成 admin-token.txt（不会被 public 静态目录暴露）
const TOKEN_FILE = path.join(__dirname, '..', 'admin-token.txt');

let cachedToken = null;

function generateToken() {
  return crypto.randomBytes(32).toString('hex');
}

/**
 * 读取或初始化管理令牌。未配置时自动生成并写入文件，
 * 方便直接在本机运行 admin.js 管理封禁。
 * @returns {string} 令牌；初始化失败时为空字符串
 */
function getAdminToken() {
  if (cachedToken != null) return cachedToken;

  const fromEnv = String(process.env.MLPD_ADMIN_TOKEN || '').trim();
  if (fromEnv) {
    cachedToken = fromEnv;
    return cachedToken;
  }

  try {
    if (fs.existsSync(TOKEN_FILE)) {
      const saved = fs.readFileSync(TOKEN_FILE, 'utf8').trim();
      if (saved) {
        cachedToken = saved;
        return cachedToken;
      }
    }
  } catch (e) {
    console.error('[ADMIN] 读取管理令牌失败:', e.message);
  }

  try {
    const token = generateToken();
    fs.writeFileSync(TOKEN_FILE, token + '\n', { encoding: 'utf8', mode: 0o600 });
    cachedToken = token;
    console.log(`[ADMIN] 已生成管理令牌文件: ${TOKEN_FILE}`);
    return cachedToken;
  } catch (e) {
    console.error('[ADMIN] 无法写入管理令牌文件:', e.message);
    return '';
  }
}

function extractToken(req) {
  const auth = req.get('Authorization') || '';
  const match = /^Bearer\s+(.+)$/i.exec(auth);
  if (match) return match[1].trim();
  return String(req.get('X-Admin-Token') || '').trim();
}

function tokenMatches(provided, expected) {
  if (!provided || !expected) return false;
  const a = Buffer.from(String(provided), 'utf8');
  const b = Buffer.from(String(expected), 'utf8');
  if (a.length !== b.length) return false;
  try {
    return crypto.timingSafeEqual(a, b);
  } catch (e) {
    return false;
  }
}

/** 校验明文管理令牌，供网页登录接口使用。 */
function verifyAdminToken(provided) {
  return tokenMatches(provided, getAdminToken());
}

/** Express 中间件：校验 Bearer / X-Admin-Token。 */
function requireAdmin(req, res, next) {
  const expected = getAdminToken();
  if (!expected) {
    return res.status(503).json({ code: -1, message: '管理接口未启用（缺少令牌）', data: null });
  }
  if (!tokenMatches(extractToken(req), expected)) {
    return res.status(403).json({ code: -1, message: '无管理权限', data: null });
  }
  next();
}

module.exports = {
  TOKEN_FILE,
  getAdminToken,
  verifyAdminToken,
  requireAdmin
};
