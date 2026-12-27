/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2024 Evan Debenham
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

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.DHXD;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.RushBossLevel;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.bossLevel;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.Statistics.lanterfireactive;
import static com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.TESTED_HYPOTHESIS;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LostBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BottleWraith;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DreamSeed;
import com.shatteredpixel.shatteredpixeldungeon.items.props.YanStudyingPaperOne;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.levels.ColdChestBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForestPoisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.nosync.DeepShadowLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.nosync.ForestHardBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.AbyssBzmdrBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.PalePalaceBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndError;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.utils.BArray;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

public class InterlevelScene extends PixelScene {

	//slow fade on entering a new region
	private static final float SLOW_FADE = 1f; //.33 in, 1.33 steady, .33 out, 2 seconds total
	//norm fade when loading, falling, returning, or descending to a new floor
	private static final float NORM_FADE = 0.67f; //.33 in, .67 steady, .33 out, 1.33 seconds total
	//fast fade when ascending, or descending to a floor you've been on
	private static final float FAST_FADE = 0.50f; //.33 in, .33 steady, .33 out, 1 second total

	private static float fadeTime;

	public enum Mode {
		DESCEND, ASCEND, CONTINUE, RESURRECT, RETURN, FALL, RESET,
		NONE,EXBOSS,GOBACK,FRGIRLBOSS,ANCITYBOSS,DR,GARDEN,AMULET,YOG,
		HIRO,
		REDSTART,
	}
	public static Mode mode;

	public static LevelTransition curTransition = null;
	public static int returnDepth;
	public static int returnBranch;
	public static int returnPos;

	public static boolean fallIntoPit;

	/** 联机楼层主控交接：同一层的静默重载，不显示换层文字/滚动动画。 */
	public static boolean silentReload = false;
	/** 联机进入 Boss 层：底层用 RETURN，但加载文字显示为“下楼中”。 */
	public static boolean bossEntryDescendText = false;

	private enum Phase {
		FADE_IN, STATIC, FADE_OUT
	}
	private Phase phase;
	private float timeLeft;

	private RenderedTextBlock message;

	private static Thread thread;
	private static Exception error = null;
	private float waitingTime;

	public static int lastRegion = -1;

	{
		inGameScene = true;
	}

	private static final int NUM_TIPS = 99;

	private static ArrayList<Integer> tipset;
	private RenderedTextBlock tip;

	private void newTipSet()
	{
		tipset = new ArrayList<>();
		for(int i = 1; i <= NUM_TIPS; i++)
			tipset.add(i);
	}

	public static boolean yxlook = false;

