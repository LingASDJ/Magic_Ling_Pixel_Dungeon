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

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.props.ArmorScalesOfBzmdr;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BlockingDrug;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BottleWraith;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BrokenBone;
import com.shatteredpixel.shatteredpixeldungeon.items.props.BrokenRing;
import com.shatteredpixel.shatteredpixeldungeon.items.props.CatGirlCosplay;
import com.shatteredpixel.shatteredpixeldungeon.items.props.CloakFragmentsOfBzmdr;
import com.shatteredpixel.shatteredpixeldungeon.items.props.ConfusedMieMieTalisman;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DeadOrAlive;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DeliciousRecipe;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Dirt_KnifeStand;
import com.shatteredpixel.shatteredpixeldungeon.items.props.DreamSeed;
import com.shatteredpixel.shatteredpixeldungeon.items.props.EmotionalAggregation;
import com.shatteredpixel.shatteredpixeldungeon.items.props.EmotionalAggregationB;
import com.shatteredpixel.shatteredpixeldungeon.items.props.FaintGlimmer;
import com.shatteredpixel.shatteredpixeldungeon.items.props.FreeCrack;
import com.shatteredpixel.shatteredpixeldungeon.items.props.HeartOfCrystalFractal;
import com.shatteredpixel.shatteredpixeldungeon.items.props.HellButterfly;
import com.shatteredpixel.shatteredpixeldungeon.items.props.KillEye;
import com.shatteredpixel.shatteredpixeldungeon.items.props.KnightStabbingSword;
import com.shatteredpixel.shatteredpixeldungeon.items.props.LuckyGlove;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Monocular;
import com.shatteredpixel.shatteredpixeldungeon.items.props.NewStem;
import com.shatteredpixel.shatteredpixeldungeon.items.props.NoteOfBzmdr;
import com.shatteredpixel.shatteredpixeldungeon.items.props.PortableWhetstone;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Prop;
import com.shatteredpixel.shatteredpixeldungeon.items.props.PureRouge;
import com.shatteredpixel.shatteredpixeldungeon.items.props.RapidEarthRoot;
import com.shatteredpixel.shatteredpixeldungeon.items.props.RustedGoldCoin;
import com.shatteredpixel.shatteredpixeldungeon.items.props.StarDust;
import com.shatteredpixel.shatteredpixeldungeon.items.props.StarSachet;
import com.shatteredpixel.shatteredpixeldungeon.items.props.TerrorDoll;
import com.shatteredpixel.shatteredpixeldungeon.items.props.TerrorDollB;
import com.shatteredpixel.shatteredpixeldungeon.items.props.TheGriefOfSpeechless;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Trash;
import com.shatteredpixel.shatteredpixeldungeon.items.props.WenStudyingPaperOne;
import com.shatteredpixel.shatteredpixeldungeon.items.props.WenStudyingPaperTwo;
import com.shatteredpixel.shatteredpixeldungeon.items.props.YanStudyingPaperOne;
import com.shatteredpixel.shatteredpixeldungeon.items.props.YanStudyingPaperTwo;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

public class Statistics {

	//BossRush LIQUMTEAL
	public static boolean LiquidMatalOnlyTen = false;
	public static int LimitLiquidMatal;

	//统计分数
	public static int progressScore;
	//种子处罚
	public static boolean seedCustom = false;
	public static boolean ExFruit = false;
	//神器限制
	public static boolean ARLing = false;
	public static boolean CatFirst = false;

	public static boolean PinkFox = false;
	public static boolean egretDefeated = false;

	public static int PinkFoxCount;

	public static int magestaffUpgrade;

	public static int RandomQuest;
	public static int GoldMobDead;

	public static int GoldMobLimit;

	public static int upgradeGold;

	public static boolean snow = false;

	public static int gdzHelpDungeon;

	public static int survey_research_points;

	//小叶12挑首次对话
	public static boolean SmallLeafGet = false;
	public static boolean noClearKill = false;

	public static boolean AutoOilPotion= false;

	public static boolean AllSearchFailedEsc = false;
	public static boolean AllSearchSuccessEsc = false;

	public static boolean OnlyBloodUpgrade= false;

	public static int zeroItemLevel;

	public static int hcDialogLevel;

	public static boolean unLockedFireDargon = false;

	//游戏局内杀死火龙
	public static boolean GameKillFireDargon = false;

	public static int wcDialogLevel;


	public static int gdzDialogLevel;


	public static boolean youNoItem = false;

	//中继器电话号码
	public static int commonrelaycall;

	public static int GetFoodLing;
	public static int GetFoodLingRegion = -1;

	//中秋节幽灵特别行动
	public static boolean findMoon = false;

	//妻管严
	public static boolean deadGo = false;

	public static boolean doNotLookLing = false;

	public static boolean NoTime = false;

	//萨卡班甲鱼二阶段
	public static int sakaBackStage;


	//难度等级
	public static int difficultyDLCEXLevel;

	public static int readBooks;
	public static int treasureScore;
	public static SparseArray<Boolean> floorsExplored = new SparseArray<>();
	public static int exploreScore;
	public static int totalBossScore;
	public static int heldItemValue;
	public static int[] questScores = new int[5];
	public static int totalQuestScore;
	public static float winMultiplier;
	public static float chalMultiplier;

	public static float badMultiplier;
	public static float goodMultiplier;

	public static int totalScore;

	public static int[] bossScores = new int[6];
	public static int highestAscent;
	public static boolean gameWon = false;
	public static boolean ascended = false;
	public static int realdeepestFloor;
	public static int boss_enhance = 0;
	public static int goldCollected;
	public static int deepestFloor;
	public static int enemiesSlain;
	public static int foodEaten;
	public static int itemsCrafted;
	public static int piranhasKilled;
	public static int ankhsUsed;
	public static int spawnersIce;

	public static int ChaicBlood;

	public static int HealingIsDied;

	public static int naiyaziCollected;
	//used for hero unlock badges
	public static int upgradesUsed;
	public static int sneakAttacks;
	public static int thrownAssists;

	public static int spawnersAlive;

	public static int spawnersTombTownAlive;

	/** 古墓死亡晶塔状态：按层数取位（1 << depth）。Alive = 未拆除，Destroyed = 已拆除。 */
	public static int tombTowerAliveMask;
	public static int tombTowerDestroyedMask;

	/** 镀金铁锤「辉耀锻造术」学习状态：巨魔铁匠处学习解锁辉耀，恶魔铁匠处学习解锁进修。 */
	public static boolean shiningForgeLearned;
	public static boolean shiningForgeAdvanced;
	
	public static float duration;
	
	public static boolean qualifiedForNoKilling = false;

