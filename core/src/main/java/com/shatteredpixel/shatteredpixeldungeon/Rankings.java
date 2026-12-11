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

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.CS;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.tumulus.Egret;
import com.shatteredpixel.shatteredpixeldungeon.custom.CollectRankings;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.tomb.PalePalaceBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum Rankings {

	INSTANCE;

    public static final int TABLE_SIZE = 11;

    public static final String RANKINGS_FILE = "rankings.dat";

    private static String generateUUID() {
        Random random = new Random();
        return Long.toHexString(random.nextLong()) + "-" + Long.toHexString(random.nextLong());
    }

    public static final String HERO = "hero";
    public static final String STATS = "stats";
    public static final String BADGES = "badges";
    public static final String HANDLERS = "handlers";
    public static final String CHALLENGES = "challenges";
    public static final String DIFFICULT = "challenges";

    public static final String GAME_VERSION = "game_version";
    public static final String SEED = "seed";
    public static final String CUSTOM_SEED = "custom_seed";
    public static final String DAILY = "daily";
    public static final String DAILY_REPLAY = "daily_replay";
    public static final Comparator<Record> scoreComparator = new Comparator<Rankings.Record>() {
        @Override
        public int compare( Record lhs, Record rhs ) {
            int result = (int)Math.signum( rhs.score - lhs.score );
            if (result == 0) {
                return (int)Math.signum( rhs.gameID.hashCode() - lhs.gameID.hashCode());
            } else{
                return result;
            }
        }
    };
    private static final String RECORDS = "records";
    private static final String LATEST = "latest";
    private static final String TOTAL = "total";
    private static final String WON = "won";
    public ArrayList<Record> records;
    public int lastRecord;
    public int totalNumber;
    public int wonNumber;
    //The number of runs which are only present locally, not in the cloud
    public int localTotal;
    public int localWon;

    public void submit(boolean win, Object cause) {

        // 标题演示：试玩成绩不写入真实排行榜
        if (GameScene.demoMode) return;

        load();

        Record rec = new Record();

        //we trim version to just the numbers, ignoring alpha/beta, etc.
        Pattern p = Pattern.compile("\\d+\\.\\d+\\.\\d+");
        Matcher m = p.matcher(ShatteredPixelDungeon.version);
        if (m.find()) {
            rec.version = "v" + m.group();
		} else {
			rec.version = "";
		}

		DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
		rec.date = format.format(new Date(Game.realTime));

        // 在白鹭 Boss 层死亡时，无论死于白鹭、召唤物还是纯白之花，统一显示为白鹭的傀儡
        if (!win && Dungeon.level instanceof PalePalaceBossLevel) {
            rec.cause = Egret.class;
        } else {
            rec.cause = cause instanceof Class ? (Class) cause : cause.getClass();
        }
        rec.win = win;
        rec.heroClass	= hero.heroClass;
		rec.armorTier	= hero.tier();
		rec.skin		= hero.heroClass.GetSkin();
        rec.herolevel = hero.lvl;
        if (Statistics.highestAscent == 0) {
            rec.depth = Statistics.deepestFloor;
            rec.ascending = false;
        } else {
            rec.depth = Statistics.highestAscent;
            rec.ascending = true;
        }
        rec.score = calculateScore();
        rec.customSeed = Dungeon.customSeedText;
        rec.daily = Dungeon.daily;

        rec.SRandMode = Statistics.RandMode;
        rec.SRushMode = Statistics.bossRushMode;

        Badges.validateHighScore(rec.score);

        INSTANCE.saveGameData(rec);

        if (DeviceCompat.isWeb()) {
            rec.gameID = generateUUID();
        } else {
            rec.gameID = UUID.randomUUID().toString();
        }

        records.add(rec);

        Collections.sort( records, scoreComparator );

        lastRecord = records.indexOf(rec);
        int size = records.size();
        while (size > TABLE_SIZE) {

            if (lastRecord == size - 1) {
				records.remove( size - 2 );
				lastRecord--;
			} else {
				records.remove( size - 1 );
			}

			size = records.size();
		}


			totalNumber++;
			if (win) {
				wonNumber++;
			}


        Badges.validateGamesPlayed();
        Badges.recordRogueSubclass(rec.heroClass, hero.subClass);

        save();
    }

    private int score(boolean win) {
        return (Statistics.goldCollected + hero.lvl * (win ? 26 : Dungeon.depth) * 100) * (win ? 2 : 1);
    }

    //assumes a ranking is loaded, or game is ending
    public int calculateScore() {
        return calculateScore(Dungeon.daily);
    }

    /**
     * Calculates the run score.
     *
     * @param dailyRun true for a daily challenge run. The custom-seed 0.5x
     *                 penalty must not apply to daily runs; passing it
     *                 explicitly lets the daily snapshot force the correct
     *                 formula even if {@code Dungeon.daily} was cleared by
     *                 accident (old clients used to submit half scores).
     */
    public int calculateScore(boolean dailyRun) {

        if (Dungeon.initialVersion > ShatteredPixelDungeon.v1_2_3) {
            Statistics.progressScore = hero.lvl * Statistics.deepestFloor * 65;
            if(Statistics.amuletObtained && Dungeon.isChallenged(CS)){
                Statistics.progressScore = 50000;
            }
            Statistics.progressScore = Math.min(Statistics.progressScore, 50_000);

            Statistics.heldItemValue = 0;
            for (Item i : hero.belongings) {
                Statistics.heldItemValue += i.value();
                if (i instanceof CorpseDust && Statistics.deepestFloor >= 10) {
                    // in case player kept the corpse dust, for a necromancer run
                    Statistics.questScores[1] = 2000;
                }
            }

            Statistics.treasureScore = Statistics.goldCollected + Statistics.heldItemValue;
            Statistics.treasureScore = Math.min(Statistics.treasureScore, 20_000);

            Statistics.exploreScore = 0;
            int scorePerFloor = Statistics.floorsExplored.size * 50;
            for (Boolean b : Statistics.floorsExplored.valueList()) {
                if (b) Statistics.exploreScore += scorePerFloor;
            }

            Statistics.totalBossScore = 0;
            for (int i : Statistics.bossScores) {
                if (i > 0) Statistics.totalBossScore += i;
            }

            Statistics.totalQuestScore = 0;
            for (int i : Statistics.questScores) {
                if (i > 0) Statistics.totalQuestScore += i;
            }

            Statistics.winMultiplier = 1f;
            if (Statistics.gameWon) Statistics.winMultiplier += 1f;
            if (Statistics.ascended) Statistics.winMultiplier += 0.5f;


            //pre v1.3.0 runs have different score calculations
            //only progress and treasure score, and they are each up to 50% bigger
            //win multiplier is a simple 2x if run was a win, challenge multi is the same as 1.3.0
        } else {
            Statistics.progressScore = hero.lvl * Statistics.deepestFloor * 100;
            Statistics.treasureScore = Math.min(Statistics.goldCollected, 30_000);

            Statistics.exploreScore = Statistics.totalBossScore = Statistics.totalQuestScore = 0;

            Statistics.winMultiplier = Statistics.gameWon ? 2 : 1;

        }

        Statistics.chalMultiplier = (float) Math.pow(1.25, Challenges.activeChallenges());
        Statistics.chalMultiplier = Math.round(Statistics.chalMultiplier * 20f) / 20f;

        Statistics.totalScore = Statistics.progressScore + Statistics.treasureScore + Statistics.exploreScore
                + Statistics.totalBossScore + Statistics.totalQuestScore;

        Statistics.totalScore *= Statistics.winMultiplier * Statistics.chalMultiplier;

        Statistics.totalScore *= Statistics.seedCustom && !dailyRun ? 0.5f : 1;

        Statistics.totalScore *= DifficultyScore();

        // 藏品倍率是按件累加的小数（正面 0.2x、混沌 0.25x、负面 0.5x），
        // 必须用浮点倍率参与计分，不能截断成整数：
        // 截断会让 WndScoreBreakdown 显示的 3.7x 实际只按 3x 结算，丢掉 0.7 倍。
        // 与界面展示保持一致（界面显示的就是这个和），最终分数四舍五入到整分。
        float totalProps = Statistics.badMultiplier + Statistics.goodMultiplier;
        if(totalProps > 0){
            Statistics.totalScore = Math.round(Statistics.totalScore * totalProps);
        }

        return Statistics.totalScore;
    }

    private float DifficultyScore() {
        float DiffcultyScore;
        if(Dungeon.dlcs.isConducted(Conducts.Conduct.EASY)){
            DiffcultyScore = 0.5f;
        } else if(Dungeon.dlcs.isConducted(Conducts.Conduct.NORMAL)){
            DiffcultyScore = 1;
        } else if(Dungeon.dlcs.isConducted(Conducts.Conduct.HARD)){
            DiffcultyScore = 2.5f;
        } else {
            DiffcultyScore = 1;
        }
        return DiffcultyScore;
    }

    public void saveGameData(Record rec) {
        if (hero == null) {
            rec.gameData = null;
            return;
        }

        rec.gameData = new Bundle();

        Belongings belongings = hero.belongings;

        //save the hero and belongings
        ArrayList<Item> allItems = (ArrayList<Item>) belongings.backpack.items.clone();
        //remove items that won't show up in the rankings screen
        for (Item item : belongings.backpack.items.toArray(new Item[0])) {
            if (item instanceof Bag) {
				for (Item bagItem : ((Bag) item).items.toArray( new Item[0])) {
                    if (Dungeon.quickslot.contains(bagItem)
                            && !Dungeon.quickslot.contains(item)) {
                        belongings.backpack.items.add(bagItem);
                    }
                }
			}
			if (!(item instanceof Trinket) && !Dungeon.quickslot.contains(item)) {
				belongings.backpack.items.remove(item);
			}
		}

		//remove all buffs (ones tied to equipment will be re-applied)
		for(Buff b : hero.buffs()){
			hero.remove(b);
		}

		rec.gameData.put( HERO, hero );

		//save stats
		Bundle stats = new Bundle();
		Statistics.storeInBundle(stats);
		rec.gameData.put( STATS, stats);

		//save badges
		Bundle badges = new Bundle();
		Badges.saveLocal(badges);
		rec.gameData.put( BADGES, badges);

		//save handler information
		Bundle handler = new Bundle();
		Scroll.saveSelectively(handler, belongings.backpack.items);
		Potion.saveSelectively(handler, belongings.backpack.items);
		//include potentially worn rings
        if (belongings.misc != null) belongings.backpack.items.add(belongings.misc);
        if (belongings.ring != null) belongings.backpack.items.add(belongings.ring);
        Ring.saveSelectively(handler, belongings.backpack.items);
        rec.gameData.put(HANDLERS, handler);

        //restore items now that we're done saving
        belongings.backpack.items = allItems;

        //save challenges
        rec.gameData.put(CHALLENGES, Dungeon.challenges);

        Dungeon.dlcs.storeInBundle(rec.gameData);

        rec.gameData.put(GAME_VERSION, Dungeon.initialVersion);

        rec.gameData.put(SEED, Dungeon.seed);
        rec.gameData.put(CUSTOM_SEED, Dungeon.customSeedText);
        rec.gameData.put(DAILY, Dungeon.daily);
        rec.gameData.put(DAILY_REPLAY, Dungeon.dailyReplay);
    }

	public void loadGameData(Record rec) {
        Bundle data = rec.gameData;

        Actor.clear();
        hero = null;
        Dungeon.level = null;
        Generator.fullReset();
        Notes.reset();
        Dungeon.quickslot.reset();
        QuickSlotButton.reset();
        //Toolbar.swappedQuickslots = false;

        if (data == null) return;

        Bundle handler = data.getBundle(HANDLERS);
        Scroll.restore(handler);
        Potion.restore(handler);
        Ring.restore(handler);

        hero = (Hero) data.get(HERO);
        hero.belongings.identify();

        // Load the record's badges after restoring the hero: restoring bags
        // triggers validateAllBagsBought(), which would otherwise leave a lone
        // "ALL_BAGS_BOUGHT" badge in an otherwise empty record.
        Badges.loadLocal(data.getBundle(BADGES));

        Statistics.restoreFromBundle(data.getBundle(STATS));

        Dungeon.challenges = data.getInt(CHALLENGES);

        Dungeon.dlcs = new Conducts.ConductStorage();
        Dungeon.dlcs.restoreFromBundle(rec.gameData);

        Dungeon.initialVersion = data.getInt(GAME_VERSION);

        // 必须在 calculateScore() 之前恢复每日标记：每日挑战使用自定义种子，
        // seedCustom 在统计中是 true；若此时 Dungeon.daily 仍为 false，
        // 详情窗口会把每日成绩按 0.5 的种子惩罚重新计算成一半。
        if (rec.gameData.contains(SEED)) {
            Dungeon.seed = rec.gameData.getLong(SEED);
            Dungeon.customSeedText = rec.gameData.getString(CUSTOM_SEED);
            Dungeon.daily = rec.gameData.getBoolean(DAILY);
            Dungeon.dailyReplay = rec.gameData.getBoolean(DAILY_REPLAY);
        } else {
			Dungeon.seed = -1;
            Dungeon.customSeedText = "";
            Dungeon.daily = Dungeon.dailyReplay = false;
        }

        if (Dungeon.initialVersion <= ShatteredPixelDungeon.v1_2_3) {
            Statistics.gameWon = rec.win;
        }
        rec.score = calculateScore();
    }
    /**
     * 检查历史记录中是否存在指定职业和子职业的通关。
     */
    public boolean hasRecordWithSubclass(
            HeroClass heroClass,
            HeroSubClass subClass
    ) {
        load();

        // 检查普通排行榜
        for (Record record : records) {
            if (recordHasSubclass(record, heroClass, subClass)) {
                return true;
            }
        }

        // 检查收藏记录
        CollectRankings collected = CollectRankings.INSTANCE;
        collected.load();

        for (Record record : collected.records.values()) {
            if (recordHasSubclass(record, heroClass, subClass)) {
                return true;
            }
        }

        return false;
    }

    private boolean recordHasSubclass(
            Record record,
            HeroClass heroClass,
            HeroSubClass subClass
    ) {
        if (record.gameData == null
                || !record.gameData.contains(HERO)) {
            return false;
        }

        Bundle heroData = record.gameData.getBundle(HERO);

        if (heroData == null
                || !heroData.contains("subClass")) {
            return false;
        }

        HeroClass savedClass = heroData.getEnum(
                "class",
                HeroClass.class
        );

        HeroSubClass savedSubClass = heroData.getEnum(
                "subClass",
                HeroSubClass.class
        );

        return savedClass == heroClass
                && savedSubClass == subClass;
    }

    public void save() {
        Bundle bundle = new Bundle();
        bundle.put(RECORDS, records);
        bundle.put(LATEST, lastRecord);
        bundle.put(TOTAL, totalNumber);
        bundle.put(WON, wonNumber);

        try {
            FileUtils.bundleToFile(RANKINGS_FILE, bundle);
        } catch (IOException e) {
            ShatteredPixelDungeon.reportException(e);
        }

    }

	public void load() {

		if (records != null) {
			return;
		}

		records = new ArrayList<>();

		try {
			Bundle bundle = FileUtils.bundleFromFile( RANKINGS_FILE );

			for (Bundlable record : bundle.getCollection( RECORDS )) {
				records.add( (Record)record );
			}
			lastRecord = bundle.getInt( LATEST );

			totalNumber = bundle.getInt( TOTAL );
			if (totalNumber == 0) {
				totalNumber = records.size();
			}

            wonNumber = bundle.getInt(WON);
            if (wonNumber == 0) {
                for (Record rec : records) {
                    if (rec.win) {
                        wonNumber++;
                    }
                }
            }

        } catch (IOException e) {
		}
	}

	public static class Record implements Bundlable {

		private static final String CAUSE   = "cause";
        private static final String WIN = "win";
        private static final String SCORE = "score";
        private static final String CLASS = "class";
        private static final String TIER = "tier";
        private static final String LEVEL = "level";
        private static final String DEPTH = "depth";
        private static final String ASCEND = "ascending";
        private static final String DATA = "gameData";
        private static final String ID = "gameID";
        private static final String SEED = "custom_seed";
        private static final String DAILY = "daily";

        private static final String DATE = "date";
        private static final String VERSION = "version";

        public Class cause;
        public boolean win;

        public HeroClass heroClass;
        public int armorTier;
        public int skin;
        public int herolevel;
        public int depth;
        public boolean ascending;

        public Bundle gameData;
        public String gameID;
        // 每日/周榜记录专用：玩家持久 UUID。本地排行记录不设置该字段，
        // 也不需要写入存档。
        public String playerId = "";

        //Note this is for summary purposes, visible score should be re-calculated from game data
        public int score;
        // Daily/weekly leaderboard entries: the server-recorded score is
        // authoritative and must match the row exactly. < 0 means unavailable
        // (local ranking records keep the re-calculated score).
        public int authoritativeScore = -1;
        // Old daily snapshots have no badge bundle; the detail window rebuilds
        // the per-run badges from the snapshot statistics instead.
        public boolean reconstructBadges;

        public boolean SRushMode;
        public boolean SRandMode;

        public String customSeed;
        public boolean daily;

        public String date;
        public String version;

        public String desc(){
            if (cause == null) {
                return Messages.get(this, "something");
            } else {
                String result = Messages.get(cause, "rankings_desc", (Messages.get(cause, "name")));
                if (result.contains("!!!NO TEXT FOUND!!!")){
                    return Messages.get(this, "something");
                } else {
                    return result;
                }
            }
        }

		@Override
		public void restoreFromBundle( Bundle bundle ) {

            if (bundle.contains(CAUSE)) {
                cause = bundle.getClass(CAUSE);
            } else {
                cause = null;
            }

            win = bundle.getBoolean(WIN);
            score = bundle.getInt(SCORE);
            customSeed = bundle.getString(SEED);

            daily = bundle.getBoolean(DAILY);

            heroClass = bundle.getEnum(CLASS, HeroClass.class);
            armorTier = bundle.getInt(TIER);
            skin = bundle.contains("skin") ? bundle.getInt("skin") : 0;
            herolevel = bundle.getInt(LEVEL);
            depth = bundle.getInt(DEPTH);
            ascending = bundle.getBoolean(ASCEND);

            if (bundle.contains(DATE)) {
                date = bundle.getString(DATE);
                version = bundle.getString(VERSION);
            } else {
                date = version = null;
            }

            if (bundle.contains(DATA)) gameData = bundle.getBundle(DATA);
            if (bundle.contains(ID)) gameID = bundle.getString(ID);

            if (gameID == null) gameID = UUID.randomUUID().toString();

        }

		@Override
		public void storeInBundle( Bundle bundle ) {

            if (cause != null) bundle.put(CAUSE, cause);

            bundle.put(WIN, win);
            bundle.put(SCORE, score);
            bundle.put(SEED, customSeed);
            bundle.put(DAILY, daily);

            bundle.put(CLASS, heroClass);
            bundle.put(TIER, armorTier);
            bundle.put("skin", skin);
            bundle.put(LEVEL, herolevel);
            bundle.put(DEPTH, depth);
            bundle.put(ASCEND, ascending);

            bundle.put(DATE, date);
            bundle.put(VERSION, version);

            if (gameData != null) bundle.put(DATA, gameData);
            bundle.put(ID, gameID);
        }
	}
}