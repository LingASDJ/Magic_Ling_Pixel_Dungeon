const fs = require('fs');
const path = require('path');
const { reconcileDailyScore } = require('./utils/bundle');
const { getTodayString, startOfUtcWeek } = require('./utils/seed');

let db = null;
// Allow tests / deployments to point at a different database file.
const dbPath = process.env.DAILY_DB || path.join(__dirname, 'daily.db');

// Weekly aggregation cache. The list contains summary entries only (no
// game_data); page requests fetch snapshots for their own rows. Past weeks are
// immutable and cached indefinitely; the current week uses a short TTL.
const weeklyCache = new Map();
const MAX_CACHED_WEEKS = 12;
const WEEKLY_CACHE_TTL_MS = 30 * 1000;

// Columns needed by every leaderboard entry. game_data is deliberately not in
// this list: it is fetched lazily for the current page / detail window only.
const ENTRY_COLUMNS_BASE = `
  id, date, player_name, player_id, hero_class, hero_subclass, hero_level, armor_tier,
  score, won, depth, duration, enemies_slain, gold_collected, food_eaten,
  items_crafted, challenges, str, version, seed, custom_seed, game_mode,
  difficulty, mode, challenge_tier, created_at
`;
// replay_scores never had the legacy daily_replay column.
const REPLAY_ENTRY_COLUMNS = ENTRY_COLUMNS_BASE;
const ENTRY_COLUMNS = ENTRY_COLUMNS_BASE + ', daily_replay';

function weeklyCachePut(weekStart, value) {
  weeklyCache.delete(weekStart);
  weeklyCache.set(weekStart, value);
  while (weeklyCache.size > MAX_CACHED_WEEKS) {
    const oldest = weeklyCache.keys().next().value;
    weeklyCache.delete(oldest);
  }
}

function noteWeeklyWrite(date) {
  // The current week is served from a short-lived cache, so a same-day submit
  // may take up to WEEKLY_CACHE_TTL_MS to appear. Backfilled/past-week scores
  // must invalidate immediately because past weeks are otherwise cached
  // indefinitely.
  const day = String(date);
  if (day >= getTodayString()) return;
  try {
    weeklyCache.delete(startOfUtcWeek(day));
  } catch (e) {
    weeklyCache.clear();
  }
}

/**
 * Converts a database row into the public leaderboard entry shape.
 * @param {object} row
 * @param {number} rank
 * @param {object} [extra] extra fields (weekly runs/medals, replay marker)
 * @param {boolean} [includeGameData]
 */
function mapEntryRow(row, rank, extra, includeGameData = true) {
  const entry = {
    id: row.id,
    rank,
    date: row.date,
    playerId: row.player_id || '',
    playerName: row.player_name,
    heroClass: row.hero_class,
    heroSubClass: row.hero_subclass,
    heroLevel: row.hero_level,
    armorTier: row.armor_tier,
    score: row.score,
    won: row.won === 1,
    depth: row.depth,
    duration: row.duration,
    enemiesSlain: row.enemies_slain,
    goldCollected: row.gold_collected,
    foodEaten: row.food_eaten,
    itemsCrafted: row.items_crafted,
    challenges: row.challenges,
    challengeCount: row.challenge_tier,
    str: row.str,
    version: row.version,
    seed: row.seed,
    customSeed: row.custom_seed,
    gameMode: row.game_mode,
    difficulty: row.difficulty,
    mode: row.mode,
    dailyReplay: row.daily_replay === 1,
    gameData: includeGameData ? (row.game_data || '') : '',
    createdAt: row.created_at
  };
  if (extra) Object.assign(entry, extra);
  return entry;
}

