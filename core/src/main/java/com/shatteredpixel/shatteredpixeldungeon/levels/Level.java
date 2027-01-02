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

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.CS;
import static com.shatteredpixel.shatteredpixeldungeon.Challenges.MOREROOM;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
import static com.shatteredpixel.shatteredpixeldungeon.Statistics.tipsgodungeon;
import static com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.ready;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GameRules;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ElectricalSmokeBlob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.alter.AltWellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Shadows;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.hollow.allsearch.HelpTeleportPoint;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.lb.BlackSoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Slyl;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SmallLeafHardDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.zero.fiveyears.BzmdrNewYears;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.pets.SmallLight;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.GameAPI;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.SoulCrackEliteSpawner;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ColdSnowParticles;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WindParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.dlcitem.BossRushBloodGold;
import com.shatteredpixel.shatteredpixeldungeon.items.dlcitem.RushMobScrollOfRandom;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.EyeOfNewt;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfSun;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.HighGrass;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.hollow.AllSearchHollowActorLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.OverlimitForm;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;

public abstract class Level implements Bundlable {
	public String diedname;
	public Item sacrificialFireItem = null;

	public boolean extraGlass = true;

	public boolean onlyBoxMove = false;

	public boolean checkID = false;
	public boolean checkDown = false;
	public boolean checkChanceFlash = false;

	// 寻宝武技的寻宝数量限制(此表示当前可以寻宝的次数)
	public int canBeFoundTreasure = 5;

