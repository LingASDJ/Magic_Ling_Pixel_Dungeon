/**
 * 管理接口 + 封禁进入每日挑战的端到端本地测试。
 * 运行：node test-admin-routes.js
 */
const assert = require('assert');
const fs = require('fs');
const os = require('os');
const path = require('path');
const http = require('http');
const { spawn } = require('child_process');
const { generateDailyConfig } = require('./utils/seed');

const PORT = 28775;
const API_PREFIX = '/MLPD/api/v1/daily';
const TOKEN = 'test-admin-token';
const dbPath = path.join(os.tmpdir(), `mlpd-admin-route-test-${process.pid}.db`);
try { fs.unlinkSync(dbPath); } catch (e) { /* ignore */ }

function request(method, pathname, body, token) {
  return new Promise((resolve, reject) => {
    const data = body == null ? '' : JSON.stringify(body);
    const req = http.request({
      hostname: '127.0.0.1',
      port: PORT,
      path: API_PREFIX + pathname,
      method,
      headers: Object.assign(
          { 'Accept': 'application/json' },
          data ? { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(data) } : {},
          token ? { 'Authorization': `Bearer ${token}` } : {})
    }, (res) => {
      let raw = '';
      res.setEncoding('utf8');
      res.on('data', (c) => { raw += c; });
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, body: JSON.parse(raw) });
        } catch (e) {
          reject(new Error(`bad response: ${raw}`));
        }
      });
    });
    req.on('error', reject);
    if (data) req.write(data);
    req.end();
  });
}

function waitForServer() {
  return new Promise((resolve, reject) => {
    const deadline = Date.now() + 15000;
    const poll = () => {
      request('GET', '/today?playerId=probe')
          .then(() => resolve())
          .catch(() => {
            if (Date.now() > deadline) reject(new Error('server did not start'));
            else setTimeout(poll, 200);
          });
    };
    poll();
  });
}

