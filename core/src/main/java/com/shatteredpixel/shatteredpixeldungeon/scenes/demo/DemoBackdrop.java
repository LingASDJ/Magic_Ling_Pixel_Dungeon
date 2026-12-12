package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonWallsTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.RaisedTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * 标题界面的“游戏实况”背景。
 *
 * <p>用真实生成的关卡 + 真实图层渲染（水会流动、墙体和装饰按游戏规则拼接），
 * 再由一个轻量脚本随机扮演玩家：探索、战斗、购物、被打死、挑战 Boss。
 * 每段演示持续 15~30 秒，随机换层、换职业，并通过淡入淡出转场。</p>
 */
public class DemoBackdrop extends Group {

	private static final int EVENT_EXPLORE = 0;
	private static final int EVENT_FIGHT = 1;
	private static final int EVENT_SHOP = 2;
	private static final int EVENT_DEATH = 3;
	private static final int EVENT_BOSS = 4;

	private static final HeroClass[] CLASSES = {
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE,
			HeroClass.HUNTRESS, HeroClass.DUELIST
	};

	private final float viewW;
	private final float viewH;

	/** 背景专用相机：只滚动地牢世界，不影响标题按钮。 */
	private final Camera cam;

	private Group world;
	private SkinnedBlock water;

	private DemoWorld.Floor floor;
	private Level level;

	private Group mobs;
	private Group items;
	private Group effects;

	private DemoHeroSprite hero;
	private HeroClass heroClass = HeroClass.WARRIOR;
	private final List<MobSpriteInfo> mobSprites = new ArrayList<>();
	private final java.util.Map<Integer, ItemSprite> heapSprites = new java.util.HashMap<>();
	private DungeonTerrainTilemap terrainTiles;
	private DungeonWallsTilemap wallTiles;
	private int stuckTicks;

	// 全屏暗化与转场黑幕（跟随背景相机）
	private final ColorBlock dim;
	private final ColorBlock blackout;
	private float fade = 1f;          // 1 = 全黑
	private int fadeDir = -1;         // -1 淡入, +1 淡出

	private float camX, camY;
	private float focusY = 0.38f;

	/** 英雄在屏幕上的纵向位置比例（0 = 顶部）。 */
	public void setFocusY(float ratio) {
		focusY = Math.max(0.15f, Math.min(0.85f, ratio));
	}

	// ---- 演示脚本状态 ----
	private int eventKind = EVENT_EXPLORE;
	private float eventTimer;
	private final ArrayDeque<Integer> path = new ArrayDeque<>();
	private float stepTimer;
	private float stepDuration = 0.12f;
	private int walkToCell = -1;
	private int stepFromX, stepFromY, stepToX, stepToY;
	private float actionTimer;
	private float targetHp;
	private boolean heroDead;
	private int lastDepth = -1;

	private int hitsTaken;

	private final List<Particle> particles = new ArrayList<>();

	private static final class MobSpriteInfo {
		final Mob mob;
		final CharSprite sprite;
		int pos;
		boolean alive = true;
		boolean boss;

		MobSpriteInfo(Mob mob, CharSprite sprite) {
			this.mob = mob;
			this.sprite = sprite;
			this.pos = mob == null ? -1 : mob.pos;
		}
	}

	private static final class Particle {
		final ColorBlock block;
		float vx, vy, age, life;

		Particle(ColorBlock block, float vx, float vy, float life) {
			this.block = block;
			this.vx = vx;
			this.vy = vy;
			this.life = life;
		}
	}

	public DemoBackdrop(float viewW, float viewH) {
		super();

		// 背景相机比标题相机放大约 1.35 倍，让角色和动作更清楚
		float zoomScale = 1.35f;
		this.viewW = viewW / zoomScale;
		this.viewH = viewH / zoomScale;

		cam = new Camera(0, 0, (int) this.viewW, (int) this.viewH, Camera.main.zoom * zoomScale);
		cam.fullScreen = true;
		this.camera = cam;

		world = new Group();
		add(world);

		dim = new ColorBlock(this.viewW, this.viewH, 0xFF000000);
		dim.alpha(0.24f);
		add(dim);

		blackout = new ColorBlock(this.viewW, this.viewH, 0xFF000000);
		blackout.alpha(1f);
		add(blackout);

		beginNextEvent();
	}