	public void teleportHeroIfHeapEmpty(Char ch, int targetPos,int heappos) {
		Heap heap = Dungeon.level.heaps.get(heappos);
		if (heap == null || heap.isEmpty()) {
			ScrollOfTeleportation.appear(ch, targetPos);
			if(ch instanceof Hero){
				((Hero) ch).interrupt();
			}
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

    //静态地图改变的轮子调用
	public void changeMap(int[] map){
		//构建全新地图，通过MAPCSV构建，并清理当前地块
		this.map = map.clone();
		buildFlagMaps();
		cleanWalls();
		//可见性和地图被完全重置
		BArray.setFalse(visited);
		BArray.setFalse(mapped);

		//清除全部Blob
		for (Blob blob: blobs.values()){
			blob.fullyClear();
		}

		//清除迷你太阳
		for (Actor a: Actor.all()){
			if(a instanceof WandOfSun.MiniSun){
				((WandOfSun.MiniSun) a).die();
			}
		}
		//重置地图的视觉
		addVisuals();

		//重新渲染地图
		GameScene.resetMap();
		Dungeon.observe();
	}
	
	public enum Feeling {
		NONE,
		CHASM,
		WATER,
		GRASS,
		DARK,
		LARGE,
		TRAPS,
		SECRETS,
		BIGTRAP,
		THREEWELL,
		LINKROOM,
		DIEDROOM,
		SKYCITY,
		BLOOD,
		BIGROOMS,;

		public String title(){
			return Messages.get(this, name()+"_title");
		}

		public String desc() {
			return Messages.get(this, name()+"_desc");
		}
	}

	protected int width;
	protected int height;
	protected int length;
	
	protected static final float TIME_TO_RESPAWN	= 50;

	public int version;
	
	public int[] map;
	public boolean[] visited;
	public boolean[] mapped;
	public boolean[] discoverable;

	public int viewDistance;

	{
		if(depth == 31 && Statistics.Hollow_Holiday){
			viewDistance = 8;
		} else if (Dungeon.isChallenged(Challenges.DARKNESS)) {
			viewDistance = 2;
		} else {
			viewDistance = 8;
		}
	}
	
	public boolean[] heroFOV;
	
	public boolean[] passable;
	public boolean[] losBlocking;
	public boolean[] flamable;
	public boolean[] secret;
	public boolean[] solid;
	public boolean[] avoid;
	public boolean[] water;
	public boolean[] pit;

	public boolean[] openSpace;
	
	public Feeling feeling = Feeling.NONE;
	
	public int entrance;
	public int exit;

	public ArrayList<LevelTransition> transitions;

	//when a boss level has become locked.
	public boolean locked = false;
	/** 联机联合对抗：本层关键道具已按玩家人数复制过（防止重复进入时反复复制）。 */
	public boolean mpCoopItemsDuped = false;
	/** 联机联合对抗：本层关键道具已标记为队伍份额（每名玩家可领取一份）。 */
	public boolean mpPartyLootInit = false;

	public HashSet<Mob> mobs;
	public SparseArray<Heap> heaps;
	public HashMap<Class<? extends Blob>,Blob> blobs;
	public SparseArray<Plant> plants;
	public SparseArray<Trap> traps;
	public HashSet<CustomTilemap> customTiles;
	public HashSet<CustomTilemap> customWalls;
	
	protected ArrayList<Item> itemsToSpawn = new ArrayList<>();

	protected Group visuals;
	protected Group wallVisuals;
	
	public int color1 = 0x004400;
	public int color2 = 0x88CC44;

	private static final String VERSION     = "version";
	private static final String WIDTH       = "width";
	private static final String HEIGHT      = "height";
	private static final String MAP			= "map";
	private static final String VISITED		= "visited";
	private static final String MAPPED		= "mapped";
	private static final String TRANSITIONS	= "transitions";
	private static final String LOCKED      = "locked";
	private static final String HEAPS		= "heaps";
	private static final String PLANTS		= "plants";
	private static final String TRAPS       = "traps";
	private static final String CUSTOM_TILES= "customTiles";
	private static final String CUSTOM_WALLS= "customWalls";
	private static final String MOBS		= "mobs";
	private static final String BLOBS		= "blobs";
	private static final String FEELING		= "feeling";
	private static final String MP_COOP_ITEMS_DUPED = "mp_coop_items_duped";
	private static final String MP_PARTY_LOOT_INIT = "mp_party_loot_init";

	public void create() {

		Random.pushGenerator( Dungeon.seedCurDepth() );

		//TODO maybe just make this part of RegularLevel?
		if (!Dungeon.bossLevel() && Dungeon.branch == 0) {

			addItemToSpawn(Generator.random(Generator.Category.FOOD));
			// 联合对抗：2/3 人补 1 份、4 人补 2 份，保证多人食物供给。
			for (int i = 0; i < Mp.get().mpExtraFoodCount(); i++) {
				addItemToSpawn(Generator.random(Generator.Category.FOOD));
			}

			if (Dungeon.posNeeded()) {
				Dungeon.LimitedDrops.STRENGTH_POTIONS.count++;
				addItemToSpawn( new PotionOfStrength() );
			}
			if (Dungeon.souNeeded()) {
				Dungeon.LimitedDrops.UPGRADE_SCROLLS.count++;
				//every 2nd scroll of upgrade is removed with forbidden runes challenge on
				//TODO while this does significantly reduce this challenge's levelgen impact, it doesn't quite remove it
				//for 0 levelgen impact, we need to do something like give the player all SOU, but nerf them
				//or give a random scroll (from a separate RNG) instead of every 2nd SOU
				if (!Dungeon.isChallenged(Challenges.NO_SCROLLS) || Dungeon.LimitedDrops.UPGRADE_SCROLLS.count%2 != 0){
					addItemToSpawn(new ScrollOfUpgrade());
				}
			}
			if (Dungeon.asNeeded()) {
				Dungeon.LimitedDrops.ARCANE_STYLI.count++;
				addItemToSpawn( new Stylus() );
			}

			if ( Dungeon.trinketCataNeeded() && !Statistics.RandMode ){
				Dungeon.LimitedDrops.TRINKET_CATA.drop();
				addItemToSpawn( new TrinketCatalyst());
				// 联机：通知全队本世界已刷出触媒，其他端之后生成楼层不再重复刷出
				Mp.get().markCoopCatalystSpawned();
			}
			//one scroll of transmutation is guaranteed to spawn somewhere on chapter 2-4
			int enchChapter = (int)((Dungeon.seed / 10) % 3) + 1;
			if ( depth / 5 == enchChapter &&
					Dungeon.seed % 4 + 1 == depth % 5){
				addItemToSpawn( new StoneOfEnchantment() );
			}
			
			if ( depth == ((Dungeon.seed % 3) + 1)){
				addItemToSpawn( new StoneOfIntuition() );
			}


			boolean moreRoomActivated = Dungeon.isChallenged(MOREROOM);

			if (depth > 1) {
					if ((depth == 9 || depth == 13 || depth == 17 || depth == 23) && moreRoomActivated){
						feeling = Feeling.BIGROOMS;
					} else if ((depth == 4  || depth == 8) && moreRoomActivated) {
						feeling = Feeling.DIEDROOM;
					} else {
						switch ( moreRoomActivated ? Random.Int(28) : Random.Int(14)) {
							case 0:
								feeling = Feeling.CHASM;
								break;
							case 1:
								if(Dungeon.isChallenged(Challenges.AQUAPHOBIA)){
									if(Random.Int(100) <= 20){
										feeling = Feeling.GRASS;
									} else {
										feeling = Feeling.WATER;
									}
								} else {
									feeling = Feeling.WATER;
								}
								break;
							case 2:
								feeling = Feeling.GRASS;
								break;
							case 3:
								feeling = Feeling.DARK;
								addItemToSpawn(new Torch());
								viewDistance = Math.round(viewDistance / 2f);
								break;
							case 4:
								feeling = Feeling.LARGE;
								addItemToSpawn(Generator.random(Generator.Category.FOOD));
								break;
							case 5:
								feeling = Feeling.TRAPS;
								break;
							case 6:
								feeling = Feeling.SECRETS;
								break;
							case 7:
								feeling = moreRoomActivated ? Feeling.BIGTRAP : Feeling.NONE;
								break;
							case 8:
								feeling =  moreRoomActivated ? Feeling.BIGROOMS : Feeling.NONE;
								break;
							case 9:
								feeling =  moreRoomActivated ? Feeling.BLOOD : Feeling.NONE;
								break;
							case 10:
								feeling =  moreRoomActivated ? Feeling.LINKROOM : Feeling.NONE;
								break;
							case 11:
								feeling =  moreRoomActivated ? Feeling.THREEWELL : Feeling.NONE;
								break;
							case 12:
								feeling =  moreRoomActivated ? Feeling.SKYCITY : Feeling.NONE;
								break;
							default:
								//if-else statements are fine here as only one chance can be above 0 at a time
								if (Random.Float() < MossyClump.overrideNormalLevelChance()) {
									feeling = MossyClump.getNextFeeling();
								} else if (Random.Float() < TrapMechanism.overrideNormalLevelChance()) {
									feeling = TrapMechanism.getNextFeeling();
								} else {
									feeling = Feeling.NONE;
								}
								break;
						}
						GameAPI.CodeCallback_OnLevelFeelingFinished( this );
					}
			}
		}
		
		do {
			width = height = length = 0;

			transitions = new ArrayList<>();

			mobs = new HashSet<>();
			heaps = new SparseArray<>();
			blobs = new HashMap<>();
			plants = new SparseArray<>();
			traps = new SparseArray<>();
			customTiles = new HashSet<>();
			customWalls = new HashSet<>();
			
		} while (!build());
		
		buildFlagMaps();
		cleanWalls();
		
		createMobs();
		createItems();

		diedname = Bones.generateHeroEpitaph();
		Random.popGenerator();
	}
	
	public void setSize(int w, int h){
		
		width = w;
		height = h;
		length = w * h;
		
		map = new int[length];

		Arrays.fill( map, feeling == Level.Feeling.CHASM ? Statistics.bossRushMode ?  Terrain.WALL : Terrain.CHASM : Terrain.WALL );
		
		visited     = new boolean[length];
		mapped      = new boolean[length];
		
		heroFOV     = new boolean[length];
		
		passable	= new boolean[length];
		losBlocking	= new boolean[length];
		flamable	= new boolean[length];
		secret		= new boolean[length];
		solid		= new boolean[length];
		avoid		= new boolean[length];
		water		= new boolean[length];
		pit			= new boolean[length];
		openSpace   = new boolean[length];
		
		PathFinder.setMapSize(w, h);
	}
	
	public void reset() {
		
		for (Mob mob : mobs.toArray( new Mob[0] )) {
			if (!mob.reset()) {
				mobs.remove( mob );
			}
		}
		createMobs();
	}

	//常规音乐播放
	public void playLevelMusic(){}

	//Boss音乐播放
	public void playBossMusic(){}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {

		version = bundle.getInt( VERSION );
		
		//saves from before v1.4.3 are not supported
		if (version < ShatteredPixelDungeon.v1_4_3){
			throw new RuntimeException("old save");
		}

		if (bundle.contains("diedname")) {
			diedname = bundle.getString("diedname");
		}

		setSize( bundle.getInt(WIDTH), bundle.getInt(HEIGHT));
		
		mobs = new HashSet<>();
		heaps = new SparseArray<>();
		blobs = new HashMap<>();
		plants = new SparseArray<>();
		traps = new SparseArray<>();
		customTiles = new HashSet<>();
		customWalls = new HashSet<>();
		
		map		= bundle.getIntArray( MAP );

		visited	= bundle.getBooleanArray( VISITED );
		mapped	= bundle.getBooleanArray( MAPPED );

		transitions = new ArrayList<>();
		for (Bundlable b : bundle.getCollection( TRANSITIONS )){
			transitions.add((LevelTransition) b);
		}

		locked      = bundle.getBoolean( LOCKED );
		
		Collection<Bundlable> collection = bundle.getCollection( HEAPS );
		for (Bundlable h : collection) {
			Heap heap = (Heap)h;
			if (!heap.isEmpty())
				heaps.put( heap.pos, heap );
		}
		
		collection = bundle.getCollection( PLANTS );
		for (Bundlable p : collection) {
			Plant plant = (Plant)p;
			plants.put( plant.pos, plant );
		}

		collection = bundle.getCollection( TRAPS );
		for (Bundlable p : collection) {
			Trap trap = (Trap)p;
			traps.put( trap.pos, trap );
		}

		collection = bundle.getCollection( CUSTOM_TILES );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customTiles.add(vis);
		}

		collection = bundle.getCollection( CUSTOM_WALLS );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customWalls.add(vis);
		}
		
		collection = bundle.getCollection( MOBS );
		for (Bundlable m : collection) {
			Mob mob = (Mob)m;
			if (mob != null) {
				mobs.add( mob );
			}
		}
		
		collection = bundle.getCollection( BLOBS );
		for (Bundlable b : collection) {
			Blob blob = (Blob)b;
			blobs.put( blob.getClass(), blob );
		}

		feeling = bundle.getEnum( FEELING, Feeling.class );
		if (feeling == Feeling.DARK)
			viewDistance = Math.round(viewDistance/2f);

		mpCoopItemsDuped = bundle.getBoolean( MP_COOP_ITEMS_DUPED );
		mpPartyLootInit = bundle.getBoolean( MP_PARTY_LOOT_INIT );

		if (bundle.contains( "mobs_to_spawn" )) {
			for (Class<? extends Mob> mob : bundle.getClassArray("mobs_to_spawn")) {
				if (mob != null) mobsToSpawn.add(mob);
			}
		}

		if (bundle.contains( "respawner" )){
			respawner = (MobSpawner) bundle.get("respawner");
		}

		if (bundle.contains("CANBEFOUNDTREASURE")) {
			canBeFoundTreasure = bundle.getInt("CANBEFOUNDTREASURE");
		}		// 寻宝武技的寻宝数量限制(此表示当前可以寻宝的次数)

		buildFlagMaps();
		cleanWalls();

		checkID = bundle.getBoolean("CHECKID");
		checkDown = bundle.getBoolean("CHECKDOWN");
		checkChanceFlash = bundle.getBoolean("CHECKFLASH");
	}
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( VERSION, Game.versionCode );
		bundle.put( WIDTH, width );
		bundle.put( HEIGHT, height );
		bundle.put( MAP, map );
		bundle.put( VISITED, visited );
		bundle.put( MAPPED, mapped );
		bundle.put( TRANSITIONS, transitions );
		bundle.put( LOCKED, locked );
		bundle.put( HEAPS, heaps.valueList() );
		bundle.put( PLANTS, plants.valueList() );
		bundle.put( TRAPS, traps.valueList() );
		bundle.put( CUSTOM_TILES, customTiles );
		bundle.put( CUSTOM_WALLS, customWalls );
		// 联机镜像（房主怪的访客只读副本 / 友方召唤物镜像）不是真实世界内容：
		// 不落盘，避免下次读档把它们当成普通怪物/NPC。
		ArrayList<Mob> savableMobs = new ArrayList<>(mobs.size());
		for (Mob m : mobs) {
			if (m != null && (m.mpMirror || m.mpAllyMirror)) continue;
			savableMobs.add(m);
		}
		bundle.put( MOBS, savableMobs );
		bundle.put( BLOBS, blobs.values() );
		bundle.put( FEELING, feeling );
		if (mpCoopItemsDuped) {
			bundle.put( MP_COOP_ITEMS_DUPED, true );
		}
		if (mpPartyLootInit) {
			bundle.put( MP_PARTY_LOOT_INIT, true );
		}
		bundle.put( "mobs_to_spawn", mobsToSpawn.toArray(new Class[0]));
		bundle.put( "respawner", respawner );
		if (diedname != null) {
			bundle.put("diedname", diedname);
		}
		bundle.put("CHECKID",checkID);
		bundle.put("CHECKDOWN",checkDown);
		bundle.put("CHECKFLASH",checkChanceFlash);
		bundle.put("CANBEFOUNDTREASURE", canBeFoundTreasure);  // 寻宝武技的寻宝数量限制(此表示当前可以寻宝的次数)
	}
	
	public int tunnelTile() {
		return feeling == Feeling.CHASM ? Terrain.EMPTY_SP : Terrain.EMPTY;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public int length() {
		return length;
	}
	
	public String tilesTex() {
		return null;
	}
	
	public String waterTex() {
		return null;
	}
	
	abstract protected boolean build();
	
	private ArrayList<Class<?extends Mob>> mobsToSpawn = new ArrayList<>();

	public Mob createMob() {
		if (mobsToSpawn == null || mobsToSpawn.isEmpty()) {
			mobsToSpawn = MobSpawner.getMobRotation(Dungeon.depth);
		}

		Mob m = Reflection.newInstance(mobsToSpawn.remove(0));
		ChampionEnemy.rollForChampion(m);
		ChampionEnemy.rollForStateLing(m);

		if(m != null){
			if(Dungeon.isChallenged(CS)){
				m.state = m.WANDERING;
			}

			if(Dungeon.isChallenged(CS) && depth>2 && depth<35 && Random.Float()<0.25f){
				Buff.affect(m, ChampionEnemy.AloneCity.class);
			}

			BzmdrNewYears.BzmdrGift bzmdrGift = Dungeon.hero.belongings.getItem(BzmdrNewYears.BzmdrGift.class);
			if(bzmdrGift != null){
				Buff.affect(m, ChampionEnemy.UnnameBless.class);
			}

			if(!(Badges.isUnlocked(Badges.Badge.KILL_MORES))){
				SoulCrackEliteSpawner.handleSoulEliteSpawn(Dungeon.hero, m, Dungeon.depth);
			}
		}
		return m;
	}

	abstract protected void createMobs();

	abstract protected void createItems();

	public int entrance(){
		LevelTransition l = getTransition(null);
		if (l != null){
			return l.cell();
		}
		return 0;
	}

	public int exit(){
		LevelTransition l = getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (l != null){
			return l.cell();
		}
		return 0;
	}

	public LevelTransition getTransition(LevelTransition.Type type){
		if (transitions.isEmpty()){
			return null;
		}
		for (LevelTransition transition : transitions){
			//if we don't specify a type, prefer to return any entrance
			if (type == null &&
					(transition.type == LevelTransition.Type.REGULAR_ENTRANCE || transition.type == LevelTransition.Type.SURFACE)){
				return transition;
			} else if (transition.type == type){
				return transition;
			}
		}
		return type != null ? getTransition(null) : transitions.get(0);
	}

	public LevelTransition getTransition(int cell){
		for (LevelTransition transition : transitions){
			if (transition.inside(cell)){
				return transition;
			}
		}
		return null;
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

	private void talkToHero(){
		if(!tipsgodungeon) {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					tell(Messages.get(Hero.class, "acs"));
				}
			});
			ready();
			tipsgodungeon = true;
		}
	}


	//returns true if we immediately transition, false otherwise
	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (GameScene.demoMode){
			// 标题演示：玩家试玩时换层留在演示世界内（不进入真实游戏、不写真实存档）；
			// AI 演示阶段则直接忽略，避免弹窗打断演示。
			if (GameScene.demoPlayerInControl) {
				GameScene.requestDemoLevel(
						transition.destDepth, transition.destBranch);
			}
			return false;
		}

		if (locked || Statistics.isSmallLeaf){
			if(Statistics.isSmallLeaf){
				Game.runOnRenderThread(new Callback() {
										   @Override
										   public void call() {
											   GameScene.show(new WndQuest(new SmallLeafHardDungeon(), Messages.get(SmallLeafHardDungeon.class, "must_reload")));
										   }
									   }
				);
				ready();
			}
			return false;
		}

		// 副本 Boss 投票：投票进行中，到达通往该 Boss 层的楼梯并点击即视为已准备。
		if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
				.tryJoinSpecialBossVote(transition)) {
			return false;
		}

		// 异界同战：前往 Boss 层前先等待同大层其他玩家（由 Mp 决定是否拦截）。
		if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
				.requestCrossBossEntry(transition)) {
			return false;
		}

		// 联机模式投票：投票进行中，其他玩家到达第 0 层楼梯并点击即加入等待队伍。
		if (com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
				.tryJoinModeVote(transition)) {
			return false;
		}

		beforeTransition();
		InterlevelScene.curTransition = transition;

		if (transition.type == LevelTransition.Type.REGULAR_EXIT
				|| transition.type == LevelTransition.Type.BRANCH_EXIT || transition.type == LevelTransition.Type.DOUBLE_ENTRANCE) {
			// 联机模式投票：第 0 层的特殊传送门/楼梯先由全房间投票决定模式。
			if (depth == 0) {
				if (hero.belongings.getItem(BossRushBloodGold.class) != null
						&& com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
								.requestBossRushModeVote()) {
					return false;
				}
				if (hero.belongings.getItem(RushMobScrollOfRandom.class) != null
						&& com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
								.requestModeVote(
										com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.MODE_VOTE_RAND, 0)) {
					return false;
				}
			}
			if(hero.belongings.getItem(BossRushBloodGold.class) != null && depth == 0){
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show(new WndOptions(Icons.get(Icons.WARNING),
								Messages.get(Level.class, "sp_mode_title"),
								Messages.get(Level.class, "sp_mode_body", new BossRushBloodGold().name()),
								Messages.get(Level.class, "sp_mode_yes",Modename())
						) {
							@Override
							protected void onSelect(int index) {
								if (index == 0) {
									GameRules.BossRush();
								} else if (index == 1) {
									talkToHero();
								}
							}
						});
					}
				});
				return false;
			} else if(hero.belongings.getItem(RushMobScrollOfRandom.class) != null && depth == 0) {
				Game.runOnRenderThread(new Callback() {
					@Override
					public void call() {
						GameScene.show(new WndOptions(Icons.get(Icons.WARNING),
								Messages.get(Level.class, "sp_mode_title"),
								Messages.get(Level.class, "sp_mode_body", new RushMobScrollOfRandom().name()),
								Messages.get(Level.class, "sp_mode_yes", Modename())
						) {
							@Override
							protected void onSelect(int index) {
								if (index == 0) {
									GameRules.RandMode();
								} else if (index == 1) {
									talkToHero();
								}
							}
						});
					}
				});
				return false;
			} else if (depth == 0 && !tipsgodungeon) {
				if (Statistics.deepestFloor == 0) {
						talkToHero();
					return false;
				}
			} else if (depth == 0 && transition.type == LevelTransition.Type.REGULAR_EXIT
					&& com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.get()
							.requestModeVote(
									com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp.MODE_VOTE_NORMAL, 0)) {
				// 普通地牢：点击下第一层的楼梯时发起全房间模式投票。
				return false;
			}
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		} else {
			InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
		}
		Game.switchScene(InterlevelScene.class);
		return true;
	}

	private String Modename() {
		String mode;
		if(hero.belongings.getItem(RushMobScrollOfRandom.class) != null) {
			mode = Messages.get(RushMobScrollOfRandom.class,"mode");
		} else if(hero.belongings.getItem(BossRushBloodGold.class) != null){
			mode = "BossRush";
		} else {
			mode = "Normal";
		}

		return mode;
	}

	//some buff effects have special logic or are cancelled from the hero before transitioning levels
	public static void beforeTransition(){

		//time freeze effects need to resolve their pressed cells before transitioning
		TimekeepersHourglass.timeFreeze timeFreeze = hero.buff(TimekeepersHourglass.timeFreeze.class);
		if (timeFreeze != null) timeFreeze.disarmPresses();
		Swiftthistle.TimeBubble timeBubble = hero.buff(Swiftthistle.TimeBubble.class);
		if (timeBubble != null) timeBubble.disarmPresses();

		//iron stomach and challenge arena do not persist between floors
		Talent.WarriorFoodImmunity foodImmune = Dungeon.hero.buff(Talent.WarriorFoodImmunity.class);
		if (foodImmune != null) foodImmune.detach();
		ScrollOfChallenge.ChallengeArena arena = Dungeon.hero.buff(ScrollOfChallenge.ChallengeArena.class);
		if (arena != null) arena.detach();

		// 换层不再把英雄的小数回合向上取整（原版 hero.spendToWhole()，会让换层/坠落把回合盘清零）：
		// 现在英雄携带的行动时间（含小数相位）由 Dungeon.switchLevel 的 HERO_TIME_KEEP 原样保留，
		// 回合盘跨层保持不变；没有向上取整后 hero.cooldown() 为 0，下面的循环自然不生效。
		for (Char ch : Actor.chars()){
			//also adjust any mobs that are now ahead of the hero due to this
			if (ch.cooldown() < hero.cooldown()){
				ch.spendToWhole();
			}
		}
	}

	public void seal(){
		if (!locked) {
			locked = true;
			Buff.affect(hero, LockedFloor.class);
			playBossMusic();
		}
	}

	public void unseal(){
		if (locked) {
			locked = false;
			if (hero.buff(LockedFloor.class) != null){
				hero.buff(LockedFloor.class).detach();
				final Level unlockedLevel = this;
				Game.runOnRenderThread(() -> Music.INSTANCE.fadeOut(5f, () -> {
					if (Dungeon.level == unlockedLevel) {unlockedLevel.playLevelMusic();}}));
			}
			// 联合对抗：房主端 Boss 层解锁 → 通知访客同步解锁/击杀横幅
			Mp.get().onLevelUnsealed(this);
		}
	}

	public ArrayList<Item> getItemsToPreserveFromSealedResurrect(){
		ArrayList<Item> items = new ArrayList<>();
		for (Heap h : heaps.valueList()){
			if (h.type == Heap.Type.HEAP) {
				for (Item i : h.items){
					if (i instanceof Bomb){
						((Bomb) i).fuse = null;
					}
					if (i.preserveOnSealedResurrect()) {
						items.add(i);
					}
				}
			}
		}
		for (Mob m : mobs){
			for (PinCushion b : m.buffs(PinCushion.class)){
				items.addAll(b.getStuckItems());
			}
		}
		for (HeavyBoomerang.CircleBack b : hero.buffs(HeavyBoomerang.CircleBack.class)){
			if (b.activeDepth() == depth) items.add(b.cancel());
		}
		return items;
	}

	public Group addVisuals() {
		if (visuals == null || visuals.parent == null){
			visuals = new Group();
		} else {
			visuals.clear();
			visuals.camera = null;
		}

		for (int i=0; i < length(); i++) {
			if (pit[i]) {
				visuals.add( new WindParticle.Wind( i ) );
				if (i >= width() && water[i-width()]) {
					visuals.add( new FlowParticle.Flow( i - width() ) );
				}
			}


			if(SPDSettings.visualBuddle()){
				if(!Statistics.bossRushMode || !Dungeon.isChallenged(CS)){
					if(depth == 0 && Dungeon.branch == 0 || depth >=1 && depth <= 10 && Dungeon.branch == 0 || branch == 5 && depth == 0){
						visuals.add( new ColdSnowParticles.Snow(i));
					}
				}

			}


		}
		return visuals;
	}

	//for visual effects that should render above wall overhang tiles
	public Group addWallVisuals(){
		if (wallVisuals == null || wallVisuals.parent == null){
			wallVisuals = new Group();
		} else {
			wallVisuals.clear();
			wallVisuals.camera = null;
		}
		return wallVisuals;
	}

	
	public int mobLimit() {
		return 0;
	}

	public int mobCount(){
		float count = 0;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY && !mob.properties().contains(Char.Property.MINIBOSS)) {
				count += mob.spawningWeight();
			}
		}
		return Math.round(count);
	}

	public Mob findMob( int pos ){
		for (Mob mob : mobs){
			if (mob.pos == pos){
				return mob;
			}
		}
		return null;
	}

	private MobSpawner respawner;

	public Actor addRespawner() {
		if (respawner == null){
			respawner = new MobSpawner();
			Actor.addDelayed(respawner, respawnCooldown());
		} else {
			Actor.add(respawner);
			if (respawner.cooldown() > respawnCooldown()){
				respawner.resetCooldown();
			}
		}
		return respawner;
	}

	public static class Respawner extends Actor {
		{
			actPriority = BUFF_PRIO; //as if it were a buff.
		}

		@Override
		protected boolean act() {

			if (Dungeon.level.mobCount() < Dungeon.level.mobLimit()) {

				if (Dungeon.level.spawnMob(12)){
					spend(Dungeon.level.respawnCooldown());
				} else {
					//try again in 1 turn
					spend(TICK);
				}

			} else {
				spend(Dungeon.level.respawnCooldown());
			}

			return true;
		}

		protected void resetCooldown(){
			spend(-cooldown());
			spend(Dungeon.level.respawnCooldown());
		}
	}

	public float respawnCooldown(){
		float cooldown;
		if (Statistics.amuletObtained){
			if (depth == 1){
				//very fast spawns on floor 1! 0/2/4/6/8/10/12, etc.
				cooldown = (Dungeon.level.mobCount()) * (TIME_TO_RESPAWN / 25f);
			} else {
				//respawn time is 5/5/10/15/20/25/25, etc.
				cooldown = Math.round(GameMath.gate( TIME_TO_RESPAWN/10f, Dungeon.level.mobCount() * (TIME_TO_RESPAWN / 10f), TIME_TO_RESPAWN / 2f));
			}
		} else if (Dungeon.level.feeling == Feeling.DARK){
			cooldown = 2*TIME_TO_RESPAWN/3f;
		} else {
			cooldown = TIME_TO_RESPAWN;
		}
		return cooldown / DimensionalSundial.spawnMultiplierAtCurrentTime();
	}

	public boolean spawnMob(int disLimit){
		PathFinder.buildDistanceMap(hero.pos, BArray.or(passable, avoid, null));

		Mob mob = createMob();
		mob.state = mob.WANDERING;
		int tries = 30;
		do {
			mob.pos = randomRespawnCell(mob);
			tries--;
		} while ((mob.pos == -1 || PathFinder.distance[mob.pos] < disLimit) && tries > 0);

		if (hero.isAlive() && mob.pos != -1 && PathFinder.distance[mob.pos] >= disLimit) {
			GameScene.add( mob );
			if (!mob.buffs(ChampionEnemy.class).isEmpty()){
				GLog.w(Messages.get(ChampionEnemy.class, "warn"));
			}
			return true;
		} else {
			return false;
		}
	}
	
	public int randomRespawnCell( Char ch ) {
		int cell;
		int count = 0;
		do {

			if (++count > 30) {
				return -1;
			}

			cell = Random.Int( length() );

		} while ((Dungeon.level == this && heroFOV[cell])
				|| !passable[cell]
				|| (Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])
				|| Actor.findChar( cell ) != null);
		return cell;
	}
	
	public int randomDestination( Char ch ) {
		int cell;
		do {
			cell = Random.Int( length() );
		} while (!passable[cell]
				|| (Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell]));
		return cell;
	}
	
	public void addItemToSpawn( Item item ) {
		if (item != null) {
			itemsToSpawn.add( item );
		}
	}

	public Item findPrizeItem(){ return findPrizeItem(null); }

	public Item findPrizeItem(Class<?extends Item> match){
		if (itemsToSpawn.size() == 0)
			return null;

		if (match == null){
			//if we have a trinket catalyst, always return that first
			for (Item item : itemsToSpawn){
				if (item instanceof TrinketCatalyst){
					itemsToSpawn.remove(item);
					return item;
				}
			}

			Item item = Random.element(itemsToSpawn);
			itemsToSpawn.remove(item);
			return item;
		}

		for (Item item : itemsToSpawn){
			if (match.isInstance(item)){
				itemsToSpawn.remove( item );
				return item;
			}
		}

		return null;
	}

	public void buildFlagMaps() {
		
		for (int i=0; i < length(); i++) {
			int flags = Terrain.flags[map[i]];
			passable[i]		= (flags & Terrain.PASSABLE) != 0;
			losBlocking[i]	= (flags & Terrain.LOS_BLOCKING) != 0;
			flamable[i]		= (flags & Terrain.FLAMABLE) != 0;
			secret[i]		= (flags & Terrain.SECRET) != 0;
			solid[i]		= (flags & Terrain.SOLID) != 0;
			avoid[i]		= (flags & Terrain.AVOID) != 0;
			water[i]		= (flags & Terrain.LIQUID) != 0;
			pit[i]			= (flags & Terrain.PIT) != 0;
		}

		for (Blob b : blobs.values()){
			b.onBuildFlagMaps(this);
		}
		
		int lastRow = length() - width();
		for (int i=0; i < width(); i++) {
			passable[i] = avoid[i] = false;
			losBlocking[i] = solid[i] = true;
			passable[lastRow + i] = avoid[lastRow + i] = false;
			losBlocking[lastRow + i] = solid[lastRow + i] = true;
		}
		for (int i=width(); i < lastRow; i += width()) {
			passable[i] = avoid[i] = false;
			losBlocking[i] = solid[i] = true;
			passable[i + width()-1] = avoid[i + width()-1] = false;
			losBlocking[i + width()-1] = solid[i + width()-1] = true;
		}

		//an open space is large enough to fit large mobs. A space is open when it is not solid
		// and there is an open corner with both adjacent cells opens
		for (int i=0; i < length(); i++) {
			if (solid[i]){
				openSpace[i] = false;
			} else {
				for (int j = 1; j < PathFinder.CIRCLE8.length; j += 2){
					if (solid[i+PathFinder.CIRCLE8[j]]) {
						openSpace[i] = false;
					} else if (!solid[i+PathFinder.CIRCLE8[(j+1)%8]]
							&& !solid[i+PathFinder.CIRCLE8[(j+2)%8]]){
						openSpace[i] = true;
						break;
					}
				}
			}
		}

	}

	public void destroy( int pos ) {
		//if raw tile type is flammable or empty
		int terr = map[pos];

		//0层 常规门 无法被摧毁
		if((terr == Terrain.DOOR || terr == Terrain.OPEN_DOOR) && (depth == 0 || depth == 31)){
			return;
		}

		if (terr == Terrain.EMPTY || terr == Terrain.EMPTY_DECO
				|| (Terrain.flags[map[pos]] & Terrain.FLAMABLE) != 0) {
			set(pos, Terrain.EMBERS);
		}
		Blob web = blobs.get(Web.class);
		if (web != null){
			web.clear(pos);
		}
	}

	public void cleanWalls() {
		if (discoverable == null || discoverable.length != length) {
			discoverable = new boolean[length()];
		}

		for (int i=0; i < length(); i++) {
			
			boolean d = false;
			
			for (int j=0; j < PathFinder.NEIGHBOURS9.length; j++) {
				int n = i + PathFinder.NEIGHBOURS9[j];
				if (n >= 0 && n < length() && map[n] != Terrain.WALL && map[n] != Terrain.WALL_DECO) {
					d = true;
					break;
				}
			}
			
			discoverable[i] = d;
		}
	}
	
	public static void set( int cell, int terrain ){
		set( cell, terrain, Dungeon.level );
		// 大同步线：访客本地踩草/发现暗门等改地形后登记到房主权威世界；
		// 房主端该方法由房主自己触发，Mp 内会直接忽略。
		if (Dungeon.level != null) {
			Mp.get().onGuestTerrainChanged(cell, terrain);
		}
	}

    public static void set( int cell, int terrain, Level level ) {
        Painter.set( level, cell, terrain );

        if (terrain != Terrain.TRAP && terrain != Terrain.SECRET_TRAP && terrain != Terrain.INACTIVE_TRAP){
            level.traps.remove( cell );
        }

        int flags = Terrain.flags[terrain];
        level.passable[cell]      = (flags & Terrain.PASSABLE) != 0;
        level.losBlocking[cell]    = (flags & Terrain.LOS_BLOCKING) != 0;
        level.flamable[cell]       = (flags & Terrain.FLAMABLE) != 0;
        level.secret[cell]         = (flags & Terrain.SECRET) != 0;
        level.solid[cell]          = (flags & Terrain.SOLID) != 0;
        level.avoid[cell]          = (flags & Terrain.AVOID) != 0;
        level.pit[cell]            = (flags & Terrain.PIT) != 0;
        level.water[cell]          = terrain == Terrain.WATER;

        int width = level.width();
        int height = level.height();

        for (int i : PathFinder.NEIGHBOURS9){
            int neighbor = cell + i;

            // 检查是否在地图范围内
            if (neighbor < 0 || neighbor >= width * height) {
                continue;
            }

            if (level.solid[neighbor]){
                level.openSpace[neighbor] = false;
            } else {
                boolean isOpenSpace = false;
                for (int j = 1; j < PathFinder.CIRCLE8.length; j += 2){
                    // 检查是否在地图边界内
                    if (neighbor % width == 0 && PathFinder.CIRCLE8[j] % width == -1) continue;
                    if (neighbor % width == width-1 && PathFinder.CIRCLE8[j] % width == 1) continue;

                    int adj1 = neighbor + PathFinder.CIRCLE8[j];
                    int adj2 = neighbor + PathFinder.CIRCLE8[(j+1)%8];
                    int adj3 = neighbor + PathFinder.CIRCLE8[(j+2)%8];

                    // 检查所有相邻位置是否在地图范围内
                    if (adj1 >= 0 && adj1 < width * height &&
                            adj2 >= 0 && adj2 < width * height &&
                            adj3 >= 0 && adj3 < width * height) {

                        if (level.solid[adj1]) {
                            level.openSpace[neighbor] = false;
                            isOpenSpace = false;
                            break;
                        } else if (!level.solid[adj2] && !level.solid[adj3]){
                            isOpenSpace = true;
                            break;
                        }
                    }
                }
                level.openSpace[neighbor] = isOpenSpace;
            }
        }
    }

	public Heap drop( Item item, int cell ) {

		if (cell < 0 || cell >= heroFOV.length) {
			Heap dummy = new Heap();
			dummy.sprite = new ItemSprite();
			dummy.sprite.link(dummy);
			return dummy;
		}

		if (item == null || Challenges.isItemBlocked(item)){
			Heap heap = new Heap();
			ItemSprite sprite = heap.sprite = new ItemSprite();
			sprite.link(heap);
			return heap;
		}

		// 大同步线：访客本地产生的任何掉落（玩家/怪物/陷阱等）先登记到房主，
		// 由房主加入权威世界并广播最终地面堆。
		if (this == Dungeon.level && Mp.get().isClient()) {
			Mp.get().onGuestLevelDrop(item, cell);
		}

		// 复活祭坛：魂火被玩家丢到地上 → 护送怪改为追落点。
		// 权威端主动放魂火到祭坛中心时由 Mp 抑制该事件。
		if (this == Dungeon.level
				&& !Mp.get().isEmberDropHookSuppressed()
				&& item instanceof com.shatteredpixel.shatteredpixeldungeon.items.quest.SoulEmber) {
			Mp.get().onSoulEmberDropped(
					(com.shatteredpixel.shatteredpixeldungeon.items.quest.SoulEmber) item, cell);
		}

		Heap heap = heaps.get( cell );
		if (heap == null) {
			heap = new Heap();
			heap.seen = Dungeon.level == this && heroFOV[cell];
			heap.pos = cell;
			heap.drop(item);
			if (map[cell] == Terrain.CHASM || (Dungeon.level != null && pit[cell])) {
				Dungeon.dropToChasm( item );
				GameScene.discard( heap );
			} else {
				heaps.put( cell, heap );
				GameScene.add( heap );
			}
		} else if ((heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.CRYSTAL_CHEST )
				&& (level instanceof AllSearchHollowActorLevel) ) {

			int n;
			int attempts = 0;
			do {
				n = cell + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
				attempts++;
			} while (attempts < 10 && (n < 0 || n >= passable.length || !passable[n] && !avoid[n]));


			if (n < 0 || n >= passable.length) {
				heap.drop(item);
				return heap;
			}

			return drop( item, n );
		} else {
			heap.drop(item);
		}

		if (Dungeon.level != null && ShatteredPixelDungeon.scene() instanceof GameScene
				&& !Mp.get().isDropPressSuppressed()
				&& !(this == Dungeon.level && Mp.get().shouldSkipGuestWellPress(cell))) {
			// 联合对抗访客丢到“还有水的井格”上时不本地抢跑井水效果，
			// 由房主收到 DROP_REQ 后在权威世界统一祝福/转化并广播结果。
			pressCell( cell );
		}

		// 大同步线：房主当前层的地面物品变化广播给访客。
		// Boss 死亡结算期间的掉落在广播前先标记队伍份额，访客收到时即带完整元数据。
		if (this == Dungeon.level) {
			Mp.get().onBossLootDrop(item, cell);
			Mp.get().onHostHeapChanged(cell);
		}

		return heap;
	}

	public Heap drop_hard( Item item, int cell ) {

		if (item == null || Challenges.isItemBlocked(item)){
			//create a dummy heap, give it a dummy sprite, don't add it to the game, and return it.
			//effectively nullifies whatever the logic calling this wants to do, including dropping items.
			Heap heap = new Heap();
			ItemSprite sprite = heap.sprite = new ItemSprite();
			sprite.link(heap);
			return heap;

		}

		Heap heap = heaps.get( cell );
		if (heap == null) {

			heap = new Heap();
			heap.seen = Dungeon.level == this && heroFOV[cell];
			heap.pos = cell;
			heap.drop(item);
			if (map[cell] == Terrain.CHASM || (Dungeon.level != null && pit[cell])) {
				Dungeon.dropToChasm( item );
				GameScene.discard( heap );
			} else {
				heaps.put( cell, heap );
				GameScene.add( heap );
			}

		} else if (heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.CRYSTAL_CHEST) {

			int n;
			do {
				n = cell + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			} while (!passable[n] && !avoid[n]);
			return drop_hard( item, n );

		} else {

			heap.drop(item);
		}

		if (Dungeon.level != null && ShatteredPixelDungeon.scene() instanceof GameScene) {
			pressCell( cell );
		}

		return heap;
	}
	
	public Plant plant( Plant.Seed seed, int pos ) {

		Plant plant = plants.get( pos );
		if (plant != null) {
			plant.wither();
		}

		if (map[pos] == Terrain.HIGH_GRASS ||
				map[pos] == Terrain.FURROWED_GRASS ||
				map[pos] == Terrain.EMPTY ||
				map[pos] == Terrain.EMBERS ||
				map[pos] == Terrain.EMPTY_DECO) {
			set(pos, Terrain.GRASS, this);
			GameScene.updateMap(pos);
		}

		//we have to get this far as grass placement has RNG implications in levelgen
		if (Dungeon.isChallenged(Challenges.NO_HERBALISM) || level instanceof UnlessEndFlowerLevel){
			return null;
		}
		
		plant = seed.couch( pos, this );
		plants.put( pos, plant );
		
		GameScene.plantSeed( pos );

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfRegrowth.Lotus
					&& ((WandOfRegrowth.Lotus) ch).inRange(pos)
					&& Actor.findChar(pos) != null){
				plant.trigger();
				return null;
			}
		}
		
		return plant;
	}
	
	public void uproot( int pos ) {
		plants.remove(pos);
		GameScene.updateMap( pos );
	}

	public Trap setTrap( Trap trap, int pos ){
		Trap existingTrap = traps.get(pos);
		if (existingTrap != null){
			traps.remove( pos );
		}
		trap.set( pos );
		traps.put( pos, trap );
		GameScene.updateMap( pos );
		return trap;
	}

	public void disarmTrap( int pos ) {
		set(pos, Terrain.INACTIVE_TRAP);
		GameScene.updateMap(pos);
	}

	public void discover( int cell ) {
		set( cell, Terrain.discover( map[cell] ) );
		Trap trap = traps.get( cell );
		if (trap != null){
			trap.reveal();
			// 联机：搜索/魔法探测揭露的陷阱同步给权威端与其他玩家，
			// 避免下一次全量层补丁把本地已揭露的陷阱又盖回隐藏。
			Mp.get().onTrapRevealed(trap);
		}
		GameScene.updateMap( cell );
	}

	public boolean setCellToWater( boolean includeTraps, int cell ){
		Point p = cellToPoint(cell);

		//if a custom tilemap is over that cell, don't put water there
		for (CustomTilemap cust : customTiles){
			Point custPoint = new Point(p);
			custPoint.x -= cust.tileX;
			custPoint.y -= cust.tileY;
			if (custPoint.x >= 0 && custPoint.y >= 0
					&& custPoint.x < cust.tileW && custPoint.y < cust.tileH){
				if (cust.image(custPoint.x, custPoint.y) != null){
					return false;
				}
			}
		}

		int terr = map[cell];
		if (terr == Terrain.EMPTY || terr == Terrain.GRASS ||
				terr == Terrain.EMBERS || terr == Terrain.EMPTY_SP ||
				terr == Terrain.HIGH_GRASS || terr == Terrain.FURROWED_GRASS
				|| terr == Terrain.EMPTY_DECO || terr == Terrain.SALT_WATER){
			set(cell, Terrain.WATER);
			GameScene.updateMap(cell);
			return true;
		} else if (includeTraps && (terr == Terrain.SECRET_TRAP ||
				terr == Terrain.TRAP || terr == Terrain.INACTIVE_TRAP)){
			set(cell, Terrain.WATER);
			Dungeon.level.traps.remove(cell);
			GameScene.updateMap(cell);
			return true;
		}

		return false;
	}
	
	public int fallCell( boolean fallIntoPit ) {
		int result;
		do {
			result = randomRespawnCell( null );
			if (result == -1) return -1;
		} while (traps.get(result) != null
				|| findMob(result) != null);
		return result;
	}
	
	public void occupyCell( Char ch ){
		if (!ch.isImmune(Web.class) && Blob.volumeAt(ch.pos, Web.class) > 0){
			blobs.get(Web.class).clear(ch.pos);
			Web.affectChar( ch );
		}

		if (!ch.flying){

			//we call act here instead of detach in case the debuffs haven't managed to deal dmg once yet
			if (map[ch.pos] == Terrain.WATER){
				if (ch.buff(Burning.class) != null){
					ch.buff(Burning.class).act();
				}
				if (ch.buff(Ooze.class) != null){
					ch.buff(Ooze.class).act();
				}
			}

			if ( (map[ch.pos] == Terrain.GRASS || map[ch.pos] == Terrain.EMBERS)
					&& ch == hero && hero.hasTalent(Talent.REJUVENATING_STEPS)
					&& ch.buff(Talent.RejuvenatingStepsCooldown.class) == null){

				if (!Regeneration.regenOn()){
					set(ch.pos, Terrain.FURROWED_GRASS);
				} else if (ch.buff(Talent.RejuvenatingStepsFurrow.class) != null && ch.buff(Talent.RejuvenatingStepsFurrow.class).count() >= 200) {
					set(ch.pos, Terrain.FURROWED_GRASS);
				} else {
					set(ch.pos, Terrain.HIGH_GRASS);
					Buff.count(ch, Talent.RejuvenatingStepsFurrow.class, 3 - hero.pointsInTalent(Talent.REJUVENATING_STEPS));
				}
				GameScene.updateMap(ch.pos);
				Buff.affect(ch, Talent.RejuvenatingStepsCooldown.class, 15f - 5f* hero.pointsInTalent(Talent.REJUVENATING_STEPS));
			}
			
			if (pit[ch.pos]){
				if (ch == hero) {
					Chasm.heroFall(ch.pos);
				} else if (ch instanceof Mob) {
					Chasm.mobFall( (Mob)ch );
				}
				return;
			}
			
			//characters which are not the hero or a sheep 'soft' press cells
			pressCell( ch.pos, ch instanceof Hero || ch instanceof Sheep);
		} else {
			if (map[ch.pos] == Terrain.DOOR){
				Door.enter( ch.pos );
			}
		}

		if (ch.isAlive() && ch instanceof Piranha && !water[ch.pos]){
			((Piranha) ch).dieOnLand();
		}
	}
	
	//public method for forcing the hard press of a cell. e.g. when an item lands on it
	public void pressCell( int cell ){
		pressCell( cell, true );
	}
	
	//a 'soft' press ignores hidden traps
	//a 'hard' press triggers all things
	private void pressCell( int cell, boolean hard ) {

		Trap trap = null;
		
		switch (map[cell]) {
		
		case Terrain.SECRET_TRAP:
			if (hard) {
				trap = traps.get( cell );
				GLog.i(Messages.get(Level.class, "hidden_trap", trap.name()));
			}
			break;
			
		case Terrain.TRAP:
			trap = traps.get( cell );
			break;
			
		case Terrain.HIGH_GRASS:
		case Terrain.FURROWED_GRASS:
			HighGrass.trample( this, cell);
			break;

			case Terrain.WELL:
				// 联合对抗访客本地走到井格上：只在本地获得一次喝井效果，不本地消耗共享井水/地形，
				// 改由请求房主权威端消耗这一格；否则访客本地 BLOB/地形同步会把全队井水清掉。
				if (hero != null && hero.pos == cell && Mp.get().shouldSkipGuestWellPress(cell)) {
					if (WellWater.applyHeroDrink(hero, cell)) {
						Mp.get().requestGuestWellUse(cell);
					}
				} else {
					WellWater.affectCell(cell);
				}
			break;

			case Terrain.ALTWELL:
				AltWellWater.affectCell(cell);
				break;

			case Terrain.DOOR:
			Door.enter( cell );
			break;
		}

		TimekeepersHourglass.timeFreeze timeFreeze =
				hero.buff(TimekeepersHourglass.timeFreeze.class);

		Swiftthistle.TimeBubble bubble =
				hero.buff(Swiftthistle.TimeBubble.class);

		if (trap != null) {
			if (bubble != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				discover(cell);
				bubble.setDelayedPress(cell);
				
			} else if (timeFreeze != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				discover(cell);
				timeFreeze.setDelayedPress(cell);
				
			} else {
				if (hero.pos == cell) {
					hero.interrupt();
				}
				trap.trigger();

			}
		}
		
		Plant plant = plants.get( cell );
		if (plant != null) {
			if (bubble != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				bubble.setDelayedPress(cell);

			} else if (timeFreeze != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				timeFreeze.setDelayedPress(cell);

			} else {
				plant.trigger();

			}
		}

		if (hard && Blob.volumeAt(cell, Web.class) > 0){
			blobs.get(Web.class).clear(cell);
		}
	}

	public static boolean[] heroMindFov;

	private static boolean[] modifiableBlocking;

	private boolean cellInBounds(int cell){
		return cell >= 0 && cell < length();
	}

	private static void markFov(boolean[] fov, int cell){
		if (cell >= 0 && cell < fov.length){
			fov[cell] = true;
		}
	}

	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {

		int cx = c.pos % width();
		int cy = c.pos / width();
		
		boolean sighted = c.buff( Blindness.class ) == null && c.buff( Shadows.class ) == null
						&& c.isAlive();
		if (sighted) {
			boolean[] blocking = null;

			if (modifiableBlocking == null || modifiableBlocking.length != Dungeon.level.losBlocking.length){
				modifiableBlocking = new boolean[Dungeon.level.losBlocking.length];
			}

			//grass is see-through by some specific entities, but not during the fungi quest
			if (!(Dungeon.level instanceof  MiningLevel) || Blacksmith.Quest.Type() != Blacksmith.Quest.FUNGI){
				if ((c instanceof Hero && ((Hero) c).subClass == HeroSubClass.WARDEN)
						|| c instanceof YogFist.SoiledFist || c instanceof GnollGeomancer) {
					if (blocking == null) {
						System.arraycopy(Dungeon.level.losBlocking, 0, modifiableBlocking, 0, modifiableBlocking.length);
						blocking = modifiableBlocking;
					}
					for (int i = 0; i < blocking.length; i++) {
						if (blocking[i] && (Dungeon.level.map[i] == Terrain.HIGH_GRASS || Dungeon.level.map[i] == Terrain.FURROWED_GRASS)) {
							blocking[i] = false;
						}
					}
				}
			}

			//allies and specific enemies can see through shrouding fog
			if ((c.alignment != Char.Alignment.ALLY && !(c instanceof GnollGeomancer))
					&& Dungeon.level.blobs.containsKey(SmokeScreen.class)
					&& (Dungeon.level.blobs.get(SmokeScreen.class).volume > 0)) {
				if (blocking == null) {
					System.arraycopy(Dungeon.level.losBlocking, 0, modifiableBlocking, 0, modifiableBlocking.length);
					blocking = modifiableBlocking;
				}
				Blob s = Dungeon.level.blobs.get(SmokeScreen.class);
				for (int i = 0; i < blocking.length; i++) {
					if (!blocking[i] && s.cur[i] > 0) {
						blocking[i] = true;
					}
				}
			}

			if ((c.alignment != Char.Alignment.ALLY && !(c instanceof GnollGeomancer))
					&& Dungeon.level.blobs.containsKey(ElectricalSmokeBlob.class)
					&& (Dungeon.level.blobs.get(ElectricalSmokeBlob.class).volume > 0)) {
				if (blocking == null) {
					System.arraycopy(Dungeon.level.losBlocking, 0, modifiableBlocking, 0, modifiableBlocking.length);
					blocking = modifiableBlocking;
				}

				Blob e = Dungeon.level.blobs.get(ElectricalSmokeBlob.class);
				for (int i = 0; i < blocking.length; i++){
					if (!blocking[i] && e.cur[i] > 0){
						blocking[i] = true;
					}
				}

			}

			if (blocking == null){
				blocking = Dungeon.level.losBlocking;
			}
			
			int viewDist = c.viewDistance;
			if (c instanceof Hero){
				viewDist *= 1f + 0.25f*((Hero) c).pointsInTalent(Talent.FARSIGHT);
				viewDist *= EyeOfNewt.visionRangeMultiplier();
			}



			// 灵触延伸：超魔武装期间视野可以越过任何墙壁和障碍物
			if (c instanceof Hero) {
				Hero h = (Hero) c;
				if (h.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR
						&& h.buff(OverlimitForm.class) != null
						&& h.pointsInTalent(Talent.SPIRIT_TOUCH) >= 3) {
					if (blocking == Dungeon.level.losBlocking) {
						blocking = new boolean[fieldOfView.length];
					} else {
						BArray.setFalse(blocking);
					}
					// 外圈仍作为遮挡，防止 ShadowCaster 射线走出地图后把整片视野清空
					int mapW = width();
					int mapH = height();
					for (int x = 0; x < mapW; x++) {
						blocking[x] = true;
						blocking[(mapH - 1) * mapW + x] = true;
					}
					for (int y = 1; y < mapH - 1; y++) {
						blocking[y * mapW] = true;
						blocking[y * mapW + mapW - 1] = true;
					}
				}
			}

			ShadowCaster.castShadow( cx, cy, width(), fieldOfView, blocking, Math.round(viewDist) );
		} else {
			BArray.setFalse(fieldOfView);
		}
		
		int sense = 1;
		//Currently only the hero can get mind vision
		if (c.isAlive() && c == hero) {
			for (Buff b : c.buffs( MindVision.class )) {
				sense = Math.max( ((MindVision)b).distance, sense );
			}
			
			if (c.buff(MagicalSight.class) != null || level instanceof TombHallExitLevel && hero.pos < 314){
				sense = Math.max( MagicalSight.DISTANCE, sense );
			}
		}
		
		//uses rounding
		if (!sighted || sense > 1) {
			
			int[][] rounding = ShadowCaster.rounding;
			
			int left, right;
			int pos;
			for (int y = Math.max(0, cy - sense); y <= Math.min(height()-1, cy + sense); y++) {
				if (rounding[sense][Math.abs(cy - y)] < Math.abs(cy - y)) {
					left = cx - rounding[sense][Math.abs(cy - y)];
				} else {
					left = sense;
					while (rounding[sense][left] < rounding[sense][Math.abs(cy - y)]){
						left--;
					}
					left = cx - left;
				}
				right = Math.min(width()-1, cx + cx - left);
				left = Math.max(0, left);
				pos = left + y * width();
				System.arraycopy(discoverable, pos, fieldOfView, pos, right - left + 1);
			}
		}

		if (c instanceof SpiritHawk.HawkAlly && hero.pointsInTalent(Talent.EAGLE_EYE) >= 3){
			int range = 1+(hero.pointsInTalent(Talent.EAGLE_EYE)-2);
			for (Mob mob : mobs) {
				int p = mob.pos;
				if (cellInBounds(p) && !fieldOfView[p] && distance(c.pos, p) <= range) {
					for (int i : PathFinder.NEIGHBOURS9) {
						markFov(fieldOfView, mob.pos + i);
					}
				}
			}
		}

		//Currently only the hero can get mind vision or awareness
		if (c.isAlive() && c == hero) {

			if (heroMindFov == null || heroMindFov.length != length()){
				heroMindFov = new boolean[length];
			} else {
				BArray.setFalse(heroMindFov);
			}

			hero.mindVisionEnemies.clear();
			Dungeon.hero.mindVisionEnemies.clear();
			if (c.buff( MindVision.class ) != null) {
				for (Mob mob : mobs) {
					if (!cellInBounds(mob.pos)){
						if (SPDSettings.Cheating()) GLog.w(Messages.get(Level.class, "invalid_mob_pos", mob.getClass().getSimpleName(), mob.pos));
						continue;
					}
					if (mob instanceof Mimic && mob.alignment == Char.Alignment.NEUTRAL&& ((Mimic) mob).stealthy()){
						continue;
					}
					for (int i : PathFinder.NEIGHBOURS9) {
						markFov(heroMindFov, mob.pos + i);
					}
				}
			} else {

				int mindVisRange = 0;
				if (((Hero) c).hasTalent(Talent.HEIGHTENED_SENSES)){
					mindVisRange = 1+((Hero) c).pointsInTalent(Talent.HEIGHTENED_SENSES);
				}
				mindVisRange = Math.max(mindVisRange, EyeOfNewt.mindVisionRange());

				if (mindVisRange >= 1) {
					for (Mob mob : mobs) {
						if (mob instanceof Mimic && mob.alignment == Char.Alignment.NEUTRAL&& ((Mimic) mob).stealthy()){
							continue;
						}
						int p = mob.pos;
						if (!cellInBounds(p)) continue;
						if (!fieldOfView[p] && distance(c.pos, p) <= mindVisRange) {
							for (int i : PathFinder.NEIGHBOURS9) {
								markFov(heroMindFov, mob.pos + i);
							}
						}
					}
				}
			}
			if (c.buff( Awareness.class ) != null) {
				for (Heap heap : heaps.valueList()) {
					int p = heap.pos;
					if (cellInBounds(p)) for (int i : PathFinder.NEIGHBOURS9) markFov(heroMindFov, p+i);
				}
			}

			for (TalismanOfForesight.CharAwareness a : c.buffs(TalismanOfForesight.CharAwareness.class)){
				Char ch = (Char) Actor.findById(a.charID);
				if (ch == null || !ch.isAlive()) {
					continue;
				}
				int p = ch.pos;
				if (cellInBounds(p)) for (int i : PathFinder.NEIGHBOURS9) markFov(heroMindFov, p+i);
			}

			for (TalismanOfForesight.HeapAwareness h : c.buffs(TalismanOfForesight.HeapAwareness.class)){
				if (depth != h.depth || Dungeon.branch != h.branch) continue;
				if (cellInBounds(h.pos)) for (int i : PathFinder.NEIGHBOURS9) markFov(heroMindFov, h.pos+i);
			}

			for (Mob m : mobs){
				if (m instanceof WandOfWarding.Ward
						|| m instanceof WandOfRegrowth.Lotus
						|| m instanceof SpiritHawk.HawkAlly
						|| m instanceof SmallLight
						|| m instanceof HelpTeleportPoint
                        || m instanceof BlackSoul){
					if (m.fieldOfView == null || m.fieldOfView.length != length()){
						m.fieldOfView = new boolean[length()];
						Dungeon.level.updateFieldOfView( m, m.fieldOfView );
					}
					BArray.or(heroMindFov, m.fieldOfView, heroMindFov);
				}
			}

			for(Actor actor : Actor.all()){
				if(actor instanceof WandOfSun.MiniSun){
					WandOfSun.MiniSun sun = (WandOfSun.MiniSun) actor;
					if (!cellInBounds(sun.pos)) continue;
					int[] neighbours7 = {
							-3,-2,-1,0,1,2,3
					};
					for (int i : neighbours7)
						if( 0 < sun.pos+i - width ) heroMindFov[sun.pos+i - width] = true;
					for (int i : neighbours7)
						if(0 < sun.pos+i - (width)*2) heroMindFov[sun.pos+i - (width)*2] = true;
					for (int i : neighbours7)
						if(0 < sun.pos+i - (width)*3) heroMindFov[sun.pos+i - (width)*3] = true;
					for (int i : neighbours7)
						if(sun.pos+i < width() * height() && 0 < sun.pos+i) heroMindFov[sun.pos+i] = true;
					for (int i : neighbours7)
						if(sun.pos+i + width < width() * height()) heroMindFov[sun.pos+i + width] = true;
					for (int i : neighbours7)
						if(sun.pos+i + (width)*2 < width() * height()) heroMindFov[sun.pos+i + (width)*2] = true;
					for (int i : neighbours7)
						if(sun.pos+i + (width)*3 < width() * height()) heroMindFov[sun.pos+i + (width)*3] = true;
				}
			}

			for (RevealedArea a : c.buffs(RevealedArea.class)){
				if (depth != a.depth || Dungeon.branch != a.branch) continue;
				if (cellInBounds(a.pos)) for (int i : PathFinder.NEIGHBOURS9) markFov(heroMindFov, a.pos+i);
			}

			//set mind vision chars
			for (Mob mob : mobs) {
				if (!cellInBounds(mob.pos)) continue;
				if (heroMindFov[mob.pos] && !fieldOfView[mob.pos]){
					hero.mindVisionEnemies.add(mob);
				}
			}

			BArray.or(heroMindFov, fieldOfView, fieldOfView);

		}

		if (c == hero) {
			for (Heap heap : heaps.valueList())
				if (!heap.seen && cellInBounds(heap.pos) && fieldOfView[heap.pos])
					heap.seen = true;
		}

	}

	/**
	 * 联机共享回合判定专用：只按视线（LOS）计算自然视野。
	 *
	 * <p>与 {@link #updateFieldOfView(Char, boolean[])} 不同，这里不叠加
	 * 灵视、魔能透视、感知类天赋/饰物提供的“透视”范围，只保留挡视线地形
	 * 决定的真实可见区域。用于判断“两名玩家是否真的同时看到同一只怪”，
	 * 避免全队喝灵视药水后隔着墙误触发共享回合；同时仍然保留怪物自身
	 * 的视野触发，玩家不能靠灵视绕开已经发现自己的怪。</p>
	 *
	 * @param c           角色
	 * @param fieldOfView 复用的输出数组（可为 null）
	 * @return 自然视野数组
	 */
	public boolean[] computeNaturalFov(Char c, boolean[] fieldOfView) {
		if (fieldOfView == null || fieldOfView.length != length()) {
			fieldOfView = new boolean[length()];
		} else {
			BArray.setFalse(fieldOfView);
		}
		if (c == null || !cellInBounds(c.pos)) return fieldOfView;

		boolean sighted = c.buff(Blindness.class) == null
				&& c.buff(Shadows.class) == null && c.isAlive();
		if (!sighted) return fieldOfView;

		int cx = c.pos % width();
		int cy = c.pos / width();
		int viewDist = c.viewDistance;
		if (c instanceof Hero) {
			viewDist *= 1f + 0.25f * ((Hero) c).pointsInTalent(Talent.FARSIGHT);
			viewDist *= EyeOfNewt.visionRangeMultiplier();
		}
		ShadowCaster.castShadow(cx, cy, width(), fieldOfView,
				losBlocking, Math.round(viewDist));
		return fieldOfView;
	}

	public boolean isLevelExplored( int depth ){
		return false;
	}
	
	public int distance( int a, int b ) {
		int ax = a % width();
		int ay = a / width();
		int bx = b % width();
		int by = b / width();
		return Math.max( Math.abs( ax - bx ), Math.abs( ay - by ) );
	}
	
	public boolean adjacent( int a, int b ) {
		return distance( a, b ) == 1;
	}
	
	//uses pythagorean theorum for true distance, as if there was no movement grid
	public float trueDistance(int a, int b){
		int ax = a % width();
		int ay = a / width();
		int bx = b % width();
		int by = b / width();
		return (float)Math.sqrt(Math.pow(Math.abs( ax - bx ), 2) + Math.pow(Math.abs( ay - by ), 2));
	}

	//usually just if a cell is solid, but other cases exist too
	public boolean invalidHeroPos( int tile ){
		return !passable[tile] && !avoid[tile];
	}

	//returns true if the input is a valid tile within the level
	public boolean insideMap( int tile ){
				//top and bottom row and beyond
		return !((tile < width || tile >= length - width) ||
				//left and right column
				(tile % width == 0 || tile % width == width-1));
	}

	public Point cellToPoint( int cell ){
		return new Point(cell % width(), cell / width());
	}

	public int pointToCell( Point p ){
		return p.x + p.y*width();
	}
	
	public String tileName( int tile ) {
		
		switch (tile) {
			case Terrain.CHASM:
				return Messages.get(Level.class, "chasm_name");
			case Terrain.EMPTY:
			case Terrain.EMPTY_SP:
			case Terrain.EMPTY_DECO:
			case Terrain.CUSTOM_DECO_EMPTY:
			case Terrain.SECRET_TRAP:
				return Messages.get(Level.class, "floor_name");
			case Terrain.GRASS:
				return Messages.get(Level.class, "grass_name");
			case Terrain.WATER:
				return Messages.get(Level.class, "water_name");
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.SECRET_DOOR:
				return Messages.get(Level.class, "wall_name");
			case Terrain.DOOR:
				return Messages.get(Level.class, "closed_door_name");
			case Terrain.OPEN_DOOR:
				return Messages.get(Level.class, "open_door_name");
			case Terrain.ENTRANCE:
				return Messages.get(Level.class, "entrace_name");
			case Terrain.EXIT:
				return Messages.get(Level.class, "exit_name");
			case Terrain.EMBERS:
				return Messages.get(Level.class, "embers_name");
			case Terrain.FURROWED_GRASS:
				return Messages.get(Level.class, "furrowed_grass_name");
			case Terrain.LOCKED_DOOR:
				return Messages.get(Level.class, "locked_door_name");
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(Level.class, "crystal_door_name");
			case Terrain.GOLDEN_DOOR:
				return Messages.get(Level.class, "golden_door_name");
			case Terrain.PEDESTAL:
				return Messages.get(Level.class, "pedestal_name");
			case Terrain.BARRICADE:
				return Messages.get(Level.class, "barricade_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(Level.class, "high_grass_name");
			case Terrain.LOCKED_EXIT:
				return Messages.get(Level.class, "locked_exit_name");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(Level.class, "unlocked_exit_name");
			case Terrain.WELL:case Terrain.ALTWELL:
				return Messages.get(Level.class, "well_name");
			case Terrain.EMPTY_WELL:
				return Messages.get(Level.class, "empty_well_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(Level.class, "statue_name");
			case Terrain.INACTIVE_TRAP:
				return Messages.get(Level.class, "inactive_trap_name");
			case Terrain.BOOKSHELF:
				return Messages.get(Level.class, "bookshelf_name");
			case Terrain.ALCHEMY:
				return Messages.get(Level.class, "alchemy_name");
			case Terrain.SALT_WATER:
				return Messages.get(Level.class, "salt_water_name");
			default:
				return Messages.get(Level.class, "default_name");
		}
	}
	
	public String tileDesc( int tile ) {

		switch (tile) {
			case Terrain.CHASM:
				return Messages.get(Level.class, "chasm_desc");
			case Terrain.WATER:
				return Messages.get(Level.class, "water_desc");
			case Terrain.ENTRANCE:
				return Messages.get(Level.class, "entrance_desc");
			case Terrain.EXIT:
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(Level.class, "exit_desc");
			case Terrain.EMBERS:
				return Messages.get(Level.class, "embers_desc");
			case Terrain.HIGH_GRASS:
			case Terrain.FURROWED_GRASS:
				return Messages.get(Level.class, "high_grass_desc");
			case Terrain.LOCKED_DOOR:
				return Messages.get(Level.class, "locked_door_desc");
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(Level.class, "crystal_door_desc");
			case Terrain.GOLDEN_DOOR:
				return Messages.get(Level.class, "golden_door_desc");
			case Terrain.LOCKED_EXIT:
				return Messages.get(Level.class, "locked_exit_desc");
			case Terrain.BARRICADE:
				return Messages.get(Level.class, "barricade_desc");
			case Terrain.INACTIVE_TRAP:
				return Messages.get(Level.class, "inactive_trap_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(Level.class, "statue_desc");
			case Terrain.ALCHEMY:
				return Messages.get(Level.class, "alchemy_desc");
			case Terrain.SALT_WATER:
				return Messages.get(Level.class, "salt_water_desc");
			case Terrain.EMPTY_WELL:
				return Messages.get(Level.class, "empty_well_desc");
			default:
				return "";
		}
	}
}
