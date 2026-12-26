/**
 * 封禁名单本地回归测试。运行：node test-ban.js
 * 使用系统临时目录中的一次性数据库。
 */
const assert = require('assert');
const fs = require('fs');
const os = require('os');
const path = require('path');

const dbPath = path.join(os.tmpdir(), `mlpd-ban-test-${process.pid}.db`);
try { fs.unlinkSync(dbPath); } catch (e) { /* ignore */ }
process.env.DAILY_DB = dbPath;

const db = require('./db');

(async () => {
  await db.initDatabase();

  assert.strictEqual(db.isPlayerBanned(''), false, 'empty id is not banned');
  assert.strictEqual(db.isPlayerBanned('uuid-test-1'), false, 'new id is not banned');

  db.banPlayer('UUID-Test-1', '  修改存档  ', 24);
  assert.strictEqual(db.isPlayerBanned('uuid-test-1'), true, 'case-insensitive lookup');
  const timedBan = db.getPlayerBan('uuid-test-1');
  assert.ok(timedBan.expiresAt > Date.now(), 'duration is stored as expiry time');
  assert.strictEqual(timedBan.permanent, false, 'timed ban is not permanent');
  assert.throws(() => db.banPlayer('uuid-test-x', '   '), 'reason is required');
  assert.strictEqual(db.isPlayerBanned('  UUID-TEST-1  '), true, 'trim + case-insensitive lookup');
  assert.strictEqual(db.isPlayerBanned('uuid-test-2'), false, 'other id is unaffected');
  assert.strictEqual(db.getPlayerBan('UUID-TEST-1').reason, '修改存档', 'reason lookup');

  const list = db.listBannedPlayers();
  assert.strictEqual(list.length, 1, 'one ban');
  assert.strictEqual(list[0].playerId, 'uuid-test-1', 'normalized id');
  assert.strictEqual(list[0].reason, '修改存档', 'trimmed reason');

  // Re-banning updates the record instead of duplicating it.
  db.banPlayer('uuid-test-1', '再次违规');
  const list2 = db.listBannedPlayers();
  assert.strictEqual(list2.length, 1, 're-ban does not duplicate');
  assert.strictEqual(list2[0].reason, '再次违规', 're-ban updates reason');

  assert.strictEqual(db.unbanPlayer('uuid-test-1'), true, 'unban existing');
  assert.strictEqual(db.isPlayerBanned('uuid-test-1'), false, 'unbanned id is allowed');
  assert.strictEqual(db.unbanPlayer('uuid-test-1'), false, 'unban missing returns false');

  console.log('test-ban: OK');
  try { fs.unlinkSync(dbPath); } catch (e) { /* ignore */ }
})().catch((e) => {
  console.error(e);
  try { fs.unlinkSync(dbPath); } catch (err) { /* ignore */ }
  process.exit(1);
});