	public boolean isReady() {
		return level != null;
	}

	// ------------------------------------------------------------------
	// 事件调度
	// ------------------------------------------------------------------

	private int pickDepth(boolean boss) {
		if (boss) {
			return 5 * Random.IntRange(1, 5);
		}
		// 0 层（小镇/古堡）是特殊层，偶尔出现
		int r = Random.Int(100);
		if (r < 12) return 0;
		return Random.IntRange(1, 25);
	}

	private void beginNextEvent() {
		int kind;
		int depth;
		int roll = Random.Int(100);

		if (roll < 30) {
			kind = EVENT_FIGHT;
			depth = pickDepth(false);
		} else if (roll < 52) {
			kind = EVENT_EXPLORE;
			depth = pickDepth(false);
		} else if (roll < 68) {
			kind = EVENT_SHOP;
			depth = pickDepth(false);
		} else if (roll < 85) {
			kind = EVENT_DEATH;
			depth = pickDepth(false);
		} else {
			kind = EVENT_BOSS;
			depth = pickDepth(true);
		}

		// 避免连续两段完全相同的楼层
		if (depth == lastDepth && Random.Int(2) == 0) {
			depth = pickDepth(kind == EVENT_BOSS);
		}
		// 0 层是安全的小镇，不安排战斗/死亡/Boss
		if (depth == 0) {
			kind = Random.Int(2) == 0 ? EVENT_EXPLORE : EVENT_SHOP;
		}
		lastDepth = depth;

		DemoWorld.Floor f = DemoWorld.get().floor(depth);
		if (f == null) {
			f = DemoWorld.get().floor(1);
			if (f == null) return;
			depth = 1;
		}

		heroClass = CLASSES[Random.Int(CLASSES.length)];

		Dungeon.level = f.level;
		Dungeon.depth = f.depth;
		try {
			build(f, kind);
		} catch (Throwable t) {
			if (DeviceCompat.isDebug()) t.printStackTrace();
		}

		eventKind = kind;
		eventTimer = Random.Float(15f, 30f);
		fade = 1f;
		fadeDir = -1;

		if (DeviceCompat.isDebug()) {
			System.out.println("[DemoBackdrop] event=" + kind + " depth=" + depth
					+ " duration=" + eventTimer + " hero=" + heroClass);
		}
	}

	// ------------------------------------------------------------------
	// 楼层加载
	// ------------------------------------------------------------------