	public static boolean completedWithNoKilling = false;
	
	public static boolean amuletObtained = false;

	public static boolean fireGirlnoshopping = false;
	public static boolean fireGirlAnary = false;

	public static boolean deadshoppingdied = false;

	public static boolean wangzheguilai = false;

	public static boolean endingbald = false;

	//灯火前行
	public static boolean lanterfireactive = false;

	//克里弗斯之果
	public static boolean crivusfruitslevel2 = false;

	//异果
	public static int CrivusbossTeleporter;
	public static boolean crivusfruitslevel3 = false;

	//仙人跳背包问题
	public static boolean ankhToExit = false;

	//拟态之王
	public static boolean TPDoorDieds = false;

	public static int KillMazeMimic;

	//前路优化
	public static boolean noGoReadHungry = false;

	//警告
	public static boolean tipsgodungeon = false;

	//宝藏迷宫
	public static int goldchestmazeCollected;

	//珍宝
	public static int dimandchestmazeCollected;

	public static int luoWhitePageCollected;

	//宝物生成限制，避免有byd的十字架重复刷取
	public static int fuckGeneratorAlone;

	public static int dageCollected;
	public static boolean Alone;

	//首次对决

	public static boolean RandomMimicItem;

	public static boolean mimicking = false;

	public static boolean mustTengu = false;

	public static boolean dm720Fight = false;

	public static boolean dm300Fight = false;

	public static boolean gooFight = false;

	public static boolean skydeadFight = false;

	public static boolean onlyBzmdr = false;

	public static boolean onlyLing = false;

	public static boolean defalult_deaddog = false;

	public static boolean isSmallLeaf = false;

	public static int LoveMagicGirl = 0;

	//昼夜更替
	public static int gameTime;
	public static int gameDay;
	public static boolean gameNight;

	public static int goldRefogreCount;

	//随机嬗变
	public static int RandModeCount;

	//特殊模式
	public static boolean bossRushMode = false;

	public static boolean RandMode = false;
	//噩梦循环模式
	public static boolean NightDreamLoop = false;

	public static boolean TryUsedAnmy = false;
	public static boolean winGame = false;
	public static boolean DwarfMasterKing = false;
	//220---SPD
	public static boolean qualifiedForBossChallengeBadge = false;
	public static boolean dwarfKill = false;
	public static boolean TrueYogNoDied = false;

	public static int killYogMobsAnargy;

	public static int gudaZiRandomSkin;

	//小游戏局内计分
	public static int getPacManScore;
	public static int getMoveBoxScore;
	public static int getAlLSearchScore;

	//防卫战
	public static int RepaierTowerCount;

	public static int AbyssCityRules;

	//Holiday Boolean
	public static boolean Hollow_Holiday = false;

	public static boolean Tomb_Reach = false;

	/** BZMDR 已被击败：再次进入20层为白鹭战后楼层（不触发白鹭Boss战）。 */
	public static boolean bzmdrDefeated = false;

	/** 返程从21层上楼进入20层时临时置位，用于本次生成BZMDR Boss层。 */
	public static boolean bzmdrReturnEncounter = false;

	// 飞贼所在楼层：0=尚未决定，8/9=将在该层刷新，-1=剧情已完成
	public static int nimbleThiefFloor = 0;

	public static boolean soulsSpawn = false;

	public static boolean godGirl = false;

	public static boolean enterHiro = false;
	// 第9层携带天狗面具尝试进入0-e的次数。
	public static int hiroAttempts = 0;
	public static boolean attackIFGirl = false;

	public static float BzmdrCJMobSpeed = 0f;
	public static float BzmdrCJMobLoot = 0f;
	public static float BzmdrCJMobAttack = 0f;
	public static int BzmdrCJMobViewDistance = 0;
	public static int BzmdrCJHeroSTR = 0;
	public static int BzmdrCJHeroViewDistance = 0;

	public static boolean MustHardLevel = false;

	public static int LenaAnaryTotal;
	public static boolean stoleItem;
	public static boolean beatMerchant;

	public static boolean moonlowgetAloneRoom;

	public static boolean isEndingbald=false;

	private static final String ICECLAN ="iceCyanBlueSquareCoin";

	private static final String GAMETIME = "gameTime";

	private static final String GAMENIGHT = "gamenight";

    private static final String LOVX = "lovx";

	private static final String MSTG = "musttengu";

	private static final String LOCD = "locd";

    private static final String FUCKALONE = "fuckplayer";
    private static final String WINGAME = "wingame";
    private static final String HIDEEN = "hideen";
	private static final String DWSX = "dwsxxx";

	private static final String STS = "sts";

    private static final String BOSS_CHALLENGE_QUALIFIED = "qualifiedForBossChallengeBadge";

	private static final String HIRO_ATTEMPTS = "HiroAttempts";
	//Directly add float time will cause accuracy lose and stop timing if time is long enough
	//so use long to record seconds, float to count sub-seconds.
    //SPD-V1.3.2-ITEM SPAWN CODE
    public static long real_seconds = 0;
    public static float second_elapsed = 0;
    public static float turnsPassed = 0f;
	
	private static final String GOLD		= "score";
	private static final String HAPPY		= "happy";
	private static final String RAND		= "randmode";
	private static final String NIGHTDR		= "nightdr";

	private static final String DEEPEST		= "maxDepth";
	private static final String SLAIN		= "enemiesSlain";
	private static final String FOOD		= "foodEaten";
	private static final String ALCHEMY		= "potionsCooked";
	private static final String PIRANHAS	= "priranhas";
	private static final String ANKHS		= "ankhsUsed";
	
	private static final String UPGRADES	= "upgradesUsed";
	private static final String SNEAKS		= "sneakAttacks";
	private static final String THROWN		= "thrownAssists";

	private static final String SPAWNERS	= "spawnersAlive";

	private static final String SPAWNTOWNERS	= "spawnersTownrsAlive";

	private static final String TOMB_TOWER_ALIVE_MASK		= "tombTowerAliveMask";
	private static final String TOMB_TOWER_DESTROYED_MASK	= "tombTowerDestroyedMask";
	private static final String SHINING_FORGE_LEARNED	= "shiningForgeLearned";
	private static final String SHINING_FORGE_ADVANCED	= "shiningForgeAdvanced";
	
	private static final String DURATION	= "duration";

	private static final String NO_KILLING_QUALIFIED	= "qualifiedForNoKilling";
	
	private static final String AMULET		= "amuletObtained";

	//浊焰契约
	private static final String NOSHOPPING		= "fireGirlnoshopping";
	private static final String FGANARY		= "fireGirlAnary";
	private static final String SHOPPINGDIED		= "deadshoppingdied";

