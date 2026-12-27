/**
 * Local regression test for deleting cheating leaderboard records.
 * Run with: node test-delete-record.js
 */
const assert = require('assert');
const fs = require('fs');
const os = require('os');
const path = require('path');

const dbPath = path.join(os.tmpdir(), `mlpd-delete-record-test-${process.pid}.db`);
try { fs.unlinkSync(dbPath); } catch (e) { /* ignore */ }
process.env.DAILY_DB = dbPath;

const db = require('./db');

function info(score, depth) {
  return {
    heroClass: 'MAGE',
    heroSubClass: 'NONE',
    heroLevel: 10,
    score,
    depth,
    duration: 100,
    enemiesSlain: 1,
    goldCollected: 1,
    foodEaten: 1,
    itemsCrafted: 0,
    challenges: 0,
    str: 10,
    version: 'test',
    seed: 1,
    customSeed: '2026-11-14',
    gameMode: 0,
    difficulty: 2
  };
}

(async () => {
  await db.initDatabase();

  const date = '2026-11-14';
  db.submitScore(date, 'A', info(300, 5), 2, 0, 0, '{}', 'p1', 0);
  db.submitReplayScore(date, 'A', info(400, 6), 2, 0, 0, '{}', 'p1');
  db.submitScore(date, 'B', info(500, 7), 2, 0, 0, '{}', 'p2', 0);
  db.submitScore(date, 'C', info(600, 8), 2, 0, 0, '{}', 'p3', 0);
  db.submitReplayScore(date, 'C', info(650, 8), 2, 0, 0, '{}', 'p3');

  const dailyBefore = db.getLeaderboard(date, 1, 20);
  const replayBefore = db.getReplayLeaderboard(date, 1, 20);
  const weekBefore = db.getWeeklyLeaderboard('2026-11-09', '2026-11-15', 1, 20);
  assert.strictEqual(dailyBefore.total, 3, 'three daily records');
  assert.strictEqual(replayBefore.total, 2, 'two replay records');
  assert.strictEqual(weekBefore.total, 3, 'three weekly players');

  // Delete one daily record only; the replay record and other players stay.
  const dailyP1 = dailyBefore.entries.find(e => e.playerId === 'p1');
  assert.ok(dailyP1, 'p1 daily record exists');
  const removed = db.deletePlayerRecord(dailyP1.id, 'daily');
  assert.ok(removed && removed.playerId === 'p1', 'single delete returns record summary');
  assert.strictEqual(db.getLeaderboard(date, 1, 20).total, 2, 'daily record removed');
  assert.strictEqual(db.getReplayLeaderboard(date, 1, 20).total, 2,
      'replay record is not touched by single delete');
  assert.strictEqual(db.getWeeklyLeaderboard('2026-11-09', '2026-11-15', 1, 20).total, 2,
      'weekly cache invalidated after delete');
  assert.strictEqual(db.deletePlayerRecord(dailyP1.id, 'daily'), null,
      'deleting the same record again is a no-op');

  // Delete all remaining records for p1 (the replay record).
  const p1All = db.deletePlayerRecords('p1');
  assert.strictEqual(p1All.deleted, 1, 'remaining replay record deleted');
  assert.strictEqual(db.getReplayLeaderboard(date, 1, 20).total, 1,
      'p1 no longer appears on replay leaderboard');

  // Delete both daily + replay records for p3.
  const p3All = db.deletePlayerRecords('p3');
  assert.strictEqual(p3All.deleted, 2, 'both p3 records deleted');
  assert.strictEqual(db.getLeaderboard(date, 1, 20).total, 1,
      'only p2 remains on daily leaderboard');
  assert.strictEqual(db.getReplayLeaderboard(date, 1, 20).total, 0,
      'replay leaderboard is empty after delete-all');
  assert.strictEqual(db.deletePlayerRecords('unknown-player').deleted, 0,
      'unknown player is a no-op');

  console.log('test-delete-record: OK');
  try { fs.unlinkSync(dbPath); } catch (e) { /* ignore */ }
})().catch((e) => {
  console.error(e);
  try { fs.unlinkSync(dbPath); } catch (err) { /* ignore */ }
  process.exit(1);
});