	private void build(DemoWorld.Floor f, int kind) {
		if (world != null) {
			world.destroy();
		}
		world = new Group();
		addToBack(world);
		particles.clear();
		heapSprites.clear();

		floor = f;
		level = f.level;
		mobSprites.clear();
		path.clear();
		heroDead = false;
		hitsTaken = 0;
		actionTimer = 0.8f;
		stepTimer = stepDuration;

		int mapW = level.width() * 16;
		int mapH = level.height() * 16;

		water = new SkinnedBlock(mapW, mapH, level.waterTex());
		water.autoAdjust = true;
		world.add(water);

		DungeonTileSheet.setupVariance(level.map.length, DemoSeed.SEED + f.depth);
		terrainTiles = new DungeonTerrainTilemap();
		world.add(terrainTiles);

		// 关卡自定义贴图（例如 0 层小镇的整图覆盖层）
		Group customTiles = new Group();
		for (CustomTilemap visual : level.customTiles) {
			try {
				customTiles.add(visual.create());
			} catch (Throwable ignored) {
			}
		}
		world.add(customTiles);

		world.add(new TerrainFeaturesTilemap(level.plants, level.traps));

		try {
			world.add(level.addVisuals());
		} catch (Throwable ignored) {
		}

		items = new Group();
		world.add(items);
		for (Heap heap : level.heaps.valueList()) {
			try {
				ItemSprite sprite = new ItemSprite(heap);
				sprite.link(heap);
				// 演示里物品全部可见（真实游戏里未探索的 heap 不可见）
				sprite.visible = true;
				items.add(sprite);
				heapSprites.put(heap.pos, sprite);
			} catch (Throwable ignored) {
			}
		}

		mobs = new Group();
		world.add(mobs);

		hero = new DemoHeroSprite(heroClass, DemoHeroSprite.tierForDepth(f.depth));
		placeHero(startCell());
		mobs.add(hero);

		MobSpriteInfo biggest = null;
		for (Mob m : level.mobs) {
			if (m.spriteClass == null) continue;
			try {
				CharSprite sprite = Reflection.newInstance(m.spriteClass);
				sprite.idle();
				sprite.place(m.pos);
				boolean friendly = (m instanceof NPC) || m.spriteClass.getName().contains("Shop")
						|| m.spriteClass.getName().contains("Keeper");
				mobs.add(sprite);
				MobSpriteInfo info = new MobSpriteInfo(m, sprite);
				info.alive = !friendly;
				mobSprites.add(info);
				if (biggest == null || sprite.width * sprite.height
						> biggest.sprite.width * biggest.sprite.height) {
					biggest = info;
				}
			} catch (Throwable t) {
				if (DeviceCompat.isDebug()) {
					System.out.println("[DemoBackdrop] mob sprite failed: "
							+ m.getClass().getSimpleName() + " / " + m.spriteClass.getName());
					t.printStackTrace();
				}
			}
		}
		if (biggest != null) biggest.boss = true;

		// Boss 层的 Boss 通常由 seal() 在玩家进房间时才生成；演示里直接放一个
		// 真实 Boss 精灵在房间中央，保证能看见、能打。
		if (isBossDepth(f.depth)) {
			CharSprite bossSprite = createBossSprite(f.depth);
			if (bossSprite != null) {
				int cell = bossRoomCell();
				try {
					bossSprite.idle();
					bossSprite.place(cell);
					mobs.add(bossSprite);
					MobSpriteInfo info = new MobSpriteInfo(null, bossSprite);
					info.pos = cell;
					info.boss = true;
					mobSprites.add(info);
					if (biggest != null) biggest.boss = false;
					biggest = info;
				} catch (Throwable ignored) {
				}
			}
		}

		world.add(new RaisedTerrainTilemap());
		wallTiles = new DungeonWallsTilemap();
		world.add(wallTiles);

		Group customWalls = new Group();
		for (CustomTilemap visual : level.customWalls) {
			try {
				customWalls.add(visual.create());
			} catch (Throwable ignored) {
			}
		}
		world.add(customWalls);

		effects = new Group();
		world.add(effects);

		updateCamera(0);

		if (DeviceCompat.isDebug()) {
			StringBuilder sb = new StringBuilder();
			for (MobSpriteInfo info : mobSprites) {
				sb.append(info.mob == null ? "BossSprite" : info.mob.getClass().getSimpleName());
				if (info.boss) sb.append("(BOSS)");
				sb.append(' ');
			}
			System.out.println("[DemoBackdrop] depth=" + f.depth + " mobs=" + level.mobs.size()
					+ " sprites=" + mobSprites.size() + " entrance=" + level.entrance
					+ " heroCell=" + heroCell() + " heaps=" + level.heaps.valueList().size()
					+ " itemSprites=" + heapSprites.size() + " list=" + sb);
		}
	}

	private int startCell() {
		int c = level.entrance;
		int n = level.map.length;
		if (c > 0 && c < n && level.passable[c]) return c;

		// 很多层（尤其 Boss 层）的 entrance 字段没有赋值，直接找地形的入口格
		for (int i = 0; i < n; i++) {
			if (level.map[i] == Terrain.ENTRANCE || level.map[i] == Terrain.ENTRANCE_SP) {
				return i;
			}
		}

		// Boss 层的把入口记在传送点里
		for (com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t : level.transitions) {
			if (t.type == com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.REGULAR_ENTRANCE
					|| t.type == com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.SURFACE) {
				int tc = t.cell();
				if (tc > 0 && tc < n && level.passable[tc]) return tc;
			}
		}

		for (int i = 0; i < n; i++) {
			if (level.passable[i] && level.map[i] != Terrain.WALL) return i;
		}
		return 0;
	}

	private static boolean isBossDepth(int depth) {
		return depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth == 25;
	}

	private CharSprite createBossSprite(int depth) {
		String name;
		if (depth <= 5) {
			name = "GooSprite";
		} else if (depth <= 10) {
			name = "TenguSprite";
		} else if (depth <= 15) {
			name = "DM300Sprite";
		} else if (depth <= 20) {
			name = "KingSprite";
		} else {
			name = "YogSprite";
		}
		try {
			Class<?> c = Class.forName("com.shatteredpixel.shatteredpixeldungeon.sprites." + name);
			return (CharSprite) c.newInstance();
		} catch (Throwable t) {
			return null;
		}
	}

