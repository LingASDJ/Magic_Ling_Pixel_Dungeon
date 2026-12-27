const express = require('express');
const router = express.Router();

const { requireAdmin, verifyAdminToken, getAdminToken } = require('../utils/adminAuth');
const {
  isPlayerBanned,
  banPlayer,
  unbanPlayer,
  listBannedPlayers,
  listReports,
  resolveReport,
  deletePlayerRecord,
  deletePlayerRecords,
  getTrackSessions,
  getTrackEvents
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

/**
 * POST /admin/login  body: { token }（兼容 password 字段）
 * 网页管理员登录接口：校验 admin-token.txt / MLPD_ADMIN_TOKEN。
 */
router.post('/login', (req, res) => {
  try {
    if (!getAdminToken()) {
      return res.status(503).json({ code: -1, message: '管理接口未启用（缺少令牌）', data: null });
    }
    const body = req.body || {};
    const token = String(body.token != null ? body.token : (body.password || '')).trim();
    if (!verifyAdminToken(token)) {
      return res.status(403).json({ code: -1, message: '管理员令牌错误', data: null });
    }
    console.log('[ADMIN] 网页管理员登录成功');
    res.json({ code: 0, message: '登录成功', data: { role: 'admin' } });
  } catch (e) {
    console.error('管理员登录失败:', e);
    fail(res, '服务器错误');
  }
});

// 除登录接口外，所有管理接口都需要令牌。
router.use(requireAdmin);

/** POST /admin/ban  body: { uuid, reason, durationHours }（durationHours=0 表示永久） */
router.post('/ban', (req, res) => {
  try {
    const body = req.body || {};
    const id = normalize(body.uuid);
    if (!validPlayerId(id)) {
      return fail(res, 'uuid 无效');
    }
    const reason = String(body.reason == null ? '' : body.reason).trim();
    if (!reason) return fail(res, '请填写封禁理由');
    const rawDuration = body.durationHours != null ? body.durationHours
      : (body.hours != null ? body.hours : body.duration);
    if (rawDuration == null || rawDuration === '') {
      return fail(res, '请填写封禁时间（时长小时数，0 表示永久）');
    }
    const durationHours = Number(rawDuration);
    if (!Number.isFinite(durationHours) || durationHours < 0) {
      return fail(res, '封禁时间无效');
    }
    const result = banPlayer(id, reason, durationHours);
    console.log(`[ADMIN] ban ${id} reason=${result.reason}`
        + (result.permanent ? ' permanent' : ` hours=${result.durationHours}`));
    res.json({
      code: 0,
      message: '已封禁',
      data: {
        playerId: result.playerId,
        reason: result.reason,
        durationHours: result.durationHours,
        expiresAt: result.expiresAt,
        permanent: result.permanent
      }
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

/** GET /admin/reports?status=pending|all&uuid=... 举报列表 */
router.get('/reports', (req, res) => {
  try {
    const status = req.query.status == null ? 'pending' : String(req.query.status);
    const uuid = req.query.uuid == null ? '' : String(req.query.uuid);
    const reports = listReports(status, uuid);
    res.json({ code: 0, message: 'ok', data: { total: reports.length, reports } });
  } catch (e) {
    console.error('读取举报列表失败:', e);
    fail(res, '服务器错误');
  }
});

/** POST /admin/report/resolve  body: { id, status, note? } */
router.post('/report/resolve', (req, res) => {
  try {
    const body = req.body || {};
    const id = Number.parseInt(String(body.id == null ? '' : body.id), 10);
    if (!Number.isInteger(id) || id <= 0) return fail(res, '举报 id 无效');
    const status = String(body.status == null ? '' : body.status).trim().toLowerCase();
    if (!['pending', 'verified', 'dismissed'].includes(status)) {
      return fail(res, '举报状态无效');
    }
    const report = resolveReport(id, status, body.note);
    if (!report) return fail(res, '举报记录不存在');
    console.log(`[ADMIN] report ${id} -> ${status}`);
    res.json({ code: 0, message: '举报状态已更新', data: report });
  } catch (e) {
    console.error('更新举报状态失败:', e);
    fail(res, '服务器错误');
  }
});

/**
 * POST /admin/record/delete  body: { id, source }
 * 删除一条每日榜/重玩榜成绩（含结算快照），并立即失效周榜缓存。
 */
router.post('/record/delete', (req, res) => {
  try {
    const body = req.body || {};
    const id = Number.parseInt(String(body.id == null ? '' : body.id), 10);
    if (!Number.isInteger(id) || id <= 0) return fail(res, '成绩 id 无效');
    const rawSource = String(body.source == null ? '' : body.source).trim().toLowerCase();
    if (rawSource && rawSource !== 'daily' && rawSource !== 'replay') {
      return fail(res, '榜单类型无效');
    }
    const source = rawSource === 'replay' ? 'replay' : 'daily';
    const removed = deletePlayerRecord(id, source);
    if (!removed) return fail(res, '成绩记录不存在或已删除');
    console.log(`[ADMIN] delete ${source} score id=${id} player=${removed.playerId} date=${removed.date}`);
    res.json({ code: 0, message: '成绩已删除', data: { deleted: true, record: removed } });
  } catch (e) {
    console.error('删除成绩失败:', e);
    fail(res, '服务器错误');
  }
});

/**
 * POST /admin/player/records/delete  body: { uuid }
 * 删除玩家在每日榜和重玩榜的全部成绩；行为追查日志保留。
 */
router.post('/player/records/delete', (req, res) => {
  try {
    const id = normalize((req.body || {}).uuid);
    if (!validPlayerId(id)) return fail(res, 'uuid 无效');
    const result = deletePlayerRecords(id);
    if (!result.deleted) {
      return res.json({ code: 0, message: '该玩家没有可删除的成绩', data: { deleted: 0, records: [] } });
    }
    console.log(`[ADMIN] delete all scores player=${id} count=${result.deleted}`);
    res.json({ code: 0, message: '已删除玩家成绩', data: result });
  } catch (e) {
    console.error('删除玩家成绩失败:', e);
    fail(res, '服务器错误');
  }
});

/** GET /admin/tracks?uuid=...&date=...&replay= 追踪会话列表 */
router.get('/tracks', (req, res) => {
  try {
    const uuid = normalize(req.query.uuid || req.query.playerId);
    if (!validPlayerId(uuid)) return fail(res, 'uuid 无效');
    const date = String(req.query.date == null ? '' : req.query.date).trim();
    const replayRaw = req.query.replay;
    let replay;
    if (replayRaw != null && String(replayRaw) !== '') {
      const v = String(replayRaw).toLowerCase();
      replay = v === '1' || v === 'true' || v === 'replay';
    }
    const sessions = getTrackSessions(uuid, date || null, replay, 100);
    res.json({ code: 0, message: 'ok', data: { uuid, sessions } });
  } catch (e) {
    console.error('读取追踪会话失败:', e);
    fail(res, '服务器错误');
  }
});

/**
 * GET /admin/track?sessionId=...&detail=0|1
 * 默认只返回关键节点；detail=1 返回包含旧版逐回合动作/伤害的完整事件。
 */
router.get('/track', (req, res) => {
  try {
    const sessionId = String(req.query.sessionId == null ? '' : req.query.sessionId).trim();
    if (!sessionId || sessionId.length > 128) return fail(res, 'sessionId 无效');
    const detail = String(req.query.detail == null ? '' : req.query.detail) === '1';
    const events = getTrackEvents(sessionId, 50000, !detail);
    res.json({ code: 0, message: 'ok', data: { sessionId, compact: !detail, events } });
  } catch (e) {
    console.error('读取追踪事件失败:', e);
    fail(res, '服务器错误');
  }
});

module.exports = router;
