/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.CHAMPION_ENEMIES;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.CS;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.SBSG;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
import static com.shatteredpixel.shatteredpixeldungeon.Statistics.lanterfireactive;
import static com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping.discover;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.PaswordBadges;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DailyTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessAnmy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessGoRead;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessGoodSTR;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessMixShiled;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessMobDied;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ClearBleesdGoodBuff.BlessNoMoney;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSayCursed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSayKill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSayMoneyMore;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSayNoSTR;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSaySlowy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicGirlDebuff.MagicGirlSayTimeLast;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.status.BlessAWP;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.status.SliceDeadBless;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.hollow.minigame.GhostTemplate;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PinkLingSprite;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Slyl;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.fiveyears.BzmdrNewYears;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.rare.SpawnEvil;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.LevelTeleporter;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.MobPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.plot.DragonBluePlot;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.IconFloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Ripple;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MIME;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.UnlessFlower;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.hollow.PacManQuest;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfSun;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.AncientMysteryCityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.DwarfGeneralBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForestPoisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LaveCavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.YogGodHardBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.CerDogBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.MorpheusBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.TheatreLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minilevels.MiniBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.nosync.ForestHardBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.nosync.SkyGooBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.spical.GalaxyKeyBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.AbyssBzmdrBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.PalePalaceBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.demo.TitleDemoScene;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyUtils;
import com.shatteredpixel.shatteredpixeldungeon.services.multiplayer.MultiplayerImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.news.News;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DiscardedItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MiniGhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonWallsTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.FogOfWar;
import com.shatteredpixel.shatteredpixeldungeon.tiles.GridTileMap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.RaisedTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.WallBlockingTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Banner;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.CharHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.LootIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ManaPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.MenuPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.NewsTicker;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ResumeIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScoreBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toast;
import com.shatteredpixel.shatteredpixeldungeon.ui.ToobarV;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndDialog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoCell;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoPlant;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoTrap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndLeaderboard;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRestart;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.watabou.glwrap.Blending;
import com.watabou.input.ControllerHandler;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

public class GameScene extends PixelScene {
	public static boolean logActorThread;

	/** 标题演示模式：不播放关卡/Boss 音乐，由 TitleDemoScene 统一播放 THEME。 */
	public static boolean demoMode = false;

	/** 标题演示模式：玩家介入前，演示 AI 操控的英雄免疫所有 Buff。 */
	public static boolean demoBuffImmune = false;

	/** 标题演示模式：玩家介入前，演示世界里所有怪物互相敌对（会自相残杀）。 */
	public static boolean demoAllHostile = false;

	/** 标题演示模式：AI 操控期间锁定玩家对相机的拖动/缩放输入。 */
	public static boolean demoCameraLocked = false;

	/** 标题演示：玩家当前是否正在接管试玩（换层/跳楼等入口用）。 */
	public static boolean demoPlayerInControl = false;

	/**
	 * 标题演示：请求演示场景加载指定深度/分支的层。
	 * 整个试玩过程都留在演示场景中重新生成关卡，不进入真实游戏流程、不写真实存档。
	 */
	public static void requestDemoLevel(int depth, int branch) {
		TitleDemoScene.requestLevel(depth, branch, true);
	}

	public static boolean tagDisappeared = false;
	public static boolean updateTags = false;

	//ensures that mob sprites are drawn from top to bottom, in case of overlap
	public static void sortMobSprites(){
		if (scene != null){
			synchronized (scene) {
				scene.mobs.sort((a, b) -> {
					//elements that aren't visual go to the end of the list
					if (a instanceof Visual && b instanceof Visual) {
						return (int) Math.signum((((Visual) a).y + ((Visual) a).height())
								- (((Visual) b).y + ((Visual) b).height()));
					} else if (a instanceof Visual){
						return -1;
					} else if (b instanceof Visual){
						return 1;
					} else {
						return 0;
					}
				});
			}
		}
	}

	public static void updateAvatar(){
		if (scene != null && scene.status != null) scene.status.updateAvatar();
	}

	public static void rebuildHeroSprite(){
		if (scene != null) scene.doRebuildHeroSprite();
	}

	private void doRebuildHeroSprite(){
		if (hero != null) {
			mobs.remove( hero );
			hero.killAndErase();
			hero = null;
		}

		hero = HeroSkins.createSprite( Dungeon.hero );
		hero.place( Dungeon.hero.pos );
		hero.updateArmor();
		mobs.add( hero );
	}

	private void tell(String text) {
		Game.runOnRenderThread(new Callback() {
								   @Override
								   public void call() {
									   GameScene.show(new WndQuest(new Slyl(), text));
								   }
							   }
		);
	}