	/** Boss 房间中心附近的可走格。 */
	private int bossRoomCell() {
		int w = level.width();
		int h = level.height();
		int cx = w / 2;
		int cy = h / 2;
		int best = level.entrance;
		for (int r = 0; r < Math.max(w, h); r++) {
			for (int y = cy - r; y <= cy + r; y++) {
				for (int x = cx - r; x <= cx + r; x++) {
					if (x < 0 || y < 0 || x >= w || y >= h) continue;
					int c = y * w + x;
					if (level.passable[c] && level.map[c] != Terrain.WATER) {
						best = c;
						if (r == 0) return c;
					}
				}
			}
			if (best != level.entrance) return best;
		}
		return best;
	}

	// ------------------------------------------------------------------
	// 英雄移动
	// ------------------------------------------------------------------

	private int heroCell() {
		int w = level.width();
		int cx = Math.round((hero.x + hero.width / 2f - 8f) / 16f);
		int cy = Math.round((hero.y + hero.height - 8f) / 16f) - 1;
		if (cx < 0) cx = 0;
		if (cy < 0) cy = 0;
		return cy * w + cx;
	}

	private void placeHero(int cell) {
		hero.x = cellX(cell);
		hero.y = cellY(cell);
		stepFromX = stepToX = (int) hero.x;
		stepFromY = stepToY = (int) hero.y;
		walkToCell = cell;
	}

	private float cellX(int cell) {
		return (cell % level.width()) * 16f + (16 - hero.width) / 2f;
	}

	private float cellY(int cell) {
		return (cell / level.width() + 1) * 16f - hero.height;
	}

	private void stepTo(int cell, float duration) {
		walkToCell = cell;
		stepFromX = (int) hero.x;
		stepFromY = (int) hero.y;
		stepToX = (int) cellX(cell);
		stepToY = (int) cellY(cell);
		stepTimer = 0;
		stepDuration = duration;
		hero.run();

		int fromX = (int) (hero.x / 16f);
		int toX = cell % level.width();
		hero.flipHorizontal = toX < fromX;
	}

	private void updateWalk(float dt) {
		if (walkToCell == -1) return;
		if (stepTimer >= stepDuration) {
			hero.idle();
			return;
		}
		stepTimer += dt;
		float p = Math.min(1f, stepTimer / stepDuration);
		hero.x = stepFromX + (stepToX - stepFromX) * p;
		hero.y = stepFromY + (stepToY - stepFromY) * p;
		if (stepTimer >= stepDuration) {
			hero.x = stepToX;
			hero.y = stepToY;
			hero.idle();
		}
	}

	// ------------------------------------------------------------------
	// 寻路
	// ------------------------------------------------------------------

	private ArrayList<Integer> findPath(int from, int to) {
		int w = level.width();
		int n = level.map.length;
		if (from < 0 || from >= n || to < 0 || to >= n) return null;

		int[] prev = new int[n];
		java.util.Arrays.fill(prev, -2);
		ArrayDeque<Integer> q = new ArrayDeque<>();
		q.add(from);
		prev[from] = -1;

		while (!q.isEmpty()) {
			int c = q.poll();
			if (c == to) break;
			int cx = c % w;
			for (int i = 0; i < 4; i++) {
				int nc = c;
				switch (i) {
					case 0: nc -= w; break;
					case 1: nc += w; break;
					case 2: if (cx > 0) nc -= 1; else continue; break;
					case 3: if (cx < w - 1) nc += 1; else continue; break;
				}
				if (nc < 0 || nc >= n) continue;
				if (prev[nc] != -2) continue;
				if (!level.passable[nc]) continue;
				prev[nc] = c;
				q.add(nc);
			}
		}

		if (prev[to] == -2) return null;

		ArrayList<Integer> result = new ArrayList<>();
		int c = to;
		while (c != -1) {
			result.add(0, c);
			c = prev[c];
		}
		return result;
	}

