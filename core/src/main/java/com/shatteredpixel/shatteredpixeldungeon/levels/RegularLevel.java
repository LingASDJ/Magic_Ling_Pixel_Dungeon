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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.AQUAPHOBIA;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.CS;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.DHXD;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.EXSG;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.MOREROOM;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AutoRandomBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RandomBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.status.SliceDeadBless;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreenDiamndMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.NimbleThief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DragonGirlBlue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.GuidePage;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.CrackedSpyglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.FigureEightBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.hollow.SliceDeadRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.DragonCaveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.FayiNaRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.AutoShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.BlueAltStoneRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.BoilerRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CerbusSleepRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.DearthRongShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.GoldRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.NxhyShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.NyzBombAndBooksRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.OilWellRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PeachGodBlessRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PumpkinRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.RandomRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SkeletonFishRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SkyDeadWellRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ThreeWellRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.AquariumRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BigEyeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.BloodCrystalRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CoinRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.DreamcatcherRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EyeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GooRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.HeartRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LinkRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LoveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.MagicDimandRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.GoldBurretyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.tomb.TombPawnShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.tomb.TombHiddenRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BlazingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ChillingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WornDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

public abstract class RegularLevel extends Level {


    public static WestHoliday holiday;

	public static ChinaHoliday chinaHoliday;

	public static AltHoliday altHoliday;

    public static DevBirthday birthday;

	public static ArrayList<Room> roomList;

    static {

        holiday =WestHoliday.NONE;
		chinaHoliday = ChinaHoliday.NONE;
		birthday = DevBirthday.NONE;

        final Calendar calendar = Calendar.getInstance();
		switch (calendar.get(Calendar.MONTH)) {
			case Calendar.JANUARY:
				if (calendar.get(Calendar.WEEK_OF_MONTH) == 1)
					holiday =WestHoliday.XMAS;
				break;
//			case Calendar.NOVEMBER:
//				if (calendar.get(Calendar.DAY_OF_MONTH) == 1)
//					holiday =WestHoliday.HWEEN;
//				break;
			case Calendar.DECEMBER:
				if (calendar.get(Calendar.WEEK_OF_MONTH) >= 3)
					holiday =WestHoliday.XMAS;
				break;
		}
    }

    protected ArrayList<Room> rooms;
    protected Builder builder;
    protected Room roomEntrance;
    protected Room roomExit;

    @Override
    protected boolean build() {

		builder = builder();

		ArrayList<Room> initRooms = initRooms();
		roomList = initRooms;
		Random.shuffle(initRooms);

		do {
			for (Room r : initRooms){
				r.neigbours.clear();
				r.connected.clear();
			}
			rooms = builder.build((ArrayList<Room>)initRooms.clone());
		} while (rooms == null);

		return painter().paint(this, rooms);

	}
    //开发团队的生日列表
    // S直接参与Calendar类计算
    // L参与Lunar-Java类计算
    public enum DevBirthday {
		NONE,
        DEV_BIRTHDAY,
        //设寄师
        DESIGN_BIRTHDAY,
        //丹尼尔
        ART_DC_BIRTHDAY,
        //冷群
        ART_LQ_BIRTHDAY,
        //小蓝 S-3.26
        ART_LB_BIRTHDAY,
        //清扬 L-12.3
        ART_CY_BIRTHDAY,
    }

	public enum AltHoliday {
		NONE,
		DWJ_2024
	}

    public enum WestHoliday {
        NONE,
		EASTER,
        HWEEN,
        XMAS
    }

	public enum ChinaHoliday {
		NONE,
		CJ, //春节
		YX, //元宵节
		QMJ, //清明节
		PQJ, //桃子节
		LDJ, //劳动节
		DWJ, //端午节
		QXJ,//七夕节
		ZYJ,//中元节
		ZQJ, //中秋节
		GQJ, //国庆节
		MSJ,
		CYJ, //重阳节
		MEJ,//战法特别委托
	}

	private boolean anCityQuestProgress = Random.NormalIntRange(1, 100)<=15;
	
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();

		initRooms.add ( roomEntrance = EntranceRoom.createEntrance());
		initRooms.add( roomExit = ExitRoom.createExit());


		//initRooms.add( roomExit = new SkeletonFishRoom());

		//force max standard rooms and multiple by 1.5x for large levels
		//force max standard rooms and multiple by 1.5x for large levels
		int standards = standardRooms(feeling == Feeling.LARGE);

		if (feeling == Feeling.BIGROOMS){
			standards = (int)Math.ceil(standards * 2.75f);
		} else if (feeling == Feeling.LARGE){
			standards = (int)Math.ceil(standards * 1.5f);
		}

