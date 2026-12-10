package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Difficulty;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.PaswordBadges;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silenced;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.NetIcons;
import com.shatteredpixel.shatteredpixeldungeon.effects.BadgeBanner;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.effects.Fireball;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.LevelRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.MpLobbyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AboutSelectScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BackupSaveScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ChangesScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.JournalScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.NewsScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PassWordBadgesScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SeedFinderScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.StartScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TexturePackScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ThanksScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyConfig;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.EndButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHardNotification;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSettings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.ColorMath;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Signal;

import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;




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
	private static final int EV_LOOT = 5;

	/** 演示 AI 用法杖攻击的最大距离（按格子数）。 */
	private static final int ZAP_RANGE = 8;

	/** 演示世界自动运转时，英雄空过一回合的真实时间间隔（秒）。 */
	private static final float DEMO_WORLD_TICK = 0.35f;

	/** 未接管时相机沿 exit → entrance 闭环漂移的角速度（弧度/秒）。 */
	private static final float DEMO_ORBIT_SPEED = 0.13f;

	private static final HeroClass[] CLASSES = {
			HeroClass.WARRIOR, HeroClass.MAGE, HeroClass.ROGUE,
			HeroClass.HUNTRESS, HeroClass.DUELIST
	};

	private Group titleUi;
	private Group titleBanner;
	private float lastUiW = -1f;
	private float lastUiH = -1f;
	private float uiResizeTimer;
	private float suppressInputTimer;
	private Group titleTopButtons;
	private StatusPane demoStatusPane;
	private RenderedTextBlock demoNotice;
	private int eventKind;
	private float eventTimer;
	private float actionCooldown;
	private boolean deadVisual;
	private boolean stepping;
	private int lastPatrolTarget = -1;
	private int noMovePos = -1;
	private float readyWait;
	private float noMoveTime;
	private float lastPlayerInput = -999f;
	private float lastClickX, lastClickY;
	private boolean clickPending;
	private boolean stairsWarned;
	private final HashSet<Integer> pickedPos = new HashSet<>();
	private int stepCount;
	private int aiState;
	private int patrolTarget = -1;
	private float debugTimer;
	private int lastDirX, lastDirY;
	private boolean headingToExit = true;
	private float mobHitCd;
	private boolean pointerDown;
	private long pointerDownTime;
	private float mobMoveCd;
	private final HashMap<Mob, float[]> mobTweens = new HashMap<>();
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
	private boolean playerIntervened;
	private float worldTick;

	// 未接管时相机的闭环漂移轨迹：以 exit/entrance 连线的中点为圆心，绕两点循环
	private boolean orbitReady;
	private float orbitAngle;
	private float orbitCenterX, orbitCenterY;
	private float orbitRadiusX, orbitRadiusY;
	private float orbitDirCos, orbitDirSin;
	private final PointF orbitTarget = new PointF();
	private float playerZoom;
	private float demoZoom;
	private boolean cameraFollowMode;
	private boolean prevPlayerInControl;
	private static final int DEMO_HERO_HT = 20210212;

	// 试玩换层请求：下一次场景重建时使用的层（-1 表示没有请求）
	private static int pendingDepth = -1;
	private static int pendingBranch = 0;
	private static HeroClass pendingClass = null;
	private static boolean pendingKeepControl = false;

	/**
	 * 玩家试玩中触发换层时调用：请求在演示场景内加载指定深度/分支的层。
	 * 不会进入真实游戏流程，也不会写入真实存档。
	 */
	public static void requestLevel(int depth, int branch, boolean keepControl) {
		if (depth < 0 || depth > 40) return;
		pendingDepth = depth;
		pendingBranch = Math.max(0, branch);
		pendingClass = Dungeon.hero != null ? Dungeon.hero.heroClass : null;
		pendingKeepControl = keepControl;
		ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
	}


	@Override
	public void create() {
		// 标题演示统一播放 THEME，不播关卡/Boss 音乐
		GameScene.demoMode = true;
		// 玩家接管前，静音演示背景里的怪物/世界音效（按钮等 UI 音效不受影响）
		Sample.muteWorldSounds = true;

		// 新主界面由 WelcomeScene 直接进入，不会经过旧 TitleScene，这里补上自定义材质包加载
		try {
			TexturePackScene.loadCustomTexture();
		} catch (Throwable ignored) {
		}

		// 与旧标题界面一致的基础初始化：
		// 联机缓存清理、每日挑战恢复、挑战锁定修复、昼夜模式与 NTP 联网时间校验
		// （Gift 礼包码与英雄选择页都依赖 TitleScene 的 NTP 校验结果）
		try {
			Mp.get().cleanupMultiplayerStorageOnStartup();
			DailyConfig.restoreIfNeeded();
			Dungeon.clearNextInitRules();
			Calendar calendar = Calendar.getInstance();
			int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
			Dungeon.whiteDaymode = currentHour > 7 && currentHour < 22;
			Challenges.repairLockedSettings();
			TitleScene.checkNTP(currentHour > 7 && currentHour < 22);
		} catch (Throwable ignored) {
		}

		try {
			Badges.loadGlobal();
		} catch (Throwable ignored) {
		}
		// 试玩换层请求优先；没有请求时随机演示层
		int depth;
		int branch;
		HeroClass cls;
		boolean keepControl;
		if (pendingDepth >= 0) {
			depth = pendingDepth;
			branch = pendingBranch;
			cls = pendingClass != null ? pendingClass : CLASSES[Random.Int(CLASSES.length)];
			keepControl = pendingKeepControl;
			pendingDepth = -1;
			pendingClass = null;
			pendingKeepControl = false;
		} else {
			depth = pickDepth();
			branch = 0;
			cls = CLASSES[Random.Int(CLASSES.length)];
			keepControl = false;
		}
		demoDepth = depth;

		prepareWorld(depth, branch, cls);

		// 玩家介入前，AI 操控的演示英雄免疫所有 Buff，避免被定身/沉默等状态打乱演示
		playerIntervened = keepControl;
		GameScene.demoBuffImmune = !keepControl;
		// 玩家介入前，演示世界里所有怪物互相敌对，会自相残杀
		GameScene.demoAllHostile = !keepControl;
		// 玩家接管前锁定相机拖动/缩放，避免打断演示镜头的运动
		GameScene.demoCameraLocked = !keepControl;
		if (keepControl) {
			// 换层后保持玩家控制（之后 15 秒无操作仍会恢复 AI 演示）
			lastPlayerInput = Game.timeTotal;
		} else {
			lastPlayerInput = -999f;
		}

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

		// 等脚本把英雄带进 Boss 房间后再走和游戏一致的 seal 流程。

		buildTitleUi();
		buildHud();

		eventKind = pickEvent(demoDepth);
		// 每张图 10-14 秒随机切换
		eventTimer = Random.Float(25f, 44f);
		hitsTaken = 0;
		deadVisual = false;
		actionCooldown = 1.2f;

		// 玩家可以亲自接管这个角色：有输入就暂停 AI 与场景切换
		pointerListener = e -> {
			if (e == null) return false;
			// 点“人机接管”后的短时间内忽略输入，避免这次点击又把控制权抢回玩家
			if (suppressInputTimer > 0) return false;
			// 长按 1 秒才算玩家接手；普通点击不接管
			if (e.type == PointerEvent.Type.DOWN) {
				pointerDown = true;
				pointerDownTime = System.currentTimeMillis();
				// 接管后，鼠标点击也算玩家操作，避免 15 秒后被 AI 抢回控制权
				if (playerIntervened) {
					lastPlayerInput = Game.timeTotal;
				}
				return false;
			}
			if (e.type == PointerEvent.Type.UP && pointerDown) {
				pointerDown = false;
				if (System.currentTimeMillis() - pointerDownTime >= 1000) {
					onPlayerIntervene();
					lastPlayerInput = Game.timeTotal;
					lastClickX = e.current.x;
					lastClickY = e.current.y;
					clickPending = true;
				} else if (playerIntervened) {
					lastPlayerInput = Game.timeTotal;
				}
			}
			return false;
		};
		keyListener = e -> {
			if (suppressInputTimer > 0) return false;
			onPlayerIntervene();
			lastPlayerInput = Game.timeTotal;
			return false;
		};
		PointerEvent.addPointerListener(pointerListener);
		KeyEvent.addKeyListener(keyListener);

		// 玩家自己的缩放设置（接管后恢复）；未接管时使用适中的演示缩放
		playerZoom = Camera.main.zoom;
		demoZoom = computeDemoZoom();
		Camera.main.zoom(demoZoom);

		// 相机立即对准出口，未接管时沿出口 ↔ 入口的闭环轨迹漂移
		if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
			initOrbit();
			if (orbitReady) {
				Camera.main.snapTo(
						orbitCenterX + orbitRadiusX * orbitDirCos,
						orbitCenterY + orbitRadiusX * orbitDirSin);
			} else {
				Camera.main.snapTo(new PointF(
						(Dungeon.level.width() / 2f) * 16f,
						(Dungeon.level.height() / 2f) * 16f));
			}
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
		// 先停止 Actor 线程，再清空 Dungeon 状态：
		// 否则 Actor 线程可能还在结算怪物攻击（如 DM100 电击动画会用到 Dungeon.level），导致空指针
		try {
			GameScene.endActorThread();
			waitForActorThread(2000, true);
		} catch (Throwable ignored) {
		}
		// 离开演示：恢复世界音效
		Sample.muteWorldSounds = false;
		GameScene.demoMode = false;
		GameScene.demoBuffImmune = false;
		GameScene.demoAllHostile = false;
		GameScene.demoCameraLocked = false;
		GameScene.demoPlayerInControl = false;
		// 演示世界与真实全局档案隔离：把演示期间内存里的图鉴/徽章恢复为磁盘上的真实进度
		try {
			Journal.resetForReload();
			Journal.loadGlobal();
		} catch (Throwable ignored) {
		}
		try {
			Badges.resetForReload();
			Badges.loadGlobal();
		} catch (Throwable ignored) {
		}
		// 离开展示场景时清掉借用的 Dungeon 状态，避免污染真正的开局
		Dungeon.level = null;
		Dungeon.depth = 0;
		super.destroy();
	}

	/** 玩家首次介入后，演示世界恢复正常的游戏规则，AI 也不再接管。 */
	private void onPlayerIntervene() {
		if (!playerIntervened) {
			playerIntervened = true;
			GameScene.demoBuffImmune = false;
			GameScene.demoAllHostile = false;
			// 本层怪物停止自相残杀，恢复正常的敌对目标
			restoreMobsForPlayer();
		}
	}

	/**
	 * 试玩中玩家死亡：重置到下一张演示地图（随机新地图，交还 AI 演示）。
	 * 由 Hero.die() 在演示模式下调用。
	 */
	public static void onDemoPlayerDeath() {
		pendingDepth = -1;
		pendingBranch = 0;
		pendingClass = null;
		pendingKeepControl = false;
		ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
	}

	/**
	 * 进入地牢：与旧标题界面一致，先处理 NTP/联网校验结果。
	 * 消息沿用旧标题界面匿名类的资源 key（scenes.titlescene$5.*）。
	 */
	private void enterGame() {
		if (TitleScene.NTP_ERROR) {
			ExecutorService executor = Executors.newSingleThreadExecutor();
			executor.submit(() -> {
				try {
					// NTP 服务器有严重延迟，直接使用百度的地址进行监测
					String ntpServer;
					switch (SPDSettings.language()) {
						default:
						case CHINESE:
							ntpServer = "www.baidu.com";
							break;
						case GREEK:
						case ENGLISH:
						case RUSSIAN:
						case JAPANESE:
						case HARDCHINESE:
							ntpServer = "www.bing.com";
							break;
					}
					URL url = new URL("https://" + ntpServer);
					URLConnection conn = url.openConnection();
					conn.connect();
					long dateL = conn.getDate();
					Date onlineDate = new Date(dateL);

					Date localDate = new Date(); // 获取本地时间
					String strDateFormat = "yyyy-MM-dd";
					SimpleDateFormat dateFormat = new SimpleDateFormat(strDateFormat, Locale.getDefault());
					String onlineTimeStr = dateFormat.format(onlineDate); // 在线时间的字符串表示
					String localTimeStr = dateFormat.format(localDate); // 本地时间的字符串表示

					Gdx.app.postRunnable(() -> ShatteredPixelDungeon.scene().add(new WndHardNotification(
							NetIcons.get(NetIcons.ALERT),
							Messages.get("scenes.titlescene$5.ntp_error"),
							Messages.get("scenes.titlescene$5.ntp_desc", (Object) onlineTimeStr, (Object) localTimeStr),
							Messages.get("scenes.titlescene$5.ok"),
							0) {
						@Override
						public void hide() {
							TitleScene.NTP_ERROR = false;
							if (GamesInProgress.checkAll().size() == 0) {
								GamesInProgress.selectedClass = null;
								GamesInProgress.curSlot = 1;
							}
							ShatteredPixelDungeon.switchNoFade(StartScene.class);
						}

						@Override
						public void onBackPressed() {
							TitleScene.NTP_ERROR = false;
							ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
						}
					}));
				} catch (IOException ignored) {
				}
			});
			executor.shutdown();
		} else if (TitleScene.NTP_NOINTER) {
			ShatteredPixelDungeon.scene().add(new WndHardNotification(
					NetIcons.get(NetIcons.ALERT),
					Messages.get("scenes.titlescene$5.lntp_error"),
					Messages.get("scenes.titlescene$5.lntp_desc"),
					Messages.get("scenes.titlescene$5.ok"),
					0) {
				@Override
				public void hide() {
					TitleScene.NTP_NOINTER = false;
					if (GamesInProgress.checkAll().size() == 0) {
						GamesInProgress.selectedClass = null;
						GamesInProgress.curSlot = 1;
					}
					ShatteredPixelDungeon.switchNoFade(StartScene.class);
				}

				@Override
				public void onBackPressed() {
					TitleScene.NTP_NOINTER = false;
					ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
				}
			});
		} else {
			if (GamesInProgress.checkAll().size() == 0) {
				GamesInProgress.selectedClass = null;
				GamesInProgress.curSlot = 1;
			}
			ShatteredPixelDungeon.switchNoFade(StartScene.class);
		}
	}

	/** 玩家点“人机接管”后，直接交还给 AI 演示（不必等待 15 秒无操作）。 */
	private void returnToAI() {
		playerIntervened = false;
		lastPlayerInput = -999f;
		// 本次点击的 UP 事件可能稍后才到，忽略一小段时间的输入，避免控制权立刻被抢回
		suppressInputTimer = 0.6f;
		GameScene.demoBuffImmune = true;
		GameScene.demoAllHostile = true;
		GameScene.demoCameraLocked = true;
		try {
			QuickSlotButton.cancel();
			QuickSlotButton.lastTarget = null;
			if (Dungeon.hero != null) {
				Dungeon.hero.curAction = null;
				Dungeon.hero.resting = false;
			}
		} catch (Throwable ignored) {
		}
	}

	/** 玩家接管后，让本层怪物退出“全敌对”状态，重新按普通规则选择目标。 */
	private void restoreMobsForPlayer() {
		if (Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs) {
			if (m == null || m instanceof NPC || m.HP <= 0) continue;
			if (m.alignment != Char.Alignment.ENEMY) continue;
			// 只设置标记，由怪物下次行动时在 Actor 线程里安全地清空目标（避免与回合处理竞争）
			m.requestAggroReset();
		}
	}

	// ------------------------------------------------------------------
	// 演示世界
	// ------------------------------------------------------------------

	private static void prepareWorld(int depth, int branch, HeroClass cls) {
		GamesInProgress.selectedClass = cls;
		Dungeon.overrideSeed = DemoSeed.SEED;
		Dungeon.setNextInitRules(0, new Conducts.ConductStorage(), new Difficulty.HardStorage());
		Dungeon.init();
		// 26-30 层是古堡（Hollow），Dungeon.init 会重置 Statistics，这里补回来
		if (depth >= 26) {
			Statistics.Hollow_Holiday = true;
		}

		// 演示默认启用：孤城、变幻莫测、基因突变、精英强敌
		Dungeon.challenges = Challenges.CS | Challenges.MOREROOM
				| Challenges.SBSG | Challenges.CHAMPION_ENEMIES;

		Badges.loadGlobal();

		Dungeon.depth = depth;
		Dungeon.branch = branch;
		Dungeon.level = null;

		Level level = branch > 0
				? LevelRules.createBranchLevel()
				: LevelRules.createStandardLevel();
		level.create();
		Dungeon.level = level;

		// 整层视为已探索：配合常驻灵视/察觉，做到“全图可见”但不直接关迷雾
		Arrays.fill(level.visited, true);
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
		Dungeon.hero.pos = randomStartCell(level);

		// 楼梯可以正常走上去，踩到时由 Level.activateTransition 弹提示并阻止换层
		Dungeon.hero.live();

		// 演示世界随机皮肤；skin >= 0 会固定使用这次抽中的皮肤，玩家接管后也不会被皮肤设置覆盖
		Dungeon.hero.skin = randomSkin(Dungeon.hero.heroClass);

		// 常驻灵视 + 魔能透视（Awareness），替代直接关掉迷雾
		Buff.affect(
				Dungeon.hero, MindVision.class, 99999f);
		Buff.affect(
				Dungeon.hero, Awareness.class, 99999f);

		// 演示角色：30 级、力量 21、血量 = 魔绫的诞生日 2021-02-12
		Dungeon.hero.lvl = Math.min(Dungeon.depth / 5 * 5 + 5, 30);
		Dungeon.hero.STR = 21;
		Dungeon.hero.HT = 20210212;
		Dungeon.hero.HP = 20210212;

		equipForDepth(depth);

		// 演示世界每层都会重新配装：清空旧快捷栏，避免残留背包里已不存在的物品
		// （否则点击这些快捷栏物品会没有反应，并且持续整个试玩场景）
		try {
			Dungeon.quickslot.reset();
			QuickSlotButton.reset();
			fillDemoQuickslots();
		} catch (Throwable ignored) {
		}

		// 把英雄和怪物注册进回合系统，否则 hero 永远不会 ready（会“罚站”）
		Actor.init();

		Dungeon.overrideSeed = -1;
	}

	/** 把演示背包里的武器/魔杖/神器/投掷物放进快捷栏，保证快捷栏物品一定在背包中。 */
	private static void fillDemoQuickslots() {
		try {
			int slot = 0;
			for (Item item : Dungeon.hero.belongings) {
				if (slot >= 4) break;
				if (item == null || item.quantity() <= 0) continue;
				if (item.defaultAction() == null) continue;
				boolean quickUse = item instanceof KindOfWeapon
						|| item instanceof Wand
						|| item instanceof Artifact
						|| item instanceof MissileWeapon;
				if (quickUse) {
					Dungeon.quickslot.setSlot(slot++, item);
				}
			}
		} catch (Throwable ignored) {
		}
	}

	/** 随机一个演示皮肤索引（包含图集内皮肤和注册的特殊皮肤）。 */
	private static int randomSkin(HeroClass cls) {
		try {
			int frameH = HeroSprite.FRAME_HEIGHT;
			int rows = 0;
			List<Integer> candidates = new ArrayList<>();

			Pixmap pixmap = null;
			try {
				// 皮肤图集是“每行一个皮肤”，行数 = 图集高度 / 单帧高度。
				// 只挑有实际像素内容的行，避免随机到图集里的空白皮肤区域。
				pixmap = new Pixmap(Gdx.files.internal(cls.GetSkinAssest()));
				rows = Math.max(1, pixmap.getHeight() / frameH);
				for (int row = 0; row < rows; row++) {
					if (row == 4) {
						continue; // 索引 4 是人格解体联动皮，贴图未完成
					}
					if (hasContent(pixmap, row, frameH)) {
						candidates.add(row);
					}
				}
			} finally {
				if (pixmap != null) {
					pixmap.dispose();
				}
			}

			// 注册了独立精灵的额外皮肤（不依赖图集行，可以正常显示）
			if (rows > 0) {
				for (int index : HeroSkins.registeredSkins(cls)) {
					if (index < rows || candidates.contains(index)) {
						continue;
					}
					HeroSkins.SkinDef def = HeroSkins.get(cls, index);
					if (def != null && def.spriteFactory != null) {
						candidates.add(index);
					}
				}
			}

			if (candidates.isEmpty()) {
				return 0;
			}
			return candidates.get(Random.Int(candidates.size()));
		} catch (Throwable ignored) {
			// 读取像素失败时退化为按行数随机（仍然排除未完成的索引 4）
			try {
				Image sheet = new Image(cls.GetSkinAssest());
				int rows = Math.max(1, sheet.texture.height / HeroSprite.FRAME_HEIGHT);
				List<Integer> fallback = new ArrayList<>();
				for (int i = 0; i < rows; i++) {
					if (i != 4) {
						fallback.add(i);
					}
				}
				if (!fallback.isEmpty()) {
					return fallback.get(Random.Int(fallback.size()));
				}
			} catch (Throwable ignored2) {
			}
			return 0;
		}
	}

	/** 检查皮肤图集某一行是否有实际像素（全透明行 = 未完成的空白皮肤）。 */
	private static boolean hasContent(Pixmap pixmap, int row, int frameH) {
		int top = row * frameH;
		int bottom = Math.min(pixmap.getHeight(), top + frameH);
		for (int y = top; y < bottom; y++) {
			for (int x = 0; x < pixmap.getWidth(); x++) {
				if ((pixmap.getPixel(x, y) & 0xFF) != 0) {
					return true;
				}
			}
		}
		return false;
	}

	/** 按区域给演示角色配装：武器/护甲/神器/戒指/投掷/药水，以及专精职业。 */
	private static void equipForDepth(int depth) {
		try {
			Belongings b = Dungeon.hero.belongings;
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
			KindOfWeapon w =
					Generator.randomWeapon(floorSet);
			if (w != null) {
				w.upgrade(wLvl);
				w.identify();
				w.cursed = false;
				b.weapon = w;
				// 按职业特点调整武器/神器
				if (Dungeon.hero.heroClass == HeroClass.ROGUE) {
					// 盗贼专属斗篷：原版开局就是已鉴定并激活的
					CloakOfShadows cloak = new CloakOfShadows();
					b.artifact = cloak;
					cloak.identify();
					cloak.activate(Dungeon.hero);
				} else if (Dungeon.hero.heroClass == HeroClass.HUNTRESS) {
					// 女猎手的灵能弓是远程武器（放背包），主手仍用近战武器
					SpiritBow bow = new SpiritBow();
					bow.upgrade(wLvl);
					bow.identify();
					bow.cursed = false;
					bow.collect();
				}
			}

			// 演示里的法师玩家：随机获得 2 + 层数/5 根法杖，方便展示法杖攻击
			if (Dungeon.hero.heroClass == HeroClass.MAGE) {
				int wandCount = 2 + depth / 5;
				for (int i = 0; i < wandCount; i++) {
					Item wandItem = Generator.random(Generator.Category.WAND);
					// 注魂法杖会消耗使用者的生命，不随机给演示 AI
					for (int tries = 0; tries < 8 && wandItem instanceof WandOfTransfusion; tries++) {
						wandItem = Generator.random(Generator.Category.WAND);
					}
					if (!(wandItem instanceof Wand) || wandItem instanceof WandOfTransfusion) continue;
					wandItem.upgrade(wLvl);
					wandItem.identify();
					wandItem.cursed = false;
					wandItem.collect();
				}
			}

			// 护甲
			Armor a =
					Generator.randomArmor(floorSet);
			if (a != null) {
				a.upgrade(aLvl);
				a.identify();
				a.cursed = false;
				b.armor = a;
			}

			// 神器 / 戒指
			// 盗贼固定用专属斗篷，不再随机覆盖
			if (artifact && Dungeon.hero.heroClass != HeroClass.ROGUE) {
				Artifact art =
						Generator.randomArtifact();
				if (art != null) {
					// 神器的显示等级是 level*10/levelCap 的刻度：按 0-10 的显示等级换算，
					// 不能直接 upgrade 内部等级，否则等级上限低的神器会显示成 +16、+20 这种异常值
					art.transferUpgrade(artLvl);
					art.identify();
					art.cursed = false;
					b.artifact = art;
					art.activate(Dungeon.hero);
				}
			}
			if (ring) {
				Item r =
						Generator.random(
								Generator.Category.RING);
				if (r instanceof Ring) {
					r.upgrade(artLvl);
					r.identify();
					r.cursed = false;
					b.ring = (Ring) r;
					// 戒指效果由激活时挂上的 buff 提供，直接赋值装备槽必须手动激活
					((Ring) r).activate(Dungeon.hero);
				}
			}

			// 投掷武器（参考主要装备的等级）
			MissileWeapon m =
					Generator.randomMissile(floorSet);
			if (m != null) {
				m.upgrade(Math.max(0, wLvl / 2));
				m.quantity(Random.IntRange(3, 6));
				m.collect();
			}

			// 药水按区域难度配
			int potions = depth <= 5 ? Random.IntRange(1, 2)
					: depth <= 15 ? Random.IntRange(2, 3) : Random.IntRange(3, 5);
			for (int i = 0; i < potions; i++) {
				Item p =
						Generator.random(
								Generator.Category.POTION);
				if (p != null) p.collect();
			}

			// 11 层起直接用本职业的专精
			if (depth >= 11 && Dungeon.hero.subClass ==
					HeroSubClass.NONE) {
				Dungeon.hero.subClass = pickSubClass(Dungeon.hero.heroClass);
				// 参考 TengusMask.choose：转职后加载专精独有天赋
				Talent.initSubclassTalents(Dungeon.hero);
			}
		} catch (Throwable ignored) {
		}
	}

	/** 按职业选对应的专精职业（11 层以上使用）。 */
	private static HeroSubClass pickSubClass(
			HeroClass cls) {
		HeroSubClass[] options;
		switch (cls) {
			case MAGE:
				options = new HeroSubClass[]{
						HeroSubClass.BATTLEMAGE,
						HeroSubClass.WARLOCK};
				break;
			case ROGUE:
				options = new HeroSubClass[]{
						HeroSubClass.ASSASSIN,
						HeroSubClass.FREERUNNER};
				break;
			case HUNTRESS:
				options = new HeroSubClass[]{
						HeroSubClass.SNIPER,
						HeroSubClass.WARDEN};
				break;
			case DUELIST:
				options = new HeroSubClass[]{
						HeroSubClass.CHAMPION,
						HeroSubClass.MONK};
				break;
			case WARRIOR:
			default:
				options = new HeroSubClass[]{
						HeroSubClass.BERSERKER,
						HeroSubClass.GLADIATOR};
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

	private int pickDepth() {
		int zeroChance = Badges.isUnlocked(Badges.Badge.KILL_MORES) ? 22 : 10;
		if (Random.Int(100) < zeroChance) {
			Statistics.Hollow_Holiday = true;
			return Random.IntRange(27, 30);
		}
		int d;
		do {
			d = Random.IntRange(1, 25);
		} while (d == 5 || d == 10 || d == 15 || d == 20 || d == 25);
		return d;
	}

	private int pickEvent(int depth) {
		if (depth == 0) {
			int r = Random.Int(3);
			return r == 0 ? EV_EXPLORE : (r == 1 ? EV_SHOP : EV_LOOT);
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
		hideDemoBars();

		// 窗口尺寸/横竖屏变化时（等尺寸稳定后）重建标题界面，让按钮字号和布局实时适配
		float uiW = PixelScene.uiCamera.width;
		float uiH = PixelScene.uiCamera.height;
		if (lastUiW > 0 && (Math.abs(uiW - lastUiW) > 0.5f || Math.abs(uiH - lastUiH) > 0.5f)) {
			uiResizeTimer = 0.25f;
		} else if (uiResizeTimer > 0) {
			uiResizeTimer -= Game.elapsed;
			if (uiResizeTimer <= 0) {
				rebuildTitleUi();
			}
		}
		lastUiW = uiW;
		lastUiH = uiH;

		if (Dungeon.hero == null) return;

		// 点“人机接管”后的输入屏蔽窗口
		if (suppressInputTimer > 0) {
			suppressInputTimer -= Game.elapsed;
			// 双保险：屏蔽期间强制保持“未接管”，避免点击的后续事件立刻把控制权抢回
			lastPlayerInput = -999f;
		}

		// 玩家接管后，超过 15 秒没有操作就恢复 AI 操作模式
		boolean playerInControl = Game.timeTotal - lastPlayerInput < 15f;

		// 玩家接管前静音游戏世界音效；接管后恢复（按钮等 UI 音效始终正常）
		Sample.muteWorldSounds = !playerInControl;

		// 玩家接管时把演示用的超大血量恢复成正常数值；AI 恢复时再还原演示血量
		if (playerInControl != prevPlayerInControl) {
			prevPlayerInControl = playerInControl;
			try {
				if (playerInControl) {
					Dungeon.hero.updateHT(false);
					Dungeon.hero.HP = Dungeon.hero.HT;
				} else {
					Dungeon.hero.HT = DEMO_HERO_HT;
					Dungeon.hero.HP = DEMO_HERO_HT;
				}
			} catch (Throwable ignored) {
			}
		}

		// 玩家接管前锁定相机拖动/缩放，避免打断演示镜头的运动
		GameScene.demoCameraLocked = !playerInControl;
		GameScene.demoPlayerInControl = playerInControl;


		// 未接管：相机沿演示轨迹漂移；玩家接管后：相机跟随英雄
		driftCamera(playerInControl);






		// 玩家操控时不再无敌：血量会正常减少，死亡后由 Hero.die 重置到下一张演示地图

		// 玩家接管状态：显示 HUD、禁楼梯、清图成就
		if (hud != null) {
			hud.visible = playerInControl;
			hud.active = playerInControl;
		}
		// 玩家接管后只隐藏标题 banner，保留最下面一行按钮，让玩家知道这里仍然是标题界面
		if (titleBanner != null) {
			titleBanner.visible = !playerInControl;
			titleBanner.active = !playerInControl;
		}
		if (titleTopButtons != null) {
			titleTopButtons.visible = !playerInControl;
			titleTopButtons.active = !playerInControl;
		}
		if (titleUi != null) {
			titleUi.visible = true;
			titleUi.active = true;
		}
		// 演示 HUD 不需要 StatusPane 左侧的快捷栏页指示器和 buff 图标
		if (demoStatusPane != null) {
			demoStatusPane.hideLeftIndicators();
		}
		// 顶部提示持续闪烁
		if (demoNotice != null) {
			demoNotice.alpha(0.55f + 0.45f * Math.abs((float) Math.sin(Game.timeTotal * 3f)));
		}
		if (playerInControl) {
			for (Mob m : Dungeon.level.mobs) {
				if (m != null && !(m instanceof NPC)
						&& m.alignment == Char.Alignment.ENEMY && m.HP > 0) {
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

		// 玩家接管后：AI 不再操作，事件计时暂停，也不再自动切场景
		if (playerInControl) {
			return;
		}

		eventTimer -= Game.elapsed;
		if (eventTimer <= 0) {
			nextEvent();
			return;
		}

		// 发呆检测：2.5 秒没挪窝就强制换巡逻目标
		if (!stepping && Dungeon.hero.pos == noMovePos) {
			noMoveTime += Game.elapsed;
			if (noMoveTime > 1.2f) {
				noMoveTime = 0;
				patrolTarget = -1;
				// 被定身等状态锁住移动时，AI 也要空过回合让状态正常倒计时，否则演示会一直卡住
				if (Dungeon.hero.ready
						&& (Dungeon.hero.rooted || Dungeon.hero.paralysed > 0)) {
					Dungeon.hero.spendAndNext(1f);
					return;
				}
				walkRandom();
				return;
			}
		} else {
			noMovePos = Dungeon.hero.pos;
			noMoveTime = 0;
		}

		debugTimer += Game.elapsed;
		if (debugTimer > 2f) {
			debugTimer = 0;
			System.err.println("[DemoAI] ready=" + Dungeon.hero.ready + " cur=" + (Dungeon.hero.curAction != null) + " cd=" + actionCooldown + " pos=" + Dungeon.hero.pos + " t=" + Game.timeTotal);
		}
		actionCooldown -= Game.elapsed;
		// 等原版动作完成，别每帧覆盖 curAction；由渲染线程直接推进英雄动作
		if (Dungeon.hero.curAction != null) return;
		if (actionCooldown > 0) {
			// 演示世界不等玩家：AI 思考/冷却期间让英雄空过回合，
			// 这样 Actor 线程不会卡在英雄的“等待输入”上，其它单位能继续共同行动。
			if (!playerInControl && Dungeon.hero.ready) {
				worldTick += Game.elapsed;
				if (worldTick >= DEMO_WORLD_TICK) {
					worldTick = 0f;
					Dungeon.hero.spendAndNext(1f);
				}
			}
			return;
		}
		worldTick = 0f;
		if (!Dungeon.hero.ready) {
			readyWait += Game.elapsed;
			if (readyWait > 2f) {
				Dungeon.hero.ready();
				readyWait = 0;
			}
			return;
		}
		readyWait = 0;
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
		// 参考 Mob.java 的 AiState：玩家未接管时，英雄也用简单的状态机行动
		int heroPos = Dungeon.hero.pos;

		if (eventKind == EV_DEATH) {
			Mob mob = nearestMob(9999);
			if (mob != null && Math.abs(mob.pos - heroPos) == 1) {
				hitsTaken++;
				Dungeon.hero.sprite.flash();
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

		// WANDERING / HUNTING 状态机
		// 演示 AI 优先使用法杖攻击：有充能的法杖能打到敌人时先施法
		if (tryZapWand()) return;

		Mob threat = nearestMob(10);
		if (threat != null) {
			aiState = 1;
			if (Dungeon.level.adjacent(threat.pos, heroPos)) {
				GameScene.handleCell(threat.pos);
				actionCooldown = 0.55f;
				return;
			}
			int adj = adjacentCell(threat.pos);
			if (adj != -1) {
				walkToward(adj);
				return;
			}
		} else {
			aiState = 0;
		}
		walkRandom();
	}

	/** 挑选一根还有充能的法杖（优先充能最多的，充能相同则随机）。 */
	private Wand pickUsableWand() {
		Wand best = null;
		int bestCharges = -1;
		for (Wand wand : Dungeon.hero.belongings.getAllItems(Wand.class)) {
			if (wand == null || wand instanceof Wand.PlaceHolder) continue;
			// 注魂法杖会消耗使用者的生命，演示 AI 不使用
			if (wand instanceof WandOfTransfusion) continue;
			int charges = wand.curCharges;
			if (charges < wand.chargesPerCast()) continue;
			if (charges > bestCharges
					|| (charges == bestCharges && Random.Int(2) == 0)) {
				best = wand;
				bestCharges = charges;
			}
		}
		return best;
	}

	/**
	 * 演示 AI 优先使用法杖攻击：有充能的法杖、且视野内有能打中的敌人时施法。
	 *
	 * <p>用真实玩家的施法流程（法杖 ZAP + 格子选择）操作英雄，
	 * 这样动画、充能消耗、回合结算都和玩家手动施法完全一致。</p>
	 */
	private boolean tryZapWand() {
		if (Dungeon.hero == null || Dungeon.level == null) return false;
		if (!Dungeon.hero.ready || Dungeon.hero.curAction != null) return false;
		// 禁魔/沉默状态下无法施法，直接转普通攻击
		if (Dungeon.hero.buff(Silenced.class) != null) return false;
		if (Dungeon.hero.buff(MagicImmune.class) != null) return false;

		Wand wand = pickUsableWand();
		if (wand == null) return false;

		Mob target = findZapTarget(wand);
		if (target == null) return false;

		try {
			wand.execute(Dungeon.hero, Wand.AC_ZAP);
			GameScene.handleCell(target.pos);
		} catch (Throwable t) {
			if (DeviceCompat.isDebug()) t.printStackTrace();
		}

		if (!Dungeon.hero.ready) {
			// 施法已经开始并消耗行动时间，别再叠加普通攻击
			actionCooldown = 0.9f;
			return true;
		}

		// 施法没有真正开始（例如状态/充能导致 ZAP 失败），恢复默认点击并转普通攻击
		try {
			GameScene.ready();
		} catch (Throwable ignored) {
		}
		return false;
	}

	/** 找视野内、弹道能打中的最近敌人。 */
	private Mob findZapTarget(Wand wand) {
		Mob best = null;
		int bestDist = ZAP_RANGE + 1;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob == null || mob instanceof NPC || mob.pos < 0 || mob.HP <= 0) continue;
			if (mob.alignment != Char.Alignment.ENEMY) continue;
			if (!Dungeon.level.heroFOV[mob.pos]) continue;
			if (mob.isInvulnerable(Dungeon.hero.getClass())) continue;
			int dist = Dungeon.level.distance(Dungeon.hero.pos, mob.pos);
			if (dist > ZAP_RANGE || dist >= bestDist) continue;
			if (!canZapAt(wand, mob.pos)) continue;
			best = mob;
			bestDist = dist;
		}
		return best;
	}

	/** 法杖弹道被墙挡住时不浪费充能。 */
	private boolean canZapAt(Wand wand, int targetPos) {
		if (targetPos == Dungeon.hero.pos) return false;
		Ballistica bolt = new Ballistica(
				Dungeon.hero.pos, targetPos, wand.collisionProperties(targetPos));
		if (bolt.collisionPos == targetPos) return true;
		// 中间有敌人挡枪也可以打（会命中更近的那个敌人），但别误伤友方
		Char blocker = Actor.findChar(bolt.collisionPos);
		return blocker != null && blocker.alignment == Char.Alignment.ENEMY;
	}
	private void wakeNearbyMobs() {
		for (Mob m : Dungeon.level.mobs) {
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

	private void moveHero(int cell) {
		if (cell < 0 || cell >= Dungeon.level.map.length) return;
		if (!Dungeon.level.passable[cell]) return;
		int w = Dungeon.level.width();
		int fromX = Dungeon.hero.pos % w;
		int toX = cell % w;
		Dungeon.hero.pos = cell;
		if (Dungeon.hero.sprite != null) {
			Dungeon.hero.sprite.flipHorizontal = toX < fromX;
			stepFromX = Dungeon.hero.sprite.x;
			stepFromY = Dungeon.hero.sprite.y;
			stepToX = (cell % w) * 16f + (16 - Dungeon.hero.sprite.width) / 2f;
			stepToY = (cell / w + 1) * 16f - Dungeon.hero.sprite.height;
			stepAnimTime = 0;
			stepAnimDur = 0.28f;
			stepping = true;
			Dungeon.hero.sprite.run();
		}
		if (Dungeon.hero.sprite != null) Camera.main.panFollow(Dungeon.hero.sprite, 8f);
		Dungeon.observe();
		checkPickup();
		wakeNearbyMobs();
		stepCount++;
		actionCooldown = 0.6f;
	}

	private void attackChar(Mob target) {
		if (target == null || target.HP <= 0) return;
		if (!Dungeon.level.adjacent(target.pos, Dungeon.hero.pos)) return;
		if (Dungeon.hero.sprite != null) Dungeon.hero.sprite.attack(target.pos);
		Dungeon.hero.attack(target);
		actionCooldown = 0.5f;
	}
	private void walkToward(int target) {
		// 用游戏自带的 Dungeon.findStep 寻路
		int step = Dungeon.findStep(Dungeon.hero, target, Dungeon.level.passable, Dungeon.level.heroFOV, true);
		if (step != -1 && step != Dungeon.hero.pos) {
			GameScene.handleCell(step);
			actionCooldown = 0.05f;
		} else {
			walkRandom();
		}
	}
	private int adjacentCell(int target) {
		int w = Dungeon.level.width();
		int[] cand = {target - w, target + w, target - 1, target + 1};
		int best = -1;
		float bestD = Float.MAX_VALUE;
		for (int c : cand) {
			if (c < 0 || c >= Dungeon.level.map.length) continue;
			if (!Dungeon.level.passable[c]) continue;
			if (Actor.findChar(c) != null) continue;
			float d = Math.abs(c - Dungeon.hero.pos);
			if (d < bestD) {
				bestD = d;
				best = c;
			}
		}
		return best;
	}

	private void walkRandom() {
		// 用游戏自带的 Dungeon.findStep 寻路；目标保持不变，走到再换，避免来回踱步
		if (patrolTarget != -1) {
			if (Dungeon.hero.pos == patrolTarget) {
				patrolTarget = -1;
				actionCooldown = 1f;
				return;
			}
			int step = Dungeon.findStep(Dungeon.hero, patrolTarget, Dungeon.level.passable, Dungeon.level.heroFOV, true);
			if (step != -1 && step != Dungeon.hero.pos) {
				GameScene.handleCell(step);
				actionCooldown = 0.05f;
				return;
			}
			patrolTarget = -1;
		}

		int n = Dungeon.level.map.length;
		for (int tries = 0; tries < 40; tries++) {
			int c = Random.Int(n);
			if (!Dungeon.level.passable[c]) continue;
			int dist = Math.abs(c - Dungeon.hero.pos);
			if (dist < 6 || dist > 25) continue;
			int step = Dungeon.findStep(Dungeon.hero, c, Dungeon.level.passable, Dungeon.level.heroFOV, true);
			if (step != -1 && step != Dungeon.hero.pos) {
				patrolTarget = c;
				GameScene.handleCell(step);
				actionCooldown = 0.05f;
				return;
			}
		}

		// 视野受限时找不到远处目标，至少朝相邻的可走格走一步，避免演示英雄长时间站桩
		int heroPos = Dungeon.hero.pos;
		int w = Dungeon.level.width();
		int[] dirs = {heroPos - w, heroPos + w, heroPos - 1, heroPos + 1};
		int start = Random.Int(dirs.length);
		for (int i = 0; i < dirs.length; i++) {
			int c = dirs[(start + i) % dirs.length];
			if (c < 0 || c >= n) continue;
			// 左右方向不能跨行
			if (c == heroPos - 1 && heroPos % w == 0) continue;
			if (c == heroPos + 1 && heroPos % w == w - 1) continue;
			if (!Dungeon.level.passable[c]) continue;
			if (Actor.findChar(c) != null) continue;
			GameScene.handleCell(c);
			actionCooldown = 0.2f;
			return;
		}
		actionCooldown = 0.15f;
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
		Arrays.fill(prev, -2);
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
				if (Actor.findChar(nc) != null) continue;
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

		// 顶部状态栏（玩家长按接管后才显示）：血量/经验/等级/金币等，和游戏内一致
		float hudTop = 0;
		try {
			demoStatusPane = new StatusPane(SPDSettings.interfaceSize() > 0);
			demoStatusPane.camera = PixelScene.uiCamera;
			demoStatusPane.setRect(0, 0, w, 0);
			hud.add(demoStatusPane);
			hudTop = demoStatusPane.height();
		} catch (Throwable ignored) {
			demoStatusPane = null;
			hudTop = 0;
		}

		// 左上角竖排 1：背包按钮（toolbar.png 第一帧 btnInventory），点击打开 WndBag
		Image bag = new Image(Assets.Interfaces.TOOLBAR);
		bag.frame(bag.texture.uvRect(0, 0, 24, 26));
		IconButton bagBtn =
				new IconButton(bag) {
					@Override
					protected void onClick() {
						try {
							GameScene.show(WndBag.lastBag(null));
						} catch (Throwable ignored) {
						}
					}
				};
		bagBtn.setRect(2, hudTop + 2, 24, 26);
		hud.add(bagBtn);

		// 左上角竖排 2：睡觉按钮（toolbar.png 的 btnWait 帧）
		Image wait = new Image(Assets.Interfaces.TOOLBAR);
		wait.frame(wait.texture.uvRect(24, 0, 44, 26));
		IconButton waitBtn =
				new IconButton(wait) {
					@Override
					protected void onClick() {
						if (Dungeon.hero != null && Dungeon.hero.ready) {
							Dungeon.hero.rest(false);
						}
					}
				};
		waitBtn.setRect(2, hudTop + 30, 20, 26);
		hud.add(waitBtn);

		// 左上角竖排 3：搜索按钮（参考 Toolbar 的 btnSearch：点击/长按当场搜索）
		Image search = new Image(Assets.Interfaces.TOOLBAR);
		search.frame(search.texture.uvRect(44, 0, 64, 26));
		IconButton searchBtn =
				new IconButton(search) {
					@Override
					protected void onClick() {
						if (Dungeon.hero != null && Dungeon.hero.ready) {
							Dungeon.hero.search(true);
						}
					}

					@Override
					protected boolean onLongClick() {
						if (Dungeon.hero != null && Dungeon.hero.ready) {
							Dungeon.hero.search(true);
						}
						return true;
					}
				};
		searchBtn.setRect(2, hudTop + 58, 20, 26);
		hud.add(searchBtn);

		// 右侧：4 个快捷栏（紫色槽位 + 可点击使用物品）
		for (int i = 0; i < 4; i++) {
			Image slotBg = new Image(Assets.Interfaces.TOOLBAR);
			slotBg.frame(slotBg.texture.uvRect(64, 0, 86, 24));
			slotBg.x = w - slotBg.width() - 2;
			slotBg.y = hudTop + 2 + i * (slotBg.height() + 2);
			hud.add(slotBg);

			QuickSlotButton slot =
					new QuickSlotButton(i);
			slot.setRect(slotBg.x + 1, slotBg.y + 1, 20, 22);
			hud.add(slot);
		}

		// 顶部中间：直接返回 AI 接管（不必等待长时间不操作自动接管）
		try {
			StyledButton aiBtn = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
					Messages.get(TitleDemoScene.class, "aiTakeover"), 7) {
				@Override
				protected void onClick() {
					returnToAI();
				}
			};
			float aiBtnW = Math.min(w - 24, 110);
			aiBtn.setRect((w - aiBtnW) / 2f, hudTop + 2, aiBtnW, 18);
			hud.add(aiBtn);
		} catch (Throwable ignored) {
		}

		// 顶部提示：演示世界的记录不会存入真实游戏存档（持续闪烁）
		try {
			demoNotice = PixelScene.renderTextBlock(
					Messages.get(TitleDemoScene.class, "notice"), 6);
			demoNotice.hardlight(Window.TITLE_COLOR);
			demoNotice.maxWidth(Math.round(w - 20));
			demoNotice.setPos((w - demoNotice.width()) / 2f, hudTop + 26);
			hud.add(demoNotice);
		} catch (Throwable ignored) {
			demoNotice = null;
		}

		hud.visible = false;
	}

	/** 相机：未接管时沿 exit ↔ entrance 的闭环轨迹漂移（或巡查整层）；接管后允许玩家自由拖动查看。 */
	private void driftCamera(boolean playerInControl) {
		if (Dungeon.level == null || Dungeon.hero == null || Dungeon.hero.sprite == null) return;

		// 只在控制权切换时切换缩放：接管后玩家可以用滚轮自由缩放，AI 恢复时再切回演示缩放
		if (playerInControl != cameraFollowMode) {
			cameraFollowMode = playerInControl;
			if (playerInControl) {
				Camera.main.zoom(playerZoom);
				// 接管瞬间把镜头带回英雄；之后允许玩家拖动地图查看其他区域，
				// 英雄移动时由 HeroSprite 自动恢复跟随（和实际游戏一致）
				Camera.main.panFollow(Dungeon.hero.sprite, 8f);
			} else {
				Camera.main.zoom(demoZoom);
				// 视野大小变了，重新计算轨迹范围
				orbitReady = false;
			}
		}

		if (!playerInControl) {
			orbitCamera();
		}
	}

	/**
	 * 演示缩放：以玩家基准缩放为上限，楼层较大时适度拉远，
	 * 让画面比例适中、也更容易看到楼层的大部分区域。
	 */
	private float computeDemoZoom() {
		float levelW = Dungeon.level.width() * 16f;
		float levelH = Dungeon.level.height() * 16f;
		// 屏幕像素尺寸（相机视野世界尺寸 × zoom，zoom 变化时保持不变）
		float screenW = Camera.main.width * Camera.main.zoom;
		float screenH = Camera.main.height * Camera.main.zoom;
		// 目标视野至少覆盖楼层宽/高的一半多一点，方便镜头巡查楼层
		float fit = Math.min(
				screenW / (levelW * 0.35f),
				screenH / (levelH * 0.35f));
		return GameMath.gate(minZoom, Math.min(defaultZoom, fit), maxZoom);
	}

	/**
	 * 未接管时的相机漂移：以 exit/entrance 连线中点为圆心做椭圆闭环，
	 * θ=0 在 exit、θ=π 在 entrance，循环往复形成莫比乌斯环式的连续轨迹。
	 */
	private void orbitCamera() {
		if (!orbitReady) {
			initOrbit();
			if (!orbitReady) return;
		}

		orbitAngle += Game.elapsed * DEMO_ORBIT_SPEED;
		float cos = (float) Math.cos(orbitAngle);
		float sin = (float) Math.sin(orbitAngle);
		float localX = orbitRadiusX * cos;
		float localY = orbitRadiusY * sin;
		float worldX = orbitCenterX + localX * orbitDirCos - localY * orbitDirSin;
		float worldY = orbitCenterY + localX * orbitDirSin + localY * orbitDirCos;

		// 相机中心限制在关卡范围内，避免看到地图外的黑边
		float halfW = Camera.main.width / 2f;
		float halfH = Camera.main.height / 2f;
		float levelW = Dungeon.level.width() * 16f;
		float levelH = Dungeon.level.height() * 16f;
		worldX = Math.max(halfW, Math.min(Math.max(halfW, levelW - halfW), worldX));
		worldY = Math.max(halfH, Math.min(Math.max(halfH, levelH - halfH), worldY));

		orbitTarget.set(worldX, worldY);
		Camera.main.panTo(orbitTarget, 8f);
	}

	/** 用本层 exit 与 entrance 计算相机的闭环轨迹；入口出口太近时改为环绕整层巡查。 */
	private void initOrbit() {
		if (Dungeon.level == null) return;

		float levelW = Dungeon.level.width() * 16f;
		float levelH = Dungeon.level.height() * 16f;
		// 相机中心可以移动的半幅范围（楼层比视野小的方向为 0）
		float availX = Math.max(0f, (levelW - Camera.main.width) / 2f);
		float availY = Math.max(0f, (levelH - Camera.main.height) / 2f);
		float maxAvail = Math.max(availX, availY);

		int entrance = Dungeon.level.entrance();
		int exitCell = Dungeon.level.exit();
		boolean hasExits = entrance > 0 && exitCell > 0 && entrance != exitCell;

		float ax = 0f, ay = 0f, bx = 0f, by = 0f;
		float len = 0f;
		if (hasExits) {
			PointF a = DungeonTilemap.tileCenterToWorld(exitCell);
			PointF b = DungeonTilemap.tileCenterToWorld(entrance);
			ax = a.x; ay = a.y;
			bx = b.x; by = b.y;
			float dx0 = bx - ax;
			float dy0 = by - ay;
			len = (float) Math.sqrt(dx0 * dx0 + dy0 * dy0);
		}

		// 入口和出口太近（或缺失）时，exit↔entrance 轨迹只能扫一小块区域；
		// 这种情况改用环绕楼层中心的大环，保证相机能把整个楼层巡查一遍。
		boolean tourWholeFloor = !hasExits || len < 1f
				|| (maxAvail > 0f && len / 2f < maxAvail * 0.55f);

		if (!tourWholeFloor) {
			float dx = bx - ax;
			float dy = by - ay;
			orbitCenterX = (ax + bx) / 2f;
			orbitCenterY = (ay + by) / 2f;
			orbitRadiusX = len / 2f;
			orbitRadiusY = Math.min(orbitRadiusX * 0.6f,
					Math.max(availY * 0.95f, 24f));
			// 轨迹方向取 entrance→exit，这样 θ=0 时相机在 exit，θ 增大后先驶向 entrance
			orbitDirCos = -dx / len;
			orbitDirSin = -dy / len;
		} else {
			// 环绕整层：以楼层中心为圆心，半径取相机可移动范围的大环
			orbitCenterX = levelW / 2f;
			orbitCenterY = levelH / 2f;
			orbitRadiusX = availX * 0.95f;
			orbitRadiusY = availY * 0.95f;
			if (orbitRadiusX < 1f && orbitRadiusY < 1f) {
				// 整层都在视野内，相机不需要移动
				orbitRadiusX = 0f;
				orbitRadiusY = 0f;
			}
			orbitDirCos = 1f;
			orbitDirSin = 0f;
		}

		orbitAngle = 0f;
		orbitReady = true;
	}

	private void checkStairsHint() {
		if (stairsWarned) return;
		// 楼梯/传送点周围只弹提示，不移动角色
		for (LevelTransition lt
				: Dungeon.level.transitions) {
			if (Math.abs(lt.cell() - Dungeon.hero.pos) <= 1) {
				stairsWarned = true;
				try {
					// 参考 SewerLevel / ZeroLevel 的离场拦截：WndMessage，只有文字
					GameScene.show(new WndMessage(
							"欢迎游玩魔绫像素地牢，这里是演示世界，要真正体验请点击主菜单的「进入地牢」。"));
				} catch (Throwable ignored) {
				}
				return;
			}
		}
	}

	/** 玩家接管期间清空这一层所有怪物后，解锁隐藏成就（徽章资源后续补充）。 */
	private void checkClear() {
		if (clearAnnounced) return;
		// 0 层是安全小镇，本来就没有怪，不参与这个成就
		if (demoDepth == 0) return;
		// 必须是玩家接管后清掉的，而不是“一开始就空”
		if (!hadEnemies) return;
		for (Mob m : Dungeon.level.mobs) {
			if (m == null || m instanceof NPC) continue;
			if (m.alignment != Char.Alignment.ENEMY) continue;
			if (m.HP > 0) return;
		}
		clearAnnounced = true;
		try {
			PaswordBadges.DEMO_CLEAR();
		} catch (Throwable ignored) {
		}
	}

	/** 窗口尺寸变化后重建标题界面（不重建演示世界），让按钮字号和布局适配横竖屏。 */
	private void rebuildTitleUi() {
		if (titleUi != null) {
			titleUi.kill();
			titleUi = null;
		}
		if (hud != null) {
			hud.kill();
			hud = null;
		}
		titleBanner = null;
		titleTopButtons = null;
		demoStatusPane = null;
		demoNotice = null;
		buildTitleUi();
		buildHud();

		boolean control = Game.timeTotal - lastPlayerInput < 15f;
		if (titleUi != null) {
			titleUi.visible = true;
			titleUi.active = true;
		}
		if (titleBanner != null) {
			titleBanner.visible = !control;
			titleBanner.active = !control;
		}
		if (titleTopButtons != null) {
			titleTopButtons.visible = !control;
			titleTopButtons.active = !control;
		}
		if (hud != null) {
			hud.visible = control;
			hud.active = control;
		}
	}

	private void buildTitleUi() {
		titleUi = new Group();
		titleUi.camera = PixelScene.uiCamera;
		add(titleUi);

		// 标题 banner 单独成组：玩家接管后隐藏，底部按钮保留
		titleBanner = new Group();
		titleBanner.camera = PixelScene.uiCamera;
		titleUi.add(titleBanner);

		// 上方两行按钮：玩家接管后隐藏，只保留最下面一行按钮
		titleTopButtons = new Group();
		titleTopButtons.camera = PixelScene.uiCamera;
		titleUi.add(titleTopButtons);

		float w = PixelScene.uiCamera.width;
		float h = PixelScene.uiCamera.height;

		// 竖屏/手机横屏（高密度缩放下 uiCamera 高度较小）时按钮更窄，文字整体缩小一档
		boolean portrait = h > w;
		// 手机横屏在 7x 左右的 UI 缩放下，uiCamera 高度只有约 180，属于紧凑布局
		boolean compact = h < 200f;
		int playFont = (portrait || compact) ? 8 : 9;
		int rowFont = (portrait || compact) ? 7 : 8;
		int smallFont = (portrait || compact) ? 6 : 7;

		Image title = BannerSprites.get(BannerSprites.Type.PIXEL_DUNGEON);
		float scale = Math.min(1f, Math.min(w * 0.92f / title.width(),
				h * (compact ? 0.33f : 0.38f) / title.height()));
		title.scale.set(scale);
		title.x = (w - title.width()) / 2f;
		title.y = 12;



		// 左右两把剑：和 TitleScene 一样的旋转入场动画
		BannerSprites.Type swordType = BannerSprites.Type.SWORD;
		Image swordLeft = new Image(BannerSprites.get(swordType)) {
			private float preCurTime = 0;
			private float curTime = 0;

			@Override
			public void update() {
				super.update();
				origin.set(width / 2, height / 2);
				float time = 0.8f;
				x = -width + curTime / time * (PixelScene.uiCamera.width / 2f + width / 2f);
				angle = 90 - curTime / time * 225;
				float preTime = 0.6f;
				if (preCurTime < preTime) {
					preCurTime += Game.elapsed;
					return;
				}
				if (curTime < time) {
					curTime += Game.elapsed;
					// 不在标题 UI 上抖世界相机
				}
			}
		};
		swordLeft.center(title.center());
		titleBanner.add(swordLeft);

		Image swordRight = new Image(BannerSprites.get(swordType)) {
			private float preCurTime = 0;
			private float curTime = 0;

			@Override
			public void update() {
				super.update();
				origin.set(width / 2, height / 2);
				float time = 0.8f;
				x = PixelScene.uiCamera.width - curTime / time * (PixelScene.uiCamera.width / 2f + width / 2f);
				angle = 90 + curTime / time * 225;
				float preTime = 0.6f;
				if (preCurTime < preTime) {
					preCurTime += Game.elapsed;
					return;
				}
				if (curTime < time) curTime += Game.elapsed;
			}
		};
		swordRight.center(title.center());
		titleBanner.add(swordRight);

		// 剑在标题背后，标题压在最上层
		titleBanner.add(title);

		Flare flare = new Flare(7, 128) {
			private float time1 = 0;
			private float time2 = 0;
			private float time3 = 0;
			@Override
			public void update() {
				super.update();
				am = Math.max(0f, (float) Math.sin(time1 += Game.elapsed));
				if (time1 >= 1.5f * Math.PI) time1 = 0;
				rm = Math.max(0f, (float) Math.sin(time2 += Game.elapsed));
				if (time2 >= Math.E) time2 = 3;
				ra = Math.max(0f, (float) Math.sin(time3 += Game.elapsed));
				if (time3 >= Math.PI) time3 = 1;
			}
		};
		flare.color(Window.BLUE_COLOR, true).show(title, 0).angularSpeed = +27;
		titleBanner.add(flare);

		// 左右各一个火把
		Fireball torchLeft = new Fireball();
		torchLeft.setPos(title.x + 10, title.y + title.height() / 2f);
		titleBanner.add(torchLeft);

		Fireball torchRight = new Fireball();
		torchRight.setPos(title.x + title.width() - 10, title.y + title.height() / 2f);
		titleBanner.add(torchRight);

		final Chrome.Type GREY_TR = Chrome.Type.GREY_BUTTON_TR;
		final int BTN_HEIGHT = 24;
		final int MARGIN = 6;
		final int GAP = 4;

		StyledButton btnPlay = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "enter"), playFont) {
			@Override
			protected void onClick() {
				enterGame();
			}
			@Override
			public void update() {
				super.update();

				if(TitleScene.NightDay){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.CBLACK,
							0.1f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "dark"));
					icon(BadgeBanner.image(Badges.Badge.STORM.image));
				} else if (TitleScene.Reusable){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.CYELLOW,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "go"));
					icon(BadgeBanner.image(Badges.Badge.HAPPY_END.image));
				} else if(TitleScene.NTP_ERROR){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.GDX_COLOR,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "ntp"));
					icon(NetIcons.get(NetIcons.ALERT));
				} else if(TitleScene.NTP_NOINTER){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.WATA_COLOR,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
					text(Messages.get(TitleScene.class, "ntp_ns"));
					icon(NetIcons.get(NetIcons.ALERT));
				}
			}
		};
		btnPlay.icon(new Image(Icons.get(Icons.ENTER)));
		titleTopButtons.add(btnPlay);

		StyledButton btnMp = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "mp"), rowFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(MpLobbyScene.class);
			}
		};
		btnMp.icon(NetIcons.get(NetIcons.PLAYERS));
		titleTopButtons.add(btnMp);

		StyledButton btnRankings = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "rankings"), rowFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(RankingsScene.class);
			}
		};
		btnRankings.icon(new Image(Icons.get(Icons.RANKINGS)));
		titleTopButtons.add(btnRankings);

		StyledButton btnBadges = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "badges"), rowFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(JournalScene.class);
			}

			@Override
			protected boolean onLongClick() {
				Badges.silentValidateHDEX();
				ShatteredPixelDungeon.switchNoFade(PassWordBadgesScene.class);
				return super.onLongClick();
			}
		};
		btnBadges.icon(new Image(Icons.get(Icons.CATALOG)));
		titleTopButtons.add(btnBadges);

		StyledButton btnSettings = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "settings"), smallFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.scene().add(new WndSettings());
			}
		};
		btnSettings.icon(new Image(Icons.get(Icons.PREFS)));
		titleUi.add(btnSettings);

		StyledButton btnSaves = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "saves"), rowFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(BackupSaveScene.class);
			}
		};
		btnSaves.icon(NetIcons.get(NetIcons.NEWS));
		titleTopButtons.add(btnSaves);

		// 只有图标的按钮（参考老界面的 ErrorsButton）：错误日志
		TitleScene.ErrorsButton btnErrors = new TitleScene.ErrorsButton();
		titleTopButtons.add(btnErrors);

		// 只有图标的按钮：致谢
		IconButton btnThanks = new IconButton(Icons.THANKS.get()) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(ThanksScene.class);
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(TitleScene.class, "support"));
			}
		};
		titleTopButtons.add(btnThanks);

		btnRankings.textBelowIcon = true;
		btnBadges.textBelowIcon = true;
		btnSettings.textBelowIcon = true;
		btnSaves.textBelowIcon = true;

		// 新增一行次要入口（参考旧 TitleScene 的按钮元素），减轻「更多」弹窗的拥挤
		StyledButton btnNews = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "news2"), smallFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(NewsScene.class);
			}
			int unreadCount = -1;

			@Override
			public void update() {
				super.update();

				if (unreadCount == -1 && News.articlesAvailable()){
					long lastRead = SPDSettings.newsLastRead();
					if (lastRead == 0){
						if (News.articles().get(0) != null) {
							SPDSettings.newsLastRead(News.articles().get(0).date.getTime());
						}
					} else {
						unreadCount = News.unreadArticles(new Date(SPDSettings.newsLastRead()));
						if (unreadCount > 0) {
							unreadCount = Math.min(unreadCount, 9);
							text(text() + "(" + unreadCount + ")");
						}
					}
				}

				if (unreadCount > 0){
					textColor(ColorMath.interpolate( 0xFFFFFF, Window.TITLE_COLOR,
							0.5f + (float)Math.sin(Game.timeTotal*5)/2f));
				}
			}
		};
		btnNews.icon(new Image(Icons.get(Icons.NEWS)));
		titleUi.add(btnNews);
		if (SPDSettings.news()) News.checkForNews();

		StyledButton btnSeed = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "seed"), rowFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(SeedFinderScene.class);
			}
		};
		btnSeed.icon(new Image(NetIcons.get(NetIcons.CHAT)));
		titleTopButtons.add(btnSeed);

		StyledButton btnTexture = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "texture"), smallFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(TexturePackScene.class);
			}
		};
		btnTexture.icon(new Image(Icons.get(Icons.DISPLAY)));
		titleUi.add(btnTexture);

		StyledButton btnChanges = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "changes"), smallFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(ChangesScene.class);
			}
		};
		btnChanges.icon(new Image(Icons.get(Icons.CHANGES)));
		titleUi.add(btnChanges);

		StyledButton btnAbout = new StyledButton(GREY_TR, Messages.get(TitleScene.class, "about"), smallFont) {
			@Override
			protected void onClick() {
				ShatteredPixelDungeon.switchNoFade(AboutSelectScene.class);
			}
		};
		btnAbout.icon(new Image(Icons.get(Icons.SHPX)));
		titleUi.add(btnAbout);

		btnNews.textBelowIcon = true;
		btnSeed.textBelowIcon = true;
		btnTexture.textBelowIcon = true;
		btnChanges.textBelowIcon = true;
		btnAbout.textBelowIcon = true;

		// 第二/三行按钮是“图标在上、文字在下”，高度必须容纳 图标16 + 间距2 + 文字行高
		float smallH = 28f;
		float smallGap = portrait ? 8f : (compact ? 4f : 6f);
		float btnH = portrait ? 26f : (compact ? 20f : BTN_HEIGHT);
		float bottomMargin = compact ? 18f : 24f;
		float iconSize = 18f;
		float iconGap = 2f;
		// 底部留出图标按钮的位置；从底部往上排：最底行 5 个文字按钮，上一行 4 个常用入口，第一行 进入地牢/联机
		float newRowY = h - bottomMargin - smallH;
		float rowY = newRowY - smallH - smallGap;
		float playY = rowY - smallGap - btnH;

		float rowW = w - MARGIN * 2;
		// 第一行：进入地牢 / 联机 各占一半
		float playW = (rowW - GAP) / 2f;
		btnPlay.setRect(MARGIN, playY, playW, btnH);
		btnMp.setRect(MARGIN + playW + GAP, playY, playW, btnH);

		// 第二行：排行榜/日志/设置/存档（4 个，间距更宽松）
		float sw = (rowW - 3 * 3) / 4f;
		btnRankings.setRect(MARGIN, rowY, sw, smallH);
		btnBadges.setRect(MARGIN + (sw + 3), rowY, sw, smallH);
		btnSeed.setRect(MARGIN + (sw + 3) * 2, rowY, sw, smallH);
		btnSaves.setRect(MARGIN + (sw + 3) * 3, rowY, sw, smallH);

		// 第三行：新闻/查种/材质包/改动/关于（5 个）
		float sw2 = (rowW - 4 * 3) / 5f;
		btnNews.setRect(MARGIN, newRowY, sw2, smallH);
		btnSettings.setRect(MARGIN + (sw2 + 3), newRowY, sw2, smallH);
		btnTexture.setRect(MARGIN + (sw2 + 3) * 2, newRowY, sw2, smallH);
		btnChanges.setRect(MARGIN + (sw2 + 3) * 3, newRowY, sw2, smallH);
		btnAbout.setRect(MARGIN + (sw2 + 3) * 4, newRowY, sw2, smallH);

		// 底行右侧的图标按钮占位在版本号左侧，见下方布局

		BitmapText seedLabel = new BitmapText("SEED", PixelScene.pixelFont);
		seedLabel.measure();
		seedLabel.alpha(0.45f);
		seedLabel.x = 4;
		seedLabel.y = h - seedLabel.height() - 2;
		titleUi.add(seedLabel);

		BitmapText seedCode = new BitmapText(DemoSeed.CODE, PixelScene.pixelFont);
		seedCode.measure();
		seedCode.alpha(0.45f);
		seedCode.x = seedLabel.x + seedLabel.width() + 4;
		seedCode.y = seedLabel.y;
		titleUi.add(seedCode);

		BitmapText version = new BitmapText("v" + Game.version,
				PixelScene.pixelFont);
		version.measure();
		version.alpha(0.4f);
		version.x = w - version.width() - 4;
		version.y = h - version.height() - 2;
		titleUi.add(version);

		// 错误日志 / 致谢：只有图标，放在版本号左边
		float iconY = h - iconSize - 2f;
		float iconX2 = version.x - 16f - iconSize;
		float iconX1 = iconX2 - iconGap - iconSize;
		btnErrors.setRect(iconX1, iconY, iconSize, iconSize);
		btnThanks.setRect(iconX2, iconY, iconSize, iconSize);

		EndButton exit = new EndButton();
		exit.setPos(w - exit.width(), 0);
		titleUi.add(exit);
	}
}