// Complete column list used for ALTER TABLE compatibility with old databases.
const ALL_COLUMNS = [
  { name: 'hero_subclass', def: 'TEXT DEFAULT "NONE"' },
  { name: 'hero_level', def: 'INTEGER NOT NULL DEFAULT 1' },
  { name: 'armor_tier', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'duration', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'enemies_slain', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'gold_collected', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'food_eaten', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'items_crafted', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'challenges', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'str', def: 'INTEGER NOT NULL DEFAULT 10' },
  { name: 'version', def: 'TEXT DEFAULT ""' },
  { name: 'seed', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'custom_seed', def: 'TEXT DEFAULT ""' },
  { name: 'game_mode', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'difficulty', def: 'INTEGER NOT NULL DEFAULT 1' },
  { name: 'mode', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'challenge_tier', def: 'INTEGER NOT NULL DEFAULT 0' },
  { name: 'player_id', def: 'TEXT DEFAULT NULL' },
  { name: 'daily_replay', def: 'INTEGER NOT NULL DEFAULT 0' }
];

async function initDatabase() {
  const initSqlJs = require('sql.js');
  const SQL = await initSqlJs();

  if (fs.existsSync(dbPath)) {
    const fileBuffer = fs.readFileSync(dbPath);
    db = new SQL.Database(fileBuffer);
  } else {
    db = new SQL.Database();
  }

  db.run(`
    CREATE TABLE IF NOT EXISTS daily_scores (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      date TEXT NOT NULL,
      player_name TEXT NOT NULL,
      hero_class TEXT NOT NULL,
      score INTEGER NOT NULL,
      won INTEGER NOT NULL DEFAULT 0,
      depth INTEGER NOT NULL DEFAULT 0,
      game_data TEXT,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    )
  `);

  // Compatibility with old databases: add any missing columns, never drop data.
  try {
    const cols = db.exec('PRAGMA table_info(daily_scores)');
    if (cols.length > 0) {
      const existingCols = cols[0].values.map(r => r[1]);
      for (const col of ALL_COLUMNS) {
        if (!existingCols.includes(col.name)) {
          console.log(`[DB] 添加缺失字段: ${col.name}`);
          db.run(`ALTER TABLE daily_scores ADD COLUMN ${col.name} ${col.def}`);
        }
      }
    }
  } catch (e) {
    console.log('[DB] 字段兼容检查跳过:', e.message);
  }

  db.run('CREATE INDEX IF NOT EXISTS idx_daily_scores_date ON daily_scores(date)');
  db.run('CREATE INDEX IF NOT EXISTS idx_daily_scores_date_score ON daily_scores(date, score DESC)');
  db.run('CREATE INDEX IF NOT EXISTS idx_daily_scores_filter ON daily_scores(date, difficulty, mode, challenge_tier, score DESC)');
  // One submitted score per player per UTC day (NULL player_id rows are old data).
  db.run('CREATE UNIQUE INDEX IF NOT EXISTS idx_daily_scores_date_player ON daily_scores(date, player_id)');

  // 重玩榜：每名玩家每天只保留最高分的一条重玩记录。
  db.run(`
    CREATE TABLE IF NOT EXISTS replay_scores (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      date TEXT NOT NULL,
      player_id TEXT NOT NULL,
      player_name TEXT NOT NULL,
      hero_class TEXT NOT NULL,
      hero_subclass TEXT DEFAULT 'NONE',
      hero_level INTEGER NOT NULL DEFAULT 1,
      armor_tier INTEGER NOT NULL DEFAULT 0,
      score INTEGER NOT NULL,
      won INTEGER NOT NULL DEFAULT 0,
      depth INTEGER NOT NULL DEFAULT 0,
      duration INTEGER NOT NULL DEFAULT 0,
      enemies_slain INTEGER NOT NULL DEFAULT 0,
      gold_collected INTEGER NOT NULL DEFAULT 0,
      food_eaten INTEGER NOT NULL DEFAULT 0,
      items_crafted INTEGER NOT NULL DEFAULT 0,
      challenges INTEGER NOT NULL DEFAULT 0,
      str INTEGER NOT NULL DEFAULT 10,
      version TEXT DEFAULT '',
      seed INTEGER NOT NULL DEFAULT 0,
      custom_seed TEXT DEFAULT '',
      game_mode INTEGER NOT NULL DEFAULT 0,
      difficulty INTEGER NOT NULL DEFAULT 1,
      mode INTEGER NOT NULL DEFAULT 0,
      challenge_tier INTEGER NOT NULL DEFAULT 0,
      game_data TEXT,
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    )
  `);
  db.run('CREATE UNIQUE INDEX IF NOT EXISTS idx_replay_scores_date_player ON replay_scores(date, player_id)');
  db.run('CREATE INDEX IF NOT EXISTS idx_replay_scores_date_score ON replay_scores(date, score DESC)');

  // 封禁名单：被封禁的 player_id 不能进入/提交每日挑战。
  // 不删除历史成绩，只阻止之后的进入与提交。
  db.run(`
    CREATE TABLE IF NOT EXISTS banned_players (
      player_id TEXT PRIMARY KEY,
      reason TEXT DEFAULT '',
      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    )
  `);

  repairLegacyDailyScores();
  repairPropMultiplierScores();

  saveToDisk();
  console.log('[DB] 数据库初始化完成');
}

