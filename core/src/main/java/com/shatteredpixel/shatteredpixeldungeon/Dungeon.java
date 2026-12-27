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

package com.shatteredpixel.shatteredpixeldungeon;

import static com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.ROGUE;
import static com.shatteredpixel.shatteredpixeldungeon.android.AndroidGameRecords.GameRecordChallenges;
import static com.shatteredpixel.shatteredpixeldungeon.levels.LevelRules.createBranchLevel;
import static com.shatteredpixel.shatteredpixeldungeon.levels.LevelRules.createStandardLevel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.DailyTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LighS;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BloodBat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.lb.BlackSoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonGirlBlue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.normal.Choco;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RedDragon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.pets.MiniCerberus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.pets.MiniSaka;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.pets.SmallLight;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.GameAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.SmallLightHeader;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfSun;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagicTorch;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.LinkLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.NormalZeroFiveLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShopBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SnowChasmLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.TombHallExitLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ZeroCityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.ZeroLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.AllSearchHollowActorLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.MorpheusBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.MoveBoxHollowActorLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.PacmanHollowActorLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.TheatreLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailySeedData;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyService;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.SubmitResultData;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndError;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndLeaderboard;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class Dungeon {
	public static boolean whiteDaymode;
	//enum of items which have limited spawns, records how many have spawned
	//could all be their own separate numbers, but this allows iterating, much nicer for bundling/initializing.


	public static boolean onlyBoxMovement(){
		return level != null && level.onlyBoxMove;
	}

	public static void setOrhMovemonet(boolean on){
		if(level != null) level.onlyBoxMove = on;
	}

	public static boolean isOrthMove(int form,int to,int width){
		int fx = form % width, fy = form / width;
		int tx = to % width, ty = to / width;
		int dx = tx - fx, dy = ty - fy;
		return (Math.abs(dx) + Math.abs(dy)) == 1;
	}


	public static enum LimitedDrops {
		//limited world drops
		STRENGTH_POTIONS,
		UPGRADE_SCROLLS,
		ARCANE_STYLI,
		BBAT,
		TRINKET_CATA,
		ENCH_STONE,
		INT_STONE,
		LAB_ROOM, //actually a room, but logic is the same
		scrollDropCount,

		//Health potion sources
		//enemies
		SWARM_HP,
		NECRO_HP,
		BAT_HP,
		WORM_HP,
		HUNR_HP,
		WARLOCK_HP,
		ICERAT_HP,
		//Demon spawners are already limited in their spawnrate, no need to limit their health drops
		//alchemy
		COOKING_HP,
		BLANDFRUIT_SEED,

		//Other limited enemy drops
		SLIME_WEP,
		SKELE_WEP,
		THEIF_MISC,
		GUARD_ARM,
		SHAMAN_WAND,

		GOLIN_RING,

		DM200_EQUIP,
		GOLEM_EQUIP,

		//containers
		VELVET_POUCH,
		SCROLL_HOLDER,
		POTION_BANDOLIER,
		MAGICAL_HOLSTER,
		BOOK_BAG,
		BLESSING_NECKLACE,
		HERB_BAG,
		KING_BAG,
		LING_BAG,

		//lore documents
		LORE_SEWERS,
		LORE_PRISON,
		LORE_CAVES,
		LORE_CITY,
		LORE_HALLS, PROP_BAG,
		WISP_PHANTOM_FIRE,
		NSR;

		public int count = 0;

		//for items which can only be dropped once, should directly access count otherwise.
		public boolean dropped(){
			return count != 0;
		}
		public void drop(){
			count = 1;
		}

		public static void reset(){
			for (LimitedDrops lim : values()){
				lim.count = 0;
			}
		}

		public static void store( Bundle bundle ){
			for (LimitedDrops lim : values()){
				bundle.put(lim.name(), lim.count);
			}
		}

		public static void restore( Bundle bundle ){
			for (LimitedDrops lim : values()){
				if (bundle.contains(lim.name())){
					lim.count = bundle.getInt(lim.name());
				} else {
					lim.count = 0;
				}

			}

			//pre-v2.2.0 saves
			if (Dungeon.version < 750
					&& Dungeon.isChallenged(Challenges.NO_SCROLLS)
					&& UPGRADE_SCROLLS.count > 0){
				//we now count SOU fully, and just don't drop every 2nd one
				UPGRADE_SCROLLS.count += UPGRADE_SCROLLS.count-1;
			}
		}

	}

	public static enum Attribute {

		MultiHP(Type.Negative,Aspect.Body),
		FasterRunner(Type.Negative,Aspect.Body),
		CrispyBody(Type.Negative,Aspect.Special),
		MagicPowerLess(Type.Negative,Aspect.Magic),
		AnotherChance(Type.Negative,Aspect.Special),
		ExtendArmor(Type.Negative,Aspect.Body);

		public boolean enabled = false;
		public int severity = 1;

		Type type;
		Aspect aspect;

		static enum Type{
			Positive,
			Negative;
		}

		static enum Aspect{
			//怪物属性
			Body,
			//炼金以及魔法相关
			Magic,
			//其他
			Special;
		}

		Attribute(Type t,Aspect a){
			type =  t;
			aspect = a;
		}

		public static void randomAttribute(){

			//随机检索出三种负面词条并启用

			ArrayList<Attribute> att_BodyA = new ArrayList<>();
			ArrayList<Attribute> att_Magic = new ArrayList<>();
			ArrayList<Attribute> att_Special = new ArrayList<>();

			for (Attribute att : values()){
				if(att.aspect == Aspect.Body) {
					att_BodyA.add(att);
				} else if (att.aspect == Aspect.Magic) {
					att_Magic.add(att);
				} else if (att.aspect == Aspect.Special) {
					att_Special.add(att);
				}
			}

			att_BodyA.get(Random.Int(0,att_BodyA.size()+1)).enabled = true;
			att_Magic.get(Random.Int(0,att_Magic.size()+1)).enabled = true;
			att_Special.get(Random.Int(0,att_Special.size()+1)).enabled = true;

		}

		public static void upgrade(Attribute att, int lvl){
			att.severity += lvl;
		}

		public static void reset(){
			for (Attribute att : values()){
				att.enabled = false;
				att.severity = 1;
			}
		}

		public static void store( Bundle bundle ){
			for (Attribute att : values()){
				bundle.put(att.name(), att.enabled);
				bundle.put(att.name(),att.severity);
			}
		}

		public static void restore( Bundle bundle ){
			for (Attribute att : values()){
				if (bundle.contains(att.name())){
					att.enabled = bundle.getBoolean(att.name());
					att.severity = bundle.getInt(att.name());
				} else {
					att.enabled = false;
					att.severity = 1;
				}

			}

		}
	}

	public static int challenges;
	public static int mobsToChampion;

	// 一次性覆盖下一次 Dungeon.init() 读取的挑战/DLC/难度。
	// 联机重生、房间新档等临时规则只影响本局，不写入 SPDSettings。
	private static boolean initRulesOverride = false;
	private static int initRulesChallenges = 0;
	private static Conducts.ConductStorage initRulesDlcs = null;
	private static Difficulty.HardStorage initRulesDifficulty = null;

	/**
	 * 覆盖下一次 {@link #init()} 读取的挑战/DLC/难度。
	 *
	 * <p>只对下一次初始化生效并自动清除；调用方不得借此修改
	 * {@link SPDSettings}，否则会污染玩家之后的单机新档。</p>
	 */
	public static void setNextInitRules(int challenges,
			Conducts.ConductStorage dlcs,
			Difficulty.HardStorage difficultys) {
		initRulesOverride = true;
		initRulesChallenges = challenges;
		initRulesDlcs = dlcs;
		initRulesDifficulty = difficultys;
	}

	/** 清除尚未消费的 init 规则覆盖（离开联机/取消开局时调用）。 */
	public static void clearNextInitRules() {
		initRulesOverride = false;
		initRulesDlcs = null;
		initRulesDifficulty = null;
	}
	private static final String GENERATED_LEVELS = "generated_levels";
	private static final String GOLD = "gold";
	private static final String ENERGY		= "energy";
	private static final String RUSHGOLD = "rushgold";

	public static Level level;
	public static int cycle;
	public static QuickSlot quickslot = new QuickSlot();

	public static int depth;
	//determines path the hero is on. Current uses:
	// 0 is the default path
	// 1 is for quest sub-floors
	public static int branch;

	//keeps track of what levels the game should try to load instead of creating fresh
	public static ArrayList<Integer> generatedLevels = new ArrayList<>();

	public static int gold;

	public static int rushgold;

	public static int energy;

	public static int anCityQuestLevel;

	public static boolean anCityQuestProgress;

	//TODO 备用
	public static boolean anCityQuest2Progress;

	public static final String TEMP_FILE = "temp.dat";

	public static HashSet<Integer> chapters;

	public static SparseArray<ArrayList<Item>> droppedItems;

	//first variable is only assigned when game is started, second is updated every time game is saved
	public static int initialVersion;
	public static int version;

	public static boolean daily;
	public static boolean dailyReplay;
	public static String customSeedText = "";
	public static long seed;

	/**
	 * 内存态种子覆盖（查种器专用）。
	 * 查种循环会频繁切换种子，若每次都写入 SPDSettings(Preferences) 并 flush 磁盘，
	 * 每个种子一次 IO 会把搜索拖到几乎无法推进（表现为"卡死"）。
	 * 设置本字段后 init() 优先使用它（不写 Preferences）；-1 表示未启用。
	 * 查种结束（含中断）必须复位为 -1，避免污染正常游戏。
	 */
	public static long overrideSeed = -1;

	//we initialize the seed separately so that things like interlevelscene can access it early
	public static void initSeed(){
		if (!SPDSettings.customSeed().isEmpty()){
			customSeedText = SPDSettings.customSeed();
			seed = DungeonSeed.convertFromText(customSeedText);
		} else {
			customSeedText = "";
			seed = DungeonSeed.randomSeed();
		}
	}

	public static boolean isChallenged( int mask ) {
		return (challenges & mask) != 0;
	}

	public static boolean levelHasBeenGenerated(int depth, int branch){
		// 大同步线：访客已缓存房主快照的楼层也视为“已生成”，走 loadLevel 而不是本地 newLevel。
		return generatedLevels.contains(depth + 1000*branch)
				|| Mp.get().hasSyncedLevel(depth, branch);
	}

	public static Level newLevel() {

		Dungeon.level = null;
		Actor.clear();

		Level level;
		if (branch == 0) level = createStandardLevel();
		else level = createBranchLevel();


		//dead end levels get cleared, don't count as generated
		if (!(level instanceof DeadEndLevel)){
			//this assumes that we will never have a depth value outside the range 0 to 999
			// or -500 to 499, etc.
			if (!generatedLevels.contains(depth + 1000*branch)) {
				generatedLevels.add(depth + 1000 * branch);
			}

			if (depth > Statistics.deepestFloor && branch == 0) {
				Statistics.deepestFloor = depth;

				if (Statistics.qualifiedForNoKilling) {
					Statistics.completedWithNoKilling = true;
				} else {
					Statistics.completedWithNoKilling = false;
				}
			}
		}

		//Statistics.qualifiedForBossRemainsBadge = false;
		GameAPI.CodeCallback_OnLevelPreCreate( level );
		level.create();
		GameAPI.CodeCallback_OnLevelCreation( level );

		// 联机：标记本次是首次生成的新楼层，供 Mp 在该层切换完成后保存初始层档
		if (!(level instanceof DeadEndLevel)) {
			Mp.get().markFreshLevel(depth, branch);
		} else {
			Mp.get().clearFreshLevel();
		}

		if (branch == 0) Statistics.qualifiedForNoKilling = !bossLevel();
		Statistics.qualifiedForBossChallengeBadge = false;

		return level;
	}

	public static boolean trinketCataNeeded(){
		//one trinket catalyst on floors 1-3
		return depth < 5 && depth != 0 && !LimitedDrops.TRINKET_CATA.dropped() && Random.Int(4-depth) == 0
				&& !com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().isCoopCatalystSpawned();
	}

	public static long seedCurDepth(){
		return seedForDepth(depth, branch);
	}

	public static long seedForDepth(int depth, int branch){
		int lookAhead = depth;
		lookAhead += 30*branch; //Assumes depth is always 1-30, and branch is always 0 or higher

		Random.pushGenerator( seed );

		for (int i = 0; i < lookAhead; i ++) {
			Random.Long(); //we don't care about these values, just need to go through them
		}
		long result = Random.Long();

		Random.popGenerator();
		return result;
	}

	public static boolean FireLevel() {
		return depth == 7 || depth == 9;
	}

	public static boolean NyzshopOnLevel() {
		return depth == 12;
	}


	public static boolean AutoShopLevel() {
		return depth == 7 || depth == 12 || depth == 17 || depth == 22;
	}
	//圣域保护
	public static boolean GodWaterLevel() {
		return depth == 1 ||depth == 2||depth == 3||depth == 4;
	}

	//监狱保护
	public static boolean PrisonWaterLevel() {
		return depth == 6 ||depth == 7||depth == 8||depth == 9;
	}

	//冰雪祝福
	public static boolean ColdWaterLevel() {
		return depth == 11 ||depth == 12||depth == 13||depth == 14;
	}

	public static boolean shopOnLevel() {
		return depth == 6 || depth == 11 || depth == 16;
	}

	public static boolean RDXLCLevel() {
		//12，18，22，24，32，40
		return depth == 12 || depth == 18|| depth == 22 ||  depth == 24 || depth == 32|| depth == 40;
	}

	public static boolean noLEvelsLeft() {
		//13 17 33 42
		return depth == 13 || depth == 17 || depth == 33 || depth == 42;
	}

	public static boolean shopRushLevel() {
		return depth == 12 || depth == 18|| depth == 22 ||  depth == 24 || depth == 32|| depth == 40;
	}

	public static boolean exgoldLevel() {
		return depth == 3 || depth == 7 || depth == 13 || depth == 17;
	}

	//Todo Roll 一下
	public static boolean RollLevel() {
		return depth == 6 || depth == 11 || depth == 16|| depth == 21;
	}

	public static boolean RDLCLevel() {
		return depth == 27 || depth == 28 || depth == 29 || depth == 30;
	}

	public static boolean iceLevel() {
		return depth > 5 && depth < 16;
	}

	public static boolean aqiLevel() {
		return depth == 4 || depth == 8 || depth == 13 || depth == 18;
	}

	public static boolean sbbossLevel() {
		return sbbossLevel( depth );
	}

	public static boolean sbbossLevel( int depth ) {
		return depth == 7 || depth == 17 || depth == 21 || depth == 29 || depth == 33 || depth == 37;
	}

	// 判断是否是Boss层
	public static boolean RushBossLevel(int depth) {
		int[] bossLevels = {1, 3, 5, 7, 9, 11, 13,15, 17,19, 21, 23, 25, 27, 29, 31, 33, 35, 37, 39, 42};
		for (int level : bossLevels) {
			if (depth == level) {
				return true;
			}
		}
		return false;
	}

	public static boolean RushBossLevel() {
		return RushBossLevel( depth );
	}

	public static boolean bossLevel() {
		return bossLevel( depth );
	}


	public static boolean bossLevel( int depth ) {
		return depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth == 25|| depth == 31 || depth == -15| depth == -31;
	}

	public static int escalatingDepth() {
		switch (cycle) {
			case 0:
				return depth;
			case 1:
				return (int) (depth * 1.4f + 31);
			case 2:
				return depth * 5 + 200;
			case 3:
				return depth * 50 + 2500;
			case 4:
				return depth * 100 + 4300;
		}
		return depth;
	}

	//value used for scaling of damage values and other effects.
	//is usually the dungeon depth, but can be set to 26 when ascending
	public static int scalingDepth(){
		if (Dungeon.hero != null && Dungeon.hero.buff(AscensionChallenge.class) != null){
			return 26;
		} else {
			return depth;
		}
	}

	public static boolean interfloorTeleportAllowed(){
        return !Dungeon.level.locked
                && !(Dungeon.level instanceof MiningLevel)
                && !(Dungeon.level instanceof TheatreLevel)
				&& !(Dungeon.level instanceof ZeroLevel)
				&& !(Dungeon.level instanceof NormalZeroFiveLevel)
				&& !(Dungeon.level instanceof ZeroCityLevel)
                && !(Dungeon.level instanceof MorpheusBossLevel)
                && !(Dungeon.level instanceof PacmanHollowActorLevel)
                && !(Dungeon.level instanceof MoveBoxHollowActorLevel)
                && !(Dungeon.level instanceof AllSearchHollowActorLevel)
                && (Dungeon.hero == null || Dungeon.hero.belongings.getItem(Amulet.class) == null) && !(Dungeon.level instanceof ShopBossLevel) && !(Dungeon.level instanceof LinkLevel) && !(Dungeon.level instanceof SnowChasmLevel);
    }

	// switchLevel 进入新层时，英雄行动时间（Actor.time）的处理方式。
	/** 刷新到当前时间（Actor.init() 后 now=0）。默认值，用于复活、重置等非换层保留的程序性切层。 */
	public static final int HERO_TIME_REFRESH = 0;
	/** 原样保留英雄携带的行动时间（含小数回合进度）。用于 InterlevelScene 的所有换层/读档：
	 *  回合盘相位随英雄保留，不因换层或退出重进被清零，也不会白赚时间。 */
	public static final int HERO_TIME_KEEP = 1;

	public static void switchLevel( final Level level, int pos ) {
		switchLevel( level, pos, HERO_TIME_REFRESH );
	}

	public static void switchLevel( final Level level, int pos, int heroTimeMode ) {

		//Position of -2 specifically means trying to place the hero the exit
		if (pos == -2){
			LevelTransition t = level.getTransition(LevelTransition.Type.REGULAR_EXIT);
			if (t != null) pos = t.cell();
		}

		//Place hero at the entrance if they are out of the map (often used for pos = -1)
		// or if they are in invalid terrain terrain (except in the mining level, where that happens normally)
		if (pos < 0 || pos >= level.length() || level.invalidHeroPos(pos)){
			pos = level.getTransition(null).cell();
		}

		PathFinder.setMapSize(level.width(), level.height());

		Dungeon.level = level;
		hero.pos = pos;

		// 委托怪在换层时加入，避免改变 Level.create() 的随机序列及查种结果。
		Choco.Quest.spawnIfNeeded(level);

		if (hero.buff(AscensionChallenge.class) != null){
			hero.buff(AscensionChallenge.class).onLevelSwitch();
		}

		if (!LimitedDrops.BBAT.dropped() && hero.isClass(ROGUE)){
			LimitedDrops.BBAT.drop();
			ArrayList<Integer> respawnPoints = new ArrayList<>();

			for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
				int p = 0;
				if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
					respawnPoints.add( p );
				}
			}
			if (!respawnPoints.isEmpty()) {
				BloodBat bat = new BloodBat();
				bat.pos = respawnPoints.get(Random.index(respawnPoints));
				bat.state = bat.WANDERING;
				Dungeon.level.mobs.add( bat );
				Actor.add( bat );

				//TODO PET
				MiniSaka saka = new MiniSaka();
				saka.pos = respawnPoints.get(Random.index(respawnPoints));
				saka.state = bat.WANDERING;
				Dungeon.level.mobs.add( saka );
				Actor.add( saka );

				MiniCerberus cerberus = new MiniCerberus();
				cerberus.pos = respawnPoints.get(Random.index(respawnPoints));
				cerberus.state = bat.WANDERING;
				Dungeon.level.mobs.add( cerberus );
				Actor.add( cerberus );
			}
		}

		Mob.restoreAllies( level, pos );

		Actor.init();

		// 换层/读档时英雄行动时间的处理：
		//  - HERO_TIME_KEEP：原样保留英雄携带的行动时间（含小数回合进度）。换层（上下楼/坠落/传送返回）
		//    之前 Level.beforeTransition() 已不再调用 hero.spendToWhole() 把小数向上取整，英雄在切换瞬间
		//    是最早的 actor（time == now），经 Actor.fixTime() 按整数平移后到达新层时 time = 小数相位 f < 1：
		//    - 新生成层的怪物在 time=0，最多先行动一次，随后英雄在 f（同一回合内）行动，不会跳过回合；
		//    - 回合盘 (1f - Actor.now()%1f)%1f 的小数相位不变（不会因换层被清零，也不会白赚时间）；
		//    - 坠落时 Chasm.Falling 被刷新到 now=0 且 VFX_PRIO 优先级更高，落地后立刻结算坠落伤害。
		//    读档恢复（restore）同样必须保留存档里的行动时间，否则退出重进会把回合盘清零、白赚小数回合。
		//  - HERO_TIME_REFRESH：刷新到 now（Actor.init() 后为 0）。仅保留给 2 参路径（复活、重置等程序性切层）。
		if (hero != null) {
			if (heroTimeMode != HERO_TIME_KEEP) {
				hero.timeToNow();
			}
			// 坠楼落地伤害由 Chasm.Falling buff 结算：换层后重新登记并刷新到当前时间，
			// 保证它按 VFX_PRIO 先于英雄行动处理，否则会延迟一回合才扣血
			Chasm.Falling falling = hero.buff(Chasm.Falling.class);
			if (falling != null) {
				Actor.add(falling);
				falling.timeToNow();
			}
		}

		level.addRespawner();

		for(Mob m : level.mobs){
			if (m.pos == hero.pos && !Char.hasProp(m, Char.Property.IMMOVABLE)){
				//displace mob
				for(int i : PathFinder.NEIGHBOURS8){
					if (Actor.findChar(m.pos+i) == null && level.passable[m.pos + i]){
						m.pos += i;
						break;
					}
				}
			}
		}

		hero.refreshViewDistance();

		hero.clearPendingActionsForLevelSwitch();
		LevelSwitchListener.onLevelSwitch();
		observe();
		try {
			saveAll();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
			/*This only catches IO errors. Yes, this means things can go wrong, and they can go wrong catastrophically.
			But when they do the user will get a nice 'report this issue' dialogue, and I can fix the bug.*/
		}

		Mp.get().onLevelSwitched(level);
	}

	public static void dropToChasm( Item item ) {
		int depth;
		if(Dungeon.branch != 0){
			 depth = Dungeon.depth;
		} else {
			 depth = Dungeon.depth + 1;
		}
		ArrayList<Item> dropped = Dungeon.droppedItems.get( depth );
		if (dropped == null) {
			Dungeon.droppedItems.put( depth, dropped = new ArrayList<>() );
		}
		dropped.add( item );
	}

	public static boolean posNeeded() {
		//2 POS each floor set
		int posLeftThisSet = 2 - (LimitedDrops.STRENGTH_POTIONS.count - (depth / 5) * 2);
		if (posLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);

		//pos drops every two floors, (numbers 1-2, and 3-4) with a 50% chance for the earlier one each time.
		int targetPOSLeft = 2 - floorThisSet/2;
		if (floorThisSet % 2 == 1 && Random.Int(2) == 0) targetPOSLeft --;

		if (targetPOSLeft < posLeftThisSet) return true;
		else return false;

	}

	public static boolean souNeeded() {

		// 排除非BR模式、Boss层、第0层、分支层等
		if ((depth < 2 && Statistics.bossRushMode) || Dungeon.RushBossLevel(depth) && Statistics.bossRushMode) {
			return false;
		}
		if (Dungeon.RDLCLevel()) return false;
		if (depth == 0) return false;
		if (Dungeon.branch != 0) return false;

		// 仅在BR模式下启用新逻辑
		if (Statistics.bossRushMode) {
			// 总随机卷轴配额为14
			final int totalRandomSOU = 14;
			int generated = LimitedDrops.UPGRADE_SCROLLS.count;

			// 如果已生成足够，直接返回false
			if (generated >= totalRandomSOU) return false;

			// 计算剩余有效层数（从当前层到41层，排除Boss层）
			int remainingValidFloors = 0;
			for (int d = depth; d <= 41; d++) {
				if (!Dungeon.RushBossLevel(d)) {
					remainingValidFloors++;
				}
			}

			// 剩余需要生成的卷轴数量
			int remainingQuota = totalRandomSOU - generated;

			// 概率 = 剩余配额 / 剩余有效层数
			// 保证在剩余层数中均匀分配剩余卷轴
			return Random.Int(remainingValidFloors) < remainingQuota;
		}

		// 原逻辑（非BR模式）
		int souLeftThisSet = 3 - (LimitedDrops.UPGRADE_SCROLLS.count - (depth / 5) * 3);
		if (souLeftThisSet <= 0) return false;
		int floorThisSet = (depth % 5);
		return Random.Int(5 - floorThisSet) < souLeftThisSet;
	}

	public static boolean asNeeded() {
		//1 AS each floor set
		int asLeftThisSet = 1 - (LimitedDrops.ARCANE_STYLI.count - (depth / 5));
		if (asLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < asLeftThisSet;
	}

	public static boolean enchStoneNeeded(){
		//1 enchantment stone, spawns on chapter 2 or 3
		if (!LimitedDrops.ENCH_STONE.dropped()){
			int region = 1+depth/5;
			if (region > 1){
				int floorsVisited = depth - 5;
				if (floorsVisited > 4) floorsVisited--; //skip floor 10
				return Random.Int(9-floorsVisited) == 0; //1/8 chance each floor
			}
		}
		return false;
	}

	public static boolean intStoneNeeded(){
		//one stone on floors 1-3
		return depth < 5 && !LimitedDrops.INT_STONE.dropped() && Random.Int(4-depth) == 0;
	}

	public static boolean labRoomNeeded(){
		//one laboratory each floor set, in floor 3 or 4, 1/2 chance each floor
		int region = 1+depth/5;
		if (region > LimitedDrops.LAB_ROOM.count){
			int floorThisRegion = depth%5;
			if (floorThisRegion >= 4 || (floorThisRegion == 3 && Random.Int(2) == 0)){
				return true;
			}
		}
		return false;
	}

	private static final String INIT_VER	= "init_ver";
	public  static final String VERSION		= "version";
	private static final String SEED		= "seed";
	private static final String CUSTOM_SEED	= "custom_seed";
	private static final String DAILY	    = "daily";
	private static final String DAILY_REPLAY= "daily_replay";
	private static final String CHALLENGES	= "challenges";
	private static final String MOBS_TO_CHAMPION	= "mobs_to_champion";
	private static final String HERO		= "hero";
	private static final String DEPTH		= "depth";
	private static final String BRANCH		= "branch";
	private static final String DROPPED = "dropped%d";
	private static final String PORTED = "ported%d";
	private static final String LEVEL = "level";
	private static final String LIMDROPS = "limited_drops";
	private static final String CHAPTERS = "chapters";
	private static final String QUESTS = "quests";
	private static final String BADGES = "badges";
	private static final String MOBS_TO_STATELING = "mobs_to_stateling";
	private static final String ZBADGES = "z-badges";
	private static final String DLCS = "dlcs";
	private static final String DIFFICULTY = "difficulty";

	private static final String NCITY       = "NCITY";

	private static final String NCITYPROGESS       = "NCITYPROGESS";
	private static final String NCITYPROGESS2       = "NCITYPROGESS2";

	public static int mobsToStateLing;
	public static Hero hero;

	//MLPD
	public static Conducts.ConductStorage dlcs = new Conducts.ConductStorage();
	public static Difficulty.HardStorage difficultys = new Difficulty.HardStorage();

	public static void saveLevel( int save ) throws IOException {
		Bundle bundle = new Bundle();
		bundle.put( LEVEL, level );

		FileUtils.bundleToFile(GamesInProgress.depthFile( save, depth, branch ), bundle);
	}

	public static void saveAll() throws IOException {
		// 联机观战：当前 Dungeon.level/hero.pos 可能是临时的观战预览层，
		// 不能写进玩家自己的存档；退出观战恢复原层后再正常保存。
		if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().isSpectating()) {
			return;
		}
		// 演示世界不写真实存档
		if (com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.demoMode) return;
		if (hero != null && (hero.isAlive() || WndResurrect.instance != null
				|| com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get().shouldPersistDeadHero())) {

			Actor.fixTime();
			updateLevelExplored();
			saveGame( GamesInProgress.curSlot );
			saveLevel( GamesInProgress.curSlot );

			GamesInProgress.set( GamesInProgress.curSlot,hero,dlcs,difficultys );

		}
	}

	public static void loadGame( int save ) throws IOException {
		loadGame( save, true );
	}

	public static void init() {

		initialVersion = version = Game.versionCode;
		if (initRulesOverride) {
			challenges = initRulesChallenges;
			dlcs = initRulesDlcs != null
					? initRulesDlcs
					: new Conducts.ConductStorage(SPDSettings.dlc());
			difficultys = initRulesDifficulty != null
					? initRulesDifficulty
					: new Difficulty.HardStorage(SPDSettings.difficulty());
			clearNextInitRules();
		} else {
			challenges = SPDSettings.challenges();

			//娱乐模式
			dlcs =  new Conducts.ConductStorage(SPDSettings.dlc());

			//难度模式
			difficultys = new Difficulty.HardStorage(SPDSettings.difficulty());
		}

		//TitleScene.Reusable = false;

		BloodBat.level = 1;

		//TitleScene.NightDay = false;

		mobsToChampion = -1;
		mobsToStateLing = -1;


		if (overrideSeed >= 0) {
			// 查种器内存态种子：避免每次测试写 Preferences 造成磁盘 IO 卡死
			customSeedText = DungeonSeed.convertToCode(overrideSeed);
			seed = overrideSeed;
		} else if (!SPDSettings.customSeed().isEmpty()) {
			customSeedText = SPDSettings.customSeed();
			seed = DungeonSeed.convertFromText(customSeedText);
		} else if(Dungeon.daily || Dungeon.dailyReplay){
			DailyImpl.getService().fetchTodaySeed(new DailyService.DailyResultCallback<DailySeedData>() {
				@Override
				public void onSuccess(DailySeedData result) {
					seed = result.seed;
				}

				@Override
				public void onFailure(String error) {
					Game.runOnRenderThread(new Callback() {
											   @Override
											   public void call() {
												   ShatteredPixelDungeon.scene().addToFront(new WndError(error));
											   }
										   }
					);

				}
			});
		} else {
			customSeedText = "";
			seed = DungeonSeed.randomSeed();
		}

		Actor.clear();
		Actor.resetNextID();

		//offset seed slightly to avoid output patterns
		Random.pushGenerator( seed+1 );

		Scroll.initLabels();
		Potion.initColors();
		Ring.initGems();

		SpecialRoom.initForRun();
		SecretRoom.initForRun();

		Generator.fullReset();

		Random.resetGenerators();

		Statistics.reset();
		Notes.reset();

		quickslot.reset();
		QuickSlotButton.reset();
		//Toolbar.swappedQuickslots = false;

		depth = 0;
		branch = 0;
		generatedLevels.clear();

		anCityQuestLevel = 18;

		anCityQuestProgress = false;
		anCityQuest2Progress = false;

		gold = 0;
		energy = 0;
		rushgold = 0;

		droppedItems = new SparseArray<>();

		LimitedDrops.reset();

		chapters = new HashSet<>();

		Ghost.Quest.reset();
		Choco.Quest.reset();
		Wandmaker.Quest.reset();
		Blacksmith.Quest.reset();

		DragonGirlBlue.Quest.reset();

		Imp.Quest.reset();
		RedDragon.Quest.reset();
		hero = new Hero();
		hero.live();

		Badges.reset();

		GamesInProgress.selectedClass.initHero( hero );
	}

	public static Level loadLevel( int save ) throws IOException {

		Dungeon.level = null;
		Actor.clear();
		Mp.get().clearFreshLevel();   // 读旧层档不是新生成，避免误抓初始快照
		// 楼层主控：房主进入离层前先向该层主控请求最新层档。
		Mp.get().beforeHostLoadFloor(depth, branch);

		// 大同步线：访客换层前先向房主请求最新快照（房主在该层时会先 saveAll），
		// 避免使用上次离开该层时的旧快照导致物品/地形残留。失败时短暂超时后回退缓存。
		Mp.get().awaitFreshFloorSnapshot(depth, branch, 1500L);

		// 大同步线：访客优先读取房主快照；没有快照时回退本地层档，并向房主请求一份。
		Bundle bundle = Mp.get().loadSyncedLevelBundle(depth, branch);
		boolean fromHostSnapshot = bundle != null;
		if (bundle == null) {
			bundle = FileUtils.bundleFromFile( GamesInProgress.depthFile( save, depth, branch ));
		}

		Level level = (Level)bundle.get( LEVEL );

		Bundle mainGameBundle = FileUtils.bundleFromFile(GamesInProgress.gameFile(save));
		if (mainGameBundle.contains("clone_id_shift")){
			level.mobs.clear();
			level.heaps.clear();
		}

		if (level == null){
			throw new IOException();
		} else {
			if (fromHostSnapshot) {
				int code = depth + 1000 * branch;
				if (!generatedLevels.contains(code)) {
					generatedLevels.add(code);
				}
				Mp.syncLog("loadLevel from host snapshot d=%d b=%d", depth, branch);
			} else {
				Mp.get().noteLevelLoad(depth, branch);
			}
			return level;
		}
	}

	public static void deleteGame( int save, boolean deleteLevels ) {

		if (deleteLevels) {
			String folder = GamesInProgress.gameFolder(save);
			for (String file : FileUtils.filesInDir(folder)){
				if (file.contains("depth")){
					FileUtils.deleteFile(folder + "/" + file);
				}
			}
		}

		FileUtils.overwriteFile(GamesInProgress.gameFile(save), 1);

		GamesInProgress.delete( save );
	}

	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.depth = bundle.getInt( DEPTH );
		info.version = bundle.getInt( VERSION );
		info.challenges = bundle.getInt( CHALLENGES );
		info.seed = bundle.getLong( SEED );
		info.customSeed = bundle.getString( CUSTOM_SEED );
		info.daily = bundle.getBoolean( DAILY );
		info.dailyReplay = bundle.getBoolean( DAILY_REPLAY );
		info.name = bundle.contains("name") ? bundle.getString("name") : "";
		Hero.preview( info, bundle.getBundle( HERO ) );
		Statistics.preview( info, bundle );
	}

	public static void fail( Object cause ) {
		// 标题演示：试玩中的死亡不计入排行榜/统计/成就
		if (GameScene.demoMode) return;
		if (WndResurrect.instance == null) {
			updateLevelExplored();
			Statistics.gameWon = false;
			if(!Dungeon.isDLC(Conducts.Conduct.DEV)) {
				Rankings.INSTANCE.submit(false, cause);
				takeDailySnapshot( cause, false );
				GameRecordChallenges(false);
			}
		}
	}

	public static void win( Object cause ) {
		// 标题演示：试玩成绩不计入排行榜/统计/成就
		if (GameScene.demoMode) return;

		updateLevelExplored();
		Statistics.gameWon = true;

		hero.belongings.identify();
		if(!Dungeon.isDLC(Conducts.Conduct.DEV)) {
			Rankings.INSTANCE.submit(true, cause);
			takeDailySnapshot( cause, true );
			GameRecordChallenges(true);
		}
	}

	private static void takeDailySnapshot( Object cause, boolean won) {
		if (!daily) return;

		DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
		Bundle snapshot = new Bundle();
		// 每日成绩必须使用“每日”口径重新计算（不应用自定义种子 0.5 倍惩罚），
		// 不能依赖 Dungeon.daily 在 Rankings.submit() 计算分数时仍为 true。
		// 旧客户端在这里提交过一半的分数，服务端需要按组件重新校准。
		Rankings.INSTANCE.calculateScore(true);
		snapshot.put(HERO, hero);
		// 记录本局获得的徽章，排行榜详情页的“成就”页需要它。
		Bundle badges = new Bundle();
		Badges.saveLocal(badges);
		snapshot.put("badges", badges);
		Statistics.storeInBundle(snapshot);
		snapshot.put(DAILY, true);
		snapshot.put(DAILY_REPLAY, dailyReplay);
		Dungeon.dlcs.storeInBundle(snapshot);
		snapshot.put(CHALLENGES, challenges);
		snapshot.put("date", format.format(new Date(Game.realTime)));
		snapshot.put("game_version", Dungeon.initialVersion);
		snapshot.put(SEED, seed);
		snapshot.put(CUSTOM_SEED, customSeedText);
		snapshot.put(DEPTH, depth);
		snapshot.put("cause", cause instanceof Class ? (Class) cause : cause.getClass());
		snapshot.put("won", won);

		// 每日结算：记录最终状态并上传追踪事件
		DailyTracker.onRunEnd(won);

		try {
			FileUtils.bundleToFile(TEMP_FILE, snapshot);
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}

		DailyImpl.getService().submitScore(snapshot, new DailyService.DailyResultCallback<SubmitResultData>() {
			@Override
			public void onSuccess(SubmitResultData result) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						String title,message;
						Image image;
						if(result.isSuccess()){
							image = Icons.get(Icons.INFO);
							title = Messages.get( WndLeaderboard.class,"submit_success" );
							message = Messages.get( WndLeaderboard.class,"submit_result", result.data.rank, result.data.totalPlayers );
							FileUtils.overwriteFile(TEMP_FILE, 1);
						}else {
							image = Icons.get(Icons.WARNING);
							title = Messages.get( WndLeaderboard.class,"submit_failed" );
							message = result.getDisplayMessage();
						}

						ShatteredPixelDungeon.scene().addToFront( new WndTitledMessage( image, title, message ){
							@Override
							public void onBackPressed() {
								super.onBackPressed();
							}
						});
					}
				});

			}

			@Override
			public void onFailure(String error) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						ShatteredPixelDungeon.scene().addToFront( new WndError( error ) );
					}
				});
			}
		});
	}

	public static void updateLevelExplored(){
		if (branch == 0 && level instanceof RegularLevel && !Dungeon.bossLevel()){
			Statistics.floorsExplored.put( depth, level.isLevelExplored(depth));
		}
	}

	//default to recomputing based on max hero vision, in case vision just shrank/grew
	public static void observe(){

		int dist = Math.max(Dungeon.hero.viewDistance, Dungeon.hero.viewDistance + Statistics.BzmdrCJHeroViewDistance);

		dist *= (1f + 0.25f*Dungeon.hero.pointsInTalent(Talent.FARSIGHT));

		if (Dungeon.hero.buff(MagicalSight.class) != null || level instanceof TombHallExitLevel && hero.pos < 314){
			dist = Math.max( dist, MagicalSight.DISTANCE );
		}

		observe( dist+1 );
	}

	public static void observe( int dist ) {

		if (level == null) {
			return;
		}

		// 观战：使用被观战者视野渲染，且不把视野并入 visited/mapped。
		if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
				.applySpectatorFov(level)) {
			return;
		}

		level.updateFieldOfView(hero, level.heroFOV);

		int x = hero.pos % level.width();
		int y = hero.pos / level.width();

		//left, right, top, bottom
		int l = Math.max( 0, x - dist );
		int r = Math.min( x + dist, level.width() - 1 );
		int t = Math.max( 0, y - dist );
		int b = Math.min( y + dist, level.height() - 1 );

		int width = r - l + 1;
		int height = b - t + 1;

		int pos = l + t * level.width();

		for (int i = t; i <= b; i++) {
			BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
			pos+=level.width();
		}

		GameScene.updateFog(l, t, width, height);

		if (hero.buff(MindVision.class) != null){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof Mimic && m.alignment == Char.Alignment.NEUTRAL && ((Mimic) m).stealthy()){
					continue;
				}

				BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
				//updates adjacent cells too
				GameScene.updateFog(m.pos, 2);
			}
		}