	private static final String WZGL		= "wangzheguilai";

	private static final String ENBR		= "endingbald";

	private static final String EXLEVEL = "Exlevel";

	//灯火前行
	private static final String LANTERACTIVE		= "lanterfireactive";

	//BUG修复的机制
	private static final String BUG_SYNC_FIXED		= "bugsyncfixed";

	//克里弗斯之果
	private static final String CrivusFruitsLevel2		= "crivusfruitslevel2";

	private static final String CrivusFruitsLevel3		= "crivusfruitslevel3";

	//拟态之王
	private static final String TPDoorDied		= "TPDoorDieds";

	private static final String TIPSGO		= "tipsgo";

	private static final String GOLDCHEST		= "goldchest";

	private static final String NAYAZICOLLECTED		= "naiyaziCollected";

	private static final String AnmyMobs		= "anmymobs";

	private static final String MMC		= "mmcsx";

	private static final String MMCITEM		= "mmcsx_item";

	private static final String MIMIC_MAZEKILL		= "mimic_mazekill";

	private static final String DDK		= "dada";

	private static final String BDK		= "bossLingCR";

	private static final String BossSelect	= "bossselect";

	private static final String XRTANKH	= "xrtankh";

	//分数
	private static final String PROG_SCORE	    = "prog_score";
	private static final String HIGHEST		= "maxAscent";
	private static final String ITEM_VAL	    = "item_val";
	private static final String TRES_SCORE      = "tres_score";
	private static final String FLR_EXPL        = "flr_expl";
	private static final String EXPL_SCORE      = "expl_score";
	private static final String BOSS_SCORES		= "boss_scores";
	private static final String TOT_BOSS		= "tot_boss";
	private static final String QUEST_SCORES	= "quest_scores";
	private static final String TOT_QUEST		= "tot_quest";
	private static final String WIN_MULT		= "win_mult";
	private static final String CHAL_MULT		= "chal_mult";

	private static final String BAD_MULT		= "bad_mult";
	private static final String GOOD_MULT		= "good_mult";
	private static final String TOTAL_SCORE		= "total_score";
	private static final String WON		        = "won";
	private static final String ASCENDED		= "ascended";

	//嗜血荆棘
	private static final String CHACEBLOOD		= "ChaicBlood";


	private static final String HEALDIED		= "HealingisDied";

	private static final String READBOOKS		= "readbooks";

	private static final String SAKATWO		= "sakatwo";

	private static final String BDTX		= "bdtx";

	private static final String LOVE		= "love";

	private static final String SEEDCUSTOM		= "seedCustom";

	private static final String SIDERLING      = "siderLing";

	private static final String DM720FIGHT      = "dm720FIGHT";

	private static final String DM300FIGHT      = "dm300FIGHT";

	private static final String GOOFIGHT      = "gooFIGHT";

	private static final String ZEROLEVEL      = "zerolevel";

	private static final String HKLEVEL      = "hklevel";
	private static final String WKLEVEL      = "wklevel";
	private static final String GZLEVEL      = "gzlevel";


	private static final String EXBOSS1		= "EXBOSS1";

	private static final String XOL		= "xol";

    //正面
	public static ArrayList<Prop> propPositive0;
	public static ArrayList<Prop> propPositive1;
	public static ArrayList<Prop> propPositive2;
	//负面
    public static ArrayList<Prop> propNegative0;
	public static ArrayList<Prop> propNegative1;
	public static ArrayList<Prop> propNegative2;
    //混沌
    public static ArrayList<Prop> propChaotic0;
    public static ArrayList<Prop> propChaotic1;
    public static ArrayList<Prop> propChaotic2;

    public static int PacManScore;

	public static int miniGamesTotalLevel;

	public static int moveBoxScoreMax;
	public static int YuanXiLimit;
	//求救信号套组的生成
	public static boolean SOSisAlreadySpawn;
	//大饼增加力量重置
	private static final String SIDERLING_REGION = "siderLingRegion";

	static {
		propPositive0 = new ArrayList<>(Arrays.asList(
				new StarSachet(),
				new ArmorScalesOfBzmdr(),
				new PortableWhetstone(),
				new NewStem(),
				new LuckyGlove(),
				new EmotionalAggregation()
		));

		propNegative0 = new ArrayList<>(Arrays.asList(
				new BrokenBone(),
				new RustedGoldCoin(),
				new ConfusedMieMieTalisman(),
				new BottleWraith(),
				new BlockingDrug(),
				new HeartOfCrystalFractal()
		));

		propPositive1 = new ArrayList<>(Arrays.asList(
				new WenStudyingPaperOne(),
				new Monocular(),
				new RapidEarthRoot(),
				new DeliciousRecipe(),
				new YanStudyingPaperTwo(),
				new KnightStabbingSword()
		));

		propNegative1 = new ArrayList<>(Arrays.asList(
				new TheGriefOfSpeechless(),
				new TerrorDoll(),
				new YanStudyingPaperOne(),
				new WenStudyingPaperTwo(),
				new CloakFragmentsOfBzmdr(),
				new EmotionalAggregationB(),
				new Dirt_KnifeStand()
		));

		propPositive2 = new ArrayList<>(Arrays.asList(
				new KillEye(),
				new PureRouge(),
				new FaintGlimmer(),
				new HellButterfly()
		));

		propNegative2 = new ArrayList<>(Arrays.asList(
				new NoteOfBzmdr(),
				new StarDust(),
				new FreeCrack(),
				new BrokenRing()
		));

		propChaotic0 = new ArrayList<>(Arrays.asList(
				new DeadOrAlive(),
				new DreamSeed(),
				new CatGirlCosplay()
		));

		propChaotic1 = new ArrayList<>(Arrays.asList(
				new Trash()
		));

		propChaotic2 = new ArrayList<>(Arrays.asList(
				new Trash()
		));
	}

