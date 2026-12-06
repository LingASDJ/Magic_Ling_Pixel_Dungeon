package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Difficulty;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.LevelRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.JournalScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.StartScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.NetIcons;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpLobbyScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.EndButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.utils.Signal;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;

/**
 * 直接用真实 {@link GameScene} 当标题背景的演示场景。
 *
 * <p>完整复用游戏的关卡、角色、怪物、光照、动画与回合系统；只隐藏 HUD，
 * 由脚本扮演玩家操作真实 Hero。标题按钮叠加在独立 uiCamera 上。</p>
 */
public class TitleDemoScene extends GameScene {

	private static final int EV_EXPLORE = 0;
	private static final int EV_FIGHT = 1;
	private static final int EV_SHOP = 2;
	private static final int EV_DEATH = 3;
	private static final int EV_BOSS = 4;
	private static final int EV_LOOT = 5;

	private static final HeroClass[] CLASSES = {
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE,
			HeroClass.HUNTRESS, HeroClass.DUELIST
	};

	private Group titleUi;
	private int eventKind;
	private float eventTimer;
	private float actionCooldown;
	private boolean deadVisual;
	private boolean bossSealed;
	private boolean stepping;
	private int patrolTarget = -1;
	private int lastPatrolTarget = -1;
	private int noMovePos = -1;
	private float readyWait;
	private float noMoveTime;
	private float lastPlayerInput = -999f;
	private float lastClickX, lastClickY;
	private boolean clickPending;
	private boolean stairsWarned;
	private final java.util.HashSet<Integer> pickedPos = new java.util.HashSet<>();
	private int stepCount;
	private int lastDirX, lastDirY;
	private boolean headingToExit = true;
	private float mobHitCd;
	private float mobMoveCd;
	private final java.util.HashMap<Mob, float[]> mobTweens = new java.util.HashMap<>();
	private final java.util.ArrayDeque<Integer> travelPath = new java.util.ArrayDeque<>();
	private Group hud;
	private boolean clearAnnounced;
	private boolean hadEnemies;
	private Signal.Listener<PointerEvent> pointerListener;
	private Signal.Listener<KeyEvent> keyListener;
	private float stepAnimTime, stepAnimDur;
	private float stepFromX, stepFromY, stepToX, stepToY;
	private float deadTimer;
	private int hitsTaken;
	private int demoDepth;


	@Override
	public void create() {
		// 标题演示统一播放 THEME，不播关卡/Boss 音乐
		GameScene.demoMode = true;

		try {
			Badges.loadGlobal();
		} catch (Throwable ignored) {
		}
		demoDepth = pickDepth();
		HeroClass cls = CLASSES[Random.Int(CLASSES.length)];

		prepareWorld(demoDepth, cls);

		// 避免 GameScene 在 DESCEND 分支里弹剧情窗口
		InterlevelScene.mode = InterlevelScene.Mode.RESURRECT;

		super.create();

		// 主界面统一背景音乐
		Music.INSTANCE.play(Assets.Music.THEME, true);

		// 刷新视野，避免开场整屏黑雾
		try {
			Dungeon.observe();
		} catch (Throwable ignored) {
		}

		try {
			GameScene.show(null);
		} catch (Throwable ignored) {
		}

		hideHudForDemo();

		// Boss 层的 Boss 由玩家进入房间触发 seal() 生成，这里不在 create 时提前关门，
		// 等脚本把英雄带进 Boss 房间后再走和游戏一致的 seal 流程。

		buildTitleUi();
		buildHud();

		eventKind = pickEvent(demoDepth);
		eventTimer = 60f;
		hitsTaken = 0;
		deadVisual = false;
		bossSealed = false;
		actionCooldown = 1.2f;

		// 玩家可以亲自接管这个角色：有输入就暂停 AI 与场景切换
		pointerListener = e -> {
			// 只有真正按下鼠标（点地移动/点 UI）才算接管，悬停不算
			if (e == null || e.type != PointerEvent.Type.DOWN) return false;
			lastPlayerInput = Game.timeTotal;
			lastClickX = e.current.x;
			lastClickY = e.current.y;
			clickPending = true;
			return false;
		};
		keyListener = e -> {
			lastPlayerInput = Game.timeTotal;
			return false;
		};
		PointerEvent.addPointerListener(pointerListener);
		KeyEvent.addKeyListener(keyListener);

		// 相机立即对准英雄，避免开场停在地图外
		if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
			// 相机从地图中心开始
			Camera.main.snapTo(new com.watabou.utils.PointF(
					(Dungeon.level.width() / 2f) * 16f,
					(Dungeon.level.height() / 2f) * 16f));
		}

		if (DeviceCompat.isDebug()) {
			System.out.println("[TitleDemoScene] depth=" + demoDepth + " class=" + Dungeon.hero.heroClass
					+ " heroPos=" + Dungeon.hero.pos + " map=" + Dungeon.level.width() + "x" + Dungeon.level.height()
					+ " cam=" + Camera.main.scroll.x + "," + Camera.main.scroll.y
					+ " zoom=" + Camera.main.zoom);
		}