	/** 找到目标周围离英雄最近的可走格。 */
	private int adjacentCell(int target) {
		int w = level.width();
		int hc = heroCell();
		int[] candidates = {target - w, target + w, target - 1, target + 1};
		int best = -1;
		float bestD = Float.MAX_VALUE;
		for (int c : candidates) {
			if (c < 0 || c >= level.map.length) continue;
			if (!level.passable[c]) continue;
			float d = Math.abs(c - hc);
			if (d < bestD) {
				bestD = d;
				best = c;
			}
		}
		return best;
	}

	// ------------------------------------------------------------------
	// 事件逻辑
	// ------------------------------------------------------------------

	private void updateScript(float dt) {
		if (level == null || hero == null) return;

		if (heroDead) {
			eventTimer -= dt;
			if (eventTimer <= 0 && fadeDir < 1) {
				fadeDir = 1;
			}
			return;
		}

		eventTimer -= dt;
		if (eventTimer <= 0 && fadeDir < 1) {
			fadeDir = 1;
			return;
		}

		// 攻击动画结算
		if (attackTarget != null) {
			actionTimer -= dt;
			if (actionTimer <= 0) {
				resolveAttack();
			}
			return;
		}

		// 沿路径行走
		if (!path.isEmpty()) {
			if (walkToCell == -1 || stepTimer >= stepDuration) {
				int next = path.peek();
				if (heroCell() == next) {
					path.poll();
				} else {
					stepTo(path.poll(), 0.12f);
				}
			}
			updateWalk(dt);
			return;
		}

		if (walkToCell != -1 && stepTimer < stepDuration) {
			updateWalk(dt);
			return;
		}

		actionTimer -= dt;
		if (actionTimer > 0) return;

		hero.idle();
		chooseAction();
	}

	private CharSprite attackTarget;
	private MobSpriteInfo attackInfo;

	private void chooseAction() {
		actionTimer = Random.Float(0.25f, 0.7f);

		// 演示里的角色是“上帝”：卡住几次就直接开门
		if (stuckTicks >= 3) {
			stuckTicks = 0;
			openNearbyDoor();
			actionTimer = 0.35f;
			return;
		}

		switch (eventKind) {
			case EVENT_FIGHT:
			case EVENT_BOSS:
			case EVENT_DEATH:
				MobSpriteInfo target = nearestMob();
				if (target != null) {
					int cell = adjacentCell(target.pos);
					if (cell != -1) {
						ArrayList<Integer> p = findPath(heroCell(), cell);
						if (p != null && p.size() > 1) {
							p.remove(0);
							path.addAll(p);
							return;
						}
						if (p != null) {
							beginAttack(target);
							return;
						}
					}
				}
				wander();
				break;

			case EVENT_SHOP:
				Heap near = nearestHeap(1);
				if (near != null) {
					buy(near);
					return;
				}
				if (walkToShop()) return;
				wander();
				break;

			case EVENT_EXPLORE:
			default:
				wander();
				break;
		}
	}

	private void wander() {
		int n = level.map.length;
		for (int tries = 0; tries < 24; tries++) {
			int c = Random.Int(n);
			if (!level.passable[c]) continue;
			ArrayList<Integer> p = findPath(heroCell(), c);
			if (p != null && p.size() > 2 && p.size() < 34) {
				p.remove(0);
				path.addAll(p);
				return;
			}
		}
		stuckTicks++;
	}

	/**
	 * 演示里的英雄可以“作弊”：把最近的门（或墙）直接打开，
	 * 防止随机生成的房间把他关死。
	 */
	private void openNearbyDoor() {
		int hc = heroCell();
		int n = level.map.length;

		int best = -1;
		int bestD = Integer.MAX_VALUE;
		for (int i = 0; i < n; i++) {
			int t = level.map[i];
			if (t == Terrain.DOOR || t == Terrain.LOCKED_DOOR
					|| t == Terrain.CRYSTAL_DOOR || t == Terrain.SECRET_DOOR) {
				int d = Math.abs(i - hc);
				if (d < bestD) {
					bestD = d;
					best = i;
				}
			}
		}

		if (best == -1) {
			// 没有门就打通最近的一堵墙
			for (int i = 0; i < n; i++) {
				int t = level.map[i];
				if (t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.BOOKSHELF) {
					int d = Math.abs(i - hc);
					if (d < bestD) {
						bestD = d;
						best = i;
					}
				}
			}
		}

		if (best == -1) return;

		level.map[best] = Terrain.OPEN_DOOR;
		level.passable[best] = true;
		level.losBlocking[best] = false;

		refreshTile(best);
		if (best % level.width() > 0) refreshTile(best - 1);
		if (best % level.width() < level.width() - 1) refreshTile(best + 1);
		refreshTile(Math.max(0, best - level.width()));
		refreshTile(Math.min(n - 1, best + level.width()));
	}