	public void create() {
		super.create();

		final boolean silent = silentReload;
		silentReload = false;
		final boolean bossDescendText = bossEntryDescendText;
		bossEntryDescendText = false;

		// 异界同战新建随机世界：本场景生成期间显示“正在创建存档”。
		boolean crossCreatingWorld = com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().isCrossCreatingWorld();
		com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().clearCrossCreatingWorld();

		int targetDepth = curTransition != null ? curTransition.destDepth : Dungeon.depth;
		int targetBranch = curTransition != null ? curTransition.destBranch : Dungeon.branch;
		boolean targetIsBoss = Dungeon.bossLevel(targetDepth)
				|| (Statistics.bossRushMode && (Dungeon.RushBossLevel(targetDepth) || Dungeon.sbbossLevel(targetDepth)));
		yxlook = Random.Int(100)<=10 && targetDepth>0 && !targetIsBoss && mode == Mode.DESCEND && targetBranch == 0;

		if(tipset == null || tipset.isEmpty())
			newTipSet();

		int tip_i = tipset.remove(Random.Int(tipset.size()));

		String tipText = crossCreatingWorld
				? Messages.get(com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.class, "cross_creating_save")
				: Messages.get(this, "dialog_" + tip_i);
		tip = PixelScene.renderTextBlock(tipText, 9);
		tip.maxWidth((int)Math.round(Camera.main.width * 0.8));
		tip.setPos((Camera.main.width - tip.width()) / 2, (Camera.main.height - tip.height()) / 2);
		align(tip);
		if (!silent) add(tip);

		String loadingAsset;
		int loadingDepth;
		final float scrollSpeed;
		fadeTime = NORM_FADE;
		switch (mode){
			default:
				loadingDepth = Dungeon.depth;
				scrollSpeed = 0;
				break;
			case CONTINUE:
				// 存档可能已被删除（例如上一局死亡后联机房间仍残留旧快照），
				// 这里只负责选择加载图；真正读档失败会在 STATIC 阶段弹出错误窗，不能在这里空指针崩溃。
				GamesInProgress.Info continueInfo = GamesInProgress.check(GamesInProgress.curSlot);
				loadingDepth = continueInfo != null ? continueInfo.depth : Dungeon.depth;
				scrollSpeed = 5;
				break;
			case DESCEND:
			case FRGIRLBOSS:
				if (hero == null){
					loadingDepth = 1;
					fadeTime = SLOW_FADE;
				} else {
					loadingDepth = Dungeon.depth+1;
					if (!(Statistics.deepestFloor < loadingDepth)) {
						fadeTime = FAST_FADE;
					} else if (loadingDepth == 6 || loadingDepth == 11
							|| loadingDepth == 16 || loadingDepth == 21) {
						fadeTime = SLOW_FADE;
					}
				}
				scrollSpeed = 5;
				break;
			case FALL:
				loadingDepth = Dungeon.depth+1;
				scrollSpeed = 50;
				break;
			case ASCEND:
				fadeTime = FAST_FADE;
				loadingDepth = Dungeon.depth-1;
				scrollSpeed = -5;
				break;
			case RETURN:
				loadingDepth = returnDepth;
				scrollSpeed = returnDepth > Dungeon.depth ? 15 : -15;
				break;
			case EXBOSS:
				scrollSpeed = -25;
				loadingDepth = returnDepth;
				break;
		}
		if (Dungeon.depth == 0)         	loadingAsset = Assets.Interfaces.LOADING_GOLD;
		else if (loadingDepth <= 5)     loadingAsset = Assets.Interfaces.LOADING_SEWERS;
		else if (loadingDepth <= 10)    loadingAsset = Assets.Interfaces.LOADING_PRISON;
		else if (loadingDepth <= 15)    loadingAsset = Statistics.Tomb_Reach ? Assets.Interfaces.LOADING_TOMB : Assets.Interfaces.LOADING_COLD;
		else if (loadingDepth <= 20)    loadingAsset = Statistics.Tomb_Reach ? Assets.Interfaces.LOADING_PALACE : Assets.Interfaces.LOADING_CITY;
		else if (loadingDepth <= 25)    loadingAsset = Assets.Interfaces.LOADING_HALLS;
		else if (loadingDepth <= 30)    loadingAsset = Assets.Interfaces.LOADING_HOLLOW;
		else if (loadingDepth <= 32)    loadingAsset = Assets.Interfaces.LOADING_THRATRE;
		else                            loadingAsset = Assets.Interfaces.SHADOW;

		//场景过渡速度
		//本地调试+桌面
		if (DeviceCompat.isDesktop_Dev()){
			fadeTime = 0.51f;
		} else {
			//打包后的环境
			fadeTime = 0.75f;
		}
		if (silent) {
			// 楼层主控交接的同层重载：不显示换层动画，只保留极短淡入淡出。
			fadeTime = 0.06f;
		}
		final float effectiveScrollSpeed = silent ? 0f : scrollSpeed;

		SkinnedBlock bg = new SkinnedBlock(Camera.main.width, Camera.main.height, loadingAsset ){
			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}

			@Override
			public void draw() {
				Blending.disable();
				super.draw();
				Blending.enable();
			}

			@Override
			public void update() {
				super.update();
				offset(0, Game.elapsed * effectiveScrollSpeed);
			}
		};
		bg.scale(4, 4);
		bg.autoAdjust = true;
		if (!silent) add(bg);