		if(feeling == Feeling.DIEDROOM && !Statistics.bossRushMode){
			switch (branch){
				case 0:
					switch (depth) {
						case 4:
							initRooms.add(new GooRoom());
						break;
						case 8:
							initRooms.add(new SkyDeadWellRoom());
						break;
					}

			}
		}

		if(RegularLevel.chinaHoliday == ChinaHoliday.ZQJ && !GameScene.demoMode){
			if(Dungeon.depth == 17 && branch == 0){
				initRooms.add(new HeartRoom());
			}
			if(Statistics.findMoon && Dungeon.depth == 18){
				initRooms.add(new LoveRoom());
			}
		}

		if(!(Statistics.RandMode || Statistics.bossRushMode) ){
			if (depth == 24) {
				initRooms.add(new BoilerRoom());
			}
		}

		if( (depth == 27) && Badges.isUnlocked(Badges.Badge.KILL_DOG) && Statistics.Hollow_Holiday){
			initRooms.add(new DearthRongShopRoom());
		}

		if (Badges.isUnlocked(Badges.Badge.KILL_MORES) && depth == 29 && Statistics.AbyssCityRules == 2){
			initRooms.add(new CerbusSleepRoom());
		}

		if (depth == 14 && branch == 0 && !Statistics.Tomb_Reach) {
			initRooms.add(new NxhyShopRoom());
		}

		if(depth == 9 && holiday == WestHoliday.XMAS && Challenges.activeChallenges()<=12 && Random.Float()>0.55f) {
			initRooms.add(new PeachGodBlessRoom());
		}

		if(depth>27 && depth <30){
			if(Random.Float() < 0.5f){
				initRooms.add(new PumpkinRoom());
			}
		}

		if(!SPDSettings.KillDragon() && !Statistics.noClearKill && depth == 9 && Badges.isUnlocked(Badges.Badge.KILL_APPLE) && !GameScene.demoMode){
			initRooms.add(new FayiNaRoom());
			initRooms.add(new DragonCaveRoom());
		} else if(depth == 9 && SPDSettings.KillDragon() && !GameScene.demoMode){
			initRooms.add(new DragonCaveRoom());
		}


		if (Dungeon.NyzshopOnLevel() && branch == 0 || Statistics.bossRushMode && Dungeon.NyzshopOnLevel()) {
			Buff.affect(hero, RandomBuff.class).set( (4 + Random.Int(9)+hero.STR/6+hero.HP/30)/Random.Int(1,2)+5, 1 );
			initRooms.add(new NyzBombAndBooksRoom());
		}

		if (Dungeon.aqiLevel() && (Dungeon.isChallenged(AQUAPHOBIA)))
			initRooms.add(new AquariumRoom());

		if(Statistics.goldchestmazeCollected>=3 && Dungeon.depth == 9 && !GameScene.demoMode){
			initRooms.add(new MagicDimandRoom());
		}
		int areas = Dungeon.depth/5 == 1 ? 2 : Dungeon.depth/5;
		int chance = Math.max(1, areas - (hero.STR() - (10 + 2 * areas)));
		//圣诞节
		if (holiday == WestHoliday.XMAS) {
			if(Dungeon.AutoShopLevel()) {
				initRooms.add(new AutoShopRoom());
				Buff.affect(hero, AutoRandomBuff.class).set(chance, 1);
			}
		} else if(Dungeon.isChallenged(EXSG)){
			//区域数-[力量数值-（10+2×区域数)]
			if(Dungeon.AutoShopLevel()) {
				initRooms.add(new AutoShopRoom());
				Buff.affect(hero, AutoRandomBuff.class).set((chance), 1);
				GLog.p(String.valueOf(chance));
			}
		}

		if(branch == 0){
			if(Dungeon.depth<26 && Random.Int(10) == 1 && !Statistics.Tomb_Reach) {
				initRooms.add(new EyeRoom());
			} else if(Random.Int(10) == 1 && depth>26 && Statistics.Hollow_Holiday) {
				initRooms.add(new BigEyeRoom());
				initRooms.add(new CoinRoom());
			}
		}

		if(Dungeon.depth<26 && Random.NormalIntRange(1, 100)<=21 && !Statistics.Tomb_Reach) {
			initRooms.add(new SkeletonFishRoom());
			initRooms.add(new BlueAltStoneRoom());
		}

		if(Dungeon.exgoldLevel()&&Dungeon.isChallenged(CS)) {
			initRooms.add(new GoldRoom());
		}

		if( Dungeon.depth<26 && Random.Int(30) == 1 && (Dungeon.isChallenged(DHXD) || Statistics.lanterfireactive )){
			initRooms.add(new OilWellRoom());
		}

