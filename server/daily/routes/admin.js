const express = require('express');
const router = express.Router();

const { requireAdmin } = require('../utils/adminAuth');
const {
  isPlayerBanned,
  banPlayer,
  unbanPlayer,
  listBannedPlayers
} = require('../db');

function fail(res, message) {
  return res.json({ code: -1, message, data: null });
}

function normalize(value) {
  return String(value == null ? '' : value).trim().toLowerCase();
}

function validPlayerId(id) {
  // 不强制 UUID 格式：历史记录里可能存在测试用 id；只限制长度和空白。
  return id.length >= 1 && id.length <= 128 && !/\s/.test(id);
}

// 所有管理接口都需要令牌。
router.use(requireAdmin);

/** POST /admin/ban  body: { uuid, reason? } */
router.post('/ban', (req, res) => {
  try {
    const body = req.body || {};
    const id = normalize(body.uuid);
    if (!validPlayerId(id)) {
      return fail(res, 'uuid 无效');
    }
    const result = banPlayer(id, body.reason);
    console.log(`[ADMIN] ban ${id}${result.reason ? ' reason=' + result.reason : ''}`);
    res.json({
      code: 0,
      message: '已封禁',
      data: { playerId: result.playerId, reason: result.reason }
    });
  } catch (e) {
    console.error('封禁失败:', e);
    fail(res, '服务器错误');
  }
});

/** POST /admin/remove  body: { uuid } */
router.post('/remove', (req, res) => {
  try {
    const id = normalize((req.body || {}).uuid);
    if (!validPlayerId(id)) {
      return fail(res, 'uuid 无效');
    }
    const removed = unbanPlayer(id);
    if (removed) {
      console.log(`[ADMIN] remove ${id}`);
      res.json({ code: 0, message: '已解除封禁', data: { playerId: id, removed: true } });
    } else {
      res.json({ code: 0, message: '该 UUID 不在封禁名单中', data: { playerId: id, removed: false } });
    }
  } catch (e) {
    console.error('解除封禁失败:', e);
    fail(res, '服务器错误');
  }
});

/** GET /admin/list */
router.get('/list', (req, res) => {
  try {
    const bans = listBannedPlayers();
    res.json({ code: 0, message: 'ok', data: { total: bans.length, bans } });
  } catch (e) {
    console.error('读取封禁名单失败:', e);
    fail(res, '服务器错误');
  }
});

/** GET /admin/check?uuid=... */
router.get('/check', (req, res) => {
  try {
    const id = normalize(req.query.uuid);
    if (!validPlayerId(id)) {
      return fail(res, 'uuid 无效');
    }
    res.json({ code: 0, message: 'ok', data: { playerId: id, banned: isPlayerBanned(id) } });
  } catch (e) {
    console.error('查询封禁状态失败:', e);
    fail(res, '服务器错误');
  }
});

module.exports = router;