		Image im = new Image(TextureCache.createGradient(0xAA000000, 0xBB000000, 0xCC000000, 0xDD000000, 0xFF000000)){
			@Override
			public void update() {
				super.update();
				if (phase == Phase.FADE_IN)         aa = Math.max( 0, (timeLeft - (fadeTime - 0.333f)));
				else if (phase == Phase.FADE_OUT)   aa = Math.max( 0, (0.333f - timeLeft));
				else                                aa = 0;
			}
		};
		im.angle = 90;
		im.x = Camera.main.width;
		im.scale.x = Camera.main.height/5f;
		im.scale.y = Camera.main.width;
		add(im);
		Mode textMode = (bossDescendText && mode == Mode.RETURN) ? Mode.DESCEND : mode;
		String text = Messages.get( Mode.class,
				Statistics.YuanXiLimit == 0 && yxlook ? "ab" :
						Statistics.YuanXiLimit == 1 && yxlook ? "cd" : textMode.name());
		message = PixelScene.renderTextBlock(text, 9);
		message.x = (Camera.main.width - message.width()) / 2;
		message.y = (Camera.main.height - message.height()) / 4;
		align(message);
		if (!silent) add(message);

		// 仅在返程“从21层上楼”进入20层（21 → 20）时显示紫色头衔；其他切换时机一律不显示
		if (!silent && mode == Mode.ASCEND
				&& Dungeon.depth == 21 && Dungeon.branch == 0
				&& targetDepth == 20 && targetBranch == 0
				&& Statistics.Tomb_Reach && Statistics.amuletObtained
				&& Dungeon.hero != null
				&& Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge.class) != null
				&& !Statistics.bzmdrDefeated) {
			RenderedTextBlock bzmdrTitle = PixelScene.renderTextBlock(
					Messages.get(InterlevelScene.class, "bzmdr_return_title"), 11);
			bzmdrTitle.maxWidth((int)Math.round(Camera.main.width * 0.8));
			bzmdrTitle.hardlight(0xA06BFF);
			bzmdrTitle.setPos((Camera.main.width - bzmdrTitle.width()) / 2,
					Math.max(8f, message.y - bzmdrTitle.height() - 8f));
			align(bzmdrTitle);
			add(bzmdrTitle);
		}

		if(tipset == null || tipset.isEmpty())
			newTipSet();

		tip = PixelScene.renderTextBlock(tipText, crossCreatingWorld ? 9 : 7);
		tip.maxWidth((int)Math.round(Camera.main.width * 0.8));
		tip.setPos((Camera.main.width - tip.width()) / 2, (Camera.main.height - tip.height()) / 2);
		align(tip);
		if (!silent) add(tip);

		phase = Phase.FADE_IN;
		timeLeft = fadeTime;

		if (thread == null) {
			thread = new Thread() {
				@Override
				public void run() {

					try {

						Actor.fixTime();

						switch (mode) {
							case DESCEND:
							case ANCITYBOSS:
							case AMULET:
							case GARDEN:
							case REDSTART:
							case HIRO:
							case YOG:
								descend();
								break;
							case ASCEND:
								ascend();
								break;
							case CONTINUE:
								restore();
								break;
							case RESURRECT:
								resurrect();
								break;
							case RETURN:
								returnTo();
								break;
							case FALL:
								fall();
								break;
							case RESET:
								reset();
								break;
						}

					} catch (Exception e) {

						error = e;

					}

					synchronized (thread) {
						if (phase == Phase.STATIC && error == null) {
							phase = Phase.FADE_OUT;
							timeLeft = fadeTime;
						}
					}
				}
			};
			thread.start();
		}
		waitingTime = 0f;
	}

	@Override
	public void update() {
		super.update();
		com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().uiHeartbeat();   // 大同步线看门狗

		waitingTime += Game.elapsed;

		float p = timeLeft / fadeTime;

		switch (phase) {

			case FADE_IN:
				message.alpha( 1 - p );
				if ((timeLeft -= Game.elapsed) <= 0) {
					synchronized (thread) {
						if (!thread.isAlive() && error == null) {
							phase = Phase.FADE_OUT;
							timeLeft = fadeTime;
						} else {
							phase = Phase.STATIC;
						}
					}
				}
				break;

			case FADE_OUT:
				message.alpha( p );

				if ((timeLeft -= Game.elapsed) <= 0) {
					Game.switchScene( GameScene.class );
					thread = null;
					error = null;
				}
				break;

			case STATIC:
				if (error != null) {
					String errorMsg;
					if (error instanceof FileNotFoundException)     errorMsg = Messages.get(this, "file_not_found");
					else if (error instanceof IOException)          errorMsg = Messages.get(this, "io_error");
					else if (error.getMessage() != null &&
							error.getMessage().equals("old save")) errorMsg = Messages.get(this, "io_error");

					else throw new RuntimeException("fatal error occurred while moving between floors. " +
								"Seed:" + Dungeon.seed + " depth:" + Dungeon.depth, error);

					add( new WndError( errorMsg ) {
						public void onBackPressed() {
							super.onBackPressed();
							Game.switchScene( StartScene.class );
						}
					} );
					thread = null;
					error = null;
				} else if (thread != null && (int)waitingTime == 10){
					waitingTime = 11f;
					String s = "";
					for (StackTraceElement t : thread.getStackTrace()){
						s += "\n";
						s += t.toString();
					}
					//we care about reporting game logic exceptions, not slow IO
					if (!s.contains("FileUtils.bundleToFile")){
						ShatteredPixelDungeon.reportException(
								new RuntimeException("waited more than 10 seconds on levelgen. " +
										"Seed:" + Dungeon.seed + " depth:" + Dungeon.depth + " trace:" +
										s));
					}
				}
				break;
		}
	}

	private void LevelDownSpawn(Level level) {

		if(!level.checkChanceFlash){
			Hero hero = Dungeon.hero;
			if (hero.hasTalent(TESTED_HYPOTHESIS)){
				Buff.affect(hero, Recharging.class, 1f + hero.pointsInTalent(TESTED_HYPOTHESIS));
				ScrollOfRecharging.charge(hero);
				Buff.affect(Dungeon.hero, ArtifactRecharge.class).prolong(1f + hero.pointsInTalent(TESTED_HYPOTHESIS));
			}
			level.checkChanceFlash = true;
		}

		if (!level.checkDown && branch == 0) {
			if (hero.belongings.getItem(BottleWraith.class) != null &&
					!(level instanceof ForestHardBossLevel || level instanceof ForestPoisonBossLevel)) {
				for (int i = 0; i < Random.Int(1, Dungeon.depth / 2); i++) {
					Wraith w = new Wraith();
					w.pos = level.randomRespawnCell(hero);
					level.mobs.add(w);
				}
			}

			if (hero.belongings.getItem(DreamSeed.class) != null && (!bossLevel() || Statistics.bossRushMode && !RushBossLevel())) {
				if(Random.NormalIntRange(0,100)>=50){
					Item randomitem = Generator.randomUsingDefaults();
					level.drop(randomitem,level.entrance()+1);
				} else {
					Mob w = Reflection.newInstance(MobSpawner.getMobRotation(Math.min(depth+Random.Int(3),24)).get(0));
					w.pos = level.entrance()+1;
					level.mobs.add(w);
				}

			}
			level.checkDown = true;
	    }

	}



	private void descend() throws IOException {

		YanStudyingPaperOne.onDescend();

		if (hero == null) {
			Mob.clearHeldAllies();
			Dungeon.init();
			Mp.get().onHostSeedConsumed();   // 联机新房档：Dungeon.init 后立即复位一次性种子覆盖
			GameLog.wipe();

			Level level = Dungeon.newLevel();
			Dungeon.switchLevel( level, -1 );
		} else {
			Mob.holdAllies( Dungeon.level );
			Dungeon.saveAll();

			Level level;
			Dungeon.depth = curTransition.destDepth;
			Dungeon.branch = curTransition.destBranch;

			// 换层（新层/已访问层）一律保留英雄携带的行动时间：回合盘小数相位跨层不变（见 Dungeon.HERO_TIME_KEEP）。
			if (Dungeon.levelHasBeenGenerated(Dungeon.depth, Dungeon.branch)) {
				level = Dungeon.loadLevel( GamesInProgress.curSlot );
			} else {
				level = Dungeon.newLevel();
			}

			LevelDownSpawn(level);

			LevelTransition destTransition = level.getTransition(curTransition.destType);
			curTransition = null;
			if(Dungeon.depth == 17 && branch == 0 && Statistics.difficultyDLCEXLevel>1 || Statistics.RandMode && level instanceof DeepShadowLevel ){
				Dungeon.switchLevel( level, 847, Dungeon.HERO_TIME_KEEP );
			} else {
				Dungeon.switchLevel( level, destTransition.cell(), Dungeon.HERO_TIME_KEEP );
			}
		}

	}

	//TODO atm falling always just increments depth by 1, do we eventually want to roll it into the transition system?
	private void fall() throws IOException {

		if (Dungeon.level != null) {
			Mob.holdAllies( Dungeon.level );
		}

		Buff.affect( hero, Chasm.Falling.class );
		Dungeon.saveAll();

		Level level;
		if (Dungeon.depth == 19 && Dungeon.branch == 0 && Statistics.Tomb_Reach) {
			// 19 层坠落应进入 20-a 的 miniboss 层，而不是直接到 20 层
			Dungeon.depth = 20;
			Dungeon.branch = 1;
		} else {
			Dungeon.depth++;
		}
		if (Dungeon.levelHasBeenGenerated(Dungeon.depth, Dungeon.branch)) {
			level = Dungeon.loadLevel( GamesInProgress.curSlot );
		} else {
			level = Dungeon.newLevel();
		}

		LevelDownSpawn(level);
		YanStudyingPaperOne.onDescend();

		// 保留英雄携带的行动时间：Chasm.Falling 会被刷新到 now 且优先级更高，落地立即结算坠落伤害；
		// 回合盘小数相位也不被清零（见 Dungeon.HERO_TIME_KEEP）。
		Dungeon.switchLevel( level, level.fallCell( fallIntoPit ), Dungeon.HERO_TIME_KEEP );
	}

	private void ascend() throws IOException {
		Mob.holdAllies( Dungeon.level );
		Dungeon.saveAll();

		boolean enteringBzmdr = Statistics.Tomb_Reach && Statistics.amuletObtained
				&& !Statistics.bzmdrDefeated
				&& Dungeon.hero != null
				&& Dungeon.hero.buff(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge.class) != null
				&& Dungeon.depth == 21 && Dungeon.branch == 0
				&& curTransition.destDepth == 20 && curTransition.destBranch == 0;
		Statistics.bzmdrReturnEncounter = enteringBzmdr;
		if (enteringBzmdr) {
			Dungeon.generatedLevels.remove(Integer.valueOf(20));
		}

		Level level;
		Dungeon.depth = curTransition.destDepth;
		Dungeon.branch = curTransition.destBranch;

		if (enteringBzmdr) {
			level = Dungeon.newLevel();
		} else if (Dungeon.levelHasBeenGenerated(Dungeon.depth, Dungeon.branch)) {
			level = Dungeon.loadLevel( GamesInProgress.curSlot );
		} else {
			level = Dungeon.newLevel();
		}
		Statistics.bzmdrReturnEncounter = false;

		LevelTransition destTransition = level.getTransition(curTransition.destType);
		curTransition = null;
		if(Dungeon.depth == 14 && branch == 0 && Statistics.difficultyDLCEXLevel>1 || Statistics.RandMode && level instanceof DeepShadowLevel){
			Dungeon.switchLevel( level, 495, Dungeon.HERO_TIME_KEEP );
		} else {
			Dungeon.switchLevel( level, destTransition.cell(), Dungeon.HERO_TIME_KEEP );
		}

	}

	private void returnTo() throws IOException {
		Mob.holdAllies( Dungeon.level );
		Dungeon.saveAll();

		// 联机副本 Boss：发起人层档由 Mp 暂存，必须在保存源层之后再写入目标层文件，
		// 否则“源层==目标层”时会被本次 saveAll 覆盖。
		com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
				.applyPendingCopiedLevel();

		Level level;
		Dungeon.depth = returnDepth;
		Dungeon.branch = returnBranch;
		if (Dungeon.levelHasBeenGenerated(Dungeon.depth, Dungeon.branch)) {
			level = Dungeon.loadLevel( GamesInProgress.curSlot );
		} else {
			level = Dungeon.newLevel();
		}

		Dungeon.switchLevel( level, returnPos, Dungeon.HERO_TIME_KEEP );
	}

	private void restore() throws IOException {

		Mob.clearHeldAllies();

		GameLog.wipe();

		Dungeon.loadGame( GamesInProgress.curSlot );
		// 读档恢复：英雄和层档来自退出前同一次 saveAll 快照，必须原样保留英雄的行动时间（含小数回合进度）。
		// 若在这里刷新到 now(=0)，退出重进会把回合盘清零，玩家就能反复白赚小数回合（卡回合盘打怪）。
		if (Dungeon.depth == -1) {
			Dungeon.depth = Statistics.deepestFloor;
			Dungeon.switchLevel( Dungeon.loadLevel( GamesInProgress.curSlot ), -1, Dungeon.HERO_TIME_KEEP );
		} else {
			Level level = Dungeon.loadLevel( GamesInProgress.curSlot );
			Dungeon.switchLevel( level, hero.pos, Dungeon.HERO_TIME_KEEP );
		}
		if(Statistics.bossRushMode){
			if(!Dungeon.noLEvelsLeft()){
				//BGMPlayer.playBGM(MUISC_RANDOM[Random.Int(MUISC_RANDOM.length)],true);
			}
		}

	}

	private void resurrect() {

		Mob.holdAllies( Dungeon.level );

		Level level;
		if (shouldResetOnResurrect())  {
			boolean bzmdrReset = Dungeon.level instanceof AbyssBzmdrBossLevel && Dungeon.level.locked;
			ArrayList<Item> preservedItems = Dungeon.level.getItemsToPreserveFromSealedResurrect();

			hero.resurrect();
			if (bzmdrReset) {
				// 未祝福十字架在 BZMDR 战败后：重置回正常的白鹭20层，且不再触发白鹭Boss战
				boolean amulet = Statistics.amuletObtained;
				Statistics.amuletObtained = false;
				try {
					level = Dungeon.newLevel();
				} finally {
					Statistics.amuletObtained = amulet;
				}
				// Dungeon.newLevel() 不会立即写入 Dungeon.level；unseal() 需要基于新关卡改写入口/出口地形，
				// 因此先绑定新关卡与英雄位置，再执行 unseal()，最后仍由 switchLevel() 正式切层。
				Dungeon.level = level;
				hero.pos = level.entrance();
				if (hero.pos == -1) hero.pos = level.randomRespawnCell(hero);
				if (level instanceof PalePalaceBossLevel) {
					((PalePalaceBossLevel) level).onEgretDefeated();
					level.unseal();
				}
				// 不缓存白鹭层：离开后再次进入20层仍可重新挑战 BZMDR
				Dungeon.generatedLevels.remove(Integer.valueOf(20));
			} else {
				level = Dungeon.newLevel();
				hero.pos = level.randomRespawnCell(hero);
			}
			if (hero.pos == -1) hero.pos = level.entrance();

			for (Item i : preservedItems){
				int pos = level.randomRespawnCell(null);
				if (pos == -1) pos = level.entrance();
				level.drop(i, pos);
			}
			int pos = level.randomRespawnCell(null);
			if (pos == -1) pos = level.entrance();
			level.drop(new LostBackpack(), pos);

		} else {
			level = Dungeon.level;
			BArray.setFalse(level.heroFOV);
			BArray.setFalse(level.visited);
			BArray.setFalse(level.mapped);
			int invPos = hero.pos;
			int tries = 0;
			do {
				hero.pos = level.randomRespawnCell(hero);
				tries++;

				//prevents spawning on traps or plants, prefers farther locations first
			} while (level.traps.get(hero.pos) != null
					|| (level.plants.get(hero.pos) != null && tries < 500)
					|| level.trueDistance(invPos, hero.pos) <= 30 - (tries/10));

			//directly trample grass
			if (level.map[hero.pos] == Terrain.HIGH_GRASS || level.map[hero.pos] == Terrain.FURROWED_GRASS){
				level.map[hero.pos] = Terrain.GRASS;
			}
			hero.resurrect();
			Ankh ankh = null;
			if(Dungeon.level instanceof ColdChestBossLevel){
				level.drop(new LostBackpack(), 717);
			} else if(Statistics.ankhToExit){

				for (Ankh i : hero.belongings.getAllItems(Ankh.class)) {
					if (ankh == null || i.isBlessed()) {
						ankh = i;
					}
				}

				if (hero.lanterfire > 40) {
					level.drop(new LostBackpack(), level.entrance());
				} else if( !lanterfireactive || !Dungeon.isChallenged(DHXD)){
					level.drop(new LostBackpack(), level.entrance());
				}
			} else {

				for (Ankh i : hero.belongings.getAllItems(Ankh.class)) {
					if (ankh == null || i.isBlessed()) {
						ankh = i;
					}
				}

				if (hero.lanterfire > 40) {
					level.drop(new LostBackpack(), invPos);
				} else if( !lanterfireactive || !Dungeon.isChallenged(DHXD)){
					level.drop(new LostBackpack(), invPos);
				}

			}
		}

		Dungeon.switchLevel( level, hero.pos );
	}
	//一个辅助方法，用于让特定在英雄使用未祝福十字架复活会重置的楼层在boss死后变为不重置的楼层（目前用于子层boss战）
	private boolean shouldResetOnResurrect() {
		// 联机房间（联合对抗等）：楼层是多人共享的，未祝福十字架复活不能像单人那样
		// 重新生成一份新楼层（会与队友的楼层/楼层主控状态失去同步），统一走
		// “本层随机位置复活 + 死亡位置掉失物背包”分支。
		if (Mp.get().isInRoom() && !Dungeon.daily) {
			return false;
		}
		// BOSS 还活着，仍然执行原有的重置逻辑
		if (Dungeon.level.locked) {
			return true;
		}

		//BOSS死亡后不再重建的层
		if (branch == 1
				&& (Dungeon.depth == 20 )) {
			return false;
		}
		if (branch == 2
				&& (Dungeon.depth == 4 || Dungeon.depth == 8)) {
			return false;
		}
		if (branch == 3
				&& (Dungeon.depth == 5 || Dungeon.depth == 18)) {
			return false;
		}

		// 其他特殊分支保持旧行为
		return branch != 0;
	}

	private void reset() throws IOException {

		Mob.holdAllies( Dungeon.level );

		SpecialRoom.resetPitRoom(Dungeon.depth+1);

		Level level = Dungeon.newLevel();
		Dungeon.switchLevel( level, level.entrance() );
	}

	@Override
	protected void onBackPressed() {
		//Do nothing
	}
}