		if(feeling == Feeling.BLOOD){
			initRooms.add(new BloodCrystalRoom());
		}

		if(feeling == Feeling.THREEWELL){
			initRooms.add(new ThreeWellRoom());
		}

		if(feeling == Feeling.LINKROOM ){
			initRooms.add(new LinkRoom());
		}

		if(Statistics.RandMode){
			initRooms.add(new RandomRoom());
			if(depth == 1 && branch == 0){
				initRooms.add(new NxhyShopRoom());
			}
		}

		for (int i = 0; i < standards; i++) {
			StandardRoom s;
			do {
				s = StandardRoom.createRoom();
			} while (!s.setSizeCat( standards-i ));
			i += s.sizeFactor()-1;
			initRooms.add(s);
		}



		if (depth == 18 && !anCityQuestProgress && !(Statistics.RandMode || Statistics.bossRushMode) && !GameScene.demoMode) {
			initRooms.add(new DreamcatcherRoom());
			DragonGirlBlue.Quest.spawned = true;
			anCityQuestProgress = true;
        }

		//Normal Shop
		if (Dungeon.shopOnLevel() && branch == 0 && !Statistics.bossRushMode && !(Statistics.Tomb_Reach && depth == 11)) {
			initRooms.add(new ShopRoom());
		}

		if(Statistics.RandMode){
			if(depth>1){
				initRooms.add(new GoldBurretyRoom());
			}
		}

		//TEST
		if(Statistics.Tomb_Reach){
			switch (depth){
				case 11:
					initRooms.add(new TombPawnShopRoom());
				break;
				case 16:
					initRooms.add(new TombHiddenRoom());
				break;
			}

		}


		if(hero.buff(SliceDeadBless.class) !=null && depth == 28 && !(Badges.isUnlocked(Badges.Badge.KILL_MORES))){
			initRooms.add(new SliceDeadRoom());
		}

		//Rush Shop
		if(Statistics.bossRushMode && branch == 0 && Dungeon.shopRushLevel()){
			initRooms.add(new ShopRoom());
		}

		//force max special rooms and add one more for large levels
		int specials = specialRooms(feeling == Feeling.LARGE || feeling == Feeling.BIGROOMS);
		if (feeling == Feeling.LARGE || feeling == Feeling.BIGROOMS){
			specials++;
		}
		SpecialRoom.initForFloor();
		for (int i = 0; i < specials; i++) {
			SpecialRoom s = SpecialRoom.createRoom();
			if (s instanceof PitRoom) specials++;
			initRooms.add(s);
		}

		if(depth<26) {
			int secrets = SecretRoom.secretsForFloor(Dungeon.depth);
			if (feeling == Feeling.SECRETS && depth < 26) secrets++;
			for (int i = 0; i < secrets; i++) {
				initRooms.add(SecretRoom.createRoom());
			}
		}

		Random.shuffle(initRooms);