		fadeIn();
	}

	@Override
	public void destroy() {
		if (pointerListener != null) {
			PointerEvent.removePointerListener(pointerListener);
			pointerListener = null;
		}
		if (keyListener != null) {
			KeyEvent.removeKeyListener(keyListener);
			keyListener = null;
		}
		GameScene.demoMode = false;
		super.destroy();
	}

	// ------------------------------------------------------------------
	// 演示世界
	// ------------------------------------------------------------------

	private static void prepareWorld(int depth, HeroClass cls) {
		GamesInProgress.selectedClass = cls;
		Dungeon.overrideSeed = DemoSeed.SEED;
		Dungeon.setNextInitRules(0, new Conducts.ConductStorage(), new Difficulty.HardStorage());
		Dungeon.init();

		Badges.loadGlobal();

		Dungeon.depth = depth;
		Dungeon.branch = 0;
		Dungeon.level = null;

		Level level = LevelRules.createStandardLevel();
		level.create();
		Dungeon.level = level;

		// 整层视为已探索：配合常驻灵视/察觉，做到“全图可见”但不直接关迷雾
		java.util.Arrays.fill(level.visited, true);
		// 相当于进入该层先用一张探地卷轴：揭示地图与隐藏门
		for (int i = 0; i < level.length(); i++) {
			if (level.discoverable[i]) {
				level.mapped[i] = true;
				if ((Terrain.flags[level.map[i]] & Terrain.SECRET) != 0) {
					level.discover(i);
				}
			}
		}

		// 非 Boss 层随机重生在本层；Boss 层用入口
		boolean bossFloor = isBossDepth(depth);
		Dungeon.hero.pos = bossFloor ? findStartCell(level) : randomStartCell(level);

		// 楼梯可以正常走上去，踩到时由 Level.activateTransition 弹提示并阻止换层
		Dungeon.hero.live();

		// 演示世界一律使用原皮
		Dungeon.hero.skin = -1;

		// 常驻灵视 + 魔能透视（Awareness），替代直接关掉迷雾
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(
				Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision.class, 99999f);
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(
				Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness.class, 99999f);

		// 演示角色：30 级、力量 21、血量 = 魔绫的诞生日 2021-02-12
		Dungeon.hero.lvl = 30;
		Dungeon.hero.STR = 21;
		Dungeon.hero.HT = 20210212;
		Dungeon.hero.HP = 20210212;

		equipForDepth(depth);

		// 把英雄和怪物注册进回合系统，否则 hero 永远不会 ready（会“罚站”）
		Actor.init();

		Dungeon.overrideSeed = -1;
	}

	/** 按区域给演示角色配装：武器/护甲/神器/戒指/投掷/药水，以及专精职业。 */
	private static void equipForDepth(int depth) {
		try {
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings b = Dungeon.hero.belongings;
			int floorSet = Math.max(0, Math.min(4, (depth - 1) / 5));

			int wLvl, aLvl, artLvl = 0;
			boolean artifact = false, ring = false;
			if (depth <= 5) {
				wLvl = Random.IntRange(0, 3);
				aLvl = Random.IntRange(0, 3);
			} else if (depth <= 10) {
				wLvl = Random.IntRange(0, 3);
				aLvl = Random.IntRange(2, 4);
			} else if (depth <= 15) {
				wLvl = Random.IntRange(2, 4);
				aLvl = Random.IntRange(3, 5);
				artLvl = Random.IntRange(0, 4);
				artifact = Random.Int(2) == 0;
				ring = Random.Int(2) == 0;
			} else if (depth <= 20) {
				wLvl = Random.IntRange(2, 4);
				aLvl = Random.IntRange(3, 5);
				artLvl = Random.IntRange(5, 7);
				artifact = true;
				ring = true;
			} else {
				wLvl = Random.IntRange(6, 12);
				aLvl = Random.IntRange(4, 6);
				artLvl = Random.IntRange(7, 10);
				artifact = true;
				ring = true;
			}

			// 武器
			com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon w =
					com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomWeapon(floorSet);
			if (w != null) {
				w.upgrade(wLvl);
				w.identify();
				w.cursed = false;
				b.weapon = w;
			}

			// 护甲
			com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor a =
					com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomArmor(floorSet);
			if (a != null) {
				a.upgrade(aLvl);
				a.identify();
				a.cursed = false;
				b.armor = a;
			}

			// 神器 / 戒指
			if (artifact) {
				com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact art =
						com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomArtifact();
				if (art != null) {
					art.upgrade(artLvl);
					art.identify();
					art.cursed = false;
					b.artifact = art;
				}
			}
			if (ring) {
				com.shatteredpixel.shatteredpixeldungeon.items.Item r =
						com.shatteredpixel.shatteredpixeldungeon.items.Generator.random(
								com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.RING);
				if (r instanceof com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring) {
					r.upgrade(artLvl);
					r.identify();
					r.cursed = false;
					b.ring = (com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring) r;
				}
			}

			// 投掷武器（参考主要装备的等级）
			com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon m =
					com.shatteredpixel.shatteredpixeldungeon.items.Generator.randomMissile(floorSet);
			if (m != null) {
				m.upgrade(Math.max(0, wLvl / 2));
				m.quantity(Random.IntRange(3, 6));
				m.collect();
			}

			// 药水按区域难度配
			int potions = depth <= 5 ? Random.IntRange(1, 2)
					: depth <= 15 ? Random.IntRange(2, 3) : Random.IntRange(3, 5);
			for (int i = 0; i < potions; i++) {
				com.shatteredpixel.shatteredpixeldungeon.items.Item p =
						com.shatteredpixel.shatteredpixeldungeon.items.Generator.random(
								com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.POTION);
				if (p != null) p.collect();
			}

			// 11 层起直接用本职业的专精
			if (depth >= 11 && Dungeon.hero.subClass ==
					com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.NONE) {
				Dungeon.hero.subClass = pickSubClass(Dungeon.hero.heroClass);
				// 参考 TengusMask.choose：转职后加载专精独有天赋
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.initSubclassTalents(Dungeon.hero);
			}
		} catch (Throwable ignored) {
		}
	}

	/** 按职业选对应的专精职业（11 层以上使用）。 */
	private static com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass pickSubClass(
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass cls) {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[] options;
		switch (cls) {
			case MAGE:
				options = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[]{
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.BATTLEMAGE,
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.WARLOCK};
				break;
			case ROGUE:
				options = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[]{
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.ASSASSIN,
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.FREERUNNER};
				break;
			case HUNTRESS:
				options = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[]{
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.SNIPER,
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.WARDEN};
				break;
			case DUELIST:
				options = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[]{
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.CHAMPION,
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.MONK};
				break;
			case WARRIOR:
			default:
				options = new com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass[]{
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.BERSERKER,
						com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass.GLADIATOR};
				break;
		}
		return options[Random.Int(options.length)];
	}

	private static int findStartCell(Level level) {
		int n = level.map.length;
		int c = level.entrance;
		if (c > 0 && c < n && level.passable[c]) return c;

		for (int i = 0; i < n; i++) {
			if (level.map[i] == Terrain.ENTRANCE || level.map[i] == Terrain.ENTRANCE_SP) {
				return i;
			}
		}
		for (int i = 0; i < n; i++) {
			if (level.passable[i] && level.map[i] != Terrain.WALL) return i;
		}
		return 0;
	}

	/** 非 Boss 层随机重生：避开墙、水、门和楼梯，避免落在上锁房间。 */
	private static int randomStartCell(Level level) {
		// 参考 Level.randomRespawnCell：避开不可通行/被占/视野内的格子
		for (int tries = 0; tries < 40; tries++) {
			int c = level.randomRespawnCell(Dungeon.hero);
			if (c == -1) break;
			return c;
		}
		return findStartCell(level);
	}

	private static boolean isBossDepth(int depth) {
		return depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth == 25;
	}

	private int pickDepth() {
		if (Random.Int(100) < 16) {
			return 5 * Random.IntRange(1, 5);
		}
		int zeroChance = Badges.isUnlocked(Badges.Badge.KILL_MORES) ? 22 : 10;
		if (Random.Int(100) < zeroChance) {
			return 0;
		}
		return Random.IntRange(1, 25);
	}

	private int pickEvent(int depth) {
		if (depth == 0) {
			int r = Random.Int(3);
			return r == 0 ? EV_EXPLORE : (r == 1 ? EV_SHOP : EV_LOOT);
		}
		if (isBossDepth(depth)) {
			return EV_BOSS;
		}
		int r = Random.Int(100);
		if (r < 30) return EV_FIGHT;
		if (r < 50) return EV_EXPLORE;
		if (r < 70) return EV_LOOT;
		if (r < 88) return EV_SHOP;
		return EV_DEATH;
	}

	// ------------------------------------------------------------------
	// 脚本操作真实 Hero
	// ------------------------------------------------------------------

	@Override
	public void update() {
		super.update();
		driftCamera();
		hideDemoBars();
		updateMobTweens();

		if (Dungeon.hero == null) return;

		// 行走补间：每格 0.16 秒滑过去，避免瞬移
		if (stepping && Dungeon.hero.sprite != null) {
			stepAnimTime += Game.elapsed;
			float p = Math.min(1f, stepAnimTime / stepAnimDur);
			Dungeon.hero.sprite.x = stepFromX + (stepToX - stepFromX) * p;
			Dungeon.hero.sprite.y = stepFromY + (stepToY - stepFromY) * p;
			if (p >= 1f) {
				stepping = false;
				Dungeon.hero.sprite.idle();
			}
		}

		// 只有玩家操控时无敌；AI 操控时让怪物能正常造成伤害
		if (!deadVisual && Game.timeTotal - lastPlayerInput < 12f) {
			Dungeon.hero.HP = Dungeon.hero.HT;
		}

		// 玩家接管状态：显示 HUD、无敌、禁楼梯、清图成就
		boolean controlling = Game.timeTotal - lastPlayerInput < 10f;
		// 玩家接管（发现彩蛋）后才显示快捷栏/背包，12 秒没操作就收起来
		if (hud != null) hud.visible = Game.timeTotal - lastPlayerInput < 12f;
		if (controlling) {
			Dungeon.hero.HP = Dungeon.hero.HT;
			// Boss 层只有玩家介入时才真正封锁并生成 Boss
			if (isBossDepth(demoDepth) && !bossSealed) {
				bossSealed = true;
				try {
					Dungeon.level.seal();
				} catch (Throwable ignored) {
				}
			}
			// 楼梯拦截改由 Level.activateTransition 处理（每次都会弹提示）
			for (Mob m : Dungeon.level.mobs) {
				if (m != null && !(m instanceof NPC) && m.HP > 0) {
					hadEnemies = true;
					break;
				}
			}
			checkClear();
		}

		if (deadVisual) {
			deadTimer -= Game.elapsed;
			if (deadTimer <= 0) {
				nextEvent();
			}
			return;
		}

		// 玩家接管期间：AI 暂停、事件计时暂停、不切换场景
		if (Game.timeTotal - lastPlayerInput < 10f) {
			return;
		}

		eventTimer -= Game.elapsed;
		if (eventTimer <= 0) {
			nextEvent();
			return;
		}

		if (stepping) return;

		// 发呆检测：2.5 秒没挪窝就强制换巡逻目标
		if (!stepping && Dungeon.hero.pos == noMovePos) {
			noMoveTime += Game.elapsed;
			if (noMoveTime > 1.2f) {
				noMoveTime = 0;
				patrolTarget = -1;
				walkRandom();
				return;
			}
		} else {
			noMovePos = Dungeon.hero.pos;
			noMoveTime = 0;
		}

		actionCooldown -= Game.elapsed;
		// 背景世界里所有怪物都不睡觉
		if (!deadVisual) {
			for (Mob m : Dungeon.level.mobs) {
				if (m == null || m.pos < 0 || m.HP <= 0 || m instanceof NPC) continue;
				if (m.state != m.HUNTING) m.state = m.HUNTING;
			}
		}

		// 演示：所有怪物都会自主行动（能追英雄就追，追不到就随机走）
		if (!controlling && !deadVisual) {
			mobMoveCd -= Game.elapsed;
			if (mobMoveCd <= 0) {
				mobMoveCd = 0.5f;
				int w = Dungeon.level.width();
				int[] offs = {-w, w, -1, 1};
				for (Mob m : Dungeon.level.mobs) {
					if (m == null || m.pos < 0 || m.HP <= 0 || m instanceof NPC) continue;
					// 不可移动的怪物（如炮台/雕像）不要动
					if (com.shatteredpixel.shatteredpixeldungeon.actors.Char.hasProp(
							m, com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.IMMOVABLE)) continue;
					int dist = Math.abs(m.pos - Dungeon.hero.pos);
					if (dist <= 1) continue;
					boolean moved = false;
					if (dist <= 20) {
						int step = nextStep(m.pos, Dungeon.hero.pos);
						if (step != -1 && step != Dungeon.hero.pos
								&& com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(step) == null) {
							moveMobSmooth(m, step);
							moved = true;
						}
					}
					if (!moved) {
						for (int off : offs) {
							int c = m.pos + off;
							if (c < 0 || c >= Dungeon.level.map.length) continue;
							if (!Dungeon.level.passable[c]) continue;
							if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) != null) continue;
							moveMobSmooth(m, c);
							break;
						}
					}
				}
				Dungeon.observe();
			}
		}

		// 演示：怪物近身就真的打英雄，不依赖 Actor 线程
		if (!controlling && !deadVisual && Dungeon.hero.isAlive()) {
			mobHitCd -= Game.elapsed;
			if (mobHitCd <= 0) {
				Mob m = nearestMob(1.5f);
				if (m != null) {
					try {
						if (m.sprite != null) m.sprite.attack(Dungeon.hero.pos);
						Dungeon.hero.damage(Random.Int(2, 6) + demoDepth, m);
						Dungeon.observe();
					} catch (Throwable ignored) {
					}
					mobHitCd = 1.2f;
				} else {
					mobHitCd = 0.3f;
				}
			}
		}

		if (actionCooldown > 0) return;
		if (!Dungeon.hero.ready) {
			readyWait += Game.elapsed;
			if (readyWait > 2f) {
				Dungeon.hero.ready();
				readyWait = 0;
			}
			return;
		}
		readyWait = 0;

		try {
			aiAct();
		} catch (Throwable t) {
			if (DeviceCompat.isDebug()) t.printStackTrace();
			actionCooldown = 1f;
		}
	}

	private void nextEvent() {
		ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
	}

	private void aiAct() {
		int heroPos = Dungeon.hero.pos;

		// 看见敌人就打：任何事件下，10 格内的敌人优先处理
		if (eventKind != EV_DEATH) {
			Mob threat = nearestMob(10);
			if (threat != null) {
				if (Math.abs(threat.pos - heroPos) == 1) {
					attackChar(threat);
					return;
				}
				int adj = adjacentCell(threat.pos);
				if (adj != -1) {
					walkToward(adj);
					return;
				}
			}
		}

		if (eventKind == EV_DEATH) {
			Mob mob = nearestMob(9999);
			if (mob != null && Math.abs(mob.pos - heroPos) == 1) {
				hitsTaken++;
				Dungeon.hero.sprite.flash();
				Dungeon.hero.sprite.x += (Dungeon.hero.sprite.x > mob.sprite.x ? 2 : -2);
				if (hitsTaken >= 4) {
					Dungeon.hero.sprite.die();
					deadVisual = true;
					deadTimer = 2.6f;
				}
				actionCooldown = 0.55f;
				return;
			}
			if (mob != null) {
				walkToward(adjacentCell(mob.pos));
				return;
			}
			walkRandom();
			return;
		}

		if (eventKind == EV_BOSS) {
			if (!bossSealed) {
				// 和游戏一致：先走进 Boss 房间，再触发 seal() 生成 Boss
				int w = Dungeon.level.width();
				int center = (Dungeon.level.height() / 2) * w + w / 2;
				Mob guard = nearestMob(9999);
				int target = guard != null ? guard.pos : center;
				if (Math.abs(heroPos - target) <= 6) {
					try {
						Dungeon.level.seal();
					} catch (Throwable t) {
						if (DeviceCompat.isDebug()) t.printStackTrace();
					}
					bossSealed = true;
					actionCooldown = 1.2f;
					if (DeviceCompat.isDebug()) {
						System.out.println("[TitleDemoScene] seal at depth " + demoDepth
								+ " mobs=" + Dungeon.level.mobs.size());
					}
					return;
				}
				walkToward(target);
				return;
			}

			Mob boss = biggestMob();
			if (boss == null) {
				walkRandom();
				return;
			}
			if (Math.abs(boss.pos - heroPos) == 1) {
				attackChar(boss);
				actionCooldown = 0.55f;
				return;
			}
			walkToward(adjacentCell(boss.pos));
			return;
		}

		if (eventKind == EV_FIGHT) {
			Mob mob = nearestMob(9999);
			if (mob == null) {
				walkRandom();
				return;
			}
			if (Math.abs(mob.pos - heroPos) == 1) {
				attackChar(mob);
				actionCooldown = 0.55f;
				return;
			}
			walkToward(adjacentCell(mob.pos));
			return;
		}

		if (eventKind == EV_SHOP) {
			// 演示里给足金币，走到商品旁“购买”
			Dungeon.gold = Math.max(Dungeon.gold, 500);
			Heap heap = nearestHeap(30);
			if (heap != null && Math.abs(heap.pos - heroPos) <= 1) {
				actionCooldown = 0.25f;
				return;
			}
			if (heap != null) {
				walkToward(heap.pos);
				return;
			}
			walkRandom();
			return;
		}

		if (eventKind == EV_LOOT) {
			// 搜寻物资：走到最近的地面物品旁
			Heap heap = nearestHeap(30);
			if (heap != null && Math.abs(heap.pos - heroPos) <= 1) {
				actionCooldown = 0.25f;
				return;
			}
			if (heap != null) {
				walkToward(heap.pos);
				return;
			}
			walkRandom();
			return;
		}

		walkRandom();
	}

	private void moveHero(int cell) {
		if (!Dungeon.level.passable[cell]) {
			actionCooldown = 0.25f;
			return;
		}

		// 上一步的补间先收尾，避免原地抖动
		if (stepping && Dungeon.hero.sprite != null) {
			Dungeon.hero.sprite.x = stepToX;
			Dungeon.hero.sprite.y = stepToY;
			stepping = false;
		}

		int w = Dungeon.level.width();
		int fromX = Dungeon.hero.pos % w;
		int toX = cell % w;
		Dungeon.hero.pos = cell;

		if (Dungeon.hero.sprite != null) {
			// 朝向跟随移动方向
			Dungeon.hero.sprite.flipHorizontal = toX < fromX;
			stepFromX = Dungeon.hero.sprite.x;
			stepFromY = Dungeon.hero.sprite.y;
			stepToX = (cell % w) * 16f + (16 - Dungeon.hero.sprite.width) / 2f;
			stepToY = (cell / w + 1) * 16f - Dungeon.hero.sprite.height;
			stepAnimTime = 0;
			stepAnimDur = 0.16f;
			stepping = true;
			Dungeon.hero.sprite.run();
			// 相机不跟随玩家：由 driftCamera() 缓慢漂移
		}

		Dungeon.observe();
		checkPickup();
		wakeNearbyMobs();
		stepCount++;
		if (stepCount % 25 == 0 && Dungeon.hero.ready) {
			try {
				// 像 btnSearch 一样偶尔调查一下隐藏门
				Dungeon.hero.search(false);
			} catch (Throwable ignored) {
			}
		}
		actionCooldown = 0.22f;
	}

	private void attackChar(com.shatteredpixel.shatteredpixeldungeon.actors.Char target) {
		if (Dungeon.hero.sprite != null) {
			Dungeon.hero.sprite.attack(target.pos);
		}
		target.damage(Random.Int(2, 5), Dungeon.hero);
		actionCooldown = 0.5f;
	}

	/** 让附近的怪注意到英雄，避免“假角色”被无视。 */
	private void wakeNearbyMobs() {
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) {
			if (m == null || m.pos < 0 || m.HP <= 0) continue;
			if (m instanceof NPC) continue;
			if (Math.abs(m.pos - Dungeon.hero.pos) <= 8) {
				m.notice();
				m.state = m.HUNTING;
			}
		}
	}

	/** 走到物品格就顺手捡起来。 */
	private void checkPickup() {
		Heap heap = Dungeon.level.heaps.get(Dungeon.hero.pos);
		if (heap == null || heap.isEmpty() || pickedPos.contains(heap.pos)) return;
		pickedPos.add(heap.pos);
		try {
			// 播放原版掉落动画，再拾取
			if (heap.sprite != null) heap.sprite.drop();
			heap.pickUp();
		} catch (Throwable ignored) {
		}
	}

	private void moveHeroInstant(int cell) {
		int w = Dungeon.level.width();
		int fromX = Dungeon.hero.pos % w;
		int toX = cell % w;
		Dungeon.hero.pos = cell;
		if (Dungeon.hero.sprite != null) {
			Dungeon.hero.sprite.flipHorizontal = toX < fromX;
			Dungeon.hero.sprite.x = (cell % w) * 16f + (16 - Dungeon.hero.sprite.width) / 2f;
			Dungeon.hero.sprite.y = (cell / w + 1) * 16f - Dungeon.hero.sprite.height;
		}
	}

	private void walkToward(int target) {
		// 正常走路：一步一格，带补间动画
		int step = nextStep(Dungeon.hero.pos, target);
		if (step == -1) {
			stepAnywhere();
			return;
		}
		moveHero(step);
		actionCooldown = 0.04f;
	}

	/** 目标周围可站、没被占的格子。 */
	private int adjacentCell(int target) {
		int w = Dungeon.level.width();
		int[] cand = {target - w, target + w, target - 1, target + 1};
		int best = -1;
		float bestD = Float.MAX_VALUE;
		for (int c : cand) {
			if (c < 0 || c >= Dungeon.level.map.length) continue;
			if (!Dungeon.level.passable[c]) continue;
			if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) != null) continue;
			float d = Math.abs(c - Dungeon.hero.pos);
			if (d < bestD) {
				bestD = d;
				best = c;
			}
		}
		return best;
	}

	private void walkRandom() {
		// 一步一步正常走；走到目的地后停下来休息一会
		if (!travelPath.isEmpty()) {
			int next = travelPath.peek();
			if (Math.abs(next - Dungeon.hero.pos) <= 1) {
				travelPath.poll();
				moveHero(next);
				actionCooldown = travelPath.isEmpty() ? 1.5f : 0.04f;
			} else {
				travelPath.clear();
				actionCooldown = 0.5f;
			}
			return;
		}

		// 三种行为：去商店、捡附近物品、随便走到一个远点后停下
		int goal = -1;
		int r = Random.Int(3);
		if (r == 0) {
			Heap shop = nearestHeap(40);
			if (shop != null) goal = shop.pos;
		} else if (r == 1) {
			Heap loot = nearestHeap(12);
			if (loot != null) goal = loot.pos;
		}
		if (goal == -1) {
			int n = Dungeon.level.map.length;
			for (int tries = 0; tries < 30; tries++) {
				int c = Random.Int(n);
				if (!Dungeon.level.passable[c]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) != null) continue;
				int d = Math.abs(c - Dungeon.hero.pos);
				if (d < 8 || d > 25) continue;
				goal = c;
				break;
			}
		}
		if (goal == -1) {
			stepAnywhere();
			return;
		}

		ArrayList<Integer> p = findPath(Dungeon.hero.pos, goal);
		if (p != null && p.size() > 1) {
			p.remove(0);
			travelPath.addAll(p);
			moveHero(travelPath.poll());
			actionCooldown = 0.04f;
		} else {
			stepAnywhere();
		}
	}

	private int findExitCell() {
		for (int i = 0; i < Dungeon.level.map.length; i++) {
			int t = Dungeon.level.map[i];
			if (t == Terrain.EXIT || t == Terrain.LOCKED_EXIT || t == Terrain.UNLOCKED_EXIT) return i;
		}
		return -1;
	}

	private int findEntranceCell() {
		for (int i = 0; i < Dungeon.level.map.length; i++) {
			int t = Dungeon.level.map[i];
			if (t == Terrain.ENTRANCE || t == Terrain.ENTRANCE_SP) return i;
		}
		return -1;
	}

	/** BFS 返回完整路径（含起点）。 */
	private ArrayList<Integer> findPath(int from, int to) {
		int w = Dungeon.level.width();
		int n = Dungeon.level.map.length;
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
				if (!Dungeon.level.passable[nc]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(nc) != null) continue;
				prev[nc] = c;
				q.add(nc);
			}
		}

		if (prev[to] == -2) return null;

		ArrayList<Integer> path = new ArrayList<>();
		int c = to;
		while (c != -1) {
			path.add(0, c);
			c = prev[c];
		}
		return path;
	}

	/** 实在找不到远目标时，至少往相邻可走格迈一步，避免站着发呆。 */
	/** 目标不可达时，从当前位置洪水填充，随机走向一个真正能到达的远处格。 */
	private void wanderReachable(int target) {
		int n = Dungeon.level.map.length;
		int w = Dungeon.level.width();
		boolean[] seen = new boolean[n];
		ArrayDeque<Integer> q = new ArrayDeque<>();
		if (Dungeon.hero.pos < 0 || Dungeon.hero.pos >= n) return;
		q.add(Dungeon.hero.pos);
		seen[Dungeon.hero.pos] = true;
		int best = -1;
		int bestD = Integer.MAX_VALUE;

		while (!q.isEmpty()) {
			int c = q.poll();
			if (Math.abs(c - Dungeon.hero.pos) >= 4) {
				int dd = Math.abs(c - target);
				if (dd < bestD) {
					bestD = dd;
					best = c;
				}
			}
			int cx = c % w;
			for (int i = 0; i < 4; i++) {
				int nc = c;
				switch (i) {
					case 0: nc -= w; break;
					case 1: nc += w; break;
					case 2: if (cx > 0) nc -= 1; else continue; break;
					case 3: if (cx < w - 1) nc += 1; else continue; break;
				}
				if (nc < 0 || nc >= n || seen[nc]) continue;
				if (!Dungeon.level.passable[nc]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(nc) != null) continue;
				seen[nc] = true;
				q.add(nc);
			}
		}

		if (best != -1 && best != Dungeon.hero.pos) {
			int c = best;
			ArrayList<Integer> p = findPath(Dungeon.hero.pos, c);
			if (p != null && p.size() > 1) {
				p.remove(0);
				travelPath.addAll(p);
				moveHero(travelPath.poll());
				actionCooldown = 0.04f;
				return;
			}
		}
		stepAnywhere();
	}

	private void stepAnywhere() {
		int w = Dungeon.level.width();
		int n = Dungeon.level.map.length;
		int[] offs = {-w, w, -1, 1};
		for (int off : offs) {
			int c = Dungeon.hero.pos + off;
			if (c < 0 || c >= n) continue;
			if (!Dungeon.level.passable[c]) continue;
			if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(c) != null) continue;
			// 单步走，不要瞬移
			moveHero(c);
			actionCooldown = 0.3f;
			return;
		}
		actionCooldown = 0.4f;
	}

	private Mob nearestMob(float maxDist) {
		Mob best = pickMob(maxDist, true);
		if (best != null) return best;
		return pickMob(maxDist, false);
	}

	private Mob pickMob(float maxDist, boolean skipInvulnerable) {
		Mob best = null;
		float bestD = maxDist;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof NPC || m.pos < 0 || m.HP <= 0) continue;
			if (skipInvulnerable && m.isInvulnerable(Dungeon.hero.getClass())) continue;
			float d = Math.abs(m.pos - Dungeon.hero.pos);
			if (d < bestD) {
				bestD = d;
				best = m;
			}
		}
		return best;
	}

	private Mob biggestMob() {
		Mob best = pickBiggest(true);
		if (best != null) return best;
		return pickBiggest(false);
	}

	private Mob pickBiggest(boolean skipInvulnerable) {
		Mob best = null;
		int bestHp = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof NPC || m.pos < 0 || m.HP <= 0) continue;
			if (skipInvulnerable && m.isInvulnerable(Dungeon.hero.getClass())) continue;
			if (m.HP + m.HT > bestHp) {
				bestHp = m.HP + m.HT;
				best = m;
			}
		}
		return best;
	}

	private Heap nearestHeap(float maxDist) {
		Heap best = null;
		float bestD = maxDist;
		for (Heap h : Dungeon.level.heaps.valueList()) {
			if (h.pos < 0) continue;
			float d = Math.abs(h.pos - Dungeon.hero.pos);
			if (d < bestD) {
				bestD = d;
				best = h;
			}
		}
		return best;
	}

	/** BFS 取路径第一步（只走可通行格）。 */
	private int nextStep(int from, int to) {
		int w = Dungeon.level.width();
		int n = Dungeon.level.map.length;
		if (from < 0 || from >= n || to < 0 || to >= n) return -1;
		if (from == to) return -1;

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
				if (!Dungeon.level.passable[nc]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findChar(nc) != null) continue;
				prev[nc] = c;
				q.add(nc);
			}
		}

		if (prev[to] == -2) return -1;

		int c = to;
		while (prev[c] != from && prev[c] != -1) {
			c = prev[c];
		}
		return c;
	}

	// ------------------------------------------------------------------
	// 标题 UI（叠加在 uiCamera 上）
	// ------------------------------------------------------------------

	private void buildHud() {
		hud = new Group();
		hud.camera = PixelScene.uiCamera;
		add(hud);

		float w = PixelScene.uiCamera.width;

		// 左上角：背包按钮（toolbar.png 第一帧 btnInventory），点击打开 WndBag
		Image bag = new Image(Assets.Interfaces.TOOLBAR);
		bag.frame(bag.texture.uvRect(0, 0, 24, 26));
		com.shatteredpixel.shatteredpixeldungeon.ui.IconButton bagBtn =
				new com.shatteredpixel.shatteredpixeldungeon.ui.IconButton(bag) {
					@Override
					protected void onClick() {
						try {
							GameScene.show(com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.lastBag(null));
						} catch (Throwable ignored) {
						}
					}
				};
		bagBtn.setRect(2, 2, 24, 26);
		hud.add(bagBtn);

		// 左上角第二个：睡觉按钮（toolbar.png 的 btnWait 帧）
		Image wait = new Image(Assets.Interfaces.TOOLBAR);
		wait.frame(wait.texture.uvRect(24, 0, 44, 26));
		com.shatteredpixel.shatteredpixeldungeon.ui.IconButton waitBtn =
				new com.shatteredpixel.shatteredpixeldungeon.ui.IconButton(wait) {
					@Override
					protected void onClick() {
						if (Dungeon.hero != null && Dungeon.hero.ready) {
							Dungeon.hero.rest(false);
						}
					}
				};
		waitBtn.setRect(2, 30, 20, 26);
		hud.add(waitBtn);

		// 右侧：4 个快捷栏（紫色槽位 + 可点击使用物品）
		for (int i = 0; i < 4; i++) {
			Image slotBg = new Image(Assets.Interfaces.TOOLBAR);
			slotBg.frame(slotBg.texture.uvRect(64, 0, 86, 24));
			slotBg.x = w - slotBg.width() - 2;
			slotBg.y = 24 + i * (slotBg.height() + 2);
			hud.add(slotBg);

			com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton slot =
					new com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton(i);
			slot.setRect(slotBg.x + 1, slotBg.y + 1, 20, 22);
			hud.add(slot);
		}

		hud.visible = false;
	}

	/** 玩家操控时禁止踩楼梯/传送点，并弹一次“这里是演示世界”的提示。 */
	private void updateMobTweens() {
		if (mobTweens.isEmpty()) return;
		java.util.Iterator<java.util.Map.Entry<Mob, float[]>> it = mobTweens.entrySet().iterator();
		while (it.hasNext()) {
			java.util.Map.Entry<Mob, float[]> en = it.next();
			Mob mm = en.getKey();
			float[] v = en.getValue();
			if (mm == null || mm.sprite == null || mm.HP <= 0) { it.remove(); continue; }
			v[4] += Game.elapsed;
			float k = Math.min(1f, v[4] / 0.3f);
			mm.sprite.x = v[0] + (v[2] - v[0]) * k;
			mm.sprite.y = v[1] + (v[3] - v[1]) * k;
			if (k >= 1f) it.remove();
		}
	}

	private void moveMobSmooth(Mob m, int cell) {
		if (m == null || m.sprite == null) return;
		int w = Dungeon.level.width();
		float tx = (cell % w) * 16f + (16 - m.sprite.width) / 2f;
		float ty = (cell / w + 1) * 16f - m.sprite.height;
		mobTweens.put(m, new float[]{m.sprite.x, m.sprite.y, tx, ty, 0f});
		m.pos = cell;
	}

	private void driftCamera() {
		if (Dungeon.level == null) return;
		// 玩家接入时追踪玩家
		if (Game.timeTotal - lastPlayerInput < 12f && Dungeon.hero.sprite != null) {
			Camera.main.panFollow(Dungeon.hero.sprite, 8f);
			return;
		}
		// AI 时：从地图中心出发 → 环绕整层一圈 → 回到中心，反复循环
		float cx0 = (Dungeon.level.width() / 2f) * 16f;
		float cy0 = (Dungeon.level.height() / 2f) * 16f;
		// 开局强制把镜头钉在地图中心，避免从边缘开始
		if (Game.timeTotal < 2f) {
			Camera.main.scroll.set(cx0, cy0);
			return;
		}
		float cycle = 60f;
		float phase = (Game.timeTotal % cycle) / cycle;
		float t = phase * (float) (Math.PI * 2);
		// 轨迹：从中心出发 → 缓慢向上 → 绕一圈 → 回到中心
		float r = Math.min(80f, Math.min(Dungeon.level.width(), Dungeon.level.height()) * 16f * 0.22f);
		float cx = cx0 + (float) Math.sin(t) * r;
		float cy = cy0 + r - (float) Math.cos(t) * r;
		// 限制在地图范围内，镜头不要跑到地图外
		float halfW = Camera.main.width / (2f * Camera.main.zoom);
		float halfH = Camera.main.height / (2f * Camera.main.zoom);
		float mapW = Dungeon.level.width() * 16f;
		float mapH = Dungeon.level.height() * 16f;
		if (mapW > halfW * 2f) cx = Math.max(halfW, Math.min(mapW - halfW, cx));
		else cx = mapW / 2f;
		if (mapH > halfH * 2f) cy = Math.max(halfH, Math.min(mapH - halfH, cy));
		else cy = mapH / 2f;
		Camera.main.scroll.x += (cx - Camera.main.scroll.x) * 0.03f;
		Camera.main.scroll.y += (cy - Camera.main.scroll.y) * 0.03f;
	}

	private void checkStairsHint() {
		if (stairsWarned) return;
		// 楼梯/传送点周围只弹提示，不移动角色
		for (com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition lt
				: Dungeon.level.transitions) {
			if (Math.abs(lt.cell() - Dungeon.hero.pos) <= 1) {
				stairsWarned = true;
				try {
					// 参考 SewerLevel / ZeroLevel 的离场拦截：WndMessage，只有文字
					GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage(
							"欢迎游玩魔绫像素地牢，这里是演示世界，要真正体验请点击主菜单的「进入地牢」。"));
				} catch (Throwable ignored) {
				}
				return;
			}
		}
	}

	/** 玩家操控期间清空这一层后，解锁隐藏成就。 */
	private void checkClear() {
		if (clearAnnounced) return;
		// 0 层是安全小镇，本来就没有怪，不参与这个成就
		if (demoDepth == 0) return;
		// 必须有怪被清掉，而不是“一开始就空”
		if (!hadEnemies) return;
		// Boss 层必须先触发 seal 并击败 Boss
		if (isBossDepth(demoDepth) && !bossSealed) return;
		for (Mob m : Dungeon.level.mobs) {
			if (m == null || m instanceof NPC) continue;
			if (m.HP > 0) return;
		}
		clearAnnounced = true;
		try {
			com.shatteredpixel.shatteredpixeldungeon.PaswordBadges.displayBadge(
					com.shatteredpixel.shatteredpixeldungeon.PaswordBadges.Badge.DEMO_CLEAR);
		} catch (Throwable ignored) {
		}
	}

	private void buildTitleUi() {
		titleUi = new Group();
		titleUi.camera = PixelScene.uiCamera;
		add(titleUi);

		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;

		Image title = BannerSprites.get(BannerSprites.Type.PIXEL_DUNGEON);
		float scale = Math.min(1f, Math.min(w * 0.92f / title.width(), h * 0.38f / title.height()));
		title.scale.set(scale);
		title.x = (w - title.width()) / 2f;
		title.y = 3;
		titleUi.add(title);

		final Chrome.Type GREY_TR = Chrome.Type.GREY_BUTTON_TR;
		final int BTN_HEIGHT = 24;
		final int MARGIN = 6;
		final int GAP = 4;

		StyledButton btnPlay = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "enter"), 9) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(StartScene.class);
			}
		};
		btnPlay.icon(new Image(Icons.get(Icons.ENTER)));
		titleUi.add(btnPlay);

		StyledButton btnMp = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "mp"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(MpLobbyScene.class);
			}
		};
		btnMp.icon(NetIcons.get(NetIcons.PLAYERS));
		titleUi.add(btnMp);

		StyledButton btnRankings = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "rankings"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(RankingsScene.class);
			}
		};
		btnRankings.icon(new Image(Icons.get(Icons.RANKINGS)));
		titleUi.add(btnRankings);

		StyledButton btnBadges = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "badges"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(JournalScene.class);
			}
		};
		btnBadges.icon(new Image(Icons.get(Icons.CATALOG)));
		titleUi.add(btnBadges);

		StyledButton btnSettings = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "settings"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().add(new WndSettings());
			}
		};
		btnSettings.icon(new Image(Icons.get(Icons.PREFS)));
		titleUi.add(btnSettings);

		StyledButton btnMore = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "more"), 8) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().add(new WndTitleMore());
			}
		};
		btnMore.icon(new Image(Icons.get(Icons.INFO)));
		titleUi.add(btnMore);

		btnMp.textBelowIcon = true;
		btnRankings.textBelowIcon = true;
		btnBadges.textBelowIcon = true;
		btnSettings.textBelowIcon = true;
		btnMore.textBelowIcon = true;

		float smallH = 26;
		float rowY = h - 18 - smallH;
		float playY = rowY - GAP - BTN_HEIGHT;

		btnPlay.setRect(MARGIN, playY, w - MARGIN * 2, BTN_HEIGHT);

		float rowW = w - MARGIN * 2;
		float sw = (rowW - 4 * 3) / 5f;
		btnMp.setRect(MARGIN, rowY, sw, smallH);
		btnRankings.setRect(MARGIN + (sw + 3), rowY, sw, smallH);
		btnBadges.setRect(MARGIN + (sw + 3) * 2, rowY, sw, smallH);
		btnSettings.setRect(MARGIN + (sw + 3) * 3, rowY, sw, smallH);
		btnMore.setRect(MARGIN + (sw + 3) * 4, rowY, sw, smallH);

		com.watabou.noosa.BitmapText version = new com.watabou.noosa.BitmapText("v" + Game.version,
				PixelScene.pixelFont);
		version.measure();
		version.alpha(0.4f);
		version.x = w - version.width() - 4;
		version.y = h - version.height() - 2;
		titleUi.add(version);

		com.watabou.noosa.BitmapText seedLabel = new com.watabou.noosa.BitmapText("SEED", PixelScene.pixelFont);
		seedLabel.measure();
		seedLabel.alpha(0.45f);
		seedLabel.x = 4;
		seedLabel.y = h - seedLabel.height() - 2;
		titleUi.add(seedLabel);

		com.watabou.noosa.BitmapText seedCode = new com.watabou.noosa.BitmapText(DemoSeed.CODE, PixelScene.pixelFont);
		seedCode.measure();
		seedCode.alpha(0.45f);
		seedCode.x = seedLabel.x + seedLabel.width() + 4;
		seedCode.y = seedLabel.y;
		titleUi.add(seedCode);

		EndButton exit = new EndButton();
		exit.setPos(w - exit.width(), 0);
		titleUi.add(exit);
	}
}