/**
 * One-time repair for daily/replay scores submitted by old clients.
 *
 * v1 only fixed rows that were exactly half of the expected score. v2 uses
 * the score components stored in the snapshot as the source of truth, so
 * every row with a complete component set is corrected to the authoritative
 * daily score (including rows the old client computed with the 0.5
 * custom-seed penalty). Guarded by a new meta marker so it runs once even on
 * databases where the v1 migration already ran.
 */
function repairLegacyDailyScores() {
  db.run('CREATE TABLE IF NOT EXISTS meta (key TEXT PRIMARY KEY, value TEXT)');

  const marker = db.prepare("SELECT value FROM meta WHERE key = 'daily_score_repair_v2' LIMIT 1");
  marker.step();
  const done = marker.getAsObject();
  marker.free();
  if (done && done.value) return;

  const dailyUpdates = repairScoreTable('daily_scores');
  const replayUpdates = repairScoreTable('replay_scores');

  db.run('INSERT OR REPLACE INTO meta (key, value) VALUES (?, ?)',
      ['daily_score_repair_v2', new Date().toISOString()]);

  const sample = dailyUpdates.concat(replayUpdates).slice(0, 5)
      .map(u => `${u.id}:${u.oldScore}->${u.newScore}`).join(', ');
  console.log(`[DB] 旧分数修复(v2): daily=${dailyUpdates.length} replay=${replayUpdates.length}`
      + (sample ? `，前几行: ${sample}` : ''));
}

/**
 * One-time repair after the prop-multiplier fix.
 *
 * v2 wrote historical scores with the old formula, which truncated the
 * collection multiplier to an integer: `(int)(bad + good)`. The client now
 * applies the multiplier as a float, exactly as WndScoreBreakdown displays it
 * (e.g. 3.7x instead of 3x), so rows repaired by v2 would again disagree with
 * the in-game breakdown. Every row with a complete component set is
 * recalculated once more from the same snapshot. A float multiplier is never
 * smaller than its truncation, so this repair can only keep or raise scores.
 */
function repairPropMultiplierScores() {
  db.run('CREATE TABLE IF NOT EXISTS meta (key TEXT PRIMARY KEY, value TEXT)');

  const marker = db.prepare("SELECT value FROM meta WHERE key = 'daily_score_repair_v3' LIMIT 1");
  marker.step();
  const done = marker.getAsObject();
  marker.free();
  if (done && done.value) return;

  const dailyUpdates = repairScoreTable('daily_scores');
  const replayUpdates = repairScoreTable('replay_scores');

  db.run('INSERT OR REPLACE INTO meta (key, value) VALUES (?, ?)',
      ['daily_score_repair_v3', new Date().toISOString()]);

  const sample = dailyUpdates.concat(replayUpdates).slice(0, 5)
      .map(u => `${u.id}:${u.oldScore}->${u.newScore}`).join(', ');
  console.log(`[DB] 藏品倍率分数修复(v3): daily=${dailyUpdates.length} replay=${replayUpdates.length}`
      + (sample ? `，前几行: ${sample}` : ''));
}