    public static void reset() {

		propPositive0 = new ArrayList<>(Arrays.asList(
				new StarSachet(),
				new ArmorScalesOfBzmdr(),
				new PortableWhetstone(),
				new NewStem(),
				new LuckyGlove(),
				new EmotionalAggregation()
		));

		propNegative0 = new ArrayList<>(Arrays.asList(
				new BrokenBone(),
				new RustedGoldCoin(),
				new ConfusedMieMieTalisman(),
				new BottleWraith(),
				new BlockingDrug(),
				new HeartOfCrystalFractal()
		));

		propPositive1 = new ArrayList<>(Arrays.asList(
				new WenStudyingPaperOne(),
				new RapidEarthRoot(),
				new Monocular(),
				new DeliciousRecipe(),
				new YanStudyingPaperTwo(),
				new KnightStabbingSword()
		));

		propNegative1 = new ArrayList<>(Arrays.asList(
				new TheGriefOfSpeechless(),
				new TerrorDoll(),
				new YanStudyingPaperOne(),
				new WenStudyingPaperTwo(),
				new CloakFragmentsOfBzmdr(),
				new EmotionalAggregationB(),
				new Dirt_KnifeStand()
		));

		propPositive2 = new ArrayList<>(Arrays.asList(
				new KillEye(),
				new PureRouge(),
				new FaintGlimmer(),
				new HellButterfly()
		));

		propNegative2 = new ArrayList<>(Arrays.asList(
				new NoteOfBzmdr(),
				new StarDust(),
				new FreeCrack(),
				new BrokenRing()
		));

		propChaotic0 = new ArrayList<>(Arrays.asList(
				new DeadOrAlive(),
				new DreamSeed(),
				new CatGirlCosplay()
		));

		propChaotic1 = new ArrayList<>(Arrays.asList(
				new Trash()
		));

		propChaotic2 = new ArrayList<>(Arrays.asList(
				new Trash()
		));

		egretDefeated = false;

		hiroAttempts = 0;

		MustHardLevel = false;

		isEndingbald = Random.Float() <= 0.2f;

		isSmallLeaf = false;

		moonlowgetAloneRoom = Random.Float() >= 0.45f;

        boss_enhance = 0;
        ChaicBlood = 0;
        readBooks = 0;

		ExFruit = false;

		DwarfMasterKing = false;

		ARLing = false;
		snow = false;
		dwarfKill = false;

		CatFirst = false;

		PinkFox = false;

		OnlyBloodUpgrade = false;

		AllSearchSuccessEsc = false;
		AllSearchFailedEsc = false;

		getPacManScore = 0;
		getMoveBoxScore = 0;
		getAlLSearchScore = 0;
		moveBoxScoreMax = 0;
		YuanXiLimit = 0;

		RepaierTowerCount = 0;

		AbyssCityRules = 0;

		SmallLeafGet = false;
		noClearKill = false;
		Statistics.AutoOilPotion = false;

		SOSisAlreadySpawn = false;

		luoWhitePageCollected = 0;

        HealingIsDied = 0;

		PinkFoxCount = 0;

		magestaffUpgrade = 0;

		upgradeGold = 18;
		RandomQuest = Random.NormalIntRange(1,3);
		GoldMobDead = 0;
		goldRefogreCount = 0;
		GoldMobLimit = 0;

		NoTime = false;
		dm720Fight = false;
		dm300Fight = false;
		onlyBzmdr = false;
		onlyLing = false;

		defalult_deaddog = false;

		godGirl = false;

		LoveMagicGirl = 0;

		gameDay = 1;

		ascended = false;

		zeroItemLevel = 0;
		hcDialogLevel = 0;
		gdzHelpDungeon = 0;

	    survey_research_points=0;

		youNoItem = false;
		unLockedFireDargon = false;

		TrueYogNoDied = false;

		GameKillFireDargon = false;

		soulsSpawn = false;

		gameTime = 0;
		gameNight = false;

		gooFight = false;
		skydeadFight = false;
		mustTengu = false;


		difficultyDLCEXLevel = 0;
		wcDialogLevel = 0;
		gdzDialogLevel = 0;
        bossRushMode = false;
		RandMode = false;

		NightDreamLoop = false;

		RandModeCount = 0;

		killYogMobsAnargy = 0;

		gudaZiRandomSkin = Random.NormalIntRange(1,2);

        findMoon = false;
		deadGo = false;
		doNotLookLing = false;
		//萨卡班甲鱼二阶段
		sakaBackStage = 0;

		goldCollected	= 0;
		deepestFloor	= -1;
		enemiesSlain	= 0;
		foodEaten		= 0;
		goldchestmazeCollected = 0;
		dimandchestmazeCollected =0;
		fuckGeneratorAlone = 0;
		itemsCrafted    = 0;
		piranhasKilled	= 0;
		ankhsUsed		= 0;
		naiyaziCollected = 0;
		upgradesUsed    = 0;
		sneakAttacks    = 0;
		thrownAssists   = 0;
		realdeepestFloor = 0;
		spawnersAlive   = 0;

		spawnersTombTownAlive = 0;

		tombTowerAliveMask = 0;
		tombTowerDestroyedMask = 0;

		shiningForgeLearned = false;
		shiningForgeAdvanced = false;

		duration	= 0;

        qualifiedForNoKilling = false;
        qualifiedForBossChallengeBadge = false;
        mimicking = false;

		RandomMimicItem = Random.NormalIntRange(0,100)>=45;
		KillMazeMimic = 0;

		//生成商店限制
		Alone = false;

		commonrelaycall = Random.IntRange(10000000,99999999);

		amuletObtained = false;

		tipsgodungeon = false;

		fireGirlnoshopping = false;

		deadshoppingdied = false;
		wangzheguilai = false;
		endingbald = false;

		lanterfireactive = false;
		noGoReadHungry =  false;

		crivusfruitslevel2 = false;
		crivusfruitslevel3 = false;
		ankhToExit = false;

		TPDoorDieds = false;

		TryUsedAnmy = false;

		second_elapsed = 0f;
		real_seconds = 0;
		turnsPassed = 0f;

		//得分
		progressScore   = 0;
		heldItemValue   = 0;
		treasureScore   = 0;
		floorsExplored  = new SparseArray<>();
		exploreScore    = 0;
		bossScores      = new int[6];
		totalBossScore  = 0;
		questScores     = new int[5];
		totalQuestScore = 0;
		winMultiplier   = 1;
		badMultiplier = 0;
		goodMultiplier = 0;
		chalMultiplier  = 1;
		totalScore      = 0;
		seedCustom = false;
		GetFoodLing = 0;
		GetFoodLingRegion = -1;
		CrivusbossTeleporter = 0;


		Hollow_Holiday = false;
		Tomb_Reach = false;
		bzmdrDefeated = false;
		bzmdrReturnEncounter = false;
		nimbleThiefFloor = 0;

		//BossRush2.5
		LimitLiquidMatal = 0;
		LiquidMatalOnlyTen = false;

		PacManScore = 0;

		miniGamesTotalLevel = 0;

		enterHiro = false;
		hiroAttempts = 0;

		attackIFGirl = DeviceCompat.isDebug() || Random.Int(100) <= 20 + Challenges.activeChallenges() * 5;

		BzmdrCJMobSpeed = 0f;
		BzmdrCJMobLoot = 0f;
		BzmdrCJMobAttack = 0f;
		BzmdrCJMobViewDistance = 0;
		BzmdrCJHeroSTR = 0;
		BzmdrCJHeroViewDistance = 0;

		fireGirlAnary = false;
		LenaAnaryTotal = 0;
		stoleItem = false;
		beatMerchant = false;
	}