		return initRooms;
	}
	
	protected int standardRooms(boolean forceMax){
		return 0;
	}
	
	protected int specialRooms(boolean forceMax){
		return 0;
	}
	
	protected Builder builder(){
		if (Random.Int(2) == 0){
			return new LoopBuilder()
					.setLoopShape( 2 ,
							Random.Float(0f, 0.65f),
							Random.Float(0f, 0.50f));
		} else {
			return new FigureEightBuilder()
					.setLoopShape( 2 ,
							Random.Float(0.3f, 0.8f),
							0f);
		}

	}
	
	protected abstract Painter painter();
	
	protected int nTraps() {
		return Random.NormalIntRange( 2, 3 + (Dungeon.depth/5) );
	}
	
	protected Class<?>[] trapClasses(){
		return new Class<?>[]{WornDartTrap.class};
	}

	protected float[] trapChances() {
		return new float[]{1};
	}
	
	@Override
	public int mobLimit() {
		int mobs;
		if (Dungeon.depth <= 1){
			mobs = !Statistics.amuletObtained ? 0 : 10;
		} else {
			mobs = 3 + Dungeon.depth % 5 + Random.Int(3);

			if (feeling == Feeling.BIGROOMS){
				mobs = (int)Math.ceil(mobs * 1.75f);
			}

			if (feeling == Feeling.SKYCITY){
				mobs = (int)Math.ceil(mobs * 0.25f);
			}

			if (feeling == Feeling.LARGE){
				mobs = (int)Math.ceil(mobs * 1.33f);
			}

			// 在特定挑战中怪物生成翻倍
			if (Dungeon.isChallenged(MOREROOM) && !Dungeon.isChallenged(CS)) {
				mobs *= Random.NormalIntRange(1,3);
			}

			if(Dungeon.isChallenged(CS) && Statistics.bossRushMode && depth != 21){
				mobs -= 1;
			} else if(Statistics.bossRushMode && depth == 21){
				mobs += 3;
			}
		}

		// 标题演示：怪物会自相残杀，生成上限提升到原始的 2倍
		if (GameScene.demoMode) {
			mobs *= 2;
		}

		// 联合对抗 4 人局：标准怪量 ×2（其他人数保持原版）。
		return Math.round(mobs * Mp.get().mpMobCountMultiplier());
	}

	@Override
	protected void createMobs() {
		int mobsToSpawn;
		if (Dungeon.depth == 1) {
			mobsToSpawn = Dungeon.isChallenged(CS) ? 5 : 10;
			// 标题演示：怪物会自相残杀，生成量提升到原始的 3 倍
			if (GameScene.demoMode) {
				mobsToSpawn *= 3;
			}
			mobsToSpawn = Math.round(mobsToSpawn * Mp.get().mpMobCountMultiplier());
		} else {
			mobsToSpawn = mobLimit();
		}

		ArrayList<Room> stdRooms = new ArrayList<>();
		for (Room room : rooms) {
			if (room instanceof StandardRoom && room != roomEntrance) {
				for (int i = 0; i < ((StandardRoom) room).mobSpawnWeight(); i++) {
					stdRooms.add(room);
				}
			}
		}

		Random.shuffle(stdRooms);
		Iterator<Room> stdRoomIter = stdRooms.iterator();

		while (mobsToSpawn > 0) {
			Mob mob = createMob();
			Room roomToSpawn;
			
			if (!stdRoomIter.hasNext()) {
				stdRoomIter = stdRooms.iterator();
			}
			roomToSpawn = stdRoomIter.next();

			int tries = 30;
			do {
				mob.pos = pointToCell(roomToSpawn.random());
				tries--;
			} while (tries >= 0 && (findMob(mob.pos) != null
					|| !passable[mob.pos]
					|| solid[mob.pos]
					|| !roomToSpawn.canPlaceCharacter(cellToPoint(mob.pos), this)
					|| mob.pos == exit()
					|| traps.get(mob.pos) != null || plants.get(mob.pos) != null
					|| (!openSpace[mob.pos] && mob.properties().contains(Char.Property.LARGE))));

			if (tries >= 0) {
				mobsToSpawn--;
				mobs.add(mob);

				//chance to add a second mob to this room, except on floor 1
				if (Dungeon.depth > 1 && mobsToSpawn > 0 && Random.Int(4) == 0){
					mob = createMob();
					tries = 30;
					do {
						mob.pos = pointToCell(roomToSpawn.random());
						tries--;
					} while (tries >= 0 && (findMob(mob.pos) != null
							|| !passable[mob.pos]
							|| solid[mob.pos]
							|| !roomToSpawn.canPlaceCharacter(cellToPoint(mob.pos), this)
							|| mob.pos == exit()
							|| traps.get(mob.pos) != null || plants.get(mob.pos) != null
							|| (!openSpace[mob.pos] && mob.properties().contains(Char.Property.LARGE))));

					if (tries >= 0) {
						mobsToSpawn--;
						mobs.add(mob);
					}
				}
			}
		}

		// 第8/9层特殊怪物：飞贼
		if(DeviceCompat.isDebug()){
			spawnNimbleThiefIfNeeded();
		}


		for (Mob m : mobs){
			if (map[m.pos] == Terrain.HIGH_GRASS || map[m.pos] == Terrain.FURROWED_GRASS) {
				map[m.pos] = Terrain.GRASS;
				losBlocking[m.pos] = false;
			}

		}

	}

	/**
	 * 每局在8层或9层中随机一层生成特殊怪物“飞贼”。
	 * 飞贼剧情完成（Tomb_Reach）后不再生成。
	 */
	private void spawnNimbleThiefIfNeeded() {
		if (Dungeon.branch != 0 || Statistics.bossRushMode || Statistics.RandMode || GameScene.demoMode) {
			return;
		}
		if (Statistics.nimbleThiefFloor == 0 && Dungeon.depth == 8 && !Statistics.Tomb_Reach) {
			Statistics.nimbleThiefFloor = Random.IntRange(8, 9);
		}
		if (Statistics.Tomb_Reach || Statistics.nimbleThiefFloor != Dungeon.depth
				|| (Dungeon.depth != 8 && Dungeon.depth != 9)) {
			return;
		}

		for (Mob m : mobs) {
			if (m instanceof NimbleThief) {
				return;
			}
		}

		ArrayList<Room> candidates = new ArrayList<>();
		for (Room room : rooms) {
			if (room instanceof StandardRoom && room != roomEntrance) {
				candidates.add(room);
			}
		}
		Random.shuffle(candidates);

		NimbleThief thief = new NimbleThief();
		for (Room room : candidates) {
			for (int tries = 0; tries < 50; tries++) {
				int cell = pointToCell(room.random());
				if (isValidNimbleThiefCell(room, cell)) {
					thief.pos = cell;
					mobs.add(thief);
					return;
				}
			}
		}

		// 兜底：在整张地图中寻找一个安全的可站立格
		int start = Random.Int(length());
		for (int i = 0; i < length(); i++) {
			int cell = (start + i) % length();
			if (passable[cell] && !solid[cell] && !pit[cell]
					&& findMob(cell) == null
					&& traps.get(cell) == null && plants.get(cell) == null
					&& cell != entrance() && cell != exit()) {
				thief.pos = cell;
				mobs.add(thief);
				return;
			}
		}
	}

	private boolean isValidNimbleThiefCell(Room room, int cell) {
		return cell != entrance() && cell != exit()
				&& findMob(cell) == null
				&& passable[cell] && !solid[cell] && !pit[cell]
				&& room.canPlaceCharacter(cellToPoint(cell), this)
				&& traps.get(cell) == null && plants.get(cell) == null;
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		int count = 0;
		int cell = -1;

		while (true) {

			if (++count > 30) {
				return -1;
			}

			Room room = randomRoom( StandardRoom.class );
			if (room == null || room == roomEntrance) {
				continue;
			}

			cell = pointToCell(room.random(1));
			if (!heroFOV[cell]
					&& Actor.findChar( cell ) == null
					&& passable[cell]
					&& !solid[cell]
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])
					&& room.canPlaceCharacter(cellToPoint(cell), this)
					&& cell != exit()) {
				return cell;
			}

		}
	}
	
	@Override
	public int randomDestination( Char ch ) {
		
		int count = 0;
		int cell = -1;
		
		while (true) {
			
			if (++count > 30) {
				return -1;
			}
			
			Room room = Random.element( rooms );
			if (room == null) {
				continue;
			}

			ArrayList<Point> points = room.charPlaceablePoints(this);
			if (!points.isEmpty()){
				cell = pointToCell(Random.element(points));
				if (passable[cell] && (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])) {
					return cell;
				}
			}
			
		}
	}
	
	@Override
	protected void createItems() {
		// drops 3/4/5 items 60%/30%/10% of the time
		int nItems = 3 + Random.chances(new float[]{6, 3, 1});


		if (feeling == Feeling.LARGE){
			nItems += 2;
		}

		if (feeling == Feeling.BIGROOMS){
			nItems += 6;
		}

		if (feeling == Feeling.SKYCITY){
			nItems -= 2;
		}

		//谜城资源量减半
		if(Dungeon.isChallenged(CS)){
			nItems /= 2;
		}

		//DLC EX()SP
		if(depth>25 && Statistics.Hollow_Holiday && branch == 0){
			nItems /= 100;
		}

		for (int i=0; i < nItems; i++) {
			Item toDrop = Generator.random();
			if (toDrop == null) continue;

			int cell = randomDropCell();
			if (cell == -1) continue;	//无可用格子时跳过该物品，防止 map[-1] 越界
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}

			Heap.Type type = null;
			switch (Random.Int( 20 )) {
			case 0:
				type = Heap.Type.SKELETON;
				break;
			case 1:
			case 2:
			case 3:
			case 4:
				//base mimic chance is 1/20, regular chest is 4/20
				// so each +1x mimic spawn rate converts to a 25% chance here

				if (RegularLevel.holiday == WestHoliday.XMAS && Random.Float() > 0.9f){
					mobs.add(Mimic.spawnAt(cell, GreenDiamndMimic.class, toDrop));
					continue;
				}

				if (Random.Float() < (MimicTooth.mimicChanceMultiplier() - 1f)/4f  && findMob(cell) == null){
					mobs.add(Mimic.spawnAt(cell, toDrop));
					continue;
				}

				type = Heap.Type.CHEST;
				break;
			case 5:
				if (Dungeon.depth > 1 && findMob(cell) == null){
					mobs.add(Mimic.spawnAt(cell, toDrop));
					continue;
				}
				type = Heap.Type.CHEST;
				break;
			default:
				type = Heap.Type.HEAP;
				break;
			}

			if ((toDrop instanceof Artifact && Random.Int(2) == 0) ||
					(toDrop.isUpgradable() && Random.Int(4 - toDrop.level()) == 0)){

				float mimicChance = 1/10f * MimicTooth.mimicChanceMultiplier();
				if (Dungeon.depth > 1 && Random.Float() < mimicChance && findMob(cell) == null){
					if (RegularLevel.holiday == WestHoliday.XMAS && Random.Float() > 0.9f){
						mobs.add(Mimic.spawnAt(cell, GreenDiamndMimic.class, toDrop));
					} else {
						mobs.add(Mimic.spawnAt(cell, GoldenMimic.class, toDrop));
					}
				} else {
					Heap dropped = drop(toDrop, cell);
					if (heaps.get(cell) == dropped) {
						dropped.type = Heap.Type.LOCKED_CHEST;
						addItemToSpawn(new GoldenKey(Dungeon.depth));
					}
				}
			} else {
				Heap dropped = drop( toDrop, cell );
				dropped.type = type;
				if (type == Heap.Type.SKELETON){
					dropped.setHauntedIfCursed();
				}
			}
		}

		for (Item item : itemsToSpawn) {
			int cell = randomDropCell();
			if (cell == -1) continue;	//无可用格子时跳过该物品，防止 map[-1] 越界
			if (item instanceof TrinketCatalyst){
				drop( item, cell ).type = Heap.Type.LOCKED_CHEST;
				int keyCell = randomDropCell();
				if (keyCell != -1){
					drop( new GoldenKey(Dungeon.depth), keyCell ).type = Heap.Type.HEAP;
					if (map[keyCell] == Terrain.HIGH_GRASS || map[keyCell] == Terrain.FURROWED_GRASS) {
						map[keyCell] = Terrain.GRASS;
						losBlocking[keyCell] = false;
					}
				}
			} else {
				drop( item, cell ).type = Heap.Type.HEAP;
			}
			if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
				map[cell] = Terrain.GRASS;
				losBlocking[cell] = false;
			}
		}

		//use separate generator(s) for this to prevent held items, meta progress, and talents from affecting levelgen
		//we can use a random long for these as they will be the same longs every time

		Random.pushGenerator( Random.Long() );
			if (Dungeon.isChallenged(Challenges.DARKNESS)){
				int cell = randomDropCell();
				if (cell != -1){
					if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
						map[cell] = Terrain.GRASS;
						losBlocking[cell] = false;
					}
					drop( new Torch(), cell );
					//add a second torch to help with the larger floor
					if (feeling == Feeling.LARGE || feeling == Feeling.BIGROOMS){
						cell = randomDropCell();
						if (cell != -1){
							if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
								map[cell] = Terrain.GRASS;
								losBlocking[cell] = false;
							}
							drop( new Torch(), cell );
						}
					}
				}
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int cell = randomDropCell();
				if (cell != -1){
					if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
						map[cell] = Terrain.GRASS;
						losBlocking[cell] = false;
					}
					for (Item i : bonesItems) {
						drop(i, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
					}
				}
			}
		Random.popGenerator();

		Random.pushGenerator( Random.Long() );
			DriedRose rose = Dungeon.hero.belongings.getItem( DriedRose.class );
			if (rose != null && rose.isIdentified() && !rose.cursed && Ghost.Quest.completed()){
				//aim to drop 1 petal every 2 floors
				int petalsNeeded = (int) Math.ceil((float)((Dungeon.depth / 2) - rose.droppedPetals) / 3);

				for (int i=1; i <= petalsNeeded; i++) {
					//the player may miss a single petal and still max their rose.
					if (rose.droppedPetals < 11) {
						Item item = new DriedRose.Petal();
						int cell = randomDropCell();
						if (cell != -1){
							drop( item, cell ).type = Heap.Type.HEAP;
							if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
								map[cell] = Terrain.GRASS;
								losBlocking[cell] = false;
							}
							rose.droppedPetals++;
						}
					}
				}
			}
		Random.popGenerator();

		//cached rations try to drop in a special room on floors 2/3/4/6/7/8, to a max of 4/6
		Random.pushGenerator( Random.Long() );
			if (Dungeon.hero.hasTalent(Talent.CACHED_RATIONS)){
				Talent.CachedRationsDropped dropped = Buff.affect(Dungeon.hero, Talent.CachedRationsDropped.class);
				if (dropped.count() < 2 + 2*Dungeon.hero.pointsInTalent(Talent.CACHED_RATIONS)){
					int cell;
					int tries = 100;
					boolean valid;
					do {
						cell = randomDropCell(SpecialRoom.class);
						valid = cell != -1 && !(room(cell) instanceof SecretRoom)
								&& !(room(cell) instanceof ShopRoom)
								&& map[cell] != Terrain.EMPTY_SP
								&& map[cell] != Terrain.WATER
								&& map[cell] != Terrain.PEDESTAL;
					} while (tries-- > 0 && !valid);
					if (valid) {
						if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
							map[cell] = Terrain.GRASS;
							losBlocking[cell] = false;
						}
						drop(new SmallRation(), cell).type = Heap.Type.CHEST;
						dropped.countUp(1);
					}
				}
			}
		Random.popGenerator();

		//guide pages
		Random.pushGenerator( Random.Long() );
			Collection<String> allPages = Document.ADVENTURERS_GUIDE.pageNames();
			ArrayList<String> missingPages = new ArrayList<>();
			for ( String page : allPages){
				if (!Document.ADVENTURERS_GUIDE.isPageFound(page)){
					missingPages.add(page);
				}
			}

			//a total of 6 pages drop randomly, the rest are specially dropped or are given at the start
			missingPages.remove(Document.GUIDE_SEARCHING);

			//chance to find a page is 0/25/50/75/100% for floors 1/2/3/4/5+
			float dropChance = 0.25f*(Dungeon.depth-1);
			if (!missingPages.isEmpty() && Random.Float() < dropChance){
				GuidePage p = new GuidePage();
				p.page(missingPages.get(0));
				int cell = randomDropCell();
				if (cell != -1){
					if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
						map[cell] = Terrain.GRASS;
						losBlocking[cell] = false;
					}
					drop( p, cell );
				}
			}
		Random.popGenerator();

		//ebony mimics >:)
		Random.pushGenerator(Random.Long());
		if (Random.Float() < MimicTooth.ebonyMimicChance()){
			ArrayList<Integer> candidateCells = new ArrayList<>();
			if (Random.Int(2) == 0){
				for (Heap h : heaps.valueList()){
					if (h.type == Heap.Type.HEAP
							&& !(room(h.pos) instanceof SpecialRoom)
							&& findMob(h.pos) == null){
						candidateCells.add(h.pos);
					}
				}
			}

			if (candidateCells.isEmpty()) {
				if (Random.Int(5) == 0 && findMob(exit()) == null) {
					candidateCells.add(exit());
				} else {
					for (int i = 0; i < length(); i++) {
						if (map[i] == Terrain.DOOR && findMob(i) == null) {
							candidateCells.add(i);
						}
					}
				}
			}

			int pos = Random.element(candidateCells);
			mobs.add(Mimic.spawnAt(pos, EbonyMimic.class, false));
		}
		Random.popGenerator();

		//extra spyglass loot
		Random.pushGenerator(Random.Long());
		int items = (int)(Random.Float() + CrackedSpyglass.extraLootChance());
		for (int i = 0; i < items; i++){
			int cell = randomDropCell();
			if (cell != -1){
				if (map[cell] == Terrain.HIGH_GRASS || map[cell] == Terrain.FURROWED_GRASS) {
					map[cell] = Terrain.GRASS;
					losBlocking[cell] = false;
				}
				drop( Generator.randomUsingDefaults(), cell).hidden = true;
			}
		}
		Random.popGenerator();

	}


	private static HashMap<Document, Dungeon.LimitedDrops> limitedDocs = new HashMap<>();
	static {
		limitedDocs.put(Document.SEWERS_GUARD, Dungeon.LimitedDrops.LORE_SEWERS);
		limitedDocs.put(Document.PRISON_WARDEN, Dungeon.LimitedDrops.LORE_PRISON);
		limitedDocs.put(Document.CAVES_EXPLORER, Dungeon.LimitedDrops.LORE_CAVES);
		limitedDocs.put(Document.CITY_WARLOCK, Dungeon.LimitedDrops.LORE_CITY);
		limitedDocs.put(Document.HALLS_KING, Dungeon.LimitedDrops.LORE_HALLS);
	}
	
	public ArrayList<Room> rooms() {
		return new ArrayList<>(rooms);
	}
	
	protected Room randomRoom( Class<?extends Room> type ) {
		Random.shuffle( rooms );
		for (Room r : rooms) {
			if (type.isInstance(r)) {
				return r;
			}
		}
		return null;
	}
	
	public Room room( int pos ) {
		for (Room room : rooms) {
			if (room.inside( cellToPoint(pos) )) {
				return room;
			}
		}
		
		return null;
	}

	protected int randomDropCell(){
		return randomDropCell(StandardRoom.class);
	}
	
	protected int randomDropCell( Class<?extends Room> roomType ) {
		int tries = 100;
		while (tries-- > 0) {
			Room room = randomRoom( roomType );
			if (room == null){
				//该类型房间不存在（如无标准房间的Boss层等）时，退而求其次使用任意房间，
				//避免直接返回-1后调用方以 map[-1] 越界崩溃
				room = randomRoom( Room.class );
				if (room == null){
					return -1;
				}
			}
			if (room != roomEntrance) {
				int pos = pointToCell(room.random());
				if (pos >= 0 && pos < map.length
						&& passable[pos] && !solid[pos]
						&& pos != exit()
						&& heaps.get(pos) == null
						&& room.canPlaceItem(cellToPoint(pos), this)
						&& findMob(pos) == null) {
					
					Trap t = traps.get(pos);
					
					//items cannot spawn on traps which destroy items
					if (!(t instanceof BurningTrap || t instanceof BlazingTrap
                            || t instanceof ChillingTrap || t instanceof FrostTrap
                            || t instanceof ExplosiveTrap || t instanceof DisintegrationTrap
                            || t instanceof PitfallTrap)) {
						
						return pos;
					}
				}
			}
		}
		//随机尝试100次全部失败时兜底：只要全图还存在任意可放置格，就返回它，杜绝返回-1
		for (Room r : rooms) {
			if (r == roomEntrance) continue;
			for (int i = r.left; i <= r.right; i++) {
				for (int j = r.top; j <= r.bottom; j++) {
					int pos = pointToCell(new Point(i, j));
					if (pos >= 0 && pos < map.length
							&& passable[pos] && !solid[pos]
							&& pos != exit()
							&& heaps.get(pos) == null
							&& r.canPlaceItem(cellToPoint(pos), this)
							&& findMob(pos) == null) {
						Trap t = traps.get(pos);
						if (!(t instanceof BurningTrap || t instanceof BlazingTrap
                                || t instanceof ChillingTrap || t instanceof FrostTrap
                                || t instanceof ExplosiveTrap || t instanceof DisintegrationTrap
                                || t instanceof PitfallTrap)) {
							return pos;
						}
					}
				}
			}
		}
		return -1;
	}
	
	@Override
	public int fallCell( boolean fallIntoPit ) {
		if (fallIntoPit) {
			for (Room room : rooms) {
				if (room instanceof PitRoom) {
					ArrayList<Integer> candidates = new ArrayList<>();
					for (Point p : room.getPoints()){
						int cell = pointToCell(p);
						if (passable[cell] &&
								findMob(cell) == null){
							candidates.add(cell);
						}
					}

					if (!candidates.isEmpty()){
						return Random.element(candidates);
					}
				}
			}
		}
		
		return super.fallCell( fallIntoPit );
	}

	@Override
	public boolean isLevelExplored( int depth ) {
		//A level is considered fully explored if:

		//There are no levelgen heaps which are undiscovered, in an openable container, or which contain keys
		for (Heap h : heaps.valueList()){
			if (h.autoExplored) continue;

			if (!h.seen || (h.type != Heap.Type.HEAP && h.type != Heap.Type.FOR_SALE && h.type != Heap.Type.CRYSTAL_CHEST && h.type != Heap.Type.BLACK && h.type != Heap.Type.FOR_ICE && h.type != Heap.Type.FOR_RUSH)){
				return false;
			}

			for (Item i : h.items){
				if (i instanceof Key ){
					return false;
				}
			}
		}

		//There is no magical fire or sacrificial fire
		for (Blob b : blobs.values()){
			if (b.volume > 0 && (b instanceof MagicalFireRoom.EternalFire || b instanceof SacrificialFire)){
				return false;
			}
		}

		//There are no statues or mimics (unless they were made allies)
		for (Mob m : mobs.toArray(new Mob[0])){
			if (m.alignment != Char.Alignment.ALLY){
				if (m instanceof Statue && ((Statue) m).levelGenStatue){
					return false;
				} else if (m instanceof Mimic){
					return false;
				}
			}
		}

		//There are no barricades, locked doors, or hidden doors
		for (int i = 0; i < length; i++){
			if (map[i] == Terrain.BARRICADE || map[i] == Terrain.LOCKED_DOOR || map[i] == Terrain.SECRET_DOOR){
				return false;
			}
		}

		//There are no unused keys for this depth in the journal
		for (Notes.KeyRecord rec : Notes.getRecords(Notes.KeyRecord.class)){
			if (rec.depth() == depth){
				return false;
			}
		}

		//Note that it is NOT required for the player to see every tile or discover every trap.
		return true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( "rooms", rooms );
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		
		rooms = new ArrayList<>( (Collection<Room>) ((Collection<?>) bundle.getCollection( "rooms" )) );
		for (Room r : rooms) {
			r.onLevelLoad( this );
			if (r instanceof EntranceRoom ){
				roomEntrance = r;
			} else if (r instanceof ExitRoom ){
				roomExit = r;
			}
		}
	}
	
}