//		if(hero.buff(MageHand.HandWareness.class) != null){
//			for (Mob m : level.mobs.toArray(new Mob[0])){
//				if (m instanceof MageHand) {
//					BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
//					BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
//					BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
//					GameScene.updateFog(m.pos, 2);
//				}
//			}
//		}

		for (Mob m : level.mobs.toArray(new Mob[0])){
			if (m instanceof BlackSoul) {
				BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
				GameScene.updateFog(m.pos, 2);
			}
		}

		if(hero.buff(SmallLightHeader.SAwareness.class) != null){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof SmallLight) {
					BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
					BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
					BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
					GameScene.updateFog(m.pos, 2);
				}
			}
		}

		if (hero.buff(MindVision.class) != null){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				BArray.or( level.visited, level.heroFOV, m.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, m.pos - 1 + level.width(), 3, level.visited );
				//updates adjacent cells too
				GameScene.updateFog(m.pos, 2);
			}
		}

		if (hero.buff(Awareness.class) != null){
			for (Heap h : level.heaps.valueList()){
				BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
				BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
				GameScene.updateFog(h.pos, 2);
			}
		}

		for (TalismanOfForesight.CharAwareness c : hero.buffs(TalismanOfForesight.CharAwareness.class)){
			Char ch = (Char) Actor.findById(c.charID);
			if (ch == null || !ch.isAlive()) continue;
			BArray.or( level.visited, level.heroFOV, ch.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, ch.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, ch.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(ch.pos, 2);
		}

		for (TalismanOfForesight.HeapAwareness h : hero.buffs(TalismanOfForesight.HeapAwareness.class)){
			if (Dungeon.depth != h.depth || Dungeon.branch != h.branch) continue;
			BArray.or( level.visited, level.heroFOV, h.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, h.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, h.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(h.pos, 2);
		}

		for (RevealedArea a : hero.buffs(RevealedArea.class)){
			if (Dungeon.depth != a.depth || Dungeon.branch != a.branch) continue;
			BArray.or( level.visited, level.heroFOV, a.pos - 1 - level.width(), 3, level.visited );
			BArray.or( level.visited, level.heroFOV, a.pos - 1, 3, level.visited );
			BArray.or( level.visited, level.heroFOV, a.pos - 1 + level.width(), 3, level.visited );
			GameScene.updateFog(a.pos, 2);
		}

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfWarding.Ward
					|| ch instanceof WandOfRegrowth.Lotus
					|| ch instanceof SpiritHawk.HawkAlly
					|| ch instanceof SmallLight){
				x = ch.pos % level.width();
				y = ch.pos / level.width();

				//left, right, top, bottom
				dist = ch.viewDistance+1;
				l = Math.max( 0, x - dist );
				r = Math.min( x + dist, level.width() - 1 );
				t = Math.max( 0, y - dist );
				b = Math.min( y + dist, level.height() - 1 );

				width = r - l + 1;
				height = b - t + 1;

				pos = l + t * level.width();

				for (int i = t; i <= b; i++) {
					BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
					pos+=level.width();
				}
				GameScene.updateFog(ch.pos, dist);
			}
		}

		for(Actor actor : Actor.all()){
			if(actor instanceof WandOfSun.MiniSun){
				WandOfSun.MiniSun sun = (WandOfSun.MiniSun) actor;
				x = sun.pos % level.width();
				y = sun.pos / level.width();

				//left, right, top, bottom
				dist = sun.viewDistance+1;
				l = Math.max( 0, x - dist );
				r = Math.min( x + dist, level.width() - 1 );
				t = Math.max( 0, y - dist );
				b = Math.min( y + dist, level.height() - 1 );

				width = r - l + 1;

				pos = l + t * level.width();

				for (int i = t; i <= b; i++) {
					BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
					pos+=level.width();
				}
				GameScene.updateFog(sun.pos, dist);
			}
		}

		GameScene.afterObserve();
	}

	//we store this to avoid having to re-allocate the array with each pathfind
	private static boolean[] passable;

	private static void setupPassable(){
		if (passable == null || passable.length != Dungeon.level.length())
			passable = new boolean[Dungeon.level.length()];
		else
			BArray.setFalse(passable);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars){
		return findPassable(ch, pass, vis, chars, chars);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars, boolean considerLarge){
		setupPassable();
		if (ch.flying || ch.buff( Amok.class ) != null) {
			BArray.or( pass, Dungeon.level.avoid, passable );
		} else {
			System.arraycopy( pass, 0, passable, 0, Dungeon.level.length() );
		}

		if (considerLarge && Char.hasProp(ch, Char.Property.LARGE)){
			BArray.and( passable, Dungeon.level.openSpace, passable );
		}

		ch.modifyPassable(passable);

		if (chars) {
			for (Char c : Actor.chars()) {
				if (vis[c.pos]) {
					passable[c.pos] = false;
				}
			}
		}

		return passable;
	}

	public static PathFinder.Path findPath(Char ch, int to, boolean[] pass, boolean[] vis, boolean chars) {

		return PathFinder.find( ch.pos, to, findPassable(ch, pass, vis, chars) );

	}

	public static int findStep(Char ch, int to, boolean[] pass, boolean[] visible, boolean chars ) {

		if (Dungeon.level.adjacent( ch.pos, to )) {
			return Actor.findChar( to ) == null && pass[to] ? to : -1;
		}

		return PathFinder.getStep( ch.pos, to, findPassable(ch, pass, visible, chars) );

	}

	public static void saveGame(int save) {
		try {
			Bundle bundle = new Bundle();

			bundle.put(INIT_VER, initialVersion);
			bundle.put(VERSION, version = Game.versionCode);
			bundle.put(SEED, seed);
			bundle.put(CUSTOM_SEED, customSeedText);
			bundle.put(DAILY, daily);
			bundle.put(DAILY_REPLAY, dailyReplay);
			bundle.put(CHALLENGES, challenges);
			Dungeon.challenges = bundle.getInt(CHALLENGES);
			//DLC模式
			bundle.put(DLCS, dlcs);
			dlcs.storeInBundle(bundle);
			difficultys.storeInBundle(bundle);
			//HARD选择
			bundle.put(DIFFICULTY, difficultys);
			Bundle z_badges = new Bundle();
			PaswordBadges.saveLocal(z_badges);
			bundle.put(NCITY, anCityQuestLevel);

			bundle.put(NCITYPROGESS, anCityQuestProgress);
			bundle.put(NCITYPROGESS2, anCityQuest2Progress);

			bundle.put(ZBADGES, z_badges);

			bundle.put(MOBS_TO_CHAMPION, mobsToChampion);

			bundle.put(MOBS_TO_STATELING, mobsToStateLing);
			bundle.put(HERO, hero);
			bundle.put(DEPTH, depth);
			bundle.put(BRANCH, branch);

			bundle.put(GOLD, gold);

			bundle.put(RUSHGOLD, rushgold);

			bundle.put(ENERGY, energy);

			for (int d : droppedItems.keyArray()) {
				bundle.put(Messages.format(DROPPED, d), droppedItems.get(d));
			}

			quickslot.storePlaceholders( bundle );

			Bundle limDrops = new Bundle();
			LimitedDrops.store( limDrops );
			bundle.put ( LIMDROPS, limDrops );

			int count = 0;
			int ids[] = new int[chapters.size()];
			for (Integer id : chapters) {
				ids[count++] = id;
			}
			bundle.put( CHAPTERS, ids );

			Bundle quests = new Bundle();
			Ghost		.Quest.storeInBundle( quests );
			Choco		.Quest.storeInBundle( quests );
			Wandmaker	.Quest.storeInBundle( quests );
			Blacksmith	.Quest.storeInBundle( quests );
			DragonGirlBlue .Quest.storeInBundle( quests );
			Imp			.Quest.storeInBundle( quests );
			RedDragon	.Quest.storeInBundle( quests );
			bundle.put( QUESTS, quests );

			SpecialRoom.storeRoomsInBundle( bundle );
			SecretRoom.storeRoomsInBundle( bundle );

			Statistics.storeInBundle( bundle );
			Notes.storeInBundle( bundle );
			Generator.storeInBundle( bundle );

			int[] bundleArr = new int[generatedLevels.size()];
			for (int i = 0; i < generatedLevels.size(); i++){
				bundleArr[i] = generatedLevels.get(i);
			}
			bundle.put( GENERATED_LEVELS, bundleArr);

			Scroll.save( bundle );
			Potion.save( bundle );
			Ring.save( bundle );

			Actor.storeNextID( bundle );

			Bundle badges = new Bundle();
			Badges.saveLocal( badges );
			bundle.put( BADGES, badges );

			Bundle passwordbadges = new Bundle();
			PaswordBadges.saveLocal( passwordbadges );
			bundle.put( ZBADGES, passwordbadges );

			BloodBat.saveLevel(bundle);

			FileUtils.bundleToFile( GamesInProgress.gameFile(save), bundle);

		} catch (IOException e) {
			GamesInProgress.setUnknown( save );
			ShatteredPixelDungeon.reportException(e);
		}
	}

	public static void loadGame( int save, boolean fullLoad ) throws IOException {

		Bundle bundle = FileUtils.bundleFromFile( GamesInProgress.gameFile( save ) );
		BloodBat.loadLevel(bundle);

		//pre-1.3.0 saves
		if (bundle.contains(INIT_VER)){
			initialVersion = bundle.getInt( INIT_VER );
		} else {
			initialVersion = bundle.getInt( VERSION );
		}

//		dlcs.isConducted(Conducts.Conduct.EASY);
		difficultys.restoreFromBundle(bundle);
		dlcs.restoreFromBundle(bundle);

		version = bundle.getInt( VERSION );

		seed = bundle.contains( SEED ) ? bundle.getLong( SEED ) : DungeonSeed.randomSeed();
		customSeedText = bundle.getString( CUSTOM_SEED );
		daily = bundle.getBoolean( DAILY );
		dailyReplay = bundle.getBoolean( DAILY_REPLAY );

		anCityQuestLevel = bundle.getInt(NCITY);

		anCityQuestProgress = bundle.getBoolean(NCITYPROGESS);
		anCityQuest2Progress = bundle.getBoolean(NCITYPROGESS2);

		Actor.clear();
		Actor.restoreNextID( bundle );

		if (bundle.contains("clone_id_shift")) {
			int shift = bundle.getInt("clone_id_shift");
			// 利用 store/restore 间接修改nextID，绕过私有访问限制
			Bundle tmp = new Bundle();
			Actor.storeNextID(tmp);
			int cur = tmp.getInt("next_id");
			tmp.put("next_id", cur + shift);
			Actor.restoreNextID(tmp);
		}

		quickslot.reset();
		QuickSlotButton.reset();
		//Toolbar.swappedQuickslots = false;

		Dungeon.challenges = bundle.getInt( CHALLENGES );
		Dungeon.mobsToChampion = bundle.getInt( MOBS_TO_CHAMPION );

		Dungeon.level = null;
		Dungeon.depth = -1;

		Scroll.restore( bundle );
		Potion.restore( bundle );
		Ring.restore( bundle );

		quickslot.restorePlaceholders( bundle );

		if (fullLoad) {

			LimitedDrops.restore( bundle.getBundle(LIMDROPS) );

			chapters = new HashSet<>();
			int ids[] = bundle.getIntArray( CHAPTERS );
			if (ids != null) {
				for (int id : ids) {
					chapters.add( id );
				}
			}

			Bundle quests = bundle.getBundle( QUESTS );
			if (!quests.isNull()) {
				Ghost.Quest.restoreFromBundle( quests );
				Choco.Quest.restoreFromBundle( quests );
				RedDragon.Quest.restoreFromBundle( quests );
				Wandmaker.Quest.restoreFromBundle( quests );
				Blacksmith.Quest.restoreFromBundle( quests );

				DragonGirlBlue.Quest.restoreFromBundle( quests );

				Imp.Quest.restoreFromBundle( quests );
			} else {
				Ghost.Quest.reset();
				Choco.Quest.reset();
				RedDragon.Quest.reset();
				Wandmaker.Quest.reset();
				Blacksmith.Quest.reset();

				DragonGirlBlue.Quest.reset();

				Imp.Quest.reset();
			}

			SpecialRoom.restoreRoomsFromBundle(bundle);
			SecretRoom.restoreRoomsFromBundle(bundle);
		}

		Bundle badges = bundle.getBundle(BADGES);
		if (!badges.isNull()) {
			Badges.loadLocal( badges );
		} else {
			Badges.reset();
		}

		Bundle pbadges = bundle.getBundle(ZBADGES);
		if (!pbadges.isNull()) {
			PaswordBadges.loadLocal( pbadges );
		} else {
			PaswordBadges.reset();
		}

		//Door.reset();

		Notes.restoreFromBundle( bundle );

		hero = null;
		hero = (Hero)bundle.get( HERO );

		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );

		gold = bundle.getInt( GOLD );
		rushgold = bundle.getInt(RUSHGOLD);
		energy = bundle.getInt( ENERGY );

		Statistics.restoreFromBundle( bundle );
		Generator.restoreFromBundle( bundle );

		generatedLevels.clear();
		if (bundle.contains(GENERATED_LEVELS)){
			for (int i : bundle.getIntArray(GENERATED_LEVELS)){
				generatedLevels.add(i);
			}
			//pre-v2.1.1 saves
		} else  {
			for (int i = 1; i <= Statistics.deepestFloor; i++){
				generatedLevels.add(i);
			}
		}

		droppedItems = new SparseArray<>();
		for (int i=1; i <= 26; i++) {

			//dropped items
			ArrayList<Item> items = new ArrayList<>();
			if (bundle.contains(Messages.format( DROPPED, i )))
				for (Bundlable b : bundle.getCollection( Messages.format( DROPPED, i ) ) ) {
					items.add( (Item)b );
				}
			if (!items.isEmpty()) {
				droppedItems.put( i, items );
			}

		}
	}

	public static int flee( Char ch, int from, boolean[] pass, boolean[] visible, boolean chars ) {
		boolean[] passable = findPassable(ch, pass, visible, false, true);
		passable[ch.pos] = true;

		//only consider other chars impassable if our retreat step may collide with them
		if (chars) {
			for (Char c : Actor.chars()) {
				if (c.pos == from || Dungeon.level.adjacent(c.pos, ch.pos)) {
					passable[c.pos] = false;
				}
			}
		}

		//chars affected by terror have a shorter lookahead and can't approach the fear source
		boolean canApproachFromPos = ch.buff(Terror.class) == null && ch.buff(Dread.class) == null;
		return PathFinder.getStepBack(ch.pos, from, canApproachFromPos ? 8 : 4, passable, canApproachFromPos);

	}

	public static boolean isDLC(Conducts.Conduct mask) {
		return dlcs.isConducted(mask);
	}

	public static boolean exportSaveToZipOnly(int srcSlot) {
		try {
			FileHandle srcDir = FileUtils.getFileHandle(GamesInProgress.gameFolder(srcSlot));
			FileHandle[] allSaveFiles = srcDir.list();

			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			try (ZipOutputStream zos = new ZipOutputStream(baos)) {
				for (FileHandle fh : allSaveFiles) {
					ZipEntry entry = new ZipEntry(fh.name());
					zos.putNextEntry(entry);
					zos.write(fh.readBytes());
					zos.closeEntry();
				}
			}

			// 外部cards目录
			FileHandle cardDir;
			if (DeviceCompat.isDesktop()) {
				String docPath = "AppData/Roaming/.shatteredpixel/Magic Ling Pixel Dungeon/cards/";
				cardDir = Gdx.files.external(docPath);
			} else {
				cardDir = Gdx.files.external("Cards/");
			}
			if (!cardDir.exists()) cardDir.mkdirs();

			// 导出zip命名：backup_slot_源槽位.zip
			FileHandle zipOutput = cardDir.child("backup_slot_" + srcSlot + ".zip");
			zipOutput.writeBytes(baos.toByteArray(), false);
			return true;
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException(e);
			return false;
		}
	}

}
