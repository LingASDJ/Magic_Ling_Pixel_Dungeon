const express = require('express');
const router = express.Router();
const {
  generateDailyConfig,
  getTodayString,
  parseUtcDay,
  shiftUtcDay,
  startOfUtcWeek,
  ALLOW_FUTURE_DATES
} = require('../utils/seed');
const { extractGameInfo, reconcileDailyScore } = require('../utils/bundle');
const {
  submitScore,
  hasSubmitted,
  getTotalPlayers,
  getPlayerRank,
  getLeaderboard,
  getWeeklyLeaderboard,
  getLeaderboardEntry,
  submitReplayScore,
  getReplayLeaderboard,
  getReplayPlayerRank,
  getReplayTotalPlayers,
  getPlayerBan,
  createReport,
  getEntryOwner,
  findPlayerName,
  findPlayerRecords,
  appendTrackEvents
} = require('../db');

function fail(res, code, message) {
  return res.json({ code, message, data: null });
}

/**
 * 被封禁的 UUID 无法进入每日挑战。
 * 1003 沿用客户端已有的“成绩异常/作弊”错误分类；data.reason 供新客户端
 * 显示「封禁原因」，data.expiresAt / permanent 供显示封禁时间；
 * message 同时带上原因和到期时间以兼容旧客户端。
 */
function banned(res, ban) {
  const cleanReason = String(ban && ban.reason != null ? ban.reason : '').trim();
  const expiresAt = ban && Number(ban.expiresAt) > 0 ? Number(ban.expiresAt) : 0;
  const permanent = expiresAt <= 0;
  const timeText = permanent
      ? '永久封禁'
      : '封禁至 ' + new Date(expiresAt).toISOString().replace('T', ' ').slice(0, 16) + ' UTC';
  let message = '该玩家已被禁止参加每日挑战。';
  if (cleanReason) message += '封禁原因：' + cleanReason + '。';
  message += timeText;
  return res.json({
    code: 1003,
    message,
    data: { reason: cleanReason, expiresAt, permanent }
  });
}

/**
 * The game client asks for list summaries (`summary=1`); older clients omit
 * the parameter and keep receiving full game_data for backwards compatibility.
 */
function wantsSummary(req) {
  const value = String(req.query.summary == null ? '' : req.query.summary).toLowerCase();
  return value === '1' || value === 'true' || String(req.query.fields || '') === 'summary';
}

function setBoardCache(res, immutable) {
  res.set('Cache-Control', immutable
      ? 'public, max-age=86400, immutable'
      : 'public, max-age=30');
}

/**
 * GET /today[?date=yyyy-MM-dd] - server-authoritative daily seed + configuration.
 */