/**
 * Recomputes every row of a score table from its snapshot components.
 * @param {string} table internal table name (daily_scores / replay_scores)
 * @returns {Array<{id:number, oldScore:number, newScore:number}>} applied updates
 */
function repairScoreTable(table) {
  const scan = db.prepare(`SELECT id, score, difficulty, game_data
                           FROM ${table}
                           WHERE game_data IS NOT NULL`);
  const updates = [];
  while (scan.step()) {
    const row = scan.getAsObject();
    const fixed = reconcileDailyScore(
        row.score, row.game_data, row.difficulty == null ? 1 : row.difficulty);
    if (fixed !== row.score) {
      updates.push({ id: row.id, oldScore: row.score, newScore: fixed });
    }
  }
  scan.free();

  if (updates.length > 0) {
    const update = db.prepare(`UPDATE ${table} SET score = ? WHERE id = ?`);
    for (const u of updates) {
      update.run([u.newScore, u.id]);
    }
    update.free();
  }
  return updates;
}

function saveToDisk() {
  // db.export() returns a Uint8Array; Node's writeFileSync accepts it directly.
  // Avoid Buffer.from(data), which copies the whole database in memory.
  const data = db.export();
  fs.writeFileSync(dbPath, data);
}

/**
 * @returns {boolean} true if this player already submitted a score for the date
 */
function hasSubmitted(date, playerId) {
  if (!playerId) return false;
  const stmt = db.prepare('SELECT id FROM daily_scores WHERE date = ? AND player_id = ? LIMIT 1');
  stmt.bind([date, playerId]);
  const exists = stmt.step();
  stmt.free();
  return exists;
}

function submitScore(date, playerName, gameInfo, difficulty, mode, challengeTier, gameData, playerId, dailyReplay) {
  const stmt = db.prepare(`
    INSERT INTO daily_scores (
      date, player_name, hero_class, hero_subclass, hero_level, armor_tier,
      score, won, depth, duration, enemies_slain, gold_collected, food_eaten,
      items_crafted, challenges, str, version, seed, custom_seed, game_mode,
      difficulty, mode, challenge_tier, game_data, player_id, daily_replay
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);
  stmt.run([
    date,
    playerName,
    gameInfo.heroClass,
    gameInfo.heroSubClass || 'NONE',
    gameInfo.heroLevel || 1,
    gameInfo.armorTier || 0,
    gameInfo.score || 0,
    gameInfo.won ? 1 : 0,
    gameInfo.depth || 0,
    gameInfo.duration || 0,
    gameInfo.enemiesSlain || 0,
    gameInfo.goldCollected || 0,
    gameInfo.foodEaten || 0,
    gameInfo.itemsCrafted || 0,
    gameInfo.challenges || 0,
    gameInfo.str || 10,
    gameInfo.version || '',
    gameInfo.seed || 0,
    gameInfo.customSeed || '',
    gameInfo.gameMode || 0,
    difficulty != null ? difficulty : 1,
    mode != null ? mode : 0,
    challengeTier != null ? challengeTier : 0,
    gameData,
    playerId || null,
    dailyReplay ? 1 : 0
  ]);
  stmt.free();

  const result = db.exec('SELECT last_insert_rowid() as id');
  const id = result[0].values[0][0];
  noteWeeklyWrite(date);
  saveToDisk();
  return id;
}

function getTotalPlayers(date, filters = {}) {
  let sql = 'SELECT COUNT(*) as count FROM daily_scores WHERE date = ?';
  const params = [date];

  if (filters.difficulty != null) {
    sql += ' AND difficulty = ?';
    params.push(filters.difficulty);
  }
  if (filters.mode != null) {
    sql += ' AND mode = ?';
    params.push(filters.mode);
  }
  if (filters.challengeTier != null) {
    sql += ' AND challenge_tier = ?';
    params.push(filters.challengeTier);
  }

  const stmt = db.prepare(sql);
  stmt.bind(params);
  stmt.step();
  const row = stmt.getAsObject();
  stmt.free();
  return row.count;
}

function getPlayerRank(date, score, id, filters = {}) {
  let sql = `
    SELECT COUNT(*) as rank FROM daily_scores
    WHERE date = ? AND (score > ? OR (score = ? AND id < ?))
  `;
  const params = [date, score, score, id];

  if (filters.difficulty != null) {
    sql += ' AND difficulty = ?';
    params.push(filters.difficulty);
  }
  if (filters.mode != null) {
    sql += ' AND mode = ?';
    params.push(filters.mode);
  }
  if (filters.challengeTier != null) {
    sql += ' AND challenge_tier = ?';
    params.push(filters.challengeTier);
  }

  const stmt = db.prepare(sql);
  stmt.bind(params);
  stmt.step();
  const row = stmt.getAsObject();
  stmt.free();
  return row.rank + 1;
}

function getLeaderboard(date, page = 1, pageSize = 20, filters = {}, includeGameData = true) {
  const offset = (page - 1) * pageSize;

  let whereSql = 'WHERE date = ?';
  const params = [date];

  if (filters.difficulty != null) {
    whereSql += ' AND difficulty = ?';
    params.push(filters.difficulty);
  }
  if (filters.mode != null) {
    whereSql += ' AND mode = ?';
    params.push(filters.mode);
  }
  if (filters.challengeTier != null) {
    whereSql += ' AND challenge_tier = ?';
    params.push(filters.challengeTier);
  }

  const countStmt = db.prepare(`SELECT COUNT(*) as total FROM daily_scores ${whereSql}`);
  countStmt.bind(params);
  countStmt.step();
  const totalRow = countStmt.getAsObject();
  countStmt.free();
  const total = totalRow.total;

  const dataParams = [...params, pageSize, offset];
  const stmt = db.prepare(`
    SELECT ${ENTRY_COLUMNS}${includeGameData ? ', game_data' : ''}
    FROM daily_scores
    ${whereSql}
    ORDER BY score DESC, id ASC
    LIMIT ? OFFSET ?
  `);
  stmt.bind(dataParams);

  const entries = [];
  let index = 0;
  while (stmt.step()) {
    const row = stmt.getAsObject();
    entries.push(mapEntryRow(row, offset + index + 1, null, includeGameData));
    index++;
  }
  stmt.free();

  return { total, entries };
}

/**
 * Aggregates one UTC week without touching game_data.
 *
 * The result is cached: past weeks are immutable, while the current week uses
 * a short TTL so recent submissions appear within WEEKLY_CACHE_TTL_MS.
 * summary.list contains one entry per player (already globally ranked), without
 * game_data.
 *
 * @param {string} weekStart yyyy-MM-dd (Monday)
 * @param {string} weekEnd yyyy-MM-dd (Sunday, or today for the current week)
 * @returns {{weekEnd: string, total: number, list: Array<object>}}
 */
function getWeeklySummary(weekStart, weekEnd) {
  const today = getTodayString();
  const currentWeek = weekEnd >= today;
  const cached = weeklyCache.get(weekStart);
  if (cached && cached.weekEnd === weekEnd
      && (!currentWeek || Date.now() - cached.builtAt < WEEKLY_CACHE_TTL_MS)) {
    return cached;
  }

  const stmt = db.prepare(`
    SELECT ${ENTRY_COLUMNS}
    FROM daily_scores
    WHERE date >= ? AND date <= ? AND daily_replay = 0
    ORDER BY date ASC, score DESC, id ASC
  `);
  stmt.bind([weekStart, weekEnd]);

  const players = new Map();
  let currentDate = null;
  let dayRank = 0;

  while (stmt.step()) {
    const row = stmt.getAsObject();

    if (row.date !== currentDate) {
      currentDate = row.date;
      dayRank = 1;
    } else {
      dayRank++;
    }

    const key = row.player_id
        ? 'id:' + row.player_id
        : 'name:' + (row.player_name || '') + '|' + (row.hero_class || '');

    let player = players.get(key);
    if (!player) {
      player = {
        key,
        best: row,
        dates: new Set(),
        gold: 0,
        silver: 0,
        bronze: 0
      };
      players.set(key, player);
    } else if (row.score > player.best.score
        || (row.score === player.best.score && row.depth > player.best.depth)
        || (row.score === player.best.score && row.depth === player.best.depth
            && row.id < player.best.id)) {
      player.best = row;
    }

    player.dates.add(row.date);
    if (dayRank === 1) player.gold++;
    else if (dayRank === 2) player.silver++;
    else if (dayRank === 3) player.bronze++;
  }
  stmt.free();

  const list = Array.from(players.values()).map(player => mapEntryRow(
      player.best,
      0,
      {
        runs: player.dates.size,
        gold: player.gold,
        silver: player.silver,
        bronze: player.bronze
      },
      false));

  list.sort((a, b) => {
    if (a.score !== b.score) return b.score - a.score;
    if (a.depth !== b.depth) return b.depth - a.depth;
    const an = (a.playerName || '').toLowerCase();
    const bn = (b.playerName || '').toLowerCase();
    return an < bn ? -1 : (an > bn ? 1 : 0);
  });
  list.forEach((entry, index) => {
    entry.rank = index + 1;
  });

  const summary = { weekEnd, total: list.length, list, builtAt: Date.now() };
  weeklyCachePut(weekStart, summary);
  return summary;
}

/**
 * Weekly leaderboard: each player's best run in [weekStart, weekEnd] (UTC).
 * Ties are broken by depth and then by the earlier submission, matching the
 * daily board's ordering. Counts how many days the player placed 1st/2nd/3rd.
 *
 * The page is sliced from the cached summary; game_data is fetched only for
 * the rows on this page (or skipped entirely in summary mode).
 *
 * @param {string} weekStart yyyy-MM-dd (Monday)
 * @param {string} weekEnd yyyy-MM-dd (Sunday)
 * @param {number} page 1-based
 * @param {number} pageSize
 * @param {boolean} [includeGameData=true]
 */
function getWeeklyLeaderboard(weekStart, weekEnd, page = 1, pageSize = 20,
                              includeGameData = true) {
  const summary = getWeeklySummary(weekStart, weekEnd);
  const offset = (page - 1) * pageSize;
  const entries = summary.list
      .slice(offset, offset + pageSize)
      .map(entry => Object.assign({}, entry));

  if (includeGameData && entries.length > 0) {
    const ids = entries.map(entry => entry.id);
    const placeholders = ids.map(() => '?').join(',');
    const stmt = db.prepare(
        `SELECT id, game_data FROM daily_scores WHERE id IN (${placeholders})`);
    stmt.bind(ids);
    const gameDataById = new Map();
    while (stmt.step()) {
      const row = stmt.getAsObject();
      gameDataById.set(row.id, row.game_data || '');
    }
    stmt.free();
    for (const entry of entries) {
      entry.gameData = gameDataById.get(entry.id) || '';
    }
  }

  return { total: summary.total, entries };
}

/**
 * Replay leaderboard: one row per player per UTC day, keeping only the highest
 * replay score. Returns the same shape as the daily leaderboard.
 */
function submitReplayScore(date, playerName, gameInfo, difficulty, mode, challengeTier, gameData, playerId) {
  const find = db.prepare('SELECT id, score FROM replay_scores WHERE date = ? AND player_id = ? LIMIT 1');
  find.bind([date, playerId]);
  find.step();
  const existing = find.getAsObject();
  find.free();

  const score = gameInfo.score || 0;
  if (existing.id) {
    if (score > existing.score) {
      const upd = db.prepare(`
        UPDATE replay_scores SET
          player_name=?, hero_class=?, hero_subclass=?, hero_level=?, armor_tier=?,
          score=?, won=?, depth=?, duration=?, enemies_slain=?, gold_collected=?,
          food_eaten=?, items_crafted=?, challenges=?, str=?, version=?, seed=?,
          custom_seed=?, game_mode=?, difficulty=?, mode=?, challenge_tier=?,
          game_data=?, created_at=CURRENT_TIMESTAMP
        WHERE id=?
      `);
      upd.run([
        playerName,
        gameInfo.heroClass,
        gameInfo.heroSubClass || 'NONE',
        gameInfo.heroLevel || 1,
        gameInfo.armorTier || 0,
        score,
        gameInfo.won ? 1 : 0,
        gameInfo.depth || 0,
        gameInfo.duration || 0,
        gameInfo.enemiesSlain || 0,
        gameInfo.goldCollected || 0,
        gameInfo.foodEaten || 0,
        gameInfo.itemsCrafted || 0,
        gameInfo.challenges || 0,
        gameInfo.str || 10,
        gameInfo.version || '',
        gameInfo.seed || 0,
        gameInfo.customSeed || '',
        gameInfo.gameMode || 0,
        difficulty != null ? difficulty : 1,
        mode != null ? mode : 0,
        challengeTier != null ? challengeTier : 0,
        gameData,
        existing.id
      ]);
      upd.free();
      saveToDisk();
    }
    return { id: existing.id, score: Math.max(existing.score, score), updated: score > existing.score };
  }

  const stmt = db.prepare(`
    INSERT INTO replay_scores (
      date, player_id, player_name, hero_class, hero_subclass, hero_level, armor_tier,
      score, won, depth, duration, enemies_slain, gold_collected, food_eaten,
      items_crafted, challenges, str, version, seed, custom_seed, game_mode,
      difficulty, mode, challenge_tier, game_data
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);
  stmt.run([
    date,
    playerId,
    playerName,
    gameInfo.heroClass,
    gameInfo.heroSubClass || 'NONE',
    gameInfo.heroLevel || 1,
    gameInfo.armorTier || 0,
    score,
    gameInfo.won ? 1 : 0,
    gameInfo.depth || 0,
    gameInfo.duration || 0,
    gameInfo.enemiesSlain || 0,
    gameInfo.goldCollected || 0,
    gameInfo.foodEaten || 0,
    gameInfo.itemsCrafted || 0,
    gameInfo.challenges || 0,
    gameInfo.str || 10,
    gameInfo.version || '',
    gameInfo.seed || 0,
    gameInfo.customSeed || '',
    gameInfo.gameMode || 0,
    difficulty != null ? difficulty : 1,
    mode != null ? mode : 0,
    challengeTier != null ? challengeTier : 0,
    gameData
  ]);
  stmt.free();

  const result = db.exec('SELECT last_insert_rowid() as id');
  const id = result[0].values[0][0];
  saveToDisk();
  return { id, score, updated: true };
}

function getReplayLeaderboard(date, page = 1, pageSize = 20, includeGameData = true) {
  const offset = (page - 1) * pageSize;

  const countStmt = db.prepare('SELECT COUNT(*) as total FROM replay_scores WHERE date = ?');
  countStmt.bind([date]);
  countStmt.step();
  const total = countStmt.getAsObject().total;
  countStmt.free();

  const stmt = db.prepare(`
    SELECT ${REPLAY_ENTRY_COLUMNS}${includeGameData ? ', game_data' : ''}
    FROM replay_scores
    WHERE date = ?
    ORDER BY score DESC, id ASC
    LIMIT ? OFFSET ?
  `);
  stmt.bind([date, pageSize, offset]);

  const entries = [];
  let index = 0;
  while (stmt.step()) {
    const row = stmt.getAsObject();
    entries.push(mapEntryRow(row, offset + index + 1,
        { replay: true, dailyReplay: true }, includeGameData));
    index++;
  }
  stmt.free();

  return { total, entries };
}

/**
 * Fetches one leaderboard row with its full game_data for the detail window.
 * @param {number} id row id
 * @param {'daily'|'replay'} source
 * @returns {object|null}
 */
function getLeaderboardEntry(id, source = 'daily') {
  const table = source === 'replay' ? 'replay_scores' : 'daily_scores';
  const columns = source === 'replay' ? REPLAY_ENTRY_COLUMNS : ENTRY_COLUMNS;
  const stmt = db.prepare(
      `SELECT ${columns}, game_data FROM ${table} WHERE id = ? LIMIT 1`);
  stmt.bind([id]);
  let entry = null;
  if (stmt.step()) {
    const row = stmt.getAsObject();
    entry = mapEntryRow(row, 0,
        source === 'replay' ? { replay: true, dailyReplay: true } : null, true);
  }
  stmt.free();
  return entry;
}

function getReplayPlayerRank(date, score, id) {
  const stmt = db.prepare(`
    SELECT COUNT(*) as rank FROM replay_scores
    WHERE date = ? AND (score > ? OR (score = ? AND id < ?))
  `);
  stmt.bind([date, score, score, id]);
  stmt.step();
  const rank = stmt.getAsObject().rank;
  stmt.free();
  return rank + 1;
}

function getReplayTotalPlayers(date) {
  const stmt = db.prepare('SELECT COUNT(*) as count FROM replay_scores WHERE date = ?');
  stmt.bind([date]);
  stmt.step();
  const count = stmt.getAsObject().count;
  stmt.free();
  return count;
}

// ---------------------------------------------------------------------------
// 封禁名单
// ---------------------------------------------------------------------------

/** 统一 UUID 格式：去空格并转小写，避免管理端大小写不一致。 */
function normalizePlayerId(playerId) {
  return String(playerId == null ? '' : playerId).trim().toLowerCase();
}

/**
 * 查询封禁记录。
 * @returns {{playerId:string, reason:string, createdAt:string}|null}
 */
function getPlayerBan(playerId) {
  const id = normalizePlayerId(playerId);
  if (!id) return null;
  const stmt = db.prepare(
      'SELECT reason, created_at FROM banned_players WHERE player_id = ? LIMIT 1');
  stmt.bind([id]);
  let ban = null;
  if (stmt.step()) {
    const row = stmt.getAsObject();
    ban = {
      playerId: id,
      reason: row.reason || '',
      createdAt: row.created_at || ''
    };
  }
  stmt.free();
  return ban;
}

/** @returns {boolean} 该 playerId 是否在封禁名单中 */
function isPlayerBanned(playerId) {
  return getPlayerBan(playerId) != null;
}

/**
 * 加入封禁名单；重复封禁会更新原因与时间。
 * @returns {{playerId:string, reason:string}}
 */
function banPlayer(playerId, reason) {
  const id = normalizePlayerId(playerId);
  if (!id) throw new Error('playerId is empty');
  const cleanReason = String(reason == null ? '' : reason).trim().substring(0, 200);
  db.run(
      'INSERT OR REPLACE INTO banned_players (player_id, reason, created_at) VALUES (?, ?, CURRENT_TIMESTAMP)',
      [id, cleanReason]);
  saveToDisk();
  return { playerId: id, reason: cleanReason };
}

/** @returns {boolean} 是否确实移除了封禁 */
function unbanPlayer(playerId) {
  const id = normalizePlayerId(playerId);
  if (!id) return false;
  const stmt = db.prepare('SELECT 1 FROM banned_players WHERE player_id = ? LIMIT 1');
  stmt.bind([id]);
  const exists = stmt.step();
  stmt.free();
  if (!exists) return false;
  db.run('DELETE FROM banned_players WHERE player_id = ?', [id]);
  saveToDisk();
  return true;
}

/** @returns {Array<{playerId:string, reason:string, createdAt:string}>} */
function listBannedPlayers() {
  const stmt = db.prepare(
      'SELECT player_id, reason, created_at FROM banned_players ORDER BY created_at DESC, player_id ASC');
  const list = [];
  while (stmt.step()) {
    const row = stmt.getAsObject();
    list.push({
      playerId: row.player_id,
      reason: row.reason || '',
      createdAt: row.created_at || ''
    });
  }
  stmt.free();
  return list;
}

module.exports = {
  initDatabase,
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
  isPlayerBanned,
  getPlayerBan,
  banPlayer,
  unbanPlayer,
  listBannedPlayers
};