	public static boolean hasAllRarenessProp(int rare,int kind){
		if(kind == 0){
			switch (rare){
				case 0:
					return propPositive0.isEmpty() && propChaotic0.isEmpty();
				case 1:
					return propPositive1.isEmpty() && propChaotic1.isEmpty();
				case 2:
					return propPositive2.isEmpty() && propChaotic2.isEmpty();
			}
		}else{
			switch (rare){
				case 0:
					return propNegative0.isEmpty() && propChaotic0.isEmpty();
				case 1:
					return propNegative1.isEmpty() && propChaotic1.isEmpty();
				case 2:
					return propNegative2.isEmpty() && propChaotic2.isEmpty();
			}
		}
		return  false;
	}

	public static void removeProp(Prop prop){
		if( prop.kind == 0){
			switch (prop.rareness){
				case 0:
					if(propPositive0.contains(prop)) propPositive0.remove(prop);
					break;
				case 1:
                    if(propPositive1.contains(prop)) propPositive1.remove(prop);
					break;
				case 2:
                    if(propPositive2.contains(prop)) propPositive2.remove(prop);
					break;
			}
		}else if( prop.kind == 1){
			switch (prop.rareness){
				case 0:
                    if(propNegative0.contains(prop)) propNegative0.remove(prop);
					break;
				case 1:
                    if(propNegative1.contains(prop))propNegative1.remove(prop);
					break;
				case 2:
                    if(propNegative2.contains(prop)) propNegative2.remove(prop);
					if(prop instanceof TerrorDoll) propNegative2.remove(new TerrorDollB());
					if(prop instanceof TerrorDollB) propNegative2.remove(new TerrorDoll());
					break;
			}
		}else if( prop.kind == 2){
            switch (prop.rareness){
                case 0:
                    if(propChaotic0.contains(prop)) propChaotic0.remove(prop);
                    break;
                case 1:
                    if(propChaotic1.contains(prop)) propChaotic1.remove(prop);
                    break;
                case 2:
                    if(propChaotic2.contains(prop)) propChaotic2.remove(prop);
                    break;
            }
        }
	}