	private void refreshTile(int cell) {
		if (terrainTiles != null) terrainTiles.updateMapCell(cell);
		if (wallTiles != null) wallTiles.updateMapCell(cell);
	}

	private boolean walkToShop() {
		Heap best = null;
		int bestDist = Integer.MAX_VALUE;
		int hc = heroCell();
		for (Heap h : level.heaps.valueList()) {
			if (h.pos < 0 || h.pos >= level.map.length) continue;
			int d = Math.abs(h.pos - hc);
			if (d < bestDist) {
				bestDist = d;
				best = h;
			}
		}
		if (best == null) return false;

		int cell = adjacentCell(best.pos);
		if (cell == -1) cell = best.pos;
		ArrayList<Integer> p = findPath(hc, cell);
		if (p == null || p.size() < 2) return false;
		p.remove(0);
		path.addAll(p);
		return true;
	}

	private Heap nearestHeap(int maxDist) {
		int hc = heroCell();
		Heap best = null;
		int bestDist = maxDist + 1;
		for (Heap h : level.heaps.valueList()) {
			int d = Math.abs(h.pos - hc);
			if (d < bestDist) {
				bestDist = d;
				best = h;
			}
		}
		return best;
	}

	/** “购买”：金色粒子 + 物品图标淡出。 */
	private void buy(Heap heap) {
		actionTimer = 0.9f;
		hero.play(hero.attack);
		ItemSprite sprite = heapSprites.remove(heap.pos);
		if (sprite == null) return;
		spawnParticles(sprite, 0xFFE8B040, 8);
		final ItemSprite s = sprite;
		final float[] t = {0};
		add(new com.watabou.noosa.Gizmo() {
			@Override
			public void update() {
				t[0] += Game.elapsed;
				if (t[0] > 0.35f) {
					float p = Math.min(1f, (t[0] - 0.35f) / 0.5f);
					s.alpha(1f - p);
					s.y -= Game.elapsed * 24f;
					if (p >= 1f) {
						s.visible = false;
						killAndErase();
					}
				}
			}
		});
	}

	private MobSpriteInfo nearestMob() {
		// Boss 事件优先找 Boss，其余事件找最近的怪
		if (eventKind == EVENT_BOSS) {
			MobSpriteInfo boss = null;
			float bestD = Float.MAX_VALUE;
			int hc = heroCell();
			for (MobSpriteInfo info : mobSprites) {
				if (!info.alive || !info.boss) continue;
				float d = Math.abs(info.pos - hc);
				if (d < bestD) {
					bestD = d;
					boss = info;
				}
			}
			if (boss != null) return boss;
		}

		MobSpriteInfo best = null;
		float bestD = (eventKind == EVENT_BOSS) ? 100000f : 70f;
		int hc = heroCell();
		for (MobSpriteInfo info : mobSprites) {
			if (!info.alive || info.pos < 0) continue;
			float d = Math.abs(info.pos - hc);
			if (d < bestD) {
				bestD = d;
				best = info;
			}
		}
		return best;
	}

	private void beginAttack(MobSpriteInfo target) {
		attackInfo = target;
		attackTarget = target.sprite;
		targetHp = eventKind == EVENT_BOSS ? 8 : 3;
		actionTimer = 0.42f;
		hero.play(hero.attack);
	}

	private void resolveAttack() {
		MobSpriteInfo info = attackInfo;
		attackTarget = null;
		attackInfo = null;
		if (info == null || !info.alive) {
			actionTimer = 0.3f;
			return;
		}

		if (eventKind == EVENT_DEATH) {
			// 死亡事件：英雄被反击（怪物精灵没有真实 Char，用闪光/位移代替攻击动画）
			hitsTaken++;
			hero.flash();
			info.sprite.flash();
			info.sprite.x += (hero.x > info.sprite.x ? -3 : 3);
			spawnParticles(hero, 0xFFB00000, 5);
			if (hitsTaken >= 4) {
				hero.die();
				heroDead = true;
				eventTimer = 3.5f;
			}
			actionTimer = 0.6f;
			return;
		}

		info.sprite.flash();
		spawnParticles(info.sprite, 0xFFB00000, 5);

		targetHp--;
		if (targetHp <= 0 || Random.Int(4) == 0) {
			info.alive = false;
			killSprite(info);
		}
		actionTimer = 0.55f;
	}

