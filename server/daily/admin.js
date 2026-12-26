#!/usr/bin/env node
/**
 * MLPD 每日挑战管理客户端
 *
 * 用法：
 *   node admin.js ban <uuid> <原因> [--hours=<小时，0=永久>]
 *   node admin.js remove <uuid>
 *   node admin.js list
 *   node admin.js check <uuid>
 *
 * 选项：
 *   --url=<baseUrl>   默认 https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily
 *   --token=<token>   默认读取 MLPD_ADMIN_TOKEN 或同目录 admin-token.txt
 *   --insecure        跳过 TLS 证书校验（用 IP/自签证书访问时使用）
 *   --hours=<小时>    封禁时长，默认 0（永久）
 */

const fs = require('fs');
const path = require('path');
const http = require('http');
const https = require('https');
const { URL } = require('url');

const DEFAULT_URL = 'https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily';
const TOKEN_FILE = path.join(__dirname, 'admin-token.txt');
const REQUEST_TIMEOUT = 15000;

function usage() {
  console.log(`用法：
  node admin.js ban <uuid> <原因> [--hours=<小时，0=永久>]   封禁指定 UUID
  node admin.js remove <uuid>       解除封禁
  node admin.js list                查看封禁名单
  node admin.js check <uuid>        查询封禁状态

选项：
  --url=<baseUrl>   默认 ${DEFAULT_URL}
  --token=<token>   默认 MLPD_ADMIN_TOKEN 或同目录 admin-token.txt
  --insecure        跳过 TLS 证书校验
  --hours=<小时>    封禁时长，默认 0（永久）`);
}

function parseArgs(argv) {
  let baseUrl = process.env.MLPD_ADMIN_URL || DEFAULT_URL;
  let token = process.env.MLPD_ADMIN_TOKEN || '';
  let insecure = false;
  let hours = 0;
  const positional = [];

  for (let i = 0; i < argv.length; i++) {
    const arg = argv[i];
    if (arg === '--insecure') {
      insecure = true;
    } else if (arg.startsWith('--url=')) {
      baseUrl = arg.substring('--url='.length);
    } else if (arg === '--url') {
      baseUrl = argv[++i] || '';
    } else if (arg.startsWith('--token=')) {
      token = arg.substring('--token='.length);
    } else if (arg === '--token') {
      token = argv[++i] || '';
    } else if (arg.startsWith('--hours=')) {
      hours = Number(arg.substring('--hours='.length));
    } else if (arg === '--hours') {
      hours = Number(argv[++i] || 0);
    } else if (arg === '-h' || arg === '--help') {
      usage();
      process.exit(0);
    } else {
      positional.push(arg);
    }
  }

  if (!token) {
    try {
      if (fs.existsSync(TOKEN_FILE)) {
        token = fs.readFileSync(TOKEN_FILE, 'utf8').trim();
      }
    } catch (e) {
      // 交给下面的错误提示
    }
  }

  return { baseUrl, token, insecure, hours, positional };
}

function request(method, pathname, body, options) {
  return new Promise((resolve, reject) => {
    const url = new URL(options.baseUrl.replace(/\/+$/, '') + pathname);
    const transport = url.protocol === 'http:' ? http : https;
    const data = body == null ? '' : JSON.stringify(body);
    const headers = {
      'Authorization': `Bearer ${options.token}`,
      'Accept': 'application/json',
      'User-Agent': 'MLPD-Daily-Admin/1.0'
    };
    if (data) {
      headers['Content-Type'] = 'application/json';
      headers['Content-Length'] = Buffer.byteLength(data);
    }

    const req = transport.request({
      protocol: url.protocol,
      hostname: url.hostname,
      port: url.port || (url.protocol === 'http:' ? 80 : 443),
      path: url.pathname + url.search,
      method,
      headers,
      rejectUnauthorized: !options.insecure,
      timeout: REQUEST_TIMEOUT
    }, (res) => {
      let raw = '';
      res.setEncoding('utf8');
      res.on('data', (chunk) => { raw += chunk; });
      res.on('end', () => {
        let parsed;
        try {
          parsed = JSON.parse(raw);
        } catch (e) {
          reject(new Error(`服务器返回无法解析（HTTP ${res.statusCode}）：${raw.substring(0, 200)}`));
          return;
        }
        if (res.statusCode !== 200) {
          reject(new Error(parsed.message || `HTTP ${res.statusCode}`));
          return;
        }
        resolve(parsed);
      });
    });

    req.on('timeout', () => {
      req.destroy(new Error(`请求超时（${REQUEST_TIMEOUT / 1000} 秒）`));
    });
    req.on('error', reject);
    if (data) req.write(data);
    req.end();
  });
}

async function main() {
  const args = parseArgs(process.argv.slice(2));
  const [command, uuid, ...reasonParts] = args.positional;

  if (!command) {
    usage();
    process.exit(1);
  }
  if (!args.token) {
    console.error('错误：缺少管理令牌。请设置 MLPD_ADMIN_TOKEN、使用 --token，'
        + '或把令牌写入 ' + TOKEN_FILE);
    process.exit(1);
  }

  const options = { baseUrl: args.baseUrl, token: args.token, insecure: args.insecure };

  if (command === 'ban') {
    if (!uuid) {
      console.error('错误：缺少 uuid');
      usage();
      process.exit(1);
    }
    const reason = reasonParts.join(' ').trim();
    if (!reason) {
      console.error('错误：缺少封禁理由');
      usage();
      process.exit(1);
    }
    if (!Number.isFinite(args.hours) || args.hours < 0) {
      console.error('错误：--hours 必须是大于等于 0 的小时数');
      process.exit(1);
    }
    const result = await request('POST', '/admin/ban',
        { uuid, reason, durationHours: args.hours }, options);
    if (result.code !== 0) throw new Error(result.message || '封禁失败');
    console.log(`已封禁 ${result.data.playerId}（${result.data.reason}）`
        + (result.data.permanent
          ? '，永久'
          : `，至 ${new Date(result.data.expiresAt).toLocaleString('zh-CN')}`));
    return;
  }

  if (command === 'remove') {
    if (!uuid) {
      console.error('错误：缺少 uuid');
      usage();
      process.exit(1);
    }
    const result = await request('POST', '/admin/remove', { uuid }, options);
    if (result.code !== 0) throw new Error(result.message || '解除封禁失败');
    console.log(result.data.removed
        ? `已解除封禁 ${result.data.playerId}`
        : `${result.data.playerId} 不在封禁名单中`);
    return;
  }

  if (command === 'list') {
    const result = await request('GET', '/admin/list', null, options);
    if (result.code !== 0) throw new Error(result.message || '读取失败');
    const bans = result.data.bans || [];
    if (bans.length === 0) {
      console.log('封禁名单为空');
      return;
    }
    console.log(`封禁名单（${bans.length}）：`);
    for (const item of bans) {
      console.log(`  ${item.playerId}  ${item.createdAt || ''}  ${item.reason || ''}`);
    }
    return;
  }

  if (command === 'check') {
    if (!uuid) {
      console.error('错误：缺少 uuid');
      usage();
      process.exit(1);
    }
    const result = await request(
        'GET', '/admin/check?uuid=' + encodeURIComponent(uuid), null, options);
    if (result.code !== 0) throw new Error(result.message || '查询失败');
    console.log(result.data.banned
        ? `${result.data.playerId} 已被封禁`
        : `${result.data.playerId} 未被封禁`);
    return;
  }

  console.error(`未知命令：${command}`);
  usage();
  process.exit(1);
}

main().catch((e) => {
  console.error('错误：' + (e && e.message ? e.message : e));
  process.exit(1);
});