    public static void storeInBundle(Bundle bundle) {
		//0-e
		bundle.put(HIRO_ATTEMPTS, hiroAttempts);

		/**/
		bundle.put("SOS_SPAWNED", SOSisAlreadySpawn);

		bundle.put("HOLLOW_DAY",Hollow_Holiday);
		bundle.put("TOMBREACH",Tomb_Reach);
		bundle.put("BZMDRDEFEATED",bzmdrDefeated);
		bundle.put("NIMBLE_THIEF_FLOOR",nimbleThiefFloor);

		/**/

		bundle.put(ICECLAN, RandModeCount);


        bundle.put(HIDEEN, DwarfMasterKing);

		bundle.put("KILL_YOG",killYogMobsAnargy);

		bundle.put("GDZRSKIN",gudaZiRandomSkin);

		bundle.put("ReSoulPing",soulsSpawn);

		bundle.put("GODGIRL",godGirl);

		bundle.put(DWSX, dwarfKill);

		bundle.put(STS, TrueYogNoDied);

        bundle.put(WINGAME, winGame);

		bundle.put(LOCD,doNotLookLing);

        bundle.put(LOVE,findMoon);

		bundle.put(ZEROLEVEL,zeroItemLevel);

		bundle.put(HKLEVEL,hcDialogLevel);

		bundle.put("PinkFoxCT",PinkFoxCount);

		bundle.put("RDXD",RandomQuest);
		bundle.put("GDXD",GoldMobDead);
		bundle.put("GDM2",GoldMobLimit);

		bundle.put("XXXXXXX",upgradeGold);

		bundle.put("BDSH", magestaffUpgrade);

		bundle.put(WKLEVEL,wcDialogLevel);

		bundle.put(GZLEVEL,gdzDialogLevel);

		bundle.put(LOVX,deadGo);

		bundle.put(SIDERLING, GetFoodLing);

		bundle.put(SIDERLING_REGION, GetFoodLingRegion);

		bundle.put(FUCKALONE,fuckGeneratorAlone);

		bundle.put(SEEDCUSTOM,seedCustom);

		bundle.put(EXBOSS1,ExFruit);

		bundle.put("ARLing",ARLing);

		bundle.put("CAT",CatFirst);

		bundle.put("FOXSD",PinkFox);

		bundle.put("GDZ",gdzHelpDungeon);

		bundle.put("SFRCFV",survey_research_points);

		bundle.put("SMALLEAFTGET",SmallLeafGet);

		bundle.put("NOCLEAR",noClearKill);

		bundle.put("OILAUTO",AutoOilPotion);

		bundle.put("OnlyUpgrade",OnlyBloodUpgrade);

		bundle.put("SNOW",snow);

		bundle.put(DM720FIGHT,dm720Fight);

		bundle.put(DM300FIGHT,dm300Fight);

		bundle.put(GOOFIGHT,gooFight);

		bundle.put("SkyDeadFight",skydeadFight);

		bundle.put("onlyB",onlyBzmdr);

		bundle.put("onlyLing",onlyLing);

		bundle.put("defalult_deaddog",defalult_deaddog);

		bundle.put("DASDXEOGBCD",isSmallLeaf);

		bundle.put("lovemagicgirl",LoveMagicGirl);

		bundle.put("NOTIME",NoTime);

		bundle.put("EGRET_DEFEATED", egretDefeated);
		bundle.put("PACMANSCORE",PacManScore);
		bundle.put("MINIGAMELEVEL",miniGamesTotalLevel);
		bundle.put("MOVEBOXSCOREMAX",moveBoxScoreMax);

		//分数
		bundle.put( PROG_SCORE,  progressScore );
		bundle.put( ITEM_VAL,    heldItemValue );
		bundle.put( TRES_SCORE,  treasureScore );
		for (int i = 1; i < 26; i++){
			if (floorsExplored.containsKey(i)){
				bundle.put( FLR_EXPL+i, floorsExplored.get(i) );
			}
		}
		bundle.put( HEALDIED, HealingIsDied);

		bundle.put( READBOOKS, readBooks);

		bundle.put( EXPL_SCORE,  exploreScore );

		bundle.put( HAPPY, bossRushMode);
		bundle.put( RAND, RandMode);
		bundle.put( NIGHTDR, NightDreamLoop);

		bundle.put( BOSS_SCORES, bossScores );
		bundle.put( TOT_BOSS,    totalBossScore );
		bundle.put( QUEST_SCORES,questScores );
		bundle.put( TOT_QUEST,   totalQuestScore );
		bundle.put( WIN_MULT,    winMultiplier );
		bundle.put( CHAL_MULT,   chalMultiplier );
		bundle.put( BAD_MULT,    badMultiplier );
		bundle.put( GOOD_MULT,   goodMultiplier);
		bundle.put( TOTAL_SCORE, totalScore );
		bundle.put( WON,        gameWon );
		bundle.put( ASCENDED,   ascended );

		bundle.put(CHACEBLOOD,ChaicBlood);

		bundle.put(BossSelect,boss_enhance);

		bundle.put(XRTANKH,ankhToExit);

		bundle.put( LANTERACTIVE, lanterfireactive );
		bundle.put(GOLDCHEST,	  goldchestmazeCollected);

		bundle.put("LWP",luoWhitePageCollected);

		bundle.put(DDK,dimandchestmazeCollected);

		bundle.put(BDK,CrivusbossTeleporter);

		bundle.put( CrivusFruitsLevel2, crivusfruitslevel2 );

		bundle.put( CrivusFruitsLevel3, crivusfruitslevel3 );

		bundle.put( TPDoorDied, TPDoorDieds );

		bundle.put(MMC,mimicking);

		bundle.put(MMC,mimicking);

		bundle.put(MMCITEM,RandomMimicItem);

		bundle.put(MIMIC_MAZEKILL,KillMazeMimic);

		bundle.put( AnmyMobs, TryUsedAnmy );

		bundle.put( TIPSGO, tipsgodungeon );

		bundle.put( BUG_SYNC_FIXED, noGoReadHungry);

		bundle.put( NAYAZICOLLECTED, naiyaziCollected );

		bundle.put( GOLD,		goldCollected );
		bundle.put( DEEPEST,	deepestFloor );
		bundle.put( SLAIN,		enemiesSlain );
		bundle.put( FOOD,		foodEaten );
		bundle.put( ALCHEMY,    itemsCrafted );
		bundle.put( PIRANHAS,	piranhasKilled );
		bundle.put( ANKHS,		ankhsUsed );
		bundle.put(	EXLEVEL, realdeepestFloor);
		bundle.put( UPGRADES,   upgradesUsed );
		bundle.put( SNEAKS,		sneakAttacks );
		bundle.put( THROWN,		thrownAssists );

		bundle.put( SPAWNERS,	spawnersAlive );
		bundle.put( SPAWNTOWNERS, spawnersTombTownAlive);
		bundle.put( TOMB_TOWER_ALIVE_MASK, tombTowerAliveMask );
		bundle.put( TOMB_TOWER_DESTROYED_MASK, tombTowerDestroyedMask );
		bundle.put( SHINING_FORGE_LEARNED, shiningForgeLearned );
		bundle.put( SHINING_FORGE_ADVANCED, shiningForgeAdvanced );
		
		bundle.put( DURATION,	duration );

		bundle.put(NO_KILLING_QUALIFIED, qualifiedForNoKilling);
		
		bundle.put( AMULET,		amuletObtained );

		bundle.put( NOSHOPPING,	fireGirlnoshopping );

		bundle.put( FGANARY , fireGirlAnary);

		bundle.put( SHOPPINGDIED, deadshoppingdied );

		bundle.put( WZGL, wangzheguilai );

		bundle.put( ENBR, endingbald );

		bundle.put( SAKATWO, sakaBackStage );

		bundle.put( XOL, difficultyDLCEXLevel);

		bundle.put(MSTG,mustTengu);

		bundle.put("DWCHSAG", goldRefogreCount);

		//SPD
		bundle.put("real_time_passed", second_elapsed);
		bundle.put("real_seconds_passed", real_seconds);
        bundle.put("turns_passed", turnsPassed);
        bundle.put(BOSS_CHALLENGE_QUALIFIED, qualifiedForBossChallengeBadge);

		bundle.put(GAMETIME,gameTime);
		bundle.put(GAMENIGHT,gameNight);
		bundle.put("gameday",gameDay);

		bundle.put("YOU",youNoItem);
		bundle.put("DCXFG",unLockedFireDargon);
		bundle.put("DRAM",GameKillFireDargon);

		bundle.put("ALXONE",Alone);

		//BossRush2.5
		bundle.put("LIMTAL",LimitLiquidMatal);
		bundle.put("LIMTAL_DROP",LiquidMatalOnlyTen);

		bundle.put("ESC",AllSearchFailedEsc);
		bundle.put("ESC2",AllSearchSuccessEsc);

		//小游戏局内计分
		bundle.put("PACMANSOCRE", getPacManScore);
		bundle.put("MOVEBOXSCORE", getMoveBoxScore);
		bundle.put("PROGRESSCORE", getAlLSearchScore);
		bundle.put("GETPRIAEX",		RepaierTowerCount);

		//自选
		bundle.put("AbyssRules",AbyssCityRules);

		bundle.put("EnterHiro",enterHiro);
		bundle.put("ICEFIRE",attackIFGirl);

		bundle.put("BZMDRCJMOBSPEED",BzmdrCJMobSpeed);
		bundle.put("BZMDRCJMOBLOOT", BzmdrCJMobLoot);
		bundle.put("BZMDRCJMOBATTACK", BzmdrCJMobAttack);
		bundle.put("BZMDRCJMOBVIEW", BzmdrCJMobViewDistance);

		bundle.put("BZMDRCJHEROSTR",BzmdrCJHeroSTR);
		bundle.put("BZMDRCJHEROVIEW",BzmdrCJHeroViewDistance);

		bundle.put("FIREANGRYTX",fireGirlAnary);

		bundle.put("YUANXI",YuanXiLimit);

		bundle.put("propPositive0", propPositive0);
		bundle.put("propPositive1", propPositive1);
		bundle.put("propPositive2", propPositive2);
		bundle.put("propNegative0", propNegative0);
		bundle.put("propNegative1", propNegative1);
		bundle.put("propNegative2", propNegative2);
        bundle.put("propChaotic0", propChaotic0);
        bundle.put("propChaotic1", propChaotic1);
        bundle.put("propChaotic2", propChaotic2);

		bundle.put("MustDFRT",MustHardLevel);
		bundle.put("MJPORALROOM",moonlowgetAloneRoom);
		bundle.put("EDXDFR",isEndingbald);

		bundle.put("STOLEITEM",stoleItem);
		bundle.put("BEATMERCHANT",beatMerchant);
	}

