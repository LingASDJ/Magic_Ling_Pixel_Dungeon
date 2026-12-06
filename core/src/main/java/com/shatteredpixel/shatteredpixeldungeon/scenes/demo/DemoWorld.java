package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Difficulty;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.LevelRules;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.watabou.utils.DeviceCompat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * 标题背景演示用的“世界”。
 *
 * <p>用 {@link DemoSeed#SEED} 和真实关卡生成器生成 0 / 12 / 15 层，因此演示
 * 画面和玩家输入彩蛋种子后看到的地牢是同一份数据（同一地形、怪物、物品）。</p>
 *
 * <p>关卡生成会读写 {@link Dungeon}、{@link Statistics} 等大量全局静态状态。
 * 这里在生成前后做一次反射快照/恢复，保证标题演示不会污染玩家接下来的正常游戏。</p>
 */
public final class DemoWorld {

	/** 演示可能使用的楼层。 */
	public static final int MIN_DEPTH = 0;
	public static final int MAX_DEPTH = 25;

	private static DemoWorld instance;

	// 只缓存最近几层，避免长时间挂机把 26 层的关卡都留在内存里
	private final Map<Integer, Floor> floors = new java.util.LinkedHashMap<Integer, Floor>(8, 0.75f, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Integer, Floor> eldest) {
			return size() > 3;
		}
	};

	private DemoWorld() {
	}

	public static DemoWorld get() {
		if (instance == null) {
			instance = new DemoWorld();
		}
		return instance;
	}

	/** 取得某一层的演示数据，第一次访问时用真实生成器生成。 */
	public Floor floor(int depth) {
		Floor f = floors.get(depth);
		if (f == null) {
			f = generate(depth);
			if (f != null) {
				floors.put(depth, f);
			}
		}
		return f;
	}

	public static final class Floor {
		public final int depth;
		public final Level level;

		private Floor(int depth, Level level) {
			this.depth = depth;
			this.level = level;
		}
	}

	// ------------------------------------------------------------------
	// 生成
	// ------------------------------------------------------------------

	private static Floor generate(int depth) {
		long start = System.currentTimeMillis();
		Snapshot snapshot = new Snapshot();
		Level level = null;
		try {
			// 模拟“新开一局、默认难度、无挑战”的生成上下文
			GamesInProgress.selectedClass = HeroClass.WARRIOR;
			Dungeon.overrideSeed = DemoSeed.SEED;
			Dungeon.setNextInitRules(0, new Conducts.ConductStorage(), new Difficulty.HardStorage());
			Dungeon.init();

			// 重新载入玩家徽章，让“有徽章才出现的特殊楼层/特殊内容”也能进演示
			Badges.loadGlobal();

			Dungeon.depth = depth;
			Dungeon.branch = 0;
			Dungeon.level = null;

			level = LevelRules.createStandardLevel();
			level.create();
			Dungeon.level = level;

			if (DeviceCompat.isDebug()) {
				System.out.println("[DemoWorld] generated depth " + depth + " in "
						+ (System.currentTimeMillis() - start) + "ms, size "
						+ level.width() + "x" + level.height());
			}
		} catch (Throwable t) {
			if (DeviceCompat.isDebug()) {
				t.printStackTrace();
			}
			level = null;
		} finally {
			snapshot.restore();
			// 生成期间 Badges.reset() 可能清空了内存里的徽章，重新读一次
			try {
				Badges.loadGlobal();
			} catch (Throwable ignored) {
			}
		}

		return level == null ? null : new Floor(depth, level);
	}

	// ------------------------------------------------------------------
	// 反射快照，防止演示生成污染玩家状态
	// ------------------------------------------------------------------

	private static final class Snapshot {

		private static final Class<?>[] CLASSES = {
				Dungeon.class,
				Statistics.class,
				Notes.class,
				Dungeon.LimitedDrops.class,
				GamesInProgress.class
		};

		private final Map<Field, Object> staticValues = new LinkedHashMap<>();
		private final Map<Field, Object> enumValues = new LinkedHashMap<>();
		private final Map<Object, Object[]> enumInstances = new LinkedHashMap<>();

		Snapshot() {
			for (Class<?> c : CLASSES) {
				captureStatics(c);
			}
		}

		private void captureStatics(Class<?> c) {
			try {
				if (c.isEnum()) {
					Object[] constants = c.getEnumConstants();
					if (constants != null) {
						for (Object constant : constants) {
							Map<Field, Object> fields = new LinkedHashMap<>();
							for (Field f : c.getDeclaredFields()) {
								if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) continue;
								try {
									f.setAccessible(true);
									fields.put(f, copy(f.get(constant)));
								} catch (Throwable ignored) {
								}
							}
							enumInstances.put(constant, new Object[]{fields});
						}
					}
					return;
				}

				for (Field f : c.getDeclaredFields()) {
					int m = f.getModifiers();
					if (!Modifier.isStatic(m) || Modifier.isFinal(m)) continue;
					try {
						f.setAccessible(true);
						staticValues.put(f, copy(f.get(null)));
					} catch (Throwable ignored) {
					}
				}
			} catch (Throwable ignored) {
			}
		}

		private static Object copy(Object v) {
			if (v == null) return null;
			if (v.getClass().isArray()) {
				if (v instanceof int[]) return ((int[]) v).clone();
				if (v instanceof boolean[]) return ((boolean[]) v).clone();
				if (v instanceof byte[]) return ((byte[]) v).clone();
				if (v instanceof long[]) return ((long[]) v).clone();
				if (v instanceof float[]) return ((float[]) v).clone();
				if (v instanceof double[]) return ((double[]) v).clone();
				if (v instanceof short[]) return ((short[]) v).clone();
				if (v instanceof char[]) return ((char[]) v).clone();
				return v;
			}
			if (v instanceof ArrayList) return new ArrayList<>((ArrayList<?>) v);
			if (v instanceof LinkedHashSet) return new LinkedHashSet<>((Collection<?>) v);
			if (v instanceof HashSet) return new HashSet<>((HashSet<?>) v);
			if (v instanceof HashMap) return new HashMap<>((HashMap<?, ?>) v);
			if (v instanceof LinkedHashMap) return new LinkedHashMap<>((LinkedHashMap<?, ?>) v);
			return v;
		}

		void restore() {
			for (Map.Entry<Field, Object> e : staticValues.entrySet()) {
				try {
					e.getKey().setAccessible(true);
					e.getKey().set(null, e.getValue());
				} catch (Throwable ignored) {
				}
			}
			for (Map.Entry<Object, Object[]> e : enumInstances.entrySet()) {
				@SuppressWarnings("unchecked")
				Map<Field, Object> fields = (Map<Field, Object>) e.getValue()[0];
				for (Map.Entry<Field, Object> fe : fields.entrySet()) {
					try {
						fe.getKey().setAccessible(true);
						fe.getKey().set(e.getKey(), fe.getValue());
					} catch (Throwable ignored) {
					}
				}
			}
			// 保险起见，内存种子覆盖必须复位，避免影响玩家之后的开局
			Dungeon.overrideSeed = -1;
		}
	}
}