(async () => {
  const child = spawn(process.execPath, ['app.js'], {
    cwd: __dirname,
    env: Object.assign({}, process.env, {
      DAILY_DB: dbPath,
      DAILY_TLS: 'false',
      PORT: String(PORT),
      MLPD_ADMIN_TOKEN: TOKEN
    }),
    stdio: ['ignore', 'pipe', 'pipe']
  });
  let logs = '';
  child.stdout.on('data', (d) => { logs += d.toString(); });
  child.stderr.on('data', (d) => { logs += d.toString(); });

  try {
    await waitForServer();

    let r = await request('GET', '/today?playerId=uuid-route-1');
    assert.strictEqual(r.status, 200);
    assert.strictEqual(r.body.code, 0, 'unbanned can fetch daily config');

    r = await request('POST', '/report', {
      targetPlayerId: 'uuid-route-1', entryId: 0, source: 'daily',
      date: '2026-12-05', reason: 'self report test', reporterId: 'uuid-route-1'
    });
    assert.notStrictEqual(r.body.code, 0, 'self report is blocked without dev flag');

    r = await request('POST', '/report', {
      targetPlayerId: 'uuid-route-1', entryId: 0, source: 'daily',
      date: '2026-12-05', reason: 'self report test', reporterId: 'uuid-route-1',
      selfReportTest: true
    });
    assert.strictEqual(r.body.code, 0, 'self report is allowed in desktop dev test mode');

    r = await request('POST', '/admin/ban',
        { uuid: 'UUID-Route-1', reason: 'test reason 123', durationHours: 24 }, TOKEN);
    assert.strictEqual(r.body.code, 0, 'ban succeeds');
    assert.ok(r.body.data.expiresAt > Date.now(), 'ban has an expiry time');
    assert.strictEqual(r.body.data.permanent, false, 'ban is temporary');

    r = await request('POST', '/admin/ban',
        { uuid: 'uuid-route-1', reason: '', durationHours: 24 }, TOKEN);
    assert.notStrictEqual(r.body.code, 0, 'ban requires a reason');

    r = await request('POST', '/admin/ban',
        { uuid: 'uuid-route-1', reason: '缺少时长' }, TOKEN);
    assert.notStrictEqual(r.body.code, 0, 'ban requires a duration');

    r = await request('GET', '/today?playerId=uuid-route-1');
    assert.strictEqual(r.body.code, 1003, 'banned is blocked at /today');
    assert.strictEqual(r.body.data.reason, 'test reason 123', 'reason is returned');
    assert.ok(r.body.data.expiresAt > Date.now(), 'ban expiry time is returned');
    assert.strictEqual(r.body.data.permanent, false, 'permanent flag is returned');
    assert.ok(r.body.message.includes('封禁原因：test reason 123'), 'message includes reason');

    // /submit must reject the same UUID even if /today was bypassed.
    r = await request('POST', '/submit', {
      playerId: 'uuid-route-1',
      date: '2026-12-05',
      seed: 1,
      difficulty: 'NORMAL',
      challenges: 0,
      replay: false,
      gameData: '{}'
    });
    assert.strictEqual(r.body.code, 1003, 'banned is blocked at /submit');
    assert.strictEqual(r.body.data.reason, 'test reason 123', 'submit returns reason');
    assert.ok(r.body.message.includes('封禁原因：test reason 123'), 'submit message includes reason');

    r = await request('POST', '/submit', {
      playerId: 'uuid-route-1',
      date: '2026-12-05',
      seed: 1,
      difficulty: 'NORMAL',
      challenges: 0,
      replay: true,
      gameData: '{}'
    });
    assert.strictEqual(r.body.code, 1003, 'banned is blocked at replay submit');

    r = await request('GET', '/today?playerId=uuid-route-2');
    assert.strictEqual(r.body.code, 0, 'other player is unaffected');

    r = await request('GET', '/admin/list', null, TOKEN);
    assert.strictEqual(r.body.data.total, 1, 'list shows one ban');
    assert.strictEqual(r.body.data.bans[0].playerId, 'uuid-route-1', 'normalized uuid');

    r = await request('GET', '/admin/list', null, null);
    assert.strictEqual(r.status, 403, 'admin list requires token');

    r = await request('POST', '/admin/remove', { uuid: 'uuid-route-1' }, TOKEN);
    assert.strictEqual(r.body.code, 0);
    assert.strictEqual(r.body.data.removed, true);

    r = await request('GET', '/today?playerId=uuid-route-1');
    assert.strictEqual(r.body.code, 0, 'unbanned can enter again');

    r = await request('POST', '/submit', {
      playerId: 'uuid-route-1',
      date: '2026-12-05',
      seed: 1,
      difficulty: 'NORMAL',
      challenges: 0,
      replay: false,
      gameData: '{}'
    });
    assert.notStrictEqual(r.body.code, 1003, 'unban lifts the submit block');

    // 关键行为追查：默认过滤旧版逐回合详细事件，并返回关键事件统计。
    const trackSession = 'track-admin-route-session';
    r = await request('POST', '/track', {
      playerId: 'uuid-route-1', date: '2026-12-05', replay: false, sessionId: trackSession,
      events: [
        { seq: 1, type: 'run_start', time: 1000, turn: 0, depth: 1,
          data: { heroClass: 'WARRIOR' } },
        { seq: 2, type: 'turn', time: 2000, turn: 10, depth: 1, data: { hp: 10 } },
        { seq: 3, type: 'action', time: 3000, turn: 11, depth: 1,
          data: { action: 'Move' } },
        { seq: 4, type: 'checkpoint', time: 4000, turn: 100, depth: 2,
          data: { hp: 8 } },
        { seq: 5, type: 'damage', time: 5000, turn: 101, depth: 2,
          data: { damage: 3 } },
        { seq: 6, type: 'item_use', time: 6000, turn: 102, depth: 2,
          data: { item: { name: '治疗药水' } } },
        { seq: 7, type: 'run_end', time: 7000, turn: 120, depth: 2,
          data: { won: false } }
      ]
    });
    assert.strictEqual(r.body.code, 0, 'track upload succeeds');

    r = await request('GET',
        '/admin/tracks?uuid=uuid-route-1&date=2026-12-05&replay=0', null, TOKEN);
    assert.strictEqual(r.body.code, 0);
    const trackSessionMeta = r.body.data.sessions.find(
        (s) => s.sessionId === trackSession);
    assert.ok(trackSessionMeta, 'track session is listed');
    assert.strictEqual(trackSessionMeta.events, 7, 'all events counted');
    assert.strictEqual(trackSessionMeta.keyEvents, 4, 'only key events counted');
    assert.strictEqual(trackSessionMeta.runEnded, true, 'run_end marks session ended');
    assert.strictEqual(trackSessionMeta.maxDepth, 2, 'max depth summarized');

    r = await request('GET', '/admin/track?sessionId=' +
        encodeURIComponent(trackSession), null, TOKEN);
    assert.strictEqual(r.body.code, 0);
    assert.strictEqual(r.body.data.compact, true, 'admin track defaults to compact');
    assert.deepStrictEqual(r.body.data.events.map((e) => e.type),
        ['run_start', 'checkpoint', 'item_use', 'run_end'],
        'compact view hides legacy turn/action/damage');

    r = await request('GET', '/admin/track?sessionId=' +
        encodeURIComponent(trackSession) + '&detail=1', null, TOKEN);
    assert.strictEqual(r.body.code, 0);
    assert.strictEqual(r.body.data.compact, false, 'detail mode returns all events');
    assert.strictEqual(r.body.data.events.length, 7, 'detail view keeps legacy logs');

    // Admin can delete individual cheating leaderboard records and all records of an account.
    const delDate = '2026-12-05';
    const delConfig = generateDailyConfig(delDate);
    const delPlayer = '22222222-2222-2222-2222-222222222222';
    const submitBody = {
      playerId: delPlayer, date: delDate, seed: delConfig.seed,
      difficulty: delConfig.difficulty, challenges: delConfig.challenges,
      gameData: '{}'
    };
    r = await request('POST', '/submit', Object.assign({ replay: false }, submitBody));
    assert.strictEqual(r.body.code, 0, 'daily score submit for delete test succeeds');
    r = await request('POST', '/submit', Object.assign({ replay: true }, submitBody));
    assert.strictEqual(r.body.code, 0, 'replay score submit for delete test succeeds');

    r = await request('GET', '/player?query=' + delPlayer);
    assert.strictEqual(r.body.code, 0);
    const delPlayerData = r.body.data.players.find(p => p.playerId === delPlayer);
    assert.ok(delPlayerData, 'player appears in query');
    assert.strictEqual(delPlayerData.records.length, 2, 'daily and replay records exist');
    const dailyRecord = delPlayerData.records.find(rec => rec.source === 'daily');
    assert.ok(dailyRecord, 'daily record exists');

    r = await request('POST', '/admin/record/delete',
        { id: dailyRecord.id, source: 'daily' }, TOKEN);
    assert.strictEqual(r.body.code, 0, 'single record delete succeeds');
    assert.strictEqual(r.body.data.record.id, dailyRecord.id);

    r = await request('GET', '/player?query=' + delPlayer);
    let afterDelete = r.body.data.players.find(p => p.playerId === delPlayer);
    assert.strictEqual(afterDelete.records.length, 1, 'only replay record remains');
    assert.strictEqual(afterDelete.records[0].source, 'replay');

    r = await request('POST', '/admin/player/records/delete', { uuid: delPlayer }, TOKEN);
    assert.strictEqual(r.body.code, 0, 'delete all player records succeeds');
    assert.strictEqual(r.body.data.deleted, 1, 'remaining replay record deleted');

    r = await request('GET', '/player?query=' + delPlayer);
    afterDelete = r.body.data.players.find(p => p.playerId === delPlayer);
    assert.ok(afterDelete, 'player still queryable after records removed');
    assert.strictEqual(afterDelete.records.length, 0, 'all leaderboard records removed');

    r = await request('POST', '/admin/record/delete',
        { id: dailyRecord.id, source: 'daily' }, null);
    assert.strictEqual(r.status, 403, 'record deletion requires admin token');

    console.log('test-admin-routes: OK');
  } catch (e) {
    console.error(e);
    if (logs) console.error(logs);
    process.exitCode = 1;
  } finally {
    child.kill();
    try { fs.unlinkSync(dbPath); } catch (e) { /* ignore */ }
  }
})();