	private static ArrayList<Prop> convertToPropList(Collection<Bundlable> bundlableCollection) {
		ArrayList<Prop> propList = new ArrayList<>();
		if (bundlableCollection == null) {
			return propList;
		}
		for (Bundlable bundlable : bundlableCollection) {
			if (bundlable instanceof Prop) {
				propList.add((Prop) bundlable);
			}
		}
		return propList;
	}
	
	public static void restoreFromBundle( Bundle bundle ) {
		SOSisAlreadySpawn = bundle.getBoolean("SOS_SPAWNED");

		moonlowgetAloneRoom = bundle.getBoolean("MJPORALROOM");
		MustHardLevel = bundle.getBoolean("MustDFRT");
		isSmallLeaf = bundle.getBoolean("DASDXEOGBCD");
		egretDefeated = bundle.getBoolean("EGRET_DEFEATED");

		propPositive0 = convertToPropList(bundle.getCollection("propPositive0"));
		propPositive1 = convertToPropList(bundle.getCollection("propPositive1"));
		propPositive2 = convertToPropList(bundle.getCollection("propPositive2"));
		propNegative0 = convertToPropList(bundle.getCollection("propNegative0"));
		propNegative1 = convertToPropList(bundle.getCollection("propNegative1"));
		propNegative2 = convertToPropList(bundle.getCollection("propNegative2"));
        propChaotic0 = convertToPropList(bundle.getCollection("propChaotic0"));
        propChaotic1 = convertToPropList(bundle.getCollection("propChaotic1"));
        propChaotic2 = convertToPropList(bundle.getCollection("propChaotic2"));

		YuanXiLimit = bundle.getInt("YUANXI");
		enterHiro = bundle.getBoolean("EnterHiro");
		hiroAttempts = bundle.contains(HIRO_ATTEMPTS)
				? bundle.getInt(HIRO_ATTEMPTS)
				: 0;

		survey_research_points = bundle.getInt("SFRCFV");

		AbyssCityRules = bundle.getInt("AbyssRules");

		//小游戏局内计分
		getPacManScore = bundle.getInt("PACMANSOCRE");
		getMoveBoxScore = bundle.getInt("MOVEBOXSCORE");
		getAlLSearchScore = bundle.getInt("PROGRESSCORE");
		moveBoxScoreMax = bundle.getInt("MOVEBOXSCOREMAX");
		RepaierTowerCount = bundle.getInt("GETPRIAEX");

		AllSearchSuccessEsc = bundle.getBoolean("ESC");
		AllSearchFailedEsc = bundle.getBoolean("ESC2");

		//BossRush2.5
		LiquidMatalOnlyTen = bundle.getBoolean("LIMTAL_DROP");
		LimitLiquidMatal = bundle.getInt("LIMTAL");

		LoveMagicGirl = bundle.getInt("lovemagicgirl");

		luoWhitePageCollected = bundle.getInt("LWP");

		defalult_deaddog = bundle.getBoolean("defalult_deaddog");

		onlyLing = bundle.getBoolean("onlyLing");

		godGirl = bundle.getBoolean("GODGIRL");

		/**/
		Hollow_Holiday = bundle.getBoolean("HOLLOW_DAY");

		soulsSpawn = bundle.getBoolean("ReSoulPing");
		/**/

		RandomMimicItem = bundle.getBoolean(MMCITEM);

		PinkFoxCount = bundle.getInt("PinkFoxCT");

		magestaffUpgrade = bundle.getInt("BDSH");

		RandomQuest = bundle.getInt("RDXD");
		GoldMobDead = bundle.getInt("GDXD");
		GoldMobLimit = bundle.getInt("GDM2");

		upgradeGold = bundle.getInt("XXXXXXX");

		KillMazeMimic = bundle.getInt(MIMIC_MAZEKILL);

		skydeadFight = bundle.getBoolean("SkyDeadFight");

		GameKillFireDargon = bundle.getBoolean("DRAM");

		TrueYogNoDied = bundle.getBoolean(STS);

		unLockedFireDargon = bundle.getBoolean("DCXFG");
		RandModeCount = bundle.getInt(ICECLAN);

		NightDreamLoop = bundle.getBoolean(NIGHTDR);

		killYogMobsAnargy = bundle.getInt("KILL_YOG");

		gudaZiRandomSkin = bundle.getInt("GDZRSKIN");

		OnlyBloodUpgrade = bundle.getBoolean("OnlyUpgrade");

		hcDialogLevel = bundle.getInt(HKLEVEL);

		snow = bundle.getBoolean("SNOW");

		PinkFox = bundle.getBoolean("FOXSD");

		CrivusbossTeleporter = bundle.getInt(BDK);

		GetFoodLing = bundle.getInt( SIDERLING);

		GetFoodLingRegion = bundle.contains(SIDERLING_REGION) ? bundle.getInt(SIDERLING_REGION) : -1;

		goldRefogreCount = bundle.getInt("DWCHSAG");

		gameDay = bundle.getInt("gameday");

		winGame = bundle.getBoolean(WINGAME);

		DwarfMasterKing = bundle.getBoolean(HIDEEN);

		difficultyDLCEXLevel = bundle.getInt(XOL);

		wcDialogLevel = bundle.getInt(WKLEVEL);

		gdzDialogLevel = bundle.getInt(GZLEVEL);

		CatFirst = bundle.getBoolean("CAT");

		gdzHelpDungeon = bundle.getInt("GDZ");

		SmallLeafGet = bundle.getBoolean("SMALLEAFTGET");

		noClearKill = bundle.getBoolean("NOCLEAR");

		AutoOilPotion = bundle.getBoolean("OILAUTO");

		doNotLookLing = bundle.getBoolean(LOCD);

		seedCustom = bundle.getBoolean(SEEDCUSTOM);

		ankhToExit = bundle.getBoolean(XRTANKH);

		ExFruit = bundle.getBoolean(EXBOSS1);

		ARLing = bundle.getBoolean("ARLing");

		dwarfKill = bundle.getBoolean(DWSX);

		onlyBzmdr = bundle.getBoolean("onlyB");

		youNoItem = bundle.getBoolean("YOU");

		zeroItemLevel = bundle.getInt(ZEROLEVEL);

		NoTime = bundle.getBoolean("NOTIME");

		PacManScore = bundle.getInt("PACMANSCORE");
		miniGamesTotalLevel = bundle.getInt("MINIGAMELEVEL");

		//嗜血荆棘等级处理
		ChaicBlood   = bundle.getInt( CHACEBLOOD );

		dm720Fight = bundle.getBoolean(DM720FIGHT);

		dm300Fight = bundle.getBoolean(DM300FIGHT);

		gooFight = bundle.getBoolean(GOOFIGHT);

		fuckGeneratorAlone = bundle.getInt(FUCKALONE);

		Alone = bundle.getBoolean("ALXONE");

		HealingIsDied   = bundle.getInt( HEALDIED );

		readBooks = bundle.getInt( READBOOKS );

		sakaBackStage = bundle.getInt( SAKATWO );

		findMoon = bundle.getBoolean(LOVE);
		deadGo = bundle.getBoolean(LOVX);

		mustTengu = bundle.getBoolean(MSTG);

		gameTime = bundle.getInt(GAMETIME);

		gameNight = bundle.getBoolean(GAMENIGHT);

		isEndingbald = bundle.getBoolean("EDXDFR");

		stoleItem = bundle.getBoolean("STOLEITEM");
		beatMerchant = bundle.getBoolean("BEATMERCHANT");

		//分数
		progressScore   = bundle.getInt( PROG_SCORE );
		heldItemValue   = bundle.getInt( ITEM_VAL );
		treasureScore   = bundle.getInt( TRES_SCORE );
		floorsExplored.clear();
		for (int i = 1; i < 26; i++){
			if (bundle.contains( FLR_EXPL+i )){
				floorsExplored.put(i, bundle.getBoolean( FLR_EXPL+i ));
			}
		}
		bundle.put( HIGHEST,	highestAscent );
		exploreScore    = bundle.getInt( EXPL_SCORE );
		if (bundle.contains( BOSS_SCORES )) bossScores = bundle.getIntArray( BOSS_SCORES );
		else                                bossScores = new int[6];
		totalBossScore  = bundle.getInt( TOT_BOSS );
		if (bundle.contains( QUEST_SCORES ))questScores = bundle.getIntArray( QUEST_SCORES );
		else                                questScores = new int[5];
		totalQuestScore = bundle.getInt( TOT_QUEST );
		winMultiplier   = bundle.getFloat( WIN_MULT );
		chalMultiplier  = bundle.getFloat( CHAL_MULT );
		totalScore      = bundle.getInt( TOTAL_SCORE );
		highestAscent   = bundle.getInt( HIGHEST );
		gameWon         = bundle.getBoolean( WON );
		ascended        = bundle.getBoolean( ASCENDED );
		bossRushMode = bundle.getBoolean(HAPPY);
		RandMode = bundle.getBoolean(RAND);
		goodMultiplier = bundle.getFloat(GOOD_MULT);
		badMultiplier = bundle.getFloat(BAD_MULT);

		dimandchestmazeCollected = bundle.getInt(DDK);

		goldchestmazeCollected = bundle.getInt(GOLDCHEST);

		naiyaziCollected = bundle.getInt(NAYAZICOLLECTED);

		mimicking = bundle.getBoolean(MMC);


		boss_enhance = bundle.getInt(BossSelect);

		goldCollected	= bundle.getInt( GOLD );
		deepestFloor	= bundle.getInt( DEEPEST );
		enemiesSlain	= bundle.getInt( SLAIN );
		foodEaten		= bundle.getInt( FOOD );
		itemsCrafted    = bundle.getInt( ALCHEMY );
		piranhasKilled	= bundle.getInt( PIRANHAS );
		ankhsUsed		= bundle.getInt( ANKHS );
		realdeepestFloor = bundle.getInt(EXLEVEL);
		upgradesUsed    = bundle.getInt( UPGRADES );
		sneakAttacks    = bundle.getInt( SNEAKS );
		thrownAssists   = bundle.getInt( THROWN );

		spawnersAlive   = bundle.getInt( SPAWNERS );
		spawnersTombTownAlive = bundle.getInt( SPAWNTOWNERS );
		tombTowerAliveMask = bundle.getInt( TOMB_TOWER_ALIVE_MASK );
		tombTowerDestroyedMask = bundle.getInt( TOMB_TOWER_DESTROYED_MASK );
		shiningForgeLearned = bundle.getBoolean( SHINING_FORGE_LEARNED );
		shiningForgeAdvanced = bundle.getBoolean( SHINING_FORGE_ADVANCED );
		
		duration		= bundle.getFloat( DURATION );

		qualifiedForNoKilling = bundle.getBoolean( NO_KILLING_QUALIFIED );

		TryUsedAnmy = bundle.getBoolean( AnmyMobs);
		
		amuletObtained	= bundle.getBoolean( AMULET );

		fireGirlnoshopping	= bundle.getBoolean( NOSHOPPING );
		fireGirlAnary = bundle.getBoolean( FGANARY );
		deadshoppingdied = bundle.getBoolean( SHOPPINGDIED );

		wangzheguilai = bundle.getBoolean( WZGL );

		endingbald = bundle.getBoolean( ENBR );

		lanterfireactive = bundle.getBoolean( LANTERACTIVE );

		noGoReadHungry = bundle.getBoolean( BUG_SYNC_FIXED );

		crivusfruitslevel2 = bundle.getBoolean( CrivusFruitsLevel2 );

		crivusfruitslevel3 = bundle.getBoolean( CrivusFruitsLevel3 );

		TPDoorDieds  = bundle.getBoolean( TPDoorDied );

		tipsgodungeon = bundle.getBoolean(TIPSGO);

		//SPD
		second_elapsed = bundle.getFloat("real_time_passed");
		real_seconds =   bundle.getLong("real_seconds_passed");
        turnsPassed = bundle.getFloat("turns_passed");
        qualifiedForBossChallengeBadge = bundle.getBoolean(BOSS_CHALLENGE_QUALIFIED);

		BzmdrCJMobSpeed = bundle.getFloat("BZMDRCJMOBSPEED");
		BzmdrCJMobAttack = bundle.getFloat("BZMDRCJMOBATTACK");
		BzmdrCJMobLoot = bundle.getFloat("BZMDRCJMOBLOOT");
		BzmdrCJMobViewDistance =  bundle.getInt("BZMDRCJMOBVIEW");

		BzmdrCJHeroSTR = bundle.getInt("BZMDRCJHEROSTR");
		BzmdrCJHeroViewDistance = bundle.getInt("BZMDRCJHEROVIEW");

		LenaAnaryTotal = bundle.getInt("FIREANGRYTX");

		attackIFGirl = bundle.getBoolean("ICEFIRE");

		Tomb_Reach = bundle.getBoolean("TOMBREACH");
		bzmdrDefeated = bundle.contains("BZMDRDEFEATED") && bundle.getBoolean("BZMDRDEFEATED");
		bzmdrReturnEncounter = false;
		nimbleThiefFloor = bundle.getInt("NIMBLE_THIEF_FLOOR");
	}
	
	public static void preview( GamesInProgress.Info info, Bundle bundle ){
		info.goldCollected  = bundle.getInt( GOLD );
		info.maxDepth       = bundle.getInt( DEEPEST );
	}

}