router.get('/today', (req, res) => {
  try {
    // 新客户端会带上 playerId；旧客户端不带时无法在进入阶段识别，但提交阶段仍会被拒绝。
    const playerId = req.query.playerId ? String(req.query.playerId) : '';
    const ban = playerId ? getPlayerBan(playerId) : null;
    if (ban) {
      return banned(res, ban);
    }
    const date = req.query.date ? String(req.query.date) : getTodayString();
    const day = parseUtcDay(date);
    if (day == null) {
      return fail(res, -1, '日期格式错误');
    }
    // Do not expose future daily seeds through the public endpoint. Admins can
    // temporarily set MLPD_DAILY_ALLOW_FUTURE_DATES=true for diagnostics.
    const todayDay = parseUtcDay(getTodayString());
    if (!ALLOW_FUTURE_DATES && todayDay != null && day > todayDay) {
      return fail(res, 1002, '日期不合法');
    }
    const config = generateDailyConfig(date);
    res.json({ code: 0, message: 'ok', data: config });
  } catch (e) {
    console.error('获取今日配置失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * POST /submit
 * body: {
 *   playerId, playerName, date, seed, difficulty, challenges, replay, gameData
 * }
 *
 * gameData is the game's Bundle.toString() JSON. The server re-parses it for
 * score/depth/etc. and validates the run against the daily configuration.
 */
router.post('/submit', (req, res) => {
  try {
    const body = req.body || {};
    let { playerId, playerName, date, seed, difficulty, challenges, replay, gameData } = body;

    if (!gameData || typeof gameData !== 'string') {
      return fail(res, -1, '参数不完整: 缺少 gameData');
    }
    if (!playerId || typeof playerId !== 'string') {
      return fail(res, -1, '参数不完整: 缺少 playerId');
    }
    const submitBan = getPlayerBan(playerId);
    if (submitBan) {
      return banned(res, submitBan);
    }

    date = date ? String(date) : getTodayString();
    const day = parseUtcDay(date);
    if (day == null) {
      return fail(res, -1, '日期格式错误');
    }
    const todayDay = parseUtcDay(getTodayString());
    if (todayDay != null && day > todayDay) {
      return fail(res, 1002, '日期不合法');
    }

    const config = generateDailyConfig(date);
    if (Number(seed) !== config.seed) {
      return fail(res, 1002, '种子不匹配');
    }
    const difficultyName = String(difficulty || '').toUpperCase();
    if (difficultyName !== config.difficulty) {
      return fail(res, 1002, '难度不匹配');
    }
    if (Number(challenges) !== config.challenges) {
      return fail(res, 1002, '挑战不匹配');
    }
    if (replay === true) {
      // 重玩成绩单独记录到重玩榜：每名玩家每天只保留最高分。
      const info = extractGameInfo(gameData);
      info.seed = config.seed;
      info.customSeed = date;
      info.challenges = config.challenges;
      info.challengeTier = config.challengeCount;
      info.difficultyName = config.difficulty;
      info.difficulty = config.difficulty === 'HARD' ? 2 : 1;
      info.gameMode = 0;

      let name = String(playerName == null ? '' : playerName).trim();
      if (!name) name = info.heroName || '冒险者';
      if (name.length > 50) name = name.substring(0, 50);

      const difficultyInt = config.difficulty === 'HARD' ? 2 : 1;
      info.score = reconcileDailyScore(info.score, gameData, difficultyInt);

      const result = submitReplayScore(
        date,
        name,
        info,
        difficultyInt,
        0,
        config.challengeCount,
        gameData,
        playerId
      );
      const rank = getReplayPlayerRank(date, result.score, result.id);
      const totalPlayers = getReplayTotalPlayers(date);
      console.log(`[REPLAY] ${name} date=${date} score=${result.score} depth=${info.depth} rank=${rank}/${totalPlayers}`);

      return res.json({
        code: 0,
        message: result.updated ? '重玩成绩已记录' : '已保留更高的重玩成绩',
        data: { rank, totalPlayers, score: result.score }
      });
    }

    if (hasSubmitted(date, playerId)) {
      return fail(res, 1001, '今日已提交过分数');
    }

    const info = extractGameInfo(gameData);
    // The server's daily configuration is authoritative.
    info.seed = config.seed;
    info.customSeed = date;
    info.challenges = config.challenges;
    info.challengeTier = config.challengeCount;
    info.difficultyName = config.difficulty;
    info.difficulty = config.difficulty === 'HARD' ? 2 : 1;
    info.gameMode = 0;

    let name = String(playerName == null ? '' : playerName).trim();
    if (!name) name = info.heroName || '冒险者';
    if (name.length > 50) name = name.substring(0, 50);

    const difficultyInt = config.difficulty === 'HARD' ? 2 : 1;
    // Old clients applied the 0.5 custom-seed penalty to daily runs. Repair
    // those submissions so the stored leaderboard score is the real score.
    info.score = reconcileDailyScore(info.score, gameData, difficultyInt);
    info.difficulty = difficultyInt;
    let id;
    try {
      id = submitScore(
        date,
        name,
        info,
        difficultyInt,
        0,
        config.challengeCount,
        gameData,
        playerId,
        0
      );
    } catch (e) {
      // Unique (date, player_id) race: treat as already submitted.
      if (hasSubmitted(date, playerId)) {
        return fail(res, 1001, '今日已提交过分数');
      }
      throw e;
    }

    const rank = getPlayerRank(date, info.score, id, {});
    const totalPlayers = getTotalPlayers(date, {});

    console.log(`[SUBMIT] ${name} date=${date} score=${info.score} depth=${info.depth} rank=${rank}/${totalPlayers}`);

    res.json({
      code: 0,
      message: '提交成功',
      data: { rank, totalPlayers }
    });
  } catch (e) {
    console.error('提交成绩失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * GET /leaderboard?date=yyyy-MM-dd&page=1&pageSize=20
 * Only total score ordering is used.
 */
router.get('/leaderboard', (req, res) => {
  try {
    let { date, page, pageSize } = req.query;
    if (!date) date = getTodayString();
    date = String(date);
    if (parseUtcDay(date) == null) {
      return fail(res, -1, '日期格式错误');
    }

    page = parseInt(page, 10) || 1;
    pageSize = parseInt(pageSize, 10) || 20;
    if (page < 1) page = 1;
    if (pageSize < 1) pageSize = 1;
    if (pageSize > 100) pageSize = 100;

    const { total, entries } = getLeaderboard(
        date, page, pageSize, {}, !wantsSummary(req));
    setBoardCache(res, date < getTodayString());

    res.json({
      code: 0,
      message: 'ok',
      data: {
        date,
        totalPlayers: total,
        page,
        pageSize,
        myRank: 0,
        myScore: 0,
        entries
      }
    });
  } catch (e) {
    console.error('获取排行榜失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * GET /weekly?weekStart=yyyy-MM-dd&page=1&pageSize=20
 *
 * Aggregates Monday..Sunday (UTC). Each player keeps their best run of the
 * week; `rank`, `runs`, `gold`, `silver`, `bronze` are computed server-side.
 * `date=` (any day in the week) can be used instead of `weekStart=`.
 */
router.get('/weekly', (req, res) => {
  try {
    let { weekStart, date, page, pageSize } = req.query;

    if (!weekStart && !date) date = getTodayString();
    if (!weekStart && date) weekStart = startOfUtcWeek(String(date));
    if (!weekStart) weekStart = startOfUtcWeek(getTodayString());
    if (parseUtcDay(String(weekStart)) == null) {
      return fail(res, -1, '日期格式错误');
    }

    // Normalize to the Monday of the requested week and never expose future
    // weeks (they have no data anyway, but keep the range bounded).
    weekStart = startOfUtcWeek(String(weekStart));
    let weekEnd = shiftUtcDay(weekStart, 6);
    const today = getTodayString();
    if (weekStart > today) {
      return fail(res, 1002, '日期不合法');
    }
    if (weekEnd > today) weekEnd = today;

    page = parseInt(page, 10) || 1;
    pageSize = parseInt(pageSize, 10) || 20;
    if (page < 1) page = 1;
    if (pageSize < 1) pageSize = 1;
    if (pageSize > 100) pageSize = 100;

    const { total, entries } = getWeeklyLeaderboard(
        weekStart, weekEnd, page, pageSize, !wantsSummary(req));
    setBoardCache(res, weekEnd < getTodayString());

    res.json({
      code: 0,
      message: 'ok',
      data: {
        date: weekStart,
        weekStart,
        weekEnd,
        totalPlayers: total,
        page,
        pageSize,
        myRank: 0,
        myScore: 0,
        entries
      }
    });
  } catch (e) {
    console.error('获取周榜失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * GET /replay?date=yyyy-MM-dd&page=1&pageSize=20
 *
 * 重玩榜：每名玩家每天只保留最高分的一条重玩记录，按分数降序。
 * 与日榜分开存储，不影响首次挑战排行榜。
 */
router.get('/replay', (req, res) => {
  try {
    let { date, page, pageSize } = req.query;
    if (!date) date = getTodayString();
    date = String(date);
    if (parseUtcDay(date) == null) {
      return fail(res, -1, '日期格式错误');
    }

    page = parseInt(page, 10) || 1;
    pageSize = parseInt(pageSize, 10) || 20;
    if (page < 1) page = 1;
    if (pageSize < 1) pageSize = 1;
    if (pageSize > 100) pageSize = 100;

    const { total, entries } = getReplayLeaderboard(
        date, page, pageSize, !wantsSummary(req));
    // Replay rows can still be updated by a later, higher replay score, so they
    // are not treated as immutable even for past dates.
    setBoardCache(res, false);

    res.json({
      code: 0,
      message: 'ok',
      data: {
        date,
        totalPlayers: total,
        page,
        pageSize,
        myRank: 0,
        myScore: 0,
        entries
      }
    });
  } catch (e) {
    console.error('获取重玩榜失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * GET /entry?id=<rowId>&source=daily|replay
 *
 * Lazy detail endpoint for the game client. List responses (summary=1) omit
 * game_data, so the detail window fetches one snapshot on demand.
 */
router.get('/entry', (req, res) => {
  try {
    const id = Number.parseInt(String(req.query.id == null ? '' : req.query.id), 10);
    if (!Number.isInteger(id) || id <= 0) {
      return fail(res, -1, '参数不完整: 缺少 id');
    }
    const source = String(req.query.source || '') === 'replay' ? 'replay' : 'daily';
    const entry = getLeaderboardEntry(id, source);
    if (!entry) {
      return fail(res, -1, '记录不存在');
    }
    const today = getTodayString();
    setBoardCache(res, source !== 'replay' && entry.date < today);
    res.json({ code: 0, message: 'ok', data: entry });
  } catch (e) {
    console.error('获取排行榜详情失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * POST /report
 * body: { targetPlayerId, entryId, source, date, reason, reporterId, reporterName? }
 * 玩家自定义举报理由，最多 72 字；服务端会优先按 entryId 校正被举报玩家。
 */
router.post('/report', (req, res) => {
  try {
    const body = req.body || {};
    const reason = String(body.reason == null ? '' : body.reason).trim();
    const chars = Array.from(reason);
    if (chars.length < 1) return fail(res, -1, '举报理由不能为空');
    if (chars.length > 72) return fail(res, -1, '举报理由最多 72 字');

    let source = String(body.source || '').toLowerCase() === 'replay' ? 'replay' : 'daily';
    let entryId = Number.parseInt(String(body.entryId == null ? '' : body.entryId), 10);
    if (!Number.isFinite(entryId) || entryId < 0) entryId = 0;
    let targetPlayerId = String(body.targetPlayerId == null ? '' : body.targetPlayerId)
        .trim().toLowerCase();
    let targetName = '';
    let date = String(body.date == null ? '' : body.date).trim();

    if (entryId > 0) {
      const owner = getEntryOwner(entryId, source);
      if (!owner) return fail(res, -1, '排行榜记录不存在');
      if (owner.playerId) targetPlayerId = owner.playerId.trim().toLowerCase();
      targetName = owner.playerName || '';
      date = owner.date || date;
      source = owner.source;
    }

    if (!targetPlayerId) return fail(res, -1, '缺少被举报玩家 UUID');
    if (targetPlayerId.length > 128 || /\s/.test(targetPlayerId)) {
      return fail(res, -1, '被举报玩家 UUID 无效');
    }
    const reporterId = String(body.reporterId == null ? '' : body.reporterId)
        .trim().toLowerCase();
    // 桌面开发环境客户端会带 selfReportTest=true，允许举报自己以便测试流程；
    // 正式环境客户端不会带该标记，仍然禁止举报自己。
    const allowSelfReport = body.selfReportTest === true;
    if (reporterId && reporterId === targetPlayerId && !allowSelfReport) {
      return fail(res, -1, '不能举报自己');
    }
    if (reporterId.length > 128 || /\s/.test(reporterId)) {
      return fail(res, -1, '举报人 UUID 无效');
    }
    if (!date) date = getTodayString();
    const report = createReport({
      targetPlayerId,
      targetPlayerName: targetName || findPlayerName(targetPlayerId),
      reporterId,
      reporterName: body.reporterName,
      entryId,
      source,
      date,
      reason
    });
    console.log(`[REPORT] ${targetPlayerId} reported by ${reporterId || 'unknown'}: ${reason}`);
    res.json({
      code: 0,
      message: '举报已提交',
      data: { id: report.id, targetPlayerId: report.targetPlayerId, status: report.status }
    });
  } catch (e) {
    console.error('提交举报失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * POST /track
 * body: { playerId, date, replay, sessionId, events: [...] }
 * 每日挑战实时追踪事件批次。按 seq 去重，可安全重试。
 */
router.post('/track', (req, res) => {
  try {
    const body = req.body || {};
    const playerId = String(body.playerId == null ? '' : body.playerId).trim().toLowerCase();
    const sessionId = String(body.sessionId == null ? '' : body.sessionId).trim();
    let date = String(body.date == null ? '' : body.date).trim();
    if (!date) date = getTodayString();
    if (parseUtcDay(date) == null) return fail(res, -1, '日期格式错误');
    if (!playerId || playerId.length > 128 || /\s/.test(playerId)) {
      return fail(res, -1, 'playerId 无效');
    }
    if (!sessionId || sessionId.length > 128) return fail(res, -1, 'sessionId 无效');
    const events = body.events;
    if (!Array.isArray(events) || events.length === 0) {
      return fail(res, -1, 'events 不能为空');
    }
    if (events.length > 200) return fail(res, -1, '单批事件过多，最多 200 条');
    const size = JSON.stringify(events).length;
    if (size > 2 * 1024 * 1024) return fail(res, -1, '单批事件数据过大');
    const replay = body.replay === true || body.replay === 1
        || body.replay === '1' || body.replay === 'true';
    const result = appendTrackEvents(playerId, date, replay, sessionId, events);
    res.json({ code: 0, message: 'ok', data: result });
  } catch (e) {
    console.error('写入追踪事件失败:', e);
    fail(res, -1, '服务器错误');
  }
});

/**
 * GET /player?uuid=...（也支持 q/query=玩家名或 UUID）
 * 返回玩家数据：基础信息、封禁状态、每日榜/重玩榜记录（不含完整快照）。
 */
router.get('/player', (req, res) => {
  try {
    const query = String(req.query.uuid || req.query.q || req.query.query || '').trim();
    if (!query) return fail(res, -1, '请提供玩家 UUID 或名字');
    if (query.length > 128) return fail(res, -1, '查询内容过长');

    const records = findPlayerRecords(query, 200);
    const players = new Map();
    for (const rec of records) {
      const pid = String(rec.playerId || '').toLowerCase();
      if (!pid) continue;
      let player = players.get(pid);
      if (!player) {
        const ban = getPlayerBan(pid);
        player = {
          playerId: pid,
          playerName: rec.playerName || '',
          banned: ban != null,
          ban: ban || null,
          records: []
        };
        players.set(pid, player);
      }
      player.records.push(rec);
    }
    for (const player of players.values()) {
      player.playerName = findPlayerName(player.playerId) || player.playerName;
    }
    // 即使没有成绩记录，输入完整 UUID 也能查看封禁状态/玩家名。
    const lower = query.toLowerCase();
    if (players.size === 0 && /^[0-9a-f-]{8,128}$/i.test(query)) {
      const ban = getPlayerBan(lower);
      players.set(lower, {
        playerId: lower,
        playerName: findPlayerName(lower),
        banned: ban != null,
        ban: ban || null,
        records: []
      });
    }
    res.json({ code: 0, message: 'ok', data: { query, players: Array.from(players.values()) } });
  } catch (e) {
    console.error('查询玩家数据失败:', e);
    fail(res, -1, '服务器错误');
  }
});

module.exports = router;