	private void killSprite(MobSpriteInfo info) {
		try {
			info.sprite.die();
		} catch (Throwable ignored) {
		}
		spawnParticles(info.sprite, 0xFF800000, 10);
		if (eventKind == EVENT_BOSS) {
			explode(info.sprite);
		}
		final CharSprite s = info.sprite;
		final float[] t = {0};
		add(new com.watabou.noosa.Gizmo() {
			@Override
			public void update() {
				t[0] += Game.elapsed;
				if (t[0] > 1.1f) {
					float p = Math.min(1f, (t[0] - 1.1f) / 0.7f);
					s.alpha(1f - p);
					if (p >= 1f) {
						s.visible = false;
						killAndErase();
					}
				}
			}
		});
	}

	private void explode(CharSprite sprite) {
		Flare f = new Flare(8, 56);
		f.color(0xFFE8B040, true).show(sprite, 0);
		effects.add(f);
	}

	private void spawnParticles(com.watabou.noosa.Visual sprite, int color, int count) {
		for (int i = 0; i < count; i++) {
			ColorBlock p = new ColorBlock(2, 2, color);
			p.x = sprite.x + sprite.width / 2f;
			p.y = sprite.y + sprite.height / 2f;
			effects.add(p);
			particles.add(new Particle(p, Random.Float(-35, 35), Random.Float(-55, -5),
					Random.Float(0.25f, 0.6f)));
		}
	}

	private void updateParticles(float dt) {
		for (int i = particles.size() - 1; i >= 0; i--) {
			Particle p = particles.get(i);
			p.age += dt;
			p.block.x += p.vx * dt;
			p.block.y += p.vy * dt;
			p.block.y += 90 * p.age * dt;
			p.block.alpha(Math.max(0f, 1f - p.age / p.life));
			if (p.age >= p.life) {
				p.block.killAndErase();
				particles.remove(i);
			}
		}
	}

	// ------------------------------------------------------------------
	// 相机与更新
	// ------------------------------------------------------------------

	private float clamp(float v, float min, float max) {
		if (max < min) return min;
		return Math.max(min, Math.min(max, v));
	}

	private void updateCamera(float dt) {
		if (level == null || hero == null) return;

		float mapW = level.width() * 16f;
		float mapH = level.height() * 16f;

		// 让英雄处在屏幕偏上的位置，避免被标题和按钮完全挡住
		float targetX = hero.x + hero.width / 2f - viewW / 2f;
		float targetY = hero.y + hero.height / 2f - viewH * focusY;

		targetX = mapW <= viewW ? (mapW - viewW) / 2f : clamp(targetX, 0, mapW - viewW);
		targetY = mapH <= viewH ? (mapH - viewH) / 2f : clamp(targetY, 0, mapH - viewH);

		if (dt > 0) {
			float k = Math.min(1f, dt * 6f);
			camX += (targetX - camX) * k;
			camY += (targetY - camY) * k;
		} else {
			camX = targetX;
			camY = targetY;
		}

		cam.scroll.set(camX, camY);
		cam.update();

		dim.x = camX;
		dim.y = camY;
		blackout.x = camX;
		blackout.y = camY;
		blackout.alpha(fade);
	}

	@Override
	public void update() {
		super.update();

		if (level == null) return;

		Dungeon.level = level;
		Dungeon.depth = floor.depth;

		if (water != null) {
			water.offset(0, -5 * Game.elapsed);
		}

		updateParticles(Game.elapsed);
		updateScript(Game.elapsed);
		updateCamera(Game.elapsed);

		// 转场
		if (fadeDir > 0) {
			fade = Math.min(1f, fade + Game.elapsed * 2.2f);
			if (fade >= 1f) {
				beginNextEvent();
			}
		} else {
			fade = Math.max(0f, fade - Game.elapsed * 1.4f);
		}
	}
}
