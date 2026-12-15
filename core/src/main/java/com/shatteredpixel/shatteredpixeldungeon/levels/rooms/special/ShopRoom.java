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

		package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import static com.shatteredpixel.shatteredpixeldungeon.Challenges.DHXD;
import static com.shatteredpixel.shatteredpixeldungeon.Statistics.lanterfireactive;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.PaswordBadges;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NullDiedTO;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LamellarArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.lightblack.OilPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.WaterSoul;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DogStick;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EasterEgg;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.SakaFishSketon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.SoulEmber;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfAntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfGolems;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.CurseInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.DistressSignalNesting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LockSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ShopRoom extends SpecialRoom {

	protected ArrayList<Item> itemsToSpawn;

	/** 单侧（商店/祭坛房）的边长。祭坛房与商店同尺寸，并排拼接。 */
	private int shopSize() {
		return Math.max(7, (int)(Math.sqrt(spacesNeeded())+3));
	}

	/**
	 * 已生成房间的单侧边长（运行时使用）。
	 * 不能再用 shopSize()：读档后 itemsToSpawn 为空，重新生成会改变尺寸，
	 * 导致祭坛中心/判定范围与画出来的地形错位。
	 */
	private int shopHalfSize() {
		return Math.max(1, (width() + 1) / 2);
	}

	@Override
	public int minWidth() {
		// 左商店 + 共用墙 + 右祭坛，两半各为 shopSize×shopSize
		return shopSize() * 2 - 1;
	}

	@Override
	public int maxWidth() {
		// 宽度固定，保证 paint() 能稳定地按 shopSize() 拆分
		return minWidth();
	}

	@Override
	public int minHeight() {
		return shopSize();
	}

	@Override
	public int maxHeight() {
		return minHeight();
	}

	/**
	 * 入口只能开在左侧商店半区的外墙上：从门口进入一定先到商人区域，
	 * 不能直接进入右侧祭坛房。
	 */
	@Override
	public boolean canConnect(Point p) {
		if (!super.canConnect(p)) return false;
		int mid = left + shopSize() - 1; // 两半共用的墙
		return p.x < mid;
	}

	public int spacesNeeded(){
		if (itemsToSpawn == null) itemsToSpawn = generateItems();

		//sandbags spawn based on current level of an hourglass the player may be holding
		// so, to avoid rare cases of min sizes differing based on that, we ignore all sandbags
		// and then add 4 items in all cases, which is max number of sandbags that can be in the shop
		int spacesNeeded = itemsToSpawn.size();
		for (Item i : itemsToSpawn){
			if (i instanceof TimekeepersHourglass.sandBag){
				spacesNeeded--;
			}
		}
		spacesNeeded += 4;

		//we also add 1 more space, for the shopkeeper
		spacesNeeded++;
		return spacesNeeded;
	}

	public void paint( Level level ) {

		Painter.fill( level, this, Terrain.WALL );

		int shop = shopHalfSize();
		int mid = left + shop - 1;          // 商店与祭坛房共用的墙
		int shopLeft = left + 1;
		int shopRight = mid - 1;
		int altarLeft = mid + 1;
		int altarRight = right - 1;
		int innerTop = top + 1;
		int innerBottom = bottom - 1;

		// 左半：商店；右半：空祭坛房。墙面/地板沿用本层风格。
		Painter.fill( level, shopLeft, innerTop,
				shopRight - shopLeft + 1, innerBottom - innerTop + 1, Terrain.EMPTY_SP );
		Painter.fill( level, altarLeft, innerTop,
				altarRight - altarLeft + 1, innerBottom - innerTop + 1, Terrain.EMPTY_SP );

		// 共用墙中间放一扇普通门（入口在商店，开门后进入祭坛）。
		int cy = (top + bottom) / 2;
		Painter.set( level, mid, cy, Terrain.DOOR );

		placeShopkeeper( level );

		placeItems( level );

		// 祭坛房保持完全空置：正中间不放置任何地形/物品；
		// 魂火由死亡流程生成，携带者到达后才放到中心。

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		//复活法阵贴图：以祭坛中心格为中心覆盖 3x3 区域
		int center = altarCenterCell(level);
		RebirthArrayTilemap rebirth = new RebirthArrayTilemap();
		rebirth.pos(center % level.width() - 1, center / level.width() - 1);
		level.customTiles.add(rebirth);

	}

	protected void placeShopkeeper( Level level ) {

		int shop = shopHalfSize();
		int mid = left + shop - 1;
		int pos = level.pointToCell(new Point((left + mid) / 2, (top + bottom) / 2));

		Mob shopkeeper = new Shopkeeper();
		shopkeeper.pos = pos;
		level.mobs.add( shopkeeper );

		if(Dungeon.RDXLCLevel() && Statistics.bossRushMode){
			NullDiedTO npc1 = new NullDiedTO();
			npc1.pos = pos+1;
			level.mobs.add(npc1);
		}

	}

	/** 祭坛地板范围（左右拼接的右半，整块地板为空地）。 */
	public int[] altarBounds() {
		int shop = shopHalfSize();
		int mid = left + shop - 1;
		return new int[] { mid + 1, top + 1, right - 1, bottom - 1 };
	}

	/** 祭坛中心格（魂火/复活落点，保持空地）。 */
	public int altarCenterCell(Level level) {
		int shop = shopHalfSize();
		int mid = left + shop - 1;
		int cx = (mid + 1 + right - 1) / 2;
		int cy = (top + 1 + bottom - 1) / 2;
		return level.pointToCell(new Point(cx, cy));
	}

	/** 某格是否在祭坛地板范围内（魂火自动扣除判定）。 */
	public boolean isAltarCell(int cell, Level level) {
		if (cell < 0 || cell >= level.length()) return false;
		int x = cell % level.width();
		int y = cell / level.width();
		int shop = shopHalfSize();
		int mid = left + shop - 1;
		return x >= mid + 1 && x <= right - 1 && y >= top + 1 && y <= bottom - 1;
	}

	protected void placeItems( Level level ){

		if (itemsToSpawn == null){
			itemsToSpawn = generateItems();
		}

		// 商品只摆在左侧商店区，不占用右侧祭坛房。
		int shop = shopHalfSize();
		int mid = left + shop - 1;
		int shopLeft = left + 1;
		int shopRight = mid - 1;
		int shopTop = top + 1;
		int shopBottom = bottom - 1;

		Point entryInset = new Point(shopLeft, shopTop);
		Point curItemPlace = entryInset.clone();

		int inset = 0;

		for (Item item : itemsToSpawn.toArray(new Item[0])) {

			//place items in a clockwise pattern
			if (curItemPlace.x == shopLeft+inset && curItemPlace.y != shopTop+inset){
				curItemPlace.y--;
			} else if (curItemPlace.y == shopTop+inset && curItemPlace.x != shopRight-inset){
				curItemPlace.x++;
			} else if (curItemPlace.x == shopRight-inset && curItemPlace.y != shopBottom-inset){
				curItemPlace.y++;
			} else {
				curItemPlace.x--;
			}

			//once we get to the inset from the entrance again, move another cell inward and loop
			if (curItemPlace.equals(entryInset)){

				if (entryInset.y == shopTop+inset){
					entryInset.y++;
				} else if (entryInset.y == shopBottom-inset){
					entryInset.y--;
				}
				if (entryInset.x == shopLeft+inset){
					entryInset.x++;
				} else if (entryInset.x == shopRight-inset){
					entryInset.x--;
				}
				inset++;

				if (inset > (Math.min(shopRight-shopLeft+1, shopBottom-shopTop+1)-3)/2){
					break; //out of space!
				}

				curItemPlace = entryInset.clone();

				//make sure to step forward again
				if (curItemPlace.x == shopLeft+inset && curItemPlace.y != shopTop+inset){
					curItemPlace.y--;
				} else if (curItemPlace.y == shopTop+inset && curItemPlace.x != shopRight-inset){
					curItemPlace.x++;
				} else if (curItemPlace.x == shopRight-inset && curItemPlace.y != shopBottom-inset){
					curItemPlace.y++;
				} else {
					curItemPlace.x--;
				}
			}

			int cell = level.pointToCell(curItemPlace);
			level.drop( item, cell ).type = Heap.Type.FOR_SALE;
			itemsToSpawn.remove(item);
		}

		//we didn't have enough space to place everything neatly, so now just fill in anything left
		if (!itemsToSpawn.isEmpty()){
			for (int y = shopTop; y <= shopBottom && !itemsToSpawn.isEmpty(); y++){
				for (int x = shopLeft; x <= shopRight && !itemsToSpawn.isEmpty(); x++){
					int cell = level.pointToCell(new Point(x, y));
					if ((level.map[cell] == Terrain.EMPTY_SP || level.map[cell] == Terrain.EMPTY)
							&& level.heaps.get(cell) == null && level.findMob(cell) == null){
						level.drop( itemsToSpawn.remove(0), cell ).type = Heap.Type.FOR_SALE;
					}
				}
			}
		}

		if (!itemsToSpawn.isEmpty()){
			ShatteredPixelDungeon.reportException(new RuntimeException("failed to place all items in a shop!"));
		}

	}

	protected static ArrayList<Item> generateItems() {

		ArrayList<Item> itemsToSpawn = new ArrayList<>();

		MeleeWeapon w;
		LockSword w2 = new LockSword();

		switch (Dungeon.depth) {
			case 5:case 6: default:
				w = (MeleeWeapon) Generator.random(Generator.wepTiers[1]);
				itemsToSpawn.add( Generator.random(Generator.misTiers[1]).quantity(2).identify(false) );
				itemsToSpawn.add( new LeatherArmor().identify(false) );

				if(!Badges.isUnlocked(Badges.Badge.ANCITY_THREE)){
					if(Random.Int(1)<1){
						//50%
						w2.lvl = Random.Int(0, 301);
						itemsToSpawn.add(w2.identify(false));
					}
				}else if(Random.Int(10)<1 ) {
					//10%
					w2.lvl = Random.Int(0, 301);
					itemsToSpawn.add(w2.identify(false));
				}

				break;

			case 11:case 12:
				w = (MeleeWeapon) Generator.random(Generator.wepTiers[2]);
				itemsToSpawn.add( Generator.random(Generator.misTiers[2]).quantity(2).identify(false) );
				itemsToSpawn.add( new MailArmor().identify(false) );

				if(!Badges.isUnlocked(Badges.Badge.ANCITY_THREE)){
					if(Random.Int(1)<1){
						//50%
						w2.lvl = Random.Int(100, 301);
						itemsToSpawn.add(w2.identify(false));
					}
				}else if(Random.Int(200)<15) {
					//7.5%
					w2 = new LockSword();
					w2.lvl = Random.Int(100, 301);
					itemsToSpawn.add(w2.identify(false));
				}


				break;

			case 16:case 19:
				w = (MeleeWeapon) Generator.random(Generator.wepTiers[3]);
				itemsToSpawn.add( Generator.random(Generator.misTiers[3]).quantity(2).identify(false) );
				if(Random.Int(10) == 0){
					itemsToSpawn.add( new LeatherArmor().identify(false) );
				} else {
					itemsToSpawn.add( new ScaleArmor().identify(false) );
				}

				if(Badges.isUnlocked(Badges.Badge.ANCITY_THREE)){
					w2.lvl = Random.Int(300, 501);
					itemsToSpawn.add(w2.identify(false));
				}else {
					w2 = new LockSword();
					w2.lvl = Random.Int(200, 501);
					itemsToSpawn.add( w2.identify(false) );
				}
				break;



			case 20: case 21:case 25:
				w = (MeleeWeapon) Generator.random(Generator.wepTiers[4]);
				itemsToSpawn.add( Generator.random(Generator.misTiers[4]).quantity(2).identify(false) );
				if(Random.Int(10) == 0){
					itemsToSpawn.add( new LamellarArmor().identify(false) );
				} else {
					itemsToSpawn.add( new PlateArmor().identify(false) );
				}
				itemsToSpawn.add( new Torch() );
				itemsToSpawn.add( new Torch() );
				itemsToSpawn.add( new Torch() );

				break;
		}
		w.enchant(null);
		w.cursed = false;
		w.level(0);
		w.identify(false);
		itemsToSpawn.add(w);

		itemsToSpawn.add( TippedDart.randomTipped(2) );

		if(!Statistics.bossRushMode){
			itemsToSpawn.add( new Alchemize().quantity(Random.IntRange(2, 3)));
		}

		if(Statistics.bossRushMode || Statistics.RandMode){
			if(Random.Int(10)<=3){
				itemsToSpawn.add( new ScrollOfGolems());
			}
		}

		if(Dungeon.isChallenged(Challenges.AQUAPHOBIA)){
			itemsToSpawn.add(new PotionOfNoWater());
			itemsToSpawn.add(new PotionOfNoWater());
		}

		if(RegularLevel.holiday == RegularLevel.WestHoliday.EASTER|| RegularLevel.holiday == RegularLevel.WestHoliday.XMAS){
			itemsToSpawn.add(new EasterEgg());
		}


		Bag bag = ChooseBag(Dungeon.hero.belongings);
		if (bag != null) {
			itemsToSpawn.add(bag);
		}

		itemsToSpawn.add( new PotionOfHealing() );
		itemsToSpawn.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
		itemsToSpawn.add( Generator.randomUsingDefaults( Generator.Category.POTION ) );
		itemsToSpawn.add(new BottledMarigoldWine());
		itemsToSpawn.add( new AlcoholMixture() );    // 酒精合剂

		if(Dungeon.isChallenged(DHXD)){
				itemsToSpawn.add(new OilPotion());
		} else if(lanterfireactive) {
			if(Challenges.activeChallenges() > 6){
				itemsToSpawn.add(new OilPotion());
				itemsToSpawn.add(new OilPotion());
			} else {
				itemsToSpawn.add(new OilPotion());
			}
		}

		//小恶魔奖励
		if(Statistics.dwarfKill){
			itemsToSpawn.add( new CurseInfusion() );

			Item brew;
			switch (Random.Int(6)){
				default:
				case 1: brew = new WaterSoul();   break;
				case 2: brew = new BlizzardBrew(); break;
				case 3: brew = new CausticBrew();    break;
				case 4: brew = new InfernalBrew();   break;
				case 5: brew = new ShockingBrew();   break;
			}

			itemsToSpawn.add( brew );

			Item w21;
			switch (Random.Int(5)){
				default:
				case 0: w21 = new ScrollOfSirensSong(); break;
				case 1: w21 = new ScrollOfChallenge(); break;
				case 2: w21 = new ScrollOfMetamorphosis(); break;
				case 3: w21 = new ScrollOfAntiMagic();    break;
				case 4: w21 = new ScrollOfPsionicBlast();   break;
			}
			itemsToSpawn.add( w21 );

			Ankh ankhPlus = new Ankh();
			ankhPlus.blessed = true;
			itemsToSpawn.add( ankhPlus );
		}

		itemsToSpawn.add( new ScrollOfIdentify() );
		itemsToSpawn.add( new ScrollOfRemoveCurse() );
		itemsToSpawn.add( new ScrollOfMagicMapping() );

		for (int i=0; i < 2; i++)
			itemsToSpawn.add( Random.Int(2) == 0 ?
					Generator.randomUsingDefaults( Generator.Category.POTION ) :
					Generator.randomUsingDefaults( Generator.Category.SCROLL ) );


		itemsToSpawn.add( new SmallRation() );
		itemsToSpawn.add( new SmallRation() );

		PaswordBadges.loadGlobal();
		List<PaswordBadges.Badge> passwordbadges = PaswordBadges.filtered( true );

		if(passwordbadges.contains(PaswordBadges.Badge.RESET_DAY)) {
			if (Random.Int(4) == 0) {
				itemsToSpawn.add(new SakaFishSketon());
			}
		}

		if(passwordbadges.contains(PaswordBadges.Badge.DOG_TOUCH)) {
			if (Random.Int(4) == 0) {
				itemsToSpawn.add(new DogStick());
			}
		}

		switch (Random.Int(4)){
			case 0:
				itemsToSpawn.add( new Bomb() );
				break;
			case 1:
			case 2:
				itemsToSpawn.add( new Bomb.DoubleBomb() );
				break;
			case 3:
				itemsToSpawn.add( new Honeypot() );
				break;
		}

		if(!Statistics.bossRushMode){
			itemsToSpawn.add( new Ankh() );
		}

		itemsToSpawn.add( new StoneOfAugmentation() );

		TimekeepersHourglass hourglass = Dungeon.hero.belongings.getItem(TimekeepersHourglass.class);
		if (hourglass != null && hourglass.isIdentified() && !hourglass.cursed){
			int bags = 0;
			//creates the given float percent of the remaining bags to be dropped.
			//this way players who get the hourglass late can still max it, usually.
			switch (Dungeon.depth) {
				case 6:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.20f ); break;
				case 11:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.25f ); break;
				case 16:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.50f ); break;
				case 20: case 21:
					bags = (int)Math.ceil(( 5-hourglass.sandBags) * 0.80f ); break;
			}

			for(int i = 1; i <= bags; i++){
				itemsToSpawn.add( new TimekeepersHourglass.sandBag());
				hourglass.sandBags ++;
			}
		}

		Item rare;
		switch (Random.Int(10)){
			case 0:
				rare = Generator.random( Generator.Category.WAND );
				rare.level( 0 );
				break;
			case 1:
				rare = Generator.random(Generator.Category.RING);
				rare.level( 0 );
				break;
			case 2:
				rare = Generator.random( Generator.Category.ARTIFACT );
				break;
			default:
				rare = new Stylus();
		}
		rare.cursed = false;
		rare.cursedKnown = true;
		itemsToSpawn.add( rare );
		// 求救信号套组
		if (!Statistics.SOSisAlreadySpawn && Random.Float() < 0.3f){
			itemsToSpawn.add(new DistressSignalNesting());
			Statistics.SOSisAlreadySpawn = true;
		}

		//hard limit is 63 items + 1 shopkeeper, as shops can't be bigger than 8x8=64 internally
		if (itemsToSpawn.size() > 63) {
			throw new RuntimeException("Shop attempted to carry more than 63 items!");
		}

		//use a new generator here to prevent items in shop stock affecting levelgen RNG (e.g. sandbags)
		//we can use a random long for the seed as it will be the same long every time
		Random.pushGenerator(Random.Long());
		Random.shuffle(itemsToSpawn);
		Random.popGenerator();

		return itemsToSpawn;
	}

	protected static Bag ChooseBag(Belongings pack){
		if(Dungeon.isDLC(Conducts.Conduct.DEV)) return null;
		//generate a hashmap of all valid bags.
		HashMap<Bag, Integer> bags = new HashMap<>();
		if (!Dungeon.LimitedDrops.VELVET_POUCH.dropped()) bags.put(new VelvetPouch(), 1);
		if (!Dungeon.LimitedDrops.SCROLL_HOLDER.dropped()) bags.put(new ScrollHolder(), 0);
		if (!Dungeon.LimitedDrops.POTION_BANDOLIER.dropped()) bags.put(new PotionBandolier(), 0);
		if (!Dungeon.LimitedDrops.MAGICAL_HOLSTER.dropped()) bags.put(new MagicalHolster(), 0);

		if (bags.isEmpty()) return null;

		//count up items in the main bag
		for (Item item : pack.backpack.items) {
			for (Bag bag : bags.keySet()){
				if (bag.canHold(item)){
					bags.put(bag, bags.get(bag)+1);
				}
			}
		}

		//find which bag will result in most inventory savings, drop that.
		Bag bestBag = null;
		for (Bag bag : bags.keySet()){
			if (bestBag == null){
				bestBag = bag;
			} else if (bags.get(bag) > bags.get(bestBag)){
				bestBag = bag;
			}
		}

		if (bestBag instanceof VelvetPouch){
			Dungeon.LimitedDrops.VELVET_POUCH.drop();
		} else if (bestBag instanceof ScrollHolder){
			Dungeon.LimitedDrops.SCROLL_HOLDER.drop();
		} else if (bestBag instanceof PotionBandolier){
			Dungeon.LimitedDrops.POTION_BANDOLIER.drop();
		} else if (bestBag instanceof MagicalHolster){
			Dungeon.LimitedDrops.MAGICAL_HOLSTER.drop();
		}

		return bestBag;

	}

	public static class RebirthArrayTilemap extends CustomTilemap {

		{
			texture = Assets.Environment.REBIRTH_ARRAY;
			tileW = tileH = 3;
		}

		final int TEX_WIDTH = 48;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 0, TEX_WIDTH), 3);
			return v;
		}

	}

}