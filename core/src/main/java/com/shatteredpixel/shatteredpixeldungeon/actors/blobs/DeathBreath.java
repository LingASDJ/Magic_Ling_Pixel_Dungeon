package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.DeathBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 死亡气息：隐藏 Boss BZMDR 的场地气体机制。
 *
 * <p>规则：</p>
 * <ul>
 *   <li>场上每格气息互相独立：生成时寿命为 {@link #LIFETIME}（200）回合，每回合结束递减，
 *       归零即消散；格子不会扩散，也不会刷新已有格子的寿命。</li>
 *   <li>英雄站在气息格上时，每回合积累 {@link #DEATH_GAIN}（5%）死亡损伤，复用既有
 *       死亡损伤系统 {@link DeathBuff}（{@code DeathBuff.level} 为静态值，满 100 的锁定/衰减
 *       机制完全沿用，本类不重写）。</li>
 *   <li>只影响英雄（{@link Hero}）；BZMDR 与其它单位站在气息中不受任何影响。</li>
 *   <li>覆盖面积由 BZMDR 侧按“每损失 200 血生成 1 格”调用 {@link #spawnRandom()} /
 *       {@link #spawnAt(int)} 逐步增加；本类只负责“生成一格 / 维护寿命 / 结算伤害 / 持久化”。</li>
 * </ul>
 *
 * <p>实现说明：</p>
 * <ul>
 *   <li>沿用 {@link Blob} 的 cur/off 双缓冲：{@code cur[cell] > 0} 表示本回合该格有气息，
 *       {@code off} 在 {@code evolve()} 中写“下一回合”的状态，随后由 {@link Blob#act()} 交换。</li>
 *   <li>{@code life[cell]} 记录该格剩余回合数，与 {@code cur} 严格同步：
 *       {@code cur[cell] > 0} 当且仅当 {@code life[cell] > 0}。外部查询
 *       （{@link #activeCount()}、{@link #isDeathBreathAt(int)}）以 {@code cur} 为准，
 *       与 {@link BlobEmitter} 的显示一致。</li>
 *   <li>没有气息时（{@code volume == 0}）自动从关卡 {@code blobs}、Actor 队列与场景发射器上
 *       移除自身（仿照 {@link WhiteFlowerWarning} 的手动清理模式），不长期空转。</li>
 *   <li>粒子复用现有 {@link Speck#DIED}（深红/黑色雾气）；新贴图与着色器暂缓。</li>
 * </ul>
 *
 * <p>寿命边界：生成后的下一次 {@code evolve()} 起，该格共被结算 {@link #LIFETIME} 次
 * （每次都施加 5% 死亡损伤并减 1 寿命）；第 200 次结算后不再进入下一回合，随后 Blob 被移除。
 * 若由 Boss/怪物/Buff 在当前回合内生成，会仿照 {@link Blob#seed} 补 {@code spend(1f)}，
 * 因此不会在同一回合多结算一次。</p>
 */
public class DeathBreath extends Blob {

	/** 每格气息的寿命（回合）。 */
	public static final int LIFETIME = 200;

	/** 英雄每回合停留在气息格上积累的死亡损伤（百分点）。 */
	public static final int DEATH_GAIN = 5;

	/** 每格剩余寿命；与 cur 同步维护，长度与关卡格数一致。 */
	private int[] life;

	{
		// 远处（heroFOV 之外）也要能看到死亡气息
		alwaysVisible = true;
	}

	// ==================================================================
	// 供 BZMDR 调用的静态 API
	// ==================================================================

	/**
	 * 在随机可走格生成 1 格死亡气息。
	 *
	 * <p>候选格会避开：墙/CHASM/不可走地形、入口与出口、已有死亡气息、英雄当前格、
	 * 以及 Boss（BZMDR）当前格。若没有可选格则返回 false。</p>
	 *
	 * @return 是否成功生成（成功时该格寿命为 {@link #LIFETIME} 回合）
	 */
	public static boolean spawnRandom() {
		Level level = Dungeon.level;
		if (level == null || level.blobs == null) return false;

		ArrayList<Integer> candidates = new ArrayList<>();
		for (int cell = 0; cell < level.length(); cell++) {
			if (canSpawnAt(cell)) {
				candidates.add(cell);
			}
		}
		if (candidates.isEmpty()) return false;

		int cell = candidates.get(Random.Int(candidates.size()));
		return spawnAt(cell);
	}

	/**
	 * 在指定格生成 1 格死亡气息；若该格不合法或已有气息则返回 false。
	 *
	 * <p>合法性规则与 {@link #spawnRandom()} 一致：必须是可走、非 CHASM 的地图格，
	 * 不是入口/出口，当前没有死亡气息，也不是英雄或 Boss 所在格。</p>
	 */
	public static boolean spawnAt(int cell) {
		if (!canSpawnAt(cell)) return false;

		DeathBreath db = getOrCreate();
		if (db == null || db.cur == null || db.life == null) return false;
		if (cell < 0 || cell >= db.cur.length) return false;
		// 再确认一次，避免并发/重入时把已有气息当空格覆盖寿命
		if (db.cur[cell] > 0) return false;

		db.life[cell] = LIFETIME;
		db.cur[cell] = 1;
		db.volume += 1;
		db.area.union(cell % Dungeon.level.width(), cell / Dungeon.level.width());

		// 先写入格数据，再把实例挂到 Actor/场景：
		// 这样即使从非 Actor 线程调用、或新实例恰好被 Actor 线程立即调度，
		// 也不会出现“volume 仍为 0 的空实例被当作全部到期而自毁”的竞态。
		if (db.emitter != null && !db.emitter.exists) {
			db.emitter = null; // 发射器已被销毁时置空，让 GameScene.add 重新挂一个
		}
		GameScene.add(db); // 幂等：Actor.add 会去重，emitter 已存在时不会重复创建
		return true;
	}

	/**
	 * {@link #spawnAt(int)} 的别名（任务书里的可选命名，返回是否成功）。
	 */
	public static boolean seedAt(int cell) {
		return spawnAt(cell);
	}

	/** 当前存活（本回合仍在场上）的气息格数。 */
	public static int activeCount() {
		DeathBreath db = get();
		if (db == null || db.cur == null) return 0;
		int count = 0;
		for (int value : db.cur) {
			if (value > 0) count++;
		}
		return count;
	}

	/** 该格当前是否为死亡气息。 */
	public static boolean isDeathBreathAt(int cell) {
		DeathBreath db = get();
		return db != null && db.cur != null
				&& cell >= 0 && cell < db.cur.length
				&& db.cur[cell] > 0;
	}

	/** 清空全部气息并移除 Blob（BZMDR 死亡/战斗结束收尾用）。可重复调用。 */
	public static void clearAll() {
		DeathBreath db = get();
		if (db != null) {
			db.dispose();
		}
	}

	/** 当前关卡上的死亡气息 Blob 实例；不存在时返回 null。 */
	public static DeathBreath get() {
		if (Dungeon.level == null || Dungeon.level.blobs == null) return null;
		Blob blob = Dungeon.level.blobs.get(DeathBreath.class);
		return blob instanceof DeathBreath ? (DeathBreath) blob : null;
	}

	// ==================================================================
	// 生成相关辅助
	// ==================================================================

	/**
	 * 获取当前关卡上的实例；不存在则创建并登记到 blobs。
	 * 注意：这里只登记，不加入 Actor/场景——由 {@link #spawnAt(int)} 写好格数据后再调用
	 * {@code GameScene.add}，避免空实例被提前调度。
	 */
	private static DeathBreath getOrCreate() {
		Level level = Dungeon.level;
		if (level == null || level.blobs == null) return null;

		Blob existing = level.blobs.get(DeathBreath.class);
		if (existing instanceof DeathBreath) {
			DeathBreath db = (DeathBreath) existing;
			db.ensureArrays();
			if (db.cur == null || db.life == null) return null;
			return db;
		}

		DeathBreath db = new DeathBreath();
		db.ensureArrays();
		if (db.cur == null || db.life == null) return null;

		level.blobs.put(DeathBreath.class, db);
		// 与 Blob.seed 一致：若由 Boss/怪物/Buff 在当前回合内创建，补 1 回合，
		// 避免新气体在同一回合多行动一次（导致寿命少算 1 回合）。
		// 统一延后 1 回合再参与 evolve：无论由英雄、Boss 还是 Buff 触发，
		// 生成当回合都不结算（避免新气息在同一 tick 立刻 +5%/多减寿命）。
		db.spend(1f);
		return db;
	}

	/** 该格是否允许生成死亡气息（规则见 {@link #spawnRandom()}）。 */
	private static boolean canSpawnAt(int cell) {
		Level level = Dungeon.level;
		if (level == null || level.blobs == null) return false;
		if (cell < 0 || cell >= level.length()) return false;
		if (!level.insideMap(cell)) return false;

		// 可走、非墙/CHASM：passable 已排除 CHASM、墙、陷阱与井，这里再做显式兜底
		if (level.passable == null || level.solid == null || level.map == null) return false;
		if (cell >= level.passable.length || cell >= level.solid.length || cell >= level.map.length) return false;
		if (!level.passable[cell] || level.solid[cell]) return false;
		if (level.map[cell] == Terrain.CHASM) return false;

		// 入口 / 出口（BZMDR 关卡里 entrance()/exit() 由 LevelTransition 决定）
		if (cell == level.entrance() || cell == level.exit()) return false;

		// 已有气息
		if (isDeathBreathAt(cell)) return false;

		// 英雄当前格
		Hero hero = Dungeon.hero;
		if (hero != null && hero.pos == cell) return false;

		// Boss（BZMDR）当前格：优先走 Actor 表，再兜底遍历关卡怪物表
		Char ch = Actor.findChar(cell);
		if (ch instanceof Hero) return false;
		if (ch != null && Char.hasProp(ch, Char.Property.BOSS)) return false;
		if (level.mobs != null) {
			for (Mob mob : level.mobs) {
				if (mob != null && mob.pos == cell && Char.hasProp(mob, Char.Property.BOSS)) {
					return false;
				}
			}
		}
		return true;
	}

	/** 确保 cur/off/life 数组与当前关卡长度一致，并修正 life 与 cur 的对应关系。 */
	private void ensureArrays() {
		if (Dungeon.level == null) return;
		int length = Dungeon.level.length();
		if (length <= 0) return;

		if (cur == null || cur.length != length) {
			// 首次创建或关卡尺寸变化：丢弃旧状态，保证 volume/area 与新数组一致
			cur = new int[length];
			off = new int[length];
			life = new int[length];
			volume = 0;
			area.setEmpty();
		} else {
			if (off == null || off.length != length) {
				off = new int[length];
			}
			if (life == null || life.length != length) {
				int[] fixed = new int[length];
				if (life != null) {
					System.arraycopy(life, 0, fixed, 0, Math.min(life.length, length));
				}
				life = fixed;
			}
		}
		normalizeLife();
	}

	/**
	 * 让 life 与 cur 保持一致（不依赖 Dungeon.level）：
	 * <ul>
	 *   <li>cur[cell] > 0 且 life[cell] <= 0：视为旧存档/数据缺失，补满 {@link #LIFETIME}，
	 *       避免出现“有气息却永远不消散”的格子；</li>
	 *   <li>cur[cell] <= 0：清零残留寿命，与显示/生效状态一致。</li>
	 * </ul>
	 * 注意：只能在 evolve 开始前或 restore/ensure 时调用，不能在递减寿命的循环中调用。
	 */
	private void normalizeLife() {
		if (cur == null) {
			life = null;
			return;
		}
		if (life == null) {
			life = new int[cur.length];
		} else if (life.length != cur.length) {
			int[] fixed = new int[cur.length];
			System.arraycopy(life, 0, fixed, 0, Math.min(life.length, cur.length));
			life = fixed;
		}
		for (int cell = 0; cell < cur.length; cell++) {
			if (cur[cell] > 0) {
				if (life[cell] <= 0) {
					life[cell] = LIFETIME;
				}
			} else {
				life[cell] = 0;
			}
		}
	}

	// ==================================================================
	// Blob 生命周期：每回合结算 + 自然结束
	// ==================================================================

	@Override
	public boolean act() {
		// 防御：若关卡已卸载或数据异常，直接清理，避免在 Blob.act 内空指针
		if (Dungeon.level == null || cur == null || life == null) {
			dispose();
			return true;
		}

		super.act(); // 花费 1 回合；volume > 0 时执行 evolve() 并交换 cur/off

		// evolve() 已经把 volume 更新为“下一回合”的存活格数；为 0 说明全部气息已到期
		if (volume <= 0) {
			dispose();
		}
		return true;
	}

	/**
	 * 结算本回合：对站在气息格上的英雄施加 5% 死亡损伤，并让每格寿命 -1，
	 * 把下一回合仍存活（寿命 > 0）的格子写入 off。
	 *
	 * <p>这里全量遍历 cur（而非只扫 area 包围盒），因为本气体不扩散，逐格独立到期，
	 * 需要把过期格从 area 中收缩掉，同时能正确处理“在 area 之外新生成的格”。</p>
	 */
	@Override
	protected void evolve() {
		if (Dungeon.level == null || cur == null) {
			volume = 0;
			return;
		}
		if (off == null || off.length != cur.length) {
			off = new int[cur.length];
		}
		normalizeLife();
		if (life == null) {
			volume = 0;
			return;
		}

		int width = Math.max(1, Dungeon.level.width());
		int alive = 0;
		area.setEmpty();

		for (int cell = 0; cell < cur.length; cell++) {
			if (cur[cell] <= 0 || life[cell] <= 0) {
				// 该格本回合没有气息（或数据异常），下一回合也不保留
				off[cell] = 0;
				if (life[cell] > 0) life[cell] = 0;
				continue;
			}

			// 1) 站在此格上的英雄积累 5% 死亡损伤。
			//    Actor.findChar 每格最多返回一个角色，且一个角色只占一格，
			//    因此同一英雄每回合至多被施加一次；BZMDR 与其它单位不在此列。
			Char ch = Actor.findChar(cell);
			if (ch instanceof Hero && ch.isAlive()) {
				Buff.affect((Hero) ch, DeathBuff.class).getDeath(DEATH_GAIN);
			}

			// 2) 寿命递减：本回合仍然生效（上面已结算伤害），递减后 > 0 才进入下一回合
			int remaining = life[cell] - 1;
			if (remaining > 0) {
				life[cell] = remaining;
				off[cell] = 1;
				alive++;
				area.union(cell % width, cell / width);
			} else {
				life[cell] = 0;
				off[cell] = 0;
			}
		}

		volume = alive;
	}

	/**
	 * 彻底移除自身：清空状态、停止发射器、从关卡 blobs 与 Actor 队列中移除。
	 * 幂等，可在 {@link #clearAll()}、自然到期或异常兜底时重复调用。
	 */
	private void dispose() {
		volume = 0;
		area.setEmpty();
		life = null;

		// 温和停止发射器：只改标志位，不跨线程改动场景分组（Group.update 是同步且检查 exists）
		if (emitter != null) {
			emitter.kill();
			emitter = null;
		}

		if (Dungeon.level != null && Dungeon.level.blobs != null) {
			// 仅当映射里仍是自己时才移除，避免误删之后新创建的实例
			Dungeon.level.blobs.remove(DeathBreath.class, this);
		}
		Actor.remove(this);
	}

	// ==================================================================
	// 表现与文案
	// ==================================================================

	@Override
	public void use(BlobEmitter emitter) {
		super.use(emitter); // 必须调用，负责给 this.emitter 赋值
		// 暂用现有 DIED 粒子（深红/黑色雾气）表现死亡气息；新贴图与着色器暂缓
		emitter.pour(Speck.factory(Speck.DIED), 0.5f);
	}

	@Override
	public String tileDesc() {
		String desc = Messages.get(this, "desc");
		if (desc == null || desc.isEmpty() || desc.startsWith("Ms:")) {
			// 尚未在 actors.properties 补 actors.blobs.deathbreath.desc 时的兜底文案
			return "这里弥漫着死亡气息：站在其中的英雄每回合将积累 5% 死亡损伤，每格气息至多存在 200 回合。";
		}
		return desc;
	}

	// ==================================================================
	// 持久化
	// ==================================================================

	private static final String LIFE_KEY = "life";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (life != null) {
			bundle.put(LIFE_KEY, life);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(LIFE_KEY)) {
			life = bundle.getIntArray(LIFE_KEY);
		}
		// 清理/修复：cur 为空表示没有活动气息；cur 与 life 长度或内容不一致时按规则修正。
		// 注意此方法可能在 Dungeon.level 指向新关卡之前调用，所以这里不访问 Dungeon.level。
		normalizeLife();
	}
}