	public static void endIntro(){
		if (scene != null){
			SPDSettings.intro(false);
			scene.add(new Tweener(scene, 2f){
				@Override
				protected void updateValues(float progress) {
					if (progress <= 0.5f) {
						scene.status.alpha(2*progress);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.visible = scene.toolbar.active = false;
						if (scene.inventory != null) scene.inventory.visible = scene.inventory.active = false;
					} else {
						scene.status.alpha(1f);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.alpha((progress - 0.5f)*2);
						scene.toolbar.visible = scene.toolbar.active = true;
						if (scene.inventory != null){
							scene.inventory.visible = scene.inventory.active = true;
							scene.inventory.alpha((progress - 0.5f)*2);
						}
					}
				}
			});
			GameLog.wipe();
			if (SPDSettings.interfaceSize() == 0){
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_mobile"));
			} else {
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_desktop"));
			}
			Dungeon.observe();
			int length = Dungeon.level.length();
			int[] map = Dungeon.level.map;
			boolean[] mapped = Dungeon.level.mapped;
			boolean[] discoverable = Dungeon.level.discoverable;
			for (int i=0; i < length; i++) {

				int terr = map[i];

				if (discoverable[i]) {

					mapped[i] = true;
					if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {

						Dungeon.level.discover( i );

						if (Dungeon.level.heroFOV[i]) {
							GameScene.discoverTile( i, terr );
							discover( i );
						}
					}
				}
			}
			SpellSprite.show( Dungeon.hero, SpellSprite.MAP );
			GameScene.updateFog();
			//clear hidden doors, it's floor 1 so there are only the entrance ones
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (Dungeon.level.map[i] == Terrain.SECRET_DOOR){
					Dungeon.level.discover(i);
					discoverTile(i, Terrain.SECRET_DOOR);
				}
			}
		}
	}

	public static GameScene scene;

	private SkinnedBlock water;
	private DungeonTerrainTilemap tiles;
	private GridTileMap visualGrid;
	private TerrainFeaturesTilemap terrainFeatures;
	private RaisedTerrainTilemap raisedTerrain;
	private DungeonWallsTilemap walls;
	private WallBlockingTilemap wallBlocking;
	private FogOfWar fog;
	private HeroSprite hero;

	private MenuPane menu;
	private StatusPane status;
	private ManaPane manaPane;

	private BossHealthBar boss;

	private ScoreBar scoreBar;


	private GameLog log;

	private static CellSelector cellSelector;

	private Group terrain;
	private Group customTiles;
	private Group levelVisuals;
	private Group customWalls;
	private Group ripples;
	private Group plants;
	private Group traps;
	private Group heaps;
	private Group mobs;
	private Group floorEmitters;
	private Group emitters;
	private Group effects;
	private Group gases;
	private Group spells;
	private Group statuses;
	private Group emoicons;
	private Group overFogEffects;
	private Group healthIndicators;

	private InventoryPane inventory;
	private static boolean invVisible = true;

	private ToobarV toolbar;
	private Toolbar toolbarv1;
	private Toast prompt;

	private AttackIndicator attack;
	private LootIndicator loot;
	private ActionIndicator action;
	private ResumeIndicator resume;
	/** 观战隐藏 HUD 前的可见性快照（退出时按原状态恢复，避免强行显示 Boss 血条等）。 */
	private final java.util.IdentityHashMap<com.watabou.noosa.Gizmo, Boolean>
			spectatorHudPrev = new java.util.IdentityHashMap<>();
	private final java.util.IdentityHashMap<com.watabou.noosa.Gizmo, Boolean>
			spectatorHudActivePrev = new java.util.IdentityHashMap<>();

	/**
	 * 私有方法，用于初始化游戏场景状态
	 * 该方法将inGameScene标志设置为true，表示当前处于游戏场景中
	 */

	{
		inGameScene = true;
	}

	// 死亡界面（横幅 + 观战/菜单/死因按钮）的引用，供进入观战/复活时收起。
	private static Banner gameOverBanner;
	private static StyledButton gameOverPrimary;
	private static StyledButton gameOverMenu;
	private static StyledButton gameOverInfo;
	private static boolean gameOverUiShown = false;

	/** 收起死亡界面（进入观战、复活成功或重建场景时调用）。 */
	public static void hideGameOverUi() {
		gameOverUiShown = false;
		if (gameOverBanner != null) {
			gameOverBanner.killAndErase();
			gameOverBanner = null;
		}
		if (gameOverPrimary != null) {
			gameOverPrimary.killAndErase();
			gameOverPrimary = null;
		}
		if (gameOverMenu != null) {
			gameOverMenu.killAndErase();
			gameOverMenu = null;
		}
		if (gameOverInfo != null) {
			gameOverInfo.killAndErase();
			gameOverInfo = null;
		}
	}

	public static void gameOver() {
		// 标题演示：不允许出现 Game Over 界面，改为重置到下一张演示地图
		if (demoMode && scene instanceof TitleDemoScene) {
			TitleDemoScene.onDemoPlayerDeath();
			return;
		}
		// 防止 create()/死亡回调/退出观战重复叠加死亡界面。
		if (gameOverUiShown) {
			if (gameOverBanner != null && gameOverBanner.parent != null) return;
			hideGameOverUi();
		}
		gameOverUiShown = true;
		// 标题演示：不允许出现 Game Over 界面，改为重置到下一张演示地图
		if (demoMode && scene instanceof TitleDemoScene) {
			TitleDemoScene.onDemoPlayerDeath();
			return;
		}

		Banner gameOver = gameOverBanner = new Banner( BannerSprites.get( BannerSprites.Type.GAME_OVER ) );
		gameOver.show( 0x000000, 2f );
		scene.showBanner( gameOver );

		// Daily runs must not offer the "new game / restart simulator" path.
		// 联机模式：不打开人生模拟器/新存档；改为在同一存档第 0 层以新英雄重生。
		final boolean multiplayer = Mp.get().isInRoom();
		StyledButton restart = null;
		restart = new StyledButton(Chrome.Type.GREY_BUTTON_TR,
				multiplayer ? Messages.get(Mp.class, "spectate")
						: Messages.get(StartScene.class, "new"), 9){
			@Override
			protected void onClick() {
				if (Dungeon.daily) {
					if (Dungeon.dailyReplay) {
						// 再次挑战（成绩不进排行榜）：按普通结束回主界面
						ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
					} else {
						// 首次挑战：直接打开当天的在线每日排行榜
						String date = Dungeon.customSeedText;
						DailyRankingsScene.date = date == null || date.isEmpty()
								? DailyUtils.todayUtc() : date;
						DailyRankingsScene.replayMode = false;
						ShatteredPixelDungeon.switchNoFade(DailyRankingsScene.class);
					}
					return;
				}
				if (multiplayer) {
					// 联机死亡：不再“重生”（会崩溃），改为进入死亡观战；
					// 观战里的“退出观战”会回到这个死亡界面。
					GameScene.hideGameOverUi();
					if (!Mp.get().spectateAfterDeath()) {
						GameScene.show(new WndMessage(
								Messages.get(Mp.class, "spectate_no_target")));
						GameScene.gameOver();
					}
					return;
				}
				GameScene.show(new WndRestart());
			}

			@Override
			public void update() {
				alpha(gameOver.am);
				super.update();
			}
		};
		restart.icon(Icons.get(Icons.ENTER));
		restart.alpha(0);
		restart.camera = uiCamera;
		restart.setSize(Math.max(80, restart.reqWidth()), 20);
		restart.setPos(
				align(uiCamera, (restart.camera.width - restart.width()) / 2),
				align(uiCamera, (restart.camera.height - restart.height()) / 2 + restart.height()/2 + 16)
		);
		if (Dungeon.daily) {
			restart.active = true;   // 狩猎结束现在是可点击按钮
			restart.icon(new PinkLingSprite());
			restart.alpha(0.8f);
			restart.text(Messages.get(WndLeaderboard.class, "daily_end"));
		}
		gameOverPrimary = restart;
		scene.add(restart);


		StyledButton menu = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(WndKeyBindings.class, "menu"), 9){
			@Override
			protected void onClick() {
				GameScene.show(new WndGame());
			}

			@Override
			public void update() {
				alpha(gameOver.am);
				super.update();
			}
		};
		menu.icon(Icons.get(Icons.PREFS));
		menu.alpha(0);
		menu.camera = uiCamera;
		menu.setSize(Math.max(80, menu.reqWidth()), 20);
		menu.setPos(
				align(uiCamera, (menu.camera.width - menu.width()) / 2),
				restart != null
						? restart.bottom() + 10
						: align(uiCamera, (menu.camera.height - menu.height()) / 2 + menu.height()/2 + 16)
		);
		gameOverMenu = menu;
		scene.add(menu);

		// 祭坛死亡流程：死亡界面底部直接显示“队友还可以复活你”，
		// 其他死亡仍显示随机死亡提示。
		String infoText;
		if (multiplayer && Mp.get().isAltarDeathFlowActive()) {
			infoText = Messages.get(Mp.class, "altar_dont_give_up");
		} else {
			String[] diedHints = {
					Messages.get(GameScene.class, "died_1"),
					Messages.get(GameScene.class, "died_2"),
					Messages.get(GameScene.class, "died_3"),
					Messages.get(GameScene.class, "died_4"),
					Messages.get(GameScene.class, "died_5"),
			};
			infoText = diedHints[Random.Int(diedHints.length)];
		}
		StyledButton info = new StyledButton(Chrome.Type.SCROLL, infoText, 5){
			@Override
			protected void onClick() {
				//GameScene.show(new WndGame());
			}

			@Override
			public void update() {
				alpha(gameOver.am);
				super.update();
			}
		};
		info.alpha(0);
		info.camera = uiCamera;
		info.setSize(Math.max(125, info.reqWidth()), 40);
		info.setPos(
				align(uiCamera, (info.camera.width - info.width()) / 2),
				restart.bottom() - 120
		);
		gameOverInfo = info;
		scene.add(info);
	}

	public void destroy() {

		//tell the actor thread to finish, then wait for it to complete any actions it may be doing.
		if (!DeviceCompat.isWeb()) {
			// 演示场景（换层/返回主界面）不阻塞渲染线程等待 Actor 线程，
			// 否则手机上会出现明显卡顿；Actor 线程已收到 interrupt，会自行退出。
			int waitMs = (this instanceof TitleDemoScene) ? 100 : 4500;
			if (!waitForActorThread(waitMs, true)) {
				// 手机端线程调度/长动作可能让等待超时。销毁场景不应因此直接崩溃，
				// 记录堆栈后继续清理；Actor 线程已在 endActorThread() 收到中断，稍后会自行退出。
				Throwable t = new Throwable();
				t.setStackTrace(actorThread.getStackTrace());
				System.out.println("[GameScene] timeout waiting for actor thread:\n" + t);
			}
		}

		Emitter.freezeEmitters = false;

		scene = null;
		Badges.saveGlobal();
		Journal.saveGlobal();
		PaswordBadges.saveGlobal();
		super.destroy();
	}

	public static void endActorThread(){
		if (actorThread != null && actorThread.isAlive()){
			Actor.keepActorThreadAlive = false;
			actorThread.interrupt();
		}
	}

	public boolean waitForActorThread(int msToWait, boolean interrupt){
		if (actorThread == null || !actorThread.isAlive()) {
			return true;
		}
		synchronized (actorThread) {
			if (interrupt) actorThread.interrupt();
			try {
				actorThread.wait(msToWait);
			} catch (InterruptedException e) {
				ShatteredPixelDungeon.reportException(e);
			}
			return !Actor.processing();
		}
	}

	@Override
	public synchronized void onPause() {
		MultiplayerImpl.getService().onGamePause();   // 联机：保存访客英雄
		try {
			Dungeon.saveAll();
			Badges.saveGlobal();
			PaswordBadges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	private static Thread actorThread;

	//sometimes UI changes can be prompted by the actor thread.
	// We queue any removed element destruction, rather than destroying them in the actor thread.
	private ArrayList<Gizmo> toDestroy = new ArrayList<>();

	//the actor thread processes at a maximum of 60 times a second
	//this caps the speed of resting for higher refresh rate displays
	private float notifyDelay = 1/60f;

	public static boolean updateItemDisplays = false;

	@Override
	public synchronized void update() {
		MultiplayerImpl.getService().tick(this);      // 联机：位置/聊天/回标题检测
		lastOffset = null;

		//TODO 临时更换素材策略 应用于吃豆人
		if(Dungeon.hero != null){
			if (Dungeon.hero.buff(PacManQuest.AntiAttack.class) != null) {
				for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
					if (mob instanceof GhostTemplate) {
						if (mob.sprite != null){
							if(!((GhostTemplate) mob).active) {
								((MiniGhostSprite)mob.sprite).crumple();
								((GhostTemplate) mob).active = true;
							}
						}
					}
				}
			}
		}

		if (updateTags){
			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			layoutTags();

		} else if (tagAttack != attack.active ||
				tagLoot != loot.visible ||
				tagAction != action.visible ||
				tagResume != resume.visible) {

			boolean tagAppearing = (attack.active && !tagAttack) ||
					(loot.visible && !tagLoot) ||
					(action.visible && !tagAction) ||
					(resume.visible && !tagResume);

			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			//if a new tag appears, re-layout tags immediately
			//otherwise, wait until the hero acts, so as to not suddenly change their position
			if (tagAppearing)   layoutTags();
			else                tagDisappeared = true;

		}

		if (logActorThread){
			if (actorThread != null){
				logActorThread = false;
				String s = "";
				for (StackTraceElement t:
						actorThread.getStackTrace()){
					s += "\n";
					s += t.toString();
				}
				Class<? extends Actor> cl =
						Actor.getCurrentActorClass();
				String msg = "Actor therad dump was requested.\n\n" +
						"Seed:" + Dungeon.seed +
						"\n\ndepth:" + Dungeon.depth +
						"\n\nchallenges:" + Dungeon.challenges +
						"\n\ncurrent actor:" + cl +
						"\n\ntrace:" + s;
				Gdx.app.getClipboard().setContents(msg);
				ShatteredPixelDungeon.reportException(new RuntimeException(msg)
				);
				add(new WndMessage(Messages.get(this,"copied")));
			}
		}

		if (updateItemDisplays){
			updateItemDisplays = false;
			QuickSlotButton.refresh();
			InventoryPane.refresh();
		}

		if (Dungeon.hero == null || scene == null) {
			return;
		}

		super.update();

		if (notifyDelay > 0) notifyDelay -= Game.elapsed;

		if (!Emitter.freezeEmitters) water.offset( 0, -5 * Game.elapsed );

		// 联合对抗房主死亡：暗影复活流程期间也要继续驱动 Actor 线程，
		// 否则房主死亡会让全队的本层世界停在 Actor 线程的 wait() 上。
		if (!Actor.processing() && (Dungeon.hero.isAlive()
				|| Mp.get().shouldKeepLocalWorldRunningWhileDead())) {
			if (actorThread == null || !actorThread.isAlive()) {
				actorThread = new Thread() {
					@Override
					public void run() {
						Actor.process();
					}
				};

				//if cpu cores are limited, game should prefer drawing the current frame
				if (Runtime.getRuntime().availableProcessors() == 1) {
					actorThread.setPriority(Thread.NORM_PRIORITY - 1);
				}
				actorThread.setName("SHPD Actor Thread");
				Thread.currentThread().setName("SHPD Render Thread");
				Actor.keepActorThreadAlive = true;
				actorThread.start();
			} else if (notifyDelay <= 0f) {
				notifyDelay += 1/60f;
				synchronized (actorThread) {
					actorThread.notify();
				}
			}

		}

		if (Dungeon.hero.ready && Dungeon.hero.paralysed == 0) {
			log.newLine();
		}

		if (tagAttack != attack.active ||
				tagLoot != loot.visible ||
				tagAction != action.visible ||
				tagResume != resume.visible) {

			//we only want to change the layout when new tags pop in, not when existing ones leave.
			boolean tagAppearing = (attack.active && !tagAttack) ||
					(loot.visible && !tagLoot) ||
					(action.visible && !tagAction) ||
					(resume.visible && !tagResume);

			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;

			if (tagAppearing) layoutTags();
		}

		// 联机共享回合里 hero.ready 可能长时间为 false（等待别人行动）。
		// 不关闭整个 CellSelector：select() 仍会检查 hero.ready 拦截点击，
		// 但地图拖动/缩放可以继续使用（否则等待时视角拖不动）。
		cellSelector.enable(true);

		for (Gizmo g : toDestroy){
			g.destroy();
		}
		toDestroy.clear();
	}

	private static Point lastOffset = null;

	@Override
	public synchronized Gizmo erase (Gizmo g) {
		Gizmo result = super.erase(g);
		if (result instanceof Window){
			lastOffset = ((Window) result).getOffset();
		}
		return result;
	}

	private boolean tagAttack    = false;
	private boolean tagLoot      = false;
	private boolean tagAction    = false;
	private boolean tagResume    = false;

	public static void layoutTags() {

		if (scene == null) return;

		//move the camera center up a bit if we're on full UI and it is taking up lots of space
		if (scene.inventory != null && scene.inventory.visible
				&& (uiCamera.width < 460 && uiCamera.height < 300)){
			Camera.main.setCenterOffset(0, Math.min(300-uiCamera.height, 460-uiCamera.width) / Camera.main.zoom);
		} else {
			Camera.main.setCenterOffset(0, 0);
		}
		//Camera.main.panTo(Dungeon.hero.sprite.center(), 5f);

		//primarily for phones displays with notches
		//TODO Android never draws into notch atm, perhaps allow it for center notches?
		RectF insets = DeviceCompat.getSafeInsets();
		insets = insets.scale(1f / uiCamera.zoom);

		boolean tagsOnLeft = SPDSettings.flipTags();
		float tagWidth = Tag.SIZE + (tagsOnLeft ? insets.left : insets.right);
		float tagLeft = tagsOnLeft ? 0 : uiCamera.width - tagWidth;

		float invWidth = (scene.inventory != null && scene.inventory.visible) ? scene.inventory.width() : 0;

		float y = SPDSettings.interfaceSize() == 0 ? SPDSettings.quickSwapper()? scene.toolbarv1.top()-2:
				scene.toolbar.top()-2 :
				scene.status.top()-2;
		if (tagsOnLeft) {
			scene.log.setRect(tagWidth, y, uiCamera.width - tagWidth - insets.right - invWidth, 0);
		} else if (invWidth > 0) {
			scene.log.setRect(insets.left, y, uiCamera.width - invWidth, 0);
		} else {
			scene.log.setRect(insets.left, y, uiCamera.width - tagWidth - insets.left, 0);
		}

		float pos = SPDSettings.quickSwapper()?scene.toolbarv1.top():scene.toolbar.top();
		if (tagsOnLeft && SPDSettings.interfaceSize() > 0){
			pos = scene.status.top();
		}

		if (scene.tagAttack){
			scene.attack.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.attack.flip(tagsOnLeft);
			pos = scene.attack.top();
		}

		if (scene.tagLoot) {
			scene.loot.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.loot.flip(tagsOnLeft);
			pos = scene.loot.top();
		}

		if (scene.tagAction) {
			scene.action.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.action.flip(tagsOnLeft);
			pos = scene.action.top();
		}

		if (scene.tagResume) {
			scene.resume.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.resume.flip(tagsOnLeft);
		}
	}

	@Override
	protected void onBackPressed() {
		if (!cancel()) {
			add( new WndGame() );
		}
	}

	public void addCustomTile( CustomTilemap visual){
		customTiles.add( visual.create() );
	}

	public void addCustomWall( CustomTilemap visual){
		customWalls.add( visual.create() );
	}

	private void addHeapSprite( Heap heap ) {
		ItemSprite sprite = heap.sprite = (ItemSprite)heaps.recycle( ItemSprite.class );
		sprite.revive();
		sprite.link( heap );
		heaps.add( sprite );
	}

	private void addDiscardedSprite( Heap heap ) {
		heap.sprite = (DiscardedItemSprite)heaps.recycle( DiscardedItemSprite.class );
		heap.sprite.revive();
		heap.sprite.link( heap );
		heaps.add( heap.sprite );
	}

	private void addPlantSprite( Plant plant ) {

	}

	private void addTrapSprite( Trap trap ) {

	}

	private void addBlobSprite( final Blob gas ) {
		if (gas.emitter == null) {
			gases.add( new BlobEmitter( gas ) );
		}
	}

	private void addMobSprite( Mob mob ) {
		CharSprite sprite = mob.sprite();
		sprite.visible = Dungeon.level.heroFOV[mob.pos];
		mobs.add( sprite );
		sprite.link( mob );
	}

	/**
	 * 联机远端玩家幽灵：放入世界层（本地英雄同一层），
	 * 保证背包、菜单、快捷栏、弹窗等 UI 始终绘制在幽灵之上。
	 */
	public void addRemotePlayerSprite( Gizmo g ) {
		mobs.add( g );
	}

	/** 联机远端玩家的名字/血条：放入血条层，位于世界层之上、UI 与弹窗之下。 */
	public void addRemotePlayerOverlay( Gizmo g ) {
		healthIndicators.add( g );
	}

	private synchronized void prompt( String text ) {

		if (prompt != null) {
			prompt.killAndErase();
			toDestroy.add(prompt);
			prompt = null;
		}

		if (text != null) {
			prompt = new Toast( text ) {
				@Override
				protected void onClose() {
					cancel();
				}
			};
			prompt.camera = uiCamera;
			prompt.setPos( (uiCamera.width - prompt.width()) / 2, uiCamera.height - 60 );

			if (inventory != null && inventory.visible && prompt.right() > inventory.left() - 10){
				prompt.setPos(inventory.left() - prompt.width() - 10, prompt.top());
			}

			add( prompt );
		}
	}

	public static void examineObject(Object o){
		if (o == Dungeon.hero){
			GameScene.show( new WndHero() );
		} else if ( o instanceof Mob ){
			GameScene.show(new WndInfoMob((Mob) o));
			if (o instanceof Snake && !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_SURPRISE_ATKS)){
				GLog.p(Messages.get(Guidebook.class, "hint"));
				//GameScene.flashForDocument(Document.GUIDE_SURPRISE_ATKS);
			}
		} else if ( o instanceof Heap ){
			GameScene.show(new WndInfoItem((Heap)o));
		} else if ( o instanceof Plant ){
			GameScene.show( new WndInfoPlant((Plant) o) );
		} else if ( o instanceof Trap ){
			GameScene.show( new WndInfoTrap((Trap) o));
		} else {
			GameScene.show( new WndMessage( Messages.get(GameScene.class, "dont_know") ) ) ;
		}
	}

	public void showLogo(Banner banner) {
		banner.camera = uiCamera;

		float offset = Camera.main.centerOffset.y;
		banner.x = align(uiCamera, (uiCamera.width - banner.width) / 2);
		banner.y = align(uiCamera, (uiCamera.height - banner.height) / 2 - banner.height / 2 - 16 - offset);

		// 修改代码开始
		if (banner.width > uiCamera.width) {
			banner.scale.set(uiCamera.width / banner.width * (landscape()? 0.35f:0.65f));
			banner.x = align(uiCamera.width / banner.width * 0.25f * banner.width / 2);
			banner.y = uiCamera.width / banner.width * 0.25f * banner.width / 2;
		}
		// 修改代码结束

		addToFront(banner);
	}

	// -------------------------------------------------------

	public static void add( Plant plant ) {
		if (scene != null) {
			scene.addPlantSprite( plant );
		}
	}

	public static void add( Trap trap ) {
		if (scene != null) {
			scene.addTrapSprite( trap );
		}
	}

	public static void add( Blob gas ) {
		Actor.add( gas );
		if (scene != null) {
			scene.addBlobSprite( gas );
		}
	}

	public void add(WandOfSun.MiniSun actor) {
		Actor.add(actor);
		if(scene != null){
			scene.add(actor.sprite);
		}
	}

	public static void add( Heap heap ) {
		if (scene != null) {
			scene.addHeapSprite( heap );
		}
	}

	public static void discard( Heap heap ) {
		if (scene != null) {
			scene.addDiscardedSprite( heap );
		}
	}

	/**1.3.0 add Mob*/
	public static void add( Mob mob ) {
		Dungeon.level.mobs.add( mob );
		if (scene != null) {
			scene.addMobSprite(mob);
			Actor.add(mob);
			// 大同步线：羊群类道具按客户端本地生成，出生点同步给对端。
			if (mob instanceof Sheep) {
				Mp.get().onSheepSpawned((Sheep) mob);
			}
		}
	}

	/**1.2.3 add( Mob mob )写法 <br>
	 * 问题：这会导致楼层场景添加粒子效果空指针 <br>
	 * 解决策略：代码已使用上述新代码*/
	/*
	public static void add( Mob mob ) {
		Dungeon.level.mobs.add( mob );
		scene.addMobSprite( mob );
		Actor.add( mob );
	}*/

	public static void addSprite( Mob mob ) {
		scene.addMobSprite( mob );
	}

	public static void add( Mob mob, float delay ) {
		Dungeon.level.mobs.add( mob );
		scene.addMobSprite( mob );
		Actor.addDelayed( mob, delay );
	}

	public static void add( EmoIcon icon ) {
		scene.emoicons.add( icon );
	}

	public static void add( CharHealthIndicator indicator ){
		if (scene != null) scene.healthIndicators.add(indicator);
	}

	public static void add( CustomTilemap t, boolean wall ){
		if (scene == null) return;
		if (wall){
			scene.addCustomWall(t);
		} else {
			scene.addCustomTile(t);
		}
	}

	public static void effect( Visual effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	/** 判断特效是否仍属于当前 GameScene 的特效层（用于退出重进/场景重建后恢复常驻特效）。 */
	public static boolean isEffectInCurrentScene( Visual effect ) {
		return scene != null && effect != null && effect.parent == scene.effects;
	}

	/** 把自定义的 Group（例如持续粒子发射器）挂到特效层，随场景一起销毁 */
	public static void effectGroup( Group effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	/** 把自定义的 Group 挂到迷雾之上的特效层，用于需要跨未探索区域显示的特效 */
	public static void effectGroupOverFog( Group effect ) {
		if (scene != null) scene.overFogEffects.add( effect );
	}

	/** 把视觉特效挂到地面层（角色与物品之下），用于脚下的影子、法阵之类 */
	public static void effectOnFloor( Visual effect ) {
		if (scene != null) scene.floorEmitters.add( effect );
	}

	public static void effectOverFog( Visual effect ) {
		scene.overFogEffects.add( effect );
	}

	public static Ripple ripple( int pos ) {
		if (scene != null) {
			Ripple ripple = (Ripple) scene.ripples.recycle(Ripple.class);
			ripple.reset(pos);
			return ripple;
		} else {
			return null;
		}
	}

	public static SpellSprite spellSprite() {
		return (SpellSprite)scene.spells.recycle( SpellSprite.class );
	}

	public static Emitter emitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.emitters.recycle( Emitter.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}

	public static Emitter floorEmitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.floorEmitters.recycle( Emitter.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}

	public static FloatingText status() {
		return scene != null ? (FloatingText)scene.statuses.recycle( FloatingText.class ) : null;
	}

	public static IconFloatingText iconstatus() {
		return scene != null ? (IconFloatingText)scene.statuses.recycle( IconFloatingText.class ) : null;
	}

	public static void pickUp( Item item, int pos ) {
		if (scene != null){
			if (SPDSettings.quickSwapper()) {
				scene.toolbarv1.pickup(item, pos);
			} else {
				scene.toolbar.pickup(item, pos);
			}
		}
	}

	public static void pickUpJournal( Item item, int pos ) {
		if (scene != null) scene.menu.pickup( item, pos );
	}

	//TODO currently only works with guidebooks
	public static void flashForDocument( Document doc, String page ){
		if (scene != null) {
			scene.menu.flashForPage( doc, page );
		}
	}
//	public static void flashForDocument( String page ){
//		if (scene != null) scene.menu.flashForPage( page );
//	}

	public static void updateKeyDisplay(){
		if (scene != null) scene.menu.updateKeys();
	}

	public static void showlevelUpStars(){
		if (scene != null) scene.status.showStarParticles();
	}

	public static void resetMap() {
		if (scene != null) {
			scene.tiles.map(Dungeon.level.map, Dungeon.level.width() );
			scene.visualGrid.map(Dungeon.level.map, Dungeon.level.width() );
			scene.terrainFeatures.map(Dungeon.level.map, Dungeon.level.width() );
			scene.raisedTerrain.map(Dungeon.level.map, Dungeon.level.width() );
			scene.walls.map(Dungeon.level.map, Dungeon.level.width() );
		}
		updateFog();
	}

	//updates the whole map
	public static void updateMap() {
		// 切屏/生成新关卡期间 Dungeon.level 可能已被清空，此时更新地图会空指针
		if (scene != null && Dungeon.level != null) {
			if (scene.tiles != null) scene.tiles.updateMap();
			if (scene.visualGrid != null) scene.visualGrid.updateMap();
			if (scene.terrainFeatures != null) scene.terrainFeatures.updateMap();
			if (scene.raisedTerrain != null) scene.raisedTerrain.updateMap();
			if (scene.walls != null) scene.walls.updateMap();
			updateFog();
		}
	}

	public static void updateMap( int cell ) {
		// 切屏/生成新关卡期间 Dungeon.level 可能已被清空，此时更新地图会空指针
		if (scene != null && Dungeon.level != null) {
			if (scene.tiles != null) scene.tiles.updateMapCell( cell );
			if (scene.visualGrid != null) scene.visualGrid.updateMapCell( cell );
			if (scene.terrainFeatures != null) scene.terrainFeatures.updateMapCell( cell );
			if (scene.raisedTerrain != null) scene.raisedTerrain.updateMapCell( cell );
			if (scene.walls != null) scene.walls.updateMapCell( cell );
			//update adjacent cells too
			updateFog( cell, 1 );
		}
	}

	public static void plantSeed( int cell ) {
		if (scene != null) {
			scene.terrainFeatures.growPlant( cell );
		}
	}

	//todo this doesn't account for walls right now
	public static void discoverTile( int pos, int oldValue ) {
		if (scene != null) {
			scene.tiles.discover( pos, oldValue );
		}
	}

	/**
	 * 标题演示模式：隐藏所有游戏 HUD，只保留世界渲染。
	 * 由 {@code TitleDemoScene} 在 create() 之后调用。
	 */
	public void hideDemoBars() {
		if (status != null) status.visible = false;
		if (boss != null) boss.visible = false;
	}

	public void hideHudForDemo() {
		// 注意：不能只隐藏 visible，隐藏的按钮仍是 active 的 PointerArea，
		// 会拦截世界点击（玩家接管后无法攻击/点击地图），所以 active 也要一起关掉。
		if (menu != null) { menu.visible = false; menu.active = false; }
		if (status != null) { status.visible = false; status.active = false; }
		if (boss != null) { boss.visible = false; boss.active = false; }
		if (scoreBar != null) { scoreBar.visible = false; scoreBar.active = false; }
		if (attack != null) { attack.visible = false; attack.active = false; }
		if (loot != null) { loot.visible = false; loot.active = false; }
		if (action != null) { action.visible = false; action.active = false; }
		if (resume != null) { resume.visible = false; resume.active = false; }
		if (log != null) { log.visible = false; log.active = false; }
		if (toolbar != null) { toolbar.visible = false; toolbar.active = false; }
		if (toolbarv1 != null) { toolbarv1.visible = false; toolbarv1.active = false; }
		if (inventory != null) { inventory.visible = false; inventory.active = false; }
		// 保留迷雾，由演示给英雄常驻灵视/透视

		if (cellSelector != null) {
			// 保留选择器给“AI 玩家”发点击用，只是不显示；
			// 玩家接管后鼠标点击地图（移动/攻击）仍然依赖它接收指针事件。
			cellSelector.enabled = true;
			cellSelector.visible = false;
		}

		if (members != null) {
			for (Gizmo g : members) {
				if (g instanceof Window) {
					g.visible = false;
					g.active = false;
				}
			}
		}
	}

	public static void show( Window wnd ) {
		if (scene != null) {
			cancelCellSelector();

			boolean noRightWindows;

			noRightWindows =
					wnd instanceof MobPlacer.WndSetMob
					||
					wnd instanceof LevelTeleporter.WndSelectLevel;

			//If a window is already present (or was just present)
			// then inherit the offset it had
			if (scene.inventory != null && scene.inventory.visible && !noRightWindows){
				Point offsetToInherit = null;
				for (Gizmo g : scene.members){
					if (g instanceof Window) offsetToInherit = ((Window) g).getOffset();
				}
				if (scene.lastOffset != null && offsetToInherit == null) {
					offsetToInherit = scene.lastOffset;
				}
				if (offsetToInherit != null) {
					wnd.offset(offsetToInherit);
					wnd.boundOffsetWithMargin(3);
				}
			}

			scene.addToFront(wnd);
		}
	}

	public static boolean showingWindow(){
		if (scene == null) return false;

		for (Gizmo g : scene.members){
			if (g instanceof Window) return true;
		}

		return false;
	}

	public static boolean interfaceBlockingHero(){
		if (scene == null) return false;

		if (showingWindow()) return true;

		if (scene.inventory != null && scene.inventory.isSelecting()){
			return true;
		}

		return false;
	}

	public static void toggleInvPane(){
		if (scene != null && scene.inventory != null){
			if (scene.inventory.visible){
				scene.inventory.visible = scene.inventory.active = invVisible = false;
				if(SPDSettings.quickSwapper()){
					scene.toolbarv1.setPos(scene.toolbarv1.left(), uiCamera.height-scene.toolbarv1.height());
				} else {
					scene.toolbar.setPos(scene.toolbar.left(), uiCamera.height-scene.toolbar.height());
				}

			} else {
				scene.inventory.visible = scene.inventory.active = invVisible = true;
				if(SPDSettings.quickSwapper()) {
					scene.toolbarv1.setPos(scene.toolbarv1.left(), scene.inventory.top() - scene.toolbarv1.height());
				} else {
					scene.toolbar.setPos(scene.toolbar.left(), scene.inventory.top() - scene.toolbar.height());
				}
			}
			layoutTags();
		}
	}

	public static void centerNextWndOnInvPane(){
		if (scene != null && scene.inventory != null && scene.inventory.visible){
			lastOffset = new Point((int)scene.inventory.centerX() - uiCamera.width/2,
					(int)scene.inventory.centerY() - uiCamera.height/2);
		}
	}

	public static void updateFog(){
		if (scene != null) {
			scene.fog.updateFog();
			// 观战快照/跨层切换的瞬间，Dungeon.level 可能已经更新而当前
			// GameScene 的 WallBlockingTilemap 仍是旧尺寸：跳过这一帧，
			// 新场景创建时会重建瓦片图，避免数组越界崩溃。
			if (scene.wallBlocking != null && scene.wallBlocking.matchesLevel()) {
				scene.wallBlocking.updateMap();
			}
		}
	}

	public static void updateFog(int x, int y, int w, int h){
		if (scene != null) {
			scene.fog.updateFogArea(x, y, w, h);
			if (scene.wallBlocking != null && scene.wallBlocking.matchesLevel()) {
				scene.wallBlocking.updateArea(x, y, w, h);
			}
		}
	}

	public static void updateFog( int cell, int radius ){
		if (scene != null) {
			scene.fog.updateFog( cell, radius );
			if (scene.wallBlocking != null && scene.wallBlocking.matchesLevel()) {
				scene.wallBlocking.updateArea( cell, radius );
			}
		}
	}

	public static void afterObserve() {
		if (scene != null) {
			boolean stealthyMimics = MimicTooth.stealthyMimics();
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.sprite != null) {
					if (stealthyMimics && mob instanceof Mimic && mob.state == mob.PASSIVE && mob.sprite.visible){
						//mimics stay visible in fog of war after being first seen
						mob.sprite.visible = true;
					} else {
						mob.sprite.visible = Dungeon.level.heroFOV[mob.pos];
					}
					// 暗影灵视：只强制显示暗影精灵，不写 heroFOV/visited，
					// 因此不会污染共享回合的自然视野判定。
					if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PlayerShadow
							&& Mp.get().isPlayerShadowRevealedToLocalHero()) {
						mob.sprite.visible = true;
					}
				}
				if (mob instanceof Ghoul){
					for (Ghoul.GhoulLifeLink link : mob.buffs(Ghoul.GhoulLifeLink.class)){
						link.updateVisibility();
					}
				}
			}
			// 魂火灵视：只把魂火周围 3x3 标为已探索（迷雾变暗不遮挡），不写 heroFOV。
			Mp.get().updateSoulEmberRevealVisibility();
		}
	}

	public static void flash( int color ) {
		flash( color, true);
	}

	public static void flash( int color, boolean lightmode ) {
		if (scene != null) {
			//greater than 0 to account for negative values (which have the first bit set to 1)
			if (color > 0 && color < 0x01000000) {
				scene.fadeIn(0xFF000000 | color, lightmode);
			} else {
				scene.fadeIn(color, lightmode);
			}
		}
	}

	public static void fadeToBlack(float duration,float delay) {
		if (scene != null) {
			Banner bossSlain = new Banner(BannerSprites.get(BannerSprites.Type.NULL));
			bossSlain.texture(Assets.Interfaces.BLACK_RECT);
			bossSlain.show(Window.CBLACK, duration, delay);
			scene.showBannerX(bossSlain);
		}
	}

	public static void fadeToWhite(float duration,float delay) {
		if (scene != null) {
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.NULL ) );
			bossSlain.texture(Assets.Interfaces.WHITE_RECT);
			bossSlain.show(Window.CBLACK, duration, delay);
			scene.showBannerX(bossSlain);
		}
	}

	public void BzmdrUnameBless(){
		if(Dungeon.depth == Statistics.deepestFloor){
			BzmdrNewYears.BzmdrGift bzmdrGift = Dungeon.hero.belongings.getItem(BzmdrNewYears.BzmdrGift.class);
			if(bzmdrGift != null) {
				switch (Random.Int(5)) {
					case 0:
						Statistics.BzmdrCJMobSpeed += 0.2f;
						break;
					case 1:
						Statistics.BzmdrCJMobAttack += 0.25f;
						break;
					case 2:
						Statistics.BzmdrCJMobViewDistance += 2;
						break;
					case 3:
						Statistics.BzmdrCJHeroSTR += 2;
						break;
					case 4:
						Statistics.BzmdrCJHeroViewDistance += 2;
						break;
				}
			}
			level.checkID = true;
		}
	}

	@Override
	public void create() {

		if (Dungeon.hero == null || Dungeon.level == null){
			ShatteredPixelDungeon.switchNoFade(TitleDemoScene.class);
			return;
		}

		// 每日挑战：确保实时追踪 buff 已挂载（读档/换层后也能恢复）
		DailyTracker.ensure(Dungeon.hero);

		//全新音乐系统 2025.4.21
		if(Dungeon.level.locked){
if (!demoMode) Dungeon.level.playBossMusic();
		} else {
if (!demoMode) Dungeon.level.playLevelMusic();
		}


		SPDSettings.lastClass(Dungeon.hero.heroClass.ordinal());

		super.create();
		Camera.main.zoom( GameMath.gate(minZoom, defaultZoom + SPDSettings.zoom(), maxZoom));

		switch (SPDSettings.cameraFollow()) {
			case 4: default:    Camera.main.setFollowDeadzone(0);      break;
			case 3:             Camera.main.setFollowDeadzone(0.2f);   break;
			case 2:             Camera.main.setFollowDeadzone(0.5f);   break;
			case 1:             Camera.main.setFollowDeadzone(0.9f);   break;
		}

		scene = this;
		// 新场景：旧场景的死亡界面引用已失效，先清掉；下方会按当前死亡状态重新显示。
		hideGameOverUi();

		terrain = new Group();
		add( terrain );

		water = new SkinnedBlock(
				Dungeon.level.width() * DungeonTilemap.SIZE,
				Dungeon.level.height() * DungeonTilemap.SIZE,
				Dungeon.level.waterTex() ){

			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}

			@Override
			public void draw() {
				//water has no alpha component, this improves performance
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		terrain.add( water );

		ripples = new Group();
		terrain.add( ripples );

		DungeonTileSheet.setupVariance(Dungeon.level.map.length, Dungeon.seedCurDepth());

		tiles = new DungeonTerrainTilemap();
		terrain.add( tiles );

		customTiles = new Group();
		terrain.add(customTiles);

		//TODO Record Floor,Should May be Used Method
		switch (Dungeon.level.feeling) {
			case CHASM:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.CHASM_FLOOR);
				break;
			case WATER:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.WATER_FLOOR);
				break;
			case GRASS:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.GRASS_FLOOR);
				break;
			case DARK:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.DARK_FLOOR);
				break;
			case LARGE:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.LARGE_FLOOR);
				break;
			case TRAPS:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.TRAPS_FLOOR);
				break;
			case SECRETS:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.SECRETS_FLOOR);
				break;

			case BIGTRAP:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.BIGTRAP_FLOOR);
				break;
			case THREEWELL:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.THREEWELL_FLOOR);
				break;
			case LINKROOM:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.LINKROOM_FLOOR);
				break;
			case DIEDROOM:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.EXBOSS_FLOOR);
				break;
			case BIGROOMS:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.BIGROOM_FLOOR);
				break;
			case BLOOD:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.BLOOD_FLOOR);
				break;
			case SKYCITY:
				GLog.w(Dungeon.level.feeling.desc());
				Notes.add(Notes.Landmark.CLOUD_FLOOR);
				break;
		}

		for( CustomTilemap visual : Dungeon.level.customTiles){
			addCustomTile(visual);
		}

		visualGrid = new GridTileMap();
		terrain.add( visualGrid );

		terrainFeatures = new TerrainFeaturesTilemap(Dungeon.level.plants, Dungeon.level.traps);
		terrain.add(terrainFeatures);

		levelVisuals = Dungeon.level.addVisuals();
		add(levelVisuals);

		floorEmitters = new Group();
		add(floorEmitters);

		heaps = new Group();
		add( heaps );

		for ( Heap heap : Dungeon.level.heaps.valueList() ) {
			addHeapSprite( heap );
		}

		emitters = new Group();
		effects = new Group();
		healthIndicators = new Group();
		emoicons = new Group();
		overFogEffects = new Group();

		mobs = new Group();
		add( mobs );

		hero = HeroSkins.createSprite( Dungeon.hero );
		hero.place( Dungeon.hero.pos );
		hero.updateArmor();
		mobs.add( hero );

		for (Mob mob : Dungeon.level.mobs) {
			addMobSprite( mob );
		}

		raisedTerrain = new RaisedTerrainTilemap();
		add( raisedTerrain );

		walls = new DungeonWallsTilemap();
		add(walls);

		customWalls = new Group();
		add(customWalls);

		for( CustomTilemap visual : Dungeon.level.customWalls){
			addCustomWall(visual);
		}

		wallBlocking = new WallBlockingTilemap();
		add (wallBlocking);

		add( emitters );
		add( effects );

		// 退出重进/读档重建场景时，恢复BZMDR战后紫色传送门特效
		if (Dungeon.level instanceof AbyssBzmdrBossLevel) {
			((AbyssBzmdrBossLevel) Dungeon.level).ensurePortalFxForScene();
		}

		gases = new Group();
		add( gases );

		for (Blob blob : Dungeon.level.blobs.values()) {
			blob.emitter = null;
			addBlobSprite( blob );
		}


		fog = new FogOfWar( Dungeon.level.width(), Dungeon.level.height() );
		add( fog );

		spells = new Group();
		add( spells );

		add(overFogEffects);

		statuses = new Group();
		add( statuses );

		add( healthIndicators );
		//always appears ontop of other health indicators
		add( new TargetHealthIndicator() );

		add( emoicons );

		add( cellSelector = new CellSelector( tiles ) );

		int uiSize = SPDSettings.interfaceSize();

		menu = new MenuPane();
		menu.camera = uiCamera;
		menu.setPos( PixelScene.uiCamera.width-MenuPane.WIDTH, uiSize > 0 ? 0 : 1);
		add(menu);

		status = new StatusPane( SPDSettings.interfaceSize() > 0 );
		status.camera = uiCamera;
		status.setRect(0, uiSize > 0 ? PixelScene.uiCamera.height-39 : 0, PixelScene.uiCamera.width, 0 );
		add(status);

		manaPane = new ManaPane();
		manaPane.camera = uiCamera;
		if (SPDSettings.interfaceSize() > 0) {
			// 大界面（底部状态栏）里饥饿条下方没有空位，保留屏幕左侧的位置
			float paneRegionTop = PixelScene.uiCamera.height * 0.30f;
			float paneRegionHeight = PixelScene.uiCamera.height * 0.29f;
			manaPane.setPos(0, PixelScene.align(
					paneRegionTop + (paneRegionHeight - ManaPane.PANE_H) / (Dungeon.depth == 0 ? 0.85f : 2f)) );
		} else {
			// 小界面：面板已顺时针旋转 90° 成水平，放在饥饿条(hg)下方，魔力条与饥饿条左对齐
			manaPane.setPos(30f - ManaPane.BAR_X, 8f + 4f);
		}
		add(manaPane);

		boss = new BossHealthBar();
		boss.camera = uiCamera;
		boss.setPos( 6 + (PixelScene.uiCamera.width - boss.width())/2, 28);
		add(boss);

		scoreBar = new ScoreBar();
		scoreBar.camera = uiCamera;
		scoreBar.setPos( 6 + (PixelScene.uiCamera.width - scoreBar.width())/2, 28);
		add(scoreBar);

		attack = new AttackIndicator();
		attack.camera = uiCamera;
		add( attack );

		loot = new LootIndicator();
		loot.camera = uiCamera;
		add( loot );

		action = new ActionIndicator();
		action.camera = uiCamera;
		add( action );

		resume = new ResumeIndicator();
		resume.camera = uiCamera;
		add( resume );

		log = new GameLog();
		log.camera = uiCamera;
		log.newLine();
		add( log );

		if (uiSize > 0){
			bringToFront(status);
		}

		/**Toolbar V1+V2 */
		if(SPDSettings.quickSwapper()) {
			toolbarv1 = new Toolbar();
			toolbarv1.camera = uiCamera;
			add(toolbarv1);
		} else {
			toolbar = new ToobarV();
			toolbar.camera = uiCamera;
			add( toolbar );
		}


		if (uiSize == 2) {
			inventory = new InventoryPane();
			inventory.camera = uiCamera;
			inventory.setPos(PixelScene.uiCamera.width - inventory.width(), PixelScene.uiCamera.height - inventory.height());
			add(inventory);
			if(SPDSettings.quickSwapper()) {
				toolbarv1.setRect(0, PixelScene.uiCamera.height - toolbarv1.height() - inventory.height(), PixelScene.uiCamera.width,
						toolbarv1.height());
			} else {
				toolbar.setRect(0, PixelScene.uiCamera.height - toolbar.height() - inventory.height(), PixelScene.uiCamera.width, toolbar.height());
			}
		} else {
			if(SPDSettings.quickSwapper()) {
				toolbarv1.setRect(0, PixelScene.uiCamera.height - toolbarv1.height(), PixelScene.uiCamera.width, toolbarv1.height());
			} else {
				toolbar.setRect(0, PixelScene.uiCamera.height - toolbar.height(), PixelScene.uiCamera.width, toolbar.height());
			}
		}

		layoutTags();

		// 获得护身符后怪物会主动追击。必须等地形/墙体/光雾与 UI 全部创建完成后再 beckon，
		// 否则 Boss 的 notice()->seal()->GameScene.updateMap() 会在 raisedTerrain 等尚未初始化时
		// 触发空指针（返程进入 BZMDR 层、或读档回到已激活 Boss 的楼层时尤其容易遇到）。
		if (Statistics.amuletObtained) {
			for (Mob mob : Dungeon.level.mobs) {
				if (mob != null && mob.isAlive()) {
					mob.beckon( Dungeon.hero.pos );
				}
			}
		}

		switch (InterlevelScene.mode) {
			case RESURRECT:
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				ScrollOfTeleportation.appearVFX( Dungeon.hero );
				SpellSprite.show(Dungeon.hero, SpellSprite.ANKH);
				new Flare( 5, 16 ).color( 0xFFFF00, true ).show( hero, 4f ) ;
				break;
			case RETURN:
				ScrollOfTeleportation.appear(  Dungeon.hero, Dungeon.hero.pos );
				break;
			case FALL:
			case DESCEND:
			case ANCITYBOSS:
			case AMULET:
			case GARDEN:
			case REDSTART:
			case HIRO:
			case YOG:
				if(Dungeon.depth >0 && branch == 0 && !level.checkID){
					BzmdrUnameBless();
				}
				if(!Statistics.bossRushMode && !Statistics.RandMode){
					switch (Dungeon.depth) {
						case 0:
							if(Dungeon.isChallenged(CS)) {
								WndStory.showChapter(WndStory.ID_ALC);
							} else {
								WndStory.showChapter(WndStory.ID_FOREST);
							}
							break;
						case 1:
							WndStory.showChapter( WndStory.ID_SEWERS );
							break;
						case 5:
							switch(Dungeon.branch) {
								case 0:
									if(Statistics.ExFruit){
										WndStory.showChapter( WndStory.ID_EXSEWERSBOSS );
									} else {
										WndStory.showChapter( WndStory.ID_SEWERSBOSS );
									}
									break;
								case 1:
									WndStory.showChapter(WndStory.ID_LAVA);
									break;
								case 3:
									WndStory.showChapter(WndStory.ID_LAVABOSS);
									break;
							}
							break;
						case 6:
							WndStory.showChapter( WndStory.ID_PRISON );
							break;
						case 10:
							if(Dungeon.branch == 0){
								if(SPDSettings.isBossEnhanceEnabled(1)  || Statistics.mimicking) {
									WndStory.showChapter(WndStory.ID_COLDCHESTBOSS);
								} else {
									WndStory.showChapter(WndStory.ID_PRISONBOSS);
								}
							}
							break;
						case 11:
							if(Statistics.Tomb_Reach){
								WndStory.showChapter( WndStory.ID_TOMBOLA );
							} else {
								WndStory.showChapter( WndStory.ID_CAVES );
							}
							break;
						case 16:
							if(Statistics.Tomb_Reach){
								WndStory.showChapter( WndStory.ID_TOMBCHURCH );
							} else {
								WndStory.showChapter( WndStory.ID_CITY );
							}

							break;
						case 17:case 18:
							switch(Dungeon.branch){
								case 1:
									WndStory.showChapter( WndStory.ID_ANCITY );
									break;
								case 3:
									DragonBluePlot.ThreeDialog plot_3 = new DragonBluePlot.ThreeDialog();
									Game.runOnRenderThread(new Callback() {
										@Override
										public void call() {
											GameScene.show(new WndDialog(plot_3,false));
										}
									});
									break;
							}
							break;
						case 21:
							WndStory.showChapter( WndStory.ID_HALLS );
							break;
						case 25:
							if(Dungeon.branch == 10){
								WndStory.showChapter(WndStory.ID_DEAD_CITY_END);
							} else if(Dungeon.branch == 5){
								WndStory.showChapter( WndStory.ID_CHAPTONEEND );
							} else if(Dungeon.isChallenged(CS)&& Dungeon.branch == 0){
								WndStory.showChapter(WndStory.ID_ZTBS);
							}
							break;
						case 26:
							if(Statistics.Hollow_Holiday){
								WndStory.showChapter(WndStory.ID_HOLLOW);
							}
							break;
						case 27:
							if(Statistics.Hollow_Holiday){
								if(Statistics.AbyssCityRules == 2) {
									WndStory.showChapter(WndStory.ID_HOLLOW_ALT_POLT);
								} else if(Statistics.AbyssCityRules == 1){
									WndStory.showChapter(WndStory.ID_HOLLOW_POLT);
								} else if((Badges.isUnlocked(Badges.Badge.KILL_DOG) )){
									WndStory.showChapter(WndStory.ID_HOLLOW_ALT_POLT);
								} else {
									WndStory.showChapter(WndStory.ID_HOLLOW_POLT);
								}
							}
							break;
						case 31:
							if(Dungeon.branch == 3){
								WndStory.showChapter(WndStory.ID_ALL_SEARCH_PLOT);
							}
							break;
					}
				}

				if (Dungeon.hero.isAlive() && Dungeon.depth > 0 ) {
					Badges.validateNoKilling();
				}
				break;
		}

		ArrayList<Item> dropped = Dungeon.droppedItems.get( Dungeon.depth );
		if (dropped != null) {
			for (Item item : dropped) {
				int pos = Dungeon.level.randomRespawnCell( null );
				// 满层/多人占位时 randomRespawnCell 可能返回 -1；直接 shatter(-1)
				// 会在 Potion.splash 里访问 heroFOV[-1] 崩溃。退化到入口格，
				// 仍无有效格则跳过这一件（物品保留在 droppedItems 外会丢弃，避免崩溃）。
				if (pos < 0) pos = Dungeon.level.entrance();
				if (pos < 0 || pos >= Dungeon.level.length()) continue;
				if (item instanceof Potion) {
					((Potion)item).shatter( pos );
				} else if (item instanceof Plant.Seed && !Dungeon.isChallenged(Challenges.NO_HERBALISM)) {
					Dungeon.level.plant((Plant.Seed) item, pos);
				} else if (item instanceof Honeypot) {
					Dungeon.level.drop(((Honeypot) item).shatter(null, pos), pos);
				} else {
					Dungeon.level.drop(item, pos);
				}
			}
			Dungeon.droppedItems.remove(Dungeon.depth);
		}

		Dungeon.hero.next();

		switch (InterlevelScene.mode) {
			case FALL:
			case DESCEND:
			case CONTINUE:
			case ANCITYBOSS:
			case AMULET:
			case GARDEN:
			case REDSTART:
			case HIRO:
			case YOG:
				Camera.main.snapTo(hero.center().x,
						hero.center().y - DungeonTilemap.SIZE * (defaultZoom / Camera.main.zoom));
				break;
			case ASCEND:
				Camera.main.snapTo(hero.center().x,
						hero.center().y + DungeonTilemap.SIZE * (defaultZoom / Camera.main.zoom));
				break;
			default:
				Camera.main.snapTo(hero.center().x, hero.center().y);
		}
		Camera.main.panTo(hero.center(), 2.5f);

		if (InterlevelScene.mode != InterlevelScene.Mode.NONE) {

			if (Dungeon.depth == Statistics.deepestFloor &&
					(InterlevelScene.mode == InterlevelScene.Mode.DESCEND ||
							InterlevelScene.mode == InterlevelScene.Mode.FALL)) {
				if (Dungeon.depth == -30) {
					GLog.h(Messages.get(this, "ancity"), Dungeon.depth);
				} else if (Dungeon.depth == -15) {
					GLog.h(Messages.get(this, "snowcynon"), Dungeon.depth);
				} else {
					GLog.h(Messages.get(this, "descend"), Dungeon.depth);
				}

				/*
				检查是否存在诅咒buff，然后在下楼的时候背刺英雄一下
				魔女的低语：束缚 本大层每下一层穿戴的装备必定被诅咒。
				 */
				if (Dungeon.hero.buff(MagicGirlSayCursed.class) != null) {
					CursingTrap cursed = new CursingTrap();
					cursed.pos = Dungeon.hero.pos;
					cursed.activate();
				}

				Sample.INSTANCE.play(Assets.Sounds.DESCEND);

				for (Char ch : Actor.chars()) {
					if (ch instanceof DriedRose.GhostHero) {
						((DriedRose.GhostHero) ch).sayAppeared();
					}
				}

				int spawnersAbove = Statistics.spawnersAlive;
				if (spawnersAbove > 0 && Dungeon.depth <= 25) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof DemonSpawner && ((DemonSpawner) m).spawnRecorded) {
							spawnersAbove--;
						}
					}

					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof SpawnEvil && ((SpawnEvil) m).spawnRecorded) {
							spawnersAbove--;
						}
					}

					if (spawnersAbove > 0) {
						if (Dungeon.bossLevel()) {
							GLog.n(Messages.get(this, "spawner_warn_final"));
						} else {
							GLog.n(Messages.get(this, "spawner_warn"));
						}
					}
				}

			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESET) {
				GLog.h(Messages.get(this, "warp"));
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESURRECT) {
				GLog.h(Messages.get(this, "resurrect"), Dungeon.depth);
			} else {
				GLog.h(Messages.get(this, "return"), Dungeon.depth);
			}

			if (Dungeon.hero.hasTalent(Talent.ROGUES_FORESIGHT)
					&& Dungeon.level instanceof RegularLevel) {

				int points = Dungeon.hero.pointsInTalent(Talent.ROGUES_FORESIGHT);

				ArrayList<Integer> hiddenRoomDoors = new ArrayList<>();

				for (Room room : ((RegularLevel) Dungeon.level).rooms()) {
					if (!(room instanceof SpecialRoom)) {
						continue;
					}

					Room.Door door = ((SpecialRoom) room).entrance();

					if (door != null && door.type == Room.Door.Type.HIDDEN) {
						int cell = Dungeon.level.pointToCell(door);

						if (Dungeon.level.map[cell] == Terrain.SECRET_DOOR
								&& !hiddenRoomDoors.contains(cell)) {
							hiddenRoomDoors.add(cell);
						}
					}
				}

				// 这个楼层确实存在密室时才处理。
				if (!hiddenRoomDoors.isEmpty()) {

					// 使用楼层种子，读档后不会重新抽取结果。
					Random.pushGenerator(Dungeon.seedCurDepth());

					try {
						// +1：75%知道存在密室
						// +2：100%知道存在密室
						boolean knowsSecret = points >= 2
								|| Random.Float() < 0.75f;

						if (knowsSecret) {
							GLog.p(Messages.get(this, "secret_hint"));

							// 知道存在密室后：
							// +1：25%直接揭示一扇秘密门
							// +2：50%直接揭示一扇秘密门
							float revealChance = points >= 2 ? 0.5f : 0.25f;

							if (Random.Float() < revealChance) {
								int cell = Random.element(hiddenRoomDoors);
								int oldValue = Dungeon.level.map[cell];

								// 揭示秘密门，但不展示密室内部。
								GameScene.discoverTile(cell, oldValue);
								Dungeon.level.discover(cell);
								Dungeon.level.mapped[cell] = true;
								GameScene.updateMap(cell);

								GLog.p(Messages.get(this, "secret_revealed"));
								Sample.INSTANCE.play(Assets.Sounds.SECRET);
							}
						}

					} finally {
						Random.popGenerator();
					}
				}
			}

			boolean unspentTalents = false;
			for (int i = 1; i <= Dungeon.hero.talents.size(); i++) {
				if (Dungeon.hero.talentPointsAvailable(i) > 0) {
					unspentTalents = true;
					break;
				}
			}
			if (unspentTalents) {
				GLog.newLine();
				GLog.w(Messages.get(Dungeon.hero, "unspent"));
				StatusPane.talentBlink = 10f;
				WndHero.lastIdx = 1;
			}

			switch (Dungeon.level.feeling) {
				case CHASM:
					GLog.w(Messages.get(this, "chasm"));
					break;
				case WATER:
					GLog.w(Messages.get(this, "water"));
					break;
				case GRASS:
					GLog.w(Messages.get(this, "grass"));
					break;
				case DARK:
					GLog.w(Messages.get(this, "dark"));
					break;
				case LARGE:
					GLog.w(Messages.get(this, "large"));
					break;
				case TRAPS:
					GLog.w(Messages.get(this, "traps"));
					break;
				case SECRETS:
					GLog.w(Messages.get(this, "secrets"));
					break;
				case BIGTRAP:
					GLog.w(Messages.get(this, "moretraps"));
					break;
				case THREEWELL:
					GLog.p(Messages.get(this, "threewells"));
					break;
				case LINKROOM:
					GLog.w(Messages.get(this, "links"));
					break;
				case DIEDROOM:
					GLog.n(Messages.get(this, "died"));
					break;
				case BIGROOMS:
					GLog.n(Messages.get(this, "broom"));
					break;
				case BLOOD:
					GLog.n(Messages.get(this, "blood"));
					break;
				case SKYCITY:
					GLog.n(Messages.get(this, "skyting"));
					break;
			}

			boolean hasChampion = false;

			for (Mob mob : Dungeon.level.mobs) {
				if (!mob.buffs(ChampionEnemy.class).isEmpty()) {
					hasChampion = true;
					break;
				}
			}

			if (hasChampion && Dungeon.isChallenged(SBSG)) {
				GLog.n(Messages.get(ChampionEnemy.class, "warn2"));
				GLog.w(Messages.get(ChampionEnemy.class, "warn"));
			} else if (hasChampion && Dungeon.isChallenged(CHAMPION_ENEMIES)) {
				GLog.w(Messages.get(ChampionEnemy.class, "warn"));
			}

			if (Dungeon.hero.buff(AscensionChallenge.class) != null) {
				Dungeon.hero.buff(AscensionChallenge.class).saySwitch();
			}

			//日晷效果 2024.7.3
			DimensionalSundial.sundialWarned = true;
			if (DimensionalSundial.spawnMultiplierAtCurrentTime() > 1){
				GLog.w(Messages.get(DimensionalSundial.class, "warning"));
			} else {
				DimensionalSundial.sundialWarned = false;
			}

			InterlevelScene.mode = InterlevelScene.Mode.NONE;


		}

		//Tutorial
		if (SPDSettings.intro() || SPDSettings.HideScreen()){
			if(SPDSettings.intro()) {
				if (Document.ADVENTURERS_GUIDE.isPageFound(Document.GUIDE_INTRO)) {
					GLog.p(Messages.get(GameScene.class, "tutorial_guidebook"));
					flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_INTRO);
				} else {
					if (ControllerHandler.isControllerConnected()) {
						GLog.p(Messages.get(GameScene.class, "tutorial_move_controller"));
					} else if (SPDSettings.interfaceSize() == 0) {
						GLog.p(Messages.get(GameScene.class, "tutorial_move_mobile"));
					} else {
						GLog.p(Messages.get(GameScene.class, "tutorial_move_desktop"));
					}
				}
			}

			toolbar.visible = toolbar.active = false;
			status.visible = status.active = false;
			if (inventory != null) inventory.visible = inventory.active = false;
		}

		if (Rankings.INSTANCE.totalNumber > 0 && !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_DIEING)){
			GLog.p(Messages.get(Guidebook.class, "hint"));
			GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_DIEING);
		}

		if (!invVisible) toggleInvPane();
		fadeIn();

		// runNews：实时轮询并在屏幕 1/4 处横向轮播（主菜单演示场景不显示）
		if (!demoMode && News.supportsNews()) {
			if (SPDSettings.news()) {
				News.checkForNews();
			}
			NewsTicker ticker = new NewsTicker();
			ticker.camera = uiCamera;
			add(ticker);
		}

		//re-show WndResurrect if needed
		// 观战中不要弹死亡界面（否则每次观战层重建都会盖住画面）。
		if (!demoMode && !Dungeon.hero.isAlive() && !Mp.get().isSpectating()){
			// 有未祝福十字架时按原版弹出“选择保留物品”复活窗（联机祭坛可用时也一样，
			// 只有没有任何重生道具/十字架时才进入魂火祭坛死亡界面）。
			Ankh ankh = null;
			for (Ankh i : Dungeon.hero.belongings.getAllItems(Ankh.class)){
				if (!i.isBlessed()
						&& !(i instanceof UnlessFlower)
						&& !(i instanceof MIME.GOLD_FIVE)){
					ankh = i;
				}
			}
			if (ankh != null && GamesInProgress.gameExists(GamesInProgress.curSlot)) {
				add(new WndResurrect(ankh));
			} else {
				// 魂火祭坛流程（含死亡后重进恢复的死档）或普通死亡：显示死亡界面
				//（祭坛流程下“观战”按钮可进入观战，退出后回到这里）。
				gameOver();
			}
		}

		// 墨菲斯 Boss 层：场景与 UI 全部就绪后自动播放梦魇开场
		// （梦雾 → 古堡苏醒/群眼与血月 → 巨眼睁开/梦神降临 → 梦醒；无需玩家先移动，已开战存档会自动跳过）
		if (Dungeon.level instanceof MorpheusBossLevel) {
			((MorpheusBossLevel) Dungeon.level).ensureIntroForScene();
		}

	}

	//todo 移除Debuff AND GoodBuff
	public static void cure( Char ch ) {
		Buff.detach( ch, BlessGoodSTR.class );
		Buff.detach( ch, BlessGoRead.class );
		Buff.detach( ch, BlessImmune.class );
		Buff.detach( ch, BlessMixShiled.class );
		Buff.detach( ch, BlessMixShiled.LanterBarrier.class );
		Buff.detach( ch, BlessMobDied.class );
		Buff.detach( ch, BlessNoMoney.class );
		Buff.detach( ch, BlessAnmy.class );

		Buff.detach( ch, MagicGirlSayCursed.class );
		Buff.detach( ch, MagicGirlSayKill.class );
		Buff.detach( ch, MagicGirlSayMoneyMore.class );
		Buff.detach( ch, MagicGirlSaySlowy.class );
		Buff.detach( ch, MagicGirlSayNoSTR.class );
		Buff.detach( ch, MagicGirlSayTimeLast.class );
	}

	/** Boss 出场的Logo显示 灵感：泰拉瑞亚灾厄炼狱 */
	public static void bossReady() {
if (!demoMode) level.playBossMusic();
		if (Dungeon.hero.isAlive()) {
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.NULL ) );

			if(level instanceof MiniBossLevel){
				bossSlain.texture(Assets.Interfaces.Goo_Title);
				bossSlain.show(Window.CBLACK, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof ForestPoisonBossLevel) {
				bossSlain.texture(Assets.Interfaces.QliPhoth_Title);
				bossSlain.show(Window.G_COLOR, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof PalePalaceBossLevel) {
				bossSlain.texture(Assets.Interfaces.EGRET_TITLE);
				bossSlain.show(0x37E3D0, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof ForestHardBossLevel) {
				bossSlain.texture(Assets.Interfaces.QliPhothEX_Title);
				bossSlain.show(Window.R_COLOR, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof PrisonBossLevel) {
				bossSlain.texture(Assets.Interfaces.Tengu_Title);
				bossSlain.show(Window.CBLACK, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof LaveCavesBossLevel) {
				bossSlain.texture(Assets.Interfaces.DIZF_Title);
				bossSlain.show(Window.RED_COLOR, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof SkyGooBossLevel) {
				bossSlain.texture(Assets.Interfaces.SGoo_Title);
				bossSlain.show(Window.WATA_COLOR, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof DwarfGeneralBossLevel) {
				bossSlain.texture(Assets.Interfaces.General_Title);
				bossSlain.show(Window.ANSDO_COLOR, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof CerDogBossLevel) {
				bossSlain.texture(Assets.Interfaces.Cerdog_Title);
				bossSlain.show(Window.CYELLOW, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof YogGodHardBossLevel) {
				bossSlain.texture(Assets.Interfaces.YogZot_Title);
				bossSlain.show(Window.R_COLOR, 0.3f, 5f);
				GameScene.flash(Window.GDX_COLOR);
				scene.showBanner(bossSlain);
			}
			if(level instanceof ColdChestBossLevel) {
				bossSlain.texture(Assets.Interfaces.D_Title);
				bossSlain.show(Window.TITLE_COLOR, 0.3f, 4f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof AncientMysteryCityBossLevel) {
				bossSlain.texture(Assets.Interfaces.SakaBJY_Title);
				bossSlain.show(Window.CYELLOW, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof TheatreLevel || level instanceof MorpheusBossLevel) {
				bossSlain.texture(Assets.Interfaces.Morpheus_Title);
				bossSlain.show(Window.DeepPK_COLOR, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}
			if(level instanceof GalaxyKeyBossLevel) {
				bossSlain.texture(Assets.Interfaces.Tawi_Title);
				bossSlain.show(0x800080, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}


			if (Dungeon.hero.buff(LockedFloor.class) == null) {
if (!demoMode) level.playLevelMusic();
			}

			//Sample.INSTANCE.play( Assets.Sounds.ALERT );
		}
	}


	public static void bossSlain() {
		bossSlain(true);
	}

	/** 不显示 BossSlain 结束标题/音效，只做必要战后清理（BZMDR 使用）。 */
	public static void bossSlainQuiet() {
		bossSlain(false);
	}

	private static void bossSlain(boolean showTitle) {
		if (Dungeon.hero.isAlive()) {
			if (showTitle) {
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.BOSS_SLAIN ) );
			bossSlain.show( 0xFFFFFF, 0.3f, 5f );
			scene.showBanner( bossSlain );

			if (level instanceof PalePalaceBossLevel) {
				bossSlain.texture(Assets.Interfaces.EGRET_CLEAR);
				bossSlain.show(0x37E3D0, 0.3f, 5f);
				scene.showBanner(bossSlain);
			}

			if(Statistics.bossRushMode){
				switch (Dungeon.depth) {
					case 9:
						bossSlain.texture(Assets.Interfaces.Tengu_Clear);
						bossSlain.show(Window.CBLACK, 0.4f, 6f);
						scene.showBanner(bossSlain);
						Statistics.GetFoodLing = 0;
						break;
					case 11:
						bossSlain.texture(Assets.Interfaces.DIZF_Slain);
						bossSlain.show(Window.R_COLOR, 0.4f, 6f);
						scene.showBanner(bossSlain);
						Statistics.GetFoodLing = 0;
						break;
					case 31:
						bossSlain.texture(Assets.Interfaces.SakaBJY_Clear);
						bossSlain.show( Window.CYELLOW, 0.3f, 5f);
						scene.showBanner(bossSlain);
						break;
					case 33:
						bossSlain.texture(Assets.Interfaces.General_Clear);
						bossSlain.show(Window.ANSDO_COLOR, 0.3f, 5f);
						scene.showBanner(bossSlain);
						break;
					case 37:
						bossSlain.texture(Assets.Interfaces.Cerdog_Clear);
						bossSlain.show(Window.CYELLOW, 0.3f, 5f);
						scene.showBanner(bossSlain);
					case 42:
						bossSlain.texture(Assets.Interfaces.YogZot_Slain);
						bossSlain.show(Window.R_COLOR, 0.4f, 6f);
						scene.showBanner(bossSlain);
						Statistics.GetFoodLing = 0;
						break;
				}
			} else {
				switch (Dungeon.depth){
					case 5:
						if(Dungeon.branch == 3) {
							bossSlain.texture(Assets.Interfaces.DIZF_Slain);
							bossSlain.show(Window.R_COLOR, 0.4f, 6f);
							scene.showBanner(bossSlain);
						} else {
							bossSlain.texture(Assets.Interfaces.QliPhoth_Clear);
							bossSlain.show( Window.CYELLOW, 0.3f, 5f);
							scene.showBanner(bossSlain);
						}
						Statistics.GetFoodLing=0;
						break;
					case 10:
						if ( (SPDSettings.isBossEnhanceEnabled(1) || Statistics.mimicking) && !Statistics.mustTengu) {
							bossSlain.texture(Assets.Interfaces.D_Clear);
							bossSlain.show( Window.TITLE_COLOR, 0.2f, 5f);
							scene.showBanner(bossSlain);
						} else {
							bossSlain.texture(Assets.Interfaces.Tengu_Clear);
							bossSlain.show( Window.R_COLOR, 0.2f, 5f);
							scene.showBanner(bossSlain);
						}
						Statistics.GetFoodLing=0;
						break;
					case 15:
						Statistics.GetFoodLing=0;
						break;
					case 17:case 18:
						if(Dungeon.branch == 3){
							bossSlain.texture(Assets.Interfaces.SakaBJY_Clear);
							bossSlain.show( Window.CYELLOW, 0.3f, 5f);
							scene.showBanner(bossSlain);
						}
						break;
					case 20:
						if(Dungeon.branch == 1){
							bossSlain.texture(Assets.Interfaces.General_Clear);
							bossSlain.show( Window.ANSDO_COLOR, 0.3f, 5f);
							scene.showBanner(bossSlain);
						}
						Statistics.GetFoodLing=0;
						break;
					case 25:
						if(Dungeon.isChallenged(CS)) {
							bossSlain.texture(Assets.Interfaces.YogZot_Slain);
							bossSlain.show(Window.GDX_COLOR, 0.3f, 5f);
							GameScene.flash(Window.TITLE_COLOR);
							scene.showBanner(bossSlain);
						}
						Statistics.GetFoodLing=0;
						break;
					case 26:
						if(Dungeon.branch == 10){
							bossSlain.texture(Assets.Interfaces.Tawi_Clear);
							bossSlain.show( 0x800080, 0.3f, 5f);
							scene.showBanner(bossSlain);
						} else {
							bossSlain.texture(Assets.Interfaces.Cerdog_Clear);
							bossSlain.show( 0xF7941D, 0.3f, 5f);
							scene.showBanner(bossSlain);
						}
						break;
					case 31:
						if(Dungeon.hero.buff(SliceDeadBless.class) !=null || Statistics.AbyssCityRules == 2 ){
							bossSlain.texture(Assets.Interfaces.Morpheus_Title);
							bossSlain.show(Window.DeepPK_COLOR, 0.3f, 5f);
							scene.showBanner(bossSlain);
						} else {
							bossSlain.texture(Assets.Interfaces.Cerdog_Clear);
							bossSlain.show(Window.CYELLOW, 0.3f, 5f);
							scene.showBanner(bossSlain);
						}
						break;
					case 33:
						bossSlain.texture(Assets.Interfaces.Morpheus_Clear);
						bossSlain.show( 0x800080, 0.3f, 5f);
						scene.showBanner(bossSlain);
						break;
				}
			}
			//Boss死亡后的处理Logo,不在Switch中就是默认的Logo。

			}
			if (!showTitle) Statistics.GetFoodLing = 0;
			if(lanterfireactive && Dungeon.branch == 0 && Dungeon.bossLevel() || Dungeon.branch == 6 || Statistics.bossRushMode && Dungeon.sbbossLevel()){
				cure( Dungeon.hero );
			}

			if(Dungeon.branch == 0 && Dungeon.bossLevel() || Statistics.bossRushMode && Dungeon.sbbossLevel() || level instanceof DwarfGeneralBossLevel){
				Buff.detach(Dungeon.hero,BlessAWP.ArmorGetReady.class);
				Buff.detach(Dungeon.hero,BlessAWP.WeaponGetReady.class);

				Statistics.BzmdrCJMobSpeed = 0f;
				Statistics.BzmdrCJMobLoot = 0f;
				Statistics.BzmdrCJMobAttack = 0f;
				Statistics.BzmdrCJMobViewDistance = 0;
				Statistics.BzmdrCJHeroSTR = 0;
				Statistics.BzmdrCJHeroViewDistance = 0;
			}


			Statistics.soulsSpawn = false;

			if (showTitle) Sample.INSTANCE.play( Assets.Sounds.BOSS );

			//金蝶重置
			if(Statistics.RandMode){
				Statistics.goldRefogreCount++;
				Statistics.magestaffUpgrade = 0;

				ArrayList<Item> food = Dungeon.hero.belongings.getAllItems(Item.class);
				for (Item w : food.toArray(new Item[0])){
					if(w.noUpgrade){
						w.noUpgrade = false;
					}
				}

				Statistics.upgradeGold = Random.NormalIntRange(9,18);

				if(Statistics.RandomQuest == 2){
					Statistics.GoldMobLimit = 0;
				}

				if(Statistics.RandomQuest == 3){
					switch (Dungeon.depth){
						case 5:
							if(Statistics.enemiesSlain <= 20){
								Statistics.goldRefogreCount++;
							}
							break;
						case 10:
							if(Statistics.enemiesSlain <= 35){
								Statistics.goldRefogreCount++;
							}
							break;
						case 15:
							if(Statistics.enemiesSlain <= 50){
								Statistics.goldRefogreCount++;
							}
							break;
						case 20:
							if(Statistics.enemiesSlain <= 70){
								Statistics.goldRefogreCount++;
							}
							break;
					}
				}


			}
		}
	}

	public static void handleCell( int cell ) {
		// 观战期间本地英雄不接收地图点击/行动。
		if (Mp.get().isSpectating()) return;
		cellSelector.select( cell, PointerEvent.LEFT );
	}

	/**
	 * 观战模式：隐藏/恢复游戏常驻 HUD。
	 * 只保留 Mp 自己管理的聊天/玩家/回合/观战按钮。
	 */
	public void setSpectatorHudVisible(boolean visible) {
		// 保留右上角菜单按钮（menu）和 Mp 自己管理的聊天/回合 UI；其余 HUD
		// 不仅要隐藏，还要从场景移除，否则隐藏按钮的 PointerArea 仍能点击。
		com.watabou.noosa.Gizmo[] hud = {status, boss, scoreBar, log,
				inventory, toolbar, toolbarv1, prompt, attack, loot, action, resume};
		if (!visible) {
			for (com.watabou.noosa.Gizmo g : hud) {
				if (g == null) continue;
				if (!spectatorHudPrev.containsKey(g)) {
					spectatorHudPrev.put(g, g.visible);
					spectatorHudActivePrev.put(g, g.active);
				}
				g.visible = false;
				// PointerArea 是全局监听器，仅 visible=false 或从 Group 移除
				// 都不会让它失效；必须同时把父组 active 置 false。
				g.active = false;
				if (g.parent == this) {
					remove(g);
				}
			}
		} else {
			for (java.util.Map.Entry<com.watabou.noosa.Gizmo, Boolean> e
					: spectatorHudPrev.entrySet()) {
				com.watabou.noosa.Gizmo g = e.getKey();
				if (g == null) continue;
				if (g.parent == null) {
					add(g);
				}
				g.visible = e.getValue();
				Boolean wasActive = spectatorHudActivePrev.get(g);
				g.active = wasActive == null || wasActive;
			}
			spectatorHudPrev.clear();
			spectatorHudActivePrev.clear();
		}
	}

	public static void selectCell( CellSelector.Listener listener ) {
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener){
			cellSelector.listener.onSelect(null);
		}
		cellSelector.listener = listener;
		cellSelector.enabled = Dungeon.hero.ready;
		if (scene != null) {
			scene.prompt(listener.prompt());
		}
	}

	static boolean cancelCellSelector() {
		cellSelector.resetKeyHold();
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener) {
			cellSelector.cancel();
			return true;
		} else {
			return false;
		}
	}

	public static WndBag selectItem( WndBag.ItemSelector listener ) {
		cancelCellSelector();

		if (scene != null) {
			//TODO can the inventory pane work in these cases? bad to fallback to mobile window
			if (scene.inventory != null && scene.inventory.visible && !showingWindow()){
				scene.inventory.setSelector(listener);
				return null;
			} else {
				WndBag wnd = WndBag.getBag( listener );
				show(wnd);
				return wnd;
			}
		}

		return null;
	}

	public static boolean cancel() {
		if (Dungeon.hero != null && (Dungeon.hero.curAction != null || Dungeon.hero.resting)) {

			Dungeon.hero.curAction = null;
			Dungeon.hero.resting = false;
			return true;

		} else {

			return cancelCellSelector();

		}
	}

	public static void ready() {
		selectCell( defaultCellListener );
		QuickSlotButton.cancel();
		InventoryPane.cancelTargeting();

		if (tagDisappeared) {
			tagDisappeared = false;
			updateTags = true;
		}
		if(SPDSettings.quickSwapper()){
			if (scene != null && scene.toolbarv1 != null){
				scene.toolbarv1.examining = false;
			}
		} else {
			if (scene != null && scene.toolbar != null){
				scene.toolbar.examining = false;
			}
		}
	}

	public static void checkKeyHold(){
		cellSelector.processKeyHold();
	}

	public static void resetKeyHold(){
		cellSelector.resetKeyHold();
	}

	public static void examineCell( Integer cell ) {
		// 联机：格子上有远端玩家幽灵时，直接显示对方的英雄详情（与看自己一致）
		if (Mp.get().examineRemote(cell)) {
			return;
		}

		if (cell == null
				|| cell < 0
				|| cell > Dungeon.level.length()
				|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
			return;
		}

		ArrayList<Object> objects = getObjectsAtCell(cell);

		if (objects.isEmpty()) {
			GameScene.show(new WndInfoCell(cell));
		} else if (objects.size() == 1){
			examineObject(objects.get(0));
		} else {
			String[] names = getObjectNames(objects).toArray(new String[0]);

			GameScene.show(new WndOptions(Icons.get(Icons.INFO),
					Messages.get(GameScene.class, "choose_examine"),
					Messages.get(GameScene.class, "multiple_examine"),
					names){
				@Override
				protected void onSelect(int index) {
					examineObject(objects.get(index));
				}
			});

		}
	}

	private static ArrayList<Object> getObjectsAtCell( int cell ){
		ArrayList<Object> objects = new ArrayList<>();

		if (cell == Dungeon.hero.pos) {
			objects.add(Dungeon.hero);

		} else if (Dungeon.level.heroFOV[cell]) {
			Mob mob = (Mob) Actor.findChar(cell);
			if (mob != null) objects.add(mob);
		}

		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null && heap.seen) objects.add(heap);

		Plant plant = Dungeon.level.plants.get( cell );
		if (plant != null) objects.add(plant);

		Trap trap = Dungeon.level.traps.get( cell );
		if (trap != null && trap.visible) objects.add(trap);

		return objects;
	}

	private static ArrayList<String> getObjectNames( ArrayList<Object> objects ){
		ArrayList<String> names = new ArrayList<>();
		for (Object obj : objects){
			if (obj instanceof Hero)        names.add(((Hero) obj).className().toUpperCase(Locale.ENGLISH));
			else if (obj instanceof Mob)    names.add(Messages.titleCase( ((Mob)obj).name() ));
			else if (obj instanceof Heap)   names.add(Messages.titleCase( ((Heap)obj).toString() ));
			else if (obj instanceof Plant)  names.add(Messages.titleCase( ((Plant) obj).name() ));
			else if (obj instanceof Trap)   names.add(Messages.titleCase( ((Trap) obj).name() ));
		}
		return names;
	}

	private void showBannerX( Banner banner ) {
		banner.camera = uiCamera;
		banner.x = 0;
		banner.y = 0;
		addToFront( banner );
	}

	private void showBanner( Banner banner ) {
		banner.camera = uiCamera;

		float offset = Camera.main.centerOffset.y;
		banner.x = align(uiCamera, (uiCamera.width - banner.width) / 2);
		banner.y = align(uiCamera, (uiCamera.height - banner.height) / 2 - banner.height / 2 - 16 - offset);

		addToFront( banner );
	}


	private static final CellSelector.Listener defaultCellListener = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (Dungeon.hero.handle( cell )) {
				Dungeon.hero.next();
			}
		}

		@Override
		public void onRightClick(Integer cell) {
			if (cell == null
					|| cell < 0
					|| cell > Dungeon.level.length()
					|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
				return;
			}

			ArrayList<Object> objects = getObjectsAtCell(cell);
			ArrayList<String> textLines = getObjectNames(objects);

			//determine title and image
			String title = null;
			Image image = null;
			if (objects.isEmpty()) {
				title = WndInfoCell.cellName(cell);
				image = WndInfoCell.cellImage(cell);
			} else if (objects.size() > 1){
				title = Messages.get(GameScene.class, "multiple");
				image = Icons.get(Icons.INFO);
			} else if (objects.get(0) instanceof Hero) {
				title = textLines.remove(0);
				image = new Image(((Hero) objects.get(0)).sprite);
			} else if (objects.get(0) instanceof Mob) {
				title = textLines.remove(0);
				image = new Image(((Mob) objects.get(0)).sprite);
			} else if (objects.get(0) instanceof Heap) {
				title = textLines.remove(0);
				image = new ItemSprite((Heap) objects.get(0));
			} else if (objects.get(0) instanceof Plant) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, Dungeon.level.map[cell]);
			} else if (objects.get(0) instanceof Trap) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, Dungeon.level.map[cell]);
			}

			//determine first text line
			if (objects.isEmpty()) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Hero) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Mob) {
				if (((Mob) objects.get(0)).alignment != Char.Alignment.ENEMY) {
					textLines.add(0, Messages.get(GameScene.class, "interact"));
				} else {
					textLines.add(0, Messages.get(GameScene.class, "attack"));
				}
			} else if (objects.get(0) instanceof Heap) {
				switch (((Heap) objects.get(0)).type) {
					case HEAP:
						textLines.add(0, Messages.get(GameScene.class, "pick_up"));
						break;
					case FOR_SALE:
						textLines.add(0, Messages.get(GameScene.class, "purchase"));
						break;
					default:
						textLines.add(0, Messages.get(GameScene.class, "interact"));
						break;
				}
			} else if (objects.get(0) instanceof Plant) {
				textLines.add(0, Messages.get(GameScene.class, "trample"));
			} else if (objects.get(0) instanceof Trap) {
				textLines.add(0, Messages.get(GameScene.class, "interact"));
			}

			//final text formatting
			if (objects.size() > 1){
				textLines.add(0, "_" + textLines.remove(0) + ":_ " + textLines.get(0));
				for (int i = 1; i < textLines.size(); i++){
					textLines.add(i, "_" + Messages.get(GameScene.class, "examine") + ":_ " + textLines.remove(i));
				}
			} else {
				textLines.add(0, "_" + textLines.remove(0) + "_");
				textLines.add(1, "_" + Messages.get(GameScene.class, "examine") + "_");
			}

			RightClickMenu menu = new RightClickMenu(image,
					title,
					textLines.toArray(new String[0])){
				@Override
				public void onSelect(int index) {
					if (index == 0){
						handleCell(cell);
					} else {
						if (objects.size() == 0){
							GameScene.show(new WndInfoCell(cell));
						} else {
							examineObject(objects.get(index-1));
						}
					}
				}
			};
			scene.addToFront(menu);
			menu.camera = PixelScene.uiCamera;
			PointF mousePos = PointerEvent.currentHoverPos();
			mousePos = menu.camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
			menu.setPos(mousePos.x-3, mousePos.y-3);

		}

		@Override
		public String prompt() {
			return null;
		}//double area.length;

	};

	public static float ToolbarHeight(){
		return SPDSettings.quickSwapper() ? scene.toolbarv1.height() : scene.toolbar.height();
	}

	public static float StatusHeight(){
		return SPDSettings.quickSwapper() ? scene.toolbarv1.height() : scene.status.height();
	}



}
