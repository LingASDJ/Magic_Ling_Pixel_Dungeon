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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.PaswordBadges;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RandomBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.NaturesPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpectralBlades;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.ElementalBlast;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WarpBeacon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.SmokeBomb;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Endure;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.HeroicLeap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior.Shockwave;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.MagicPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.spellsoword.TenThousandFrosts;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.spellsoword.DimensionalRift;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.spellsoword.DemonicWill;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.AttributeViewer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.BuffGenerator;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.CustomPlayer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.CustomWeapon;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.DebugBossWorld;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.LevelTeleporter;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.MobPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.SpawnArmor;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.SpawnArtifact;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.SpawnMisc;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.SpawnMissile;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.SpawnRingOrWand;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.SpawnWeapon;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TerrainPlacer;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TrapPlacer;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.HerbBag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.PropBag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.books.bookslist.TestBooks;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.WaterSoul;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Prop;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.BlessingNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DevItem.CrystalLing;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.SakaFishSketon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.SmallLightHeader;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfFlameCursed;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfGolems;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ImperialExorcism;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MagicFlyBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingSpike;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

import java.util.List;

public enum HeroClass {
/**
 *  <h3>各初始职业的转职选项（以枚举类表示）</h3>
 * **/
	// 战士 - 蕾零安洁：狂战领主、角斗之王
	WARRIOR( HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR ),
	// 法师 - 茉莉伊洛：敕灵天女、噬魂少女、战斗巫女
	MAGE( HeroSubClass.BATTLEMAGE, HeroSubClass.WARLOCK, HeroSubClass.OLDBATTLEMAGE),
	// 刺客 - 极影铃虹：皇家刺客、风行之子、幽冥猎手
	ROGUE( HeroSubClass.ASSASSIN, HeroSubClass.FREERUNNER,HeroSubClass.PHANTOM_HUNTER ),
	// 猎手 - 颐莲梅錵：远灵之主、自然仙子
	HUNTRESS( HeroSubClass.SNIPER, HeroSubClass.WARDEN ),
	// 决斗 - 艾诺琳娜：乾坤宗师、武道宗师
	DUELIST( HeroSubClass.CHAMPION, HeroSubClass.MONK ),
	// 魔剑 - 法尔塔娅：奥法剑圣、超魔武装
	SPELLSWORD( HeroSubClass.ARCANE_SWORD_SAINT, HeroSubClass.OVERLIMIT_MAGIC_WARRIOR);

	private HeroSubClass[] subClasses;
	// 可变参数构造方法
	HeroClass( HeroSubClass...subClasses ) {
		this.subClasses = subClasses;
	}

	// 似乎是死代码
	public String[] perks() {
		switch (this) {
			case WARRIOR: default:
				return new String[]{
						Messages.get(HeroClass.class, "warrior_perk1"),
						Messages.get(HeroClass.class, "warrior_perk2"),
						Messages.get(HeroClass.class, "warrior_perk3"),
						Messages.get(HeroClass.class, "warrior_perk4"),
						Messages.get(HeroClass.class, "warrior_perk5"),
				};
			case MAGE:
				return new String[]{
						Messages.get(HeroClass.class, "mage_perk1"),
						Messages.get(HeroClass.class, "mage_perk2"),
						Messages.get(HeroClass.class, "mage_perk3"),
						Messages.get(HeroClass.class, "mage_perk4"),
						Messages.get(HeroClass.class, "mage_perk5"),
				};
			case ROGUE:
				return new String[]{
						Messages.get(HeroClass.class, "rogue_perk1"),
						Messages.get(HeroClass.class, "rogue_perk2"),
						Messages.get(HeroClass.class, "rogue_perk3"),
						Messages.get(HeroClass.class, "rogue_perk4"),
						Messages.get(HeroClass.class, "rogue_perk5"),
				};
			case HUNTRESS:
				return new String[]{
						Messages.get(HeroClass.class, "huntress_perk1"),
						Messages.get(HeroClass.class, "huntress_perk2"),
						Messages.get(HeroClass.class, "huntress_perk3"),
						Messages.get(HeroClass.class, "huntress_perk4"),
						Messages.get(HeroClass.class, "huntress_perk5"),
			 	};
		}
	}

	// 徽章相关->
	private static class BadgeMigrateEntry {
		public final PaswordBadges.Badge oldBadge;
		public final Badges.Badge targetBadge;
		public final Runnable unlockAction;

		public BadgeMigrateEntry(PaswordBadges.Badge oldBadge, Badges.Badge targetBadge, Runnable unlockAction) {
			this.oldBadge = oldBadge;
			this.targetBadge = targetBadge;
			this.unlockAction = unlockAction;
		}
	}

	private static final BadgeMigrateEntry[] MIGRATE_LIST = {
			new BadgeMigrateEntry(PaswordBadges.Badge.FIREGIRL, Badges.Badge.KILL_FIREGIRL, Badges::KILL_FIREGIRL),
			new BadgeMigrateEntry(PaswordBadges.Badge.DRAWF_HEAD, Badges.Badge.KILL_DWMASTER, Badges::KILL_DWMASTER),
			new BadgeMigrateEntry(PaswordBadges.Badge.SPICEALBOSS, Badges.Badge.KILL_SPBOSS, Badges::KILL_YOGZOT),
			new BadgeMigrateEntry(PaswordBadges.Badge.SAKA_DIED, Badges.Badge.SAKAFISH, Badges::KILLSAKA),
			new BadgeMigrateEntry(PaswordBadges.Badge.BRCLER, Badges.Badge.BOSSRUSH, Badges::BOSSRUSH),
			new BadgeMigrateEntry(PaswordBadges.Badge.SKY_XEAD, Badges.Badge.SKY_DEAD, Badges::SKY_DEAD),
			new BadgeMigrateEntry(PaswordBadges.Badge.GODD_MAKE, Badges.Badge.GOOD_MAKER, Badges::validateGOODMAKE),
			new BadgeMigrateEntry(PaswordBadges.Badge.EXSG, Badges.Badge.EXSG_WIN, Badges::EXSG),
			new BadgeMigrateEntry(PaswordBadges.Badge.BIG_X, Badges.Badge.RLPT_WIN, Badges::BIGX),
			new BadgeMigrateEntry(PaswordBadges.Badge.SWORDDREAM, Badges.Badge.WAR_RIP, Badges::SWORDDRAGON),
			new BadgeMigrateEntry(PaswordBadges.Badge.HELLORWORLD, Badges.Badge.ALONECITY, Badges::NightOrHell),
			new BadgeMigrateEntry(PaswordBadges.Badge.KILL_DWG, Badges.Badge.KILL_DWG, Badges::KILLDWG),
			new BadgeMigrateEntry(PaswordBadges.Badge.KILL_FISHBOSS, Badges.Badge.KILL_FISHKING, Badges::KILL_FISH),
	};

	public static void migrateOldPaswordBadges() {
		for (BadgeMigrateEntry entry : MIGRATE_LIST) {
			if (PaswordBadges.isUnlocked(entry.oldBadge) && !Badges.isUnlocked(entry.targetBadge)) {
				entry.unlockAction.run();
				GLog.p("Migrate badge: " + entry.oldBadge.name() + " → " + entry.targetBadge.name());
			}
		}
	}
	// <-徽章相关

	public void initHero( Hero hero ) {

		// 徽章相关——包括对局内有影响的成就->
		PaswordBadges.loadGlobal();
		List<PaswordBadges.Badge> passwordbadges = PaswordBadges.filtered(true);

		if (!Dungeon.isDLC(Conducts.Conduct.SEED)) {

			if (Dungeon.isChallenged(Challenges.AQUAPHOBIA)) {
				new WaterSoul().quantity(4).identify().collect();
			}

			if (Badges.isUnlocked(Badges.Badge.NYZ_SHOP)) {
				Dungeon.gold += 320;
				Buff.affect(hero, RandomBuff.class).set((5), 1);
			}

			//Buff.affect(hero, ScaryDamageBuff.class).set((50),1);

			if (Badges.isUnlocked(Badges.Badge.EXSG_WIN)) {
				Dungeon.gold += 400;
				if (!Dungeon.isDLC(Conducts.Conduct.DEV)) {
					new IceCyanBlueSquareCoin().quantity(3).identify().collect();
				}
			}
		}
		// <-徽章相关——包括对局内有影响的成就


		// 英雄创建相关：
		// 初始化英雄职业
		hero.heroClass = this;

		// 根据英雄职业注入天赋
		Talent.initClassTalents(hero);

		// 发放初始物品:
		// 衣服
		Item i = new ClothArmor().identify();
		// 挑战不禁用则发衣服
		if (!Challenges.isItemBlocked(i)) hero.belongings.armor = (ClothArmor)i;

		// 吃的
		i = new Food();
		// 挑战不禁用则发吃的
		if (!Challenges.isItemBlocked(i)) i.collect();
		new VelvetPouch().collect();
		Dungeon.LimitedDrops.VELVET_POUCH.drop();

		// 水袋
		Waterskin waterskin = new Waterskin();
		waterskin.collect();

		// 食物袋
		new HerbBag().quantity(1).identify().collect();
		// 鉴定：鉴定卷轴
		new ScrollOfIdentify().identify();

		// TODO 可能是徽章进度载入
		migrateOldPaswordBadges();

		// 开发者模式相关
		 if (Dungeon.isDLC(Conducts.Conduct.DEV)){
//		if (true){
			new PropBag().quantity(1).identify().collect();

			new ScrollOfGolems().collect();

			new Amulet().collect();

			new PotionBandolier().collect();
			Dungeon.LimitedDrops.POTION_BANDOLIER.dropped();
			new ScrollHolder().collect();
			Dungeon.LimitedDrops.SCROLL_HOLDER.dropped();
			new MagicalHolster().collect();
			Dungeon.LimitedDrops.MAGICAL_HOLSTER.dropped();
			new BlessingNecklace().quantity(1).identify()	.collect();
			Dungeon.LimitedDrops.BLESSING_NECKLACE.dropped();

			new SpawnMisc().quantity(1).identify().collect();
			new LevelTeleporter().quantity(1).identify().collect();
			new SakaFishSketon().quantity(1).identify().collect();
			new SmallLightHeader().quantity(100).identify().collect();
			new SpawnWeapon().quantity(1).identify().collect();
			new SpawnArmor().quantity(1).identify().collect();
			new SpawnArtifact().quantity(1).identify().collect();
			new SpawnRingOrWand().quantity(1).identify().collect();
			new SpawnMissile().quantity(1).identify().collect();
			new CustomPlayer().quantity(1).identify().collect();
			new AttributeViewer().quantity(1).identify().collect();
			new TrapPlacer().quantity(1).identify().collect();
			new BuffGenerator().quantity(1).identify().collect();

			CustomWeapon customWeapon = new CustomWeapon();
			customWeapon.adjustStatus();
			customWeapon.identify().collect();

			new CrystalLing().quantity(1).identify().collect();
			new TerrainPlacer().quantity(1).identify().collect();
			new DebugBossWorld().quantity(1).identify().collect();

			new MobPlacer().quantity(1).identify().collect();
			new Pickaxe().quantity(1).identify().collect();
			new PotionOfMindVision().quantity(50).identify().collect();
			new PotionOfHealing().quantity(50).identify().collect();
			new PotionOfLiquidFlame().quantity(50).identify().collect();
			new ScrollOfMagicMapping().quantity(100).identify().collect();
			new ScrollOfUpgrade().quantity(100).identify().collect();

			new TestBooks().quantity(1).identify().collect();

			new ScrollOfFlameCursed().quantity(50).identify().collect();

			Dungeon.gold = 600000000;
			hero.STR = 30;
			hero.lvl = 30;
			hero.HP= hero.HT = 325114514;
			hero.exp=-1;
			if(DeviceCompat.isMidTest() || DeviceCompat.isMDP() || DeviceCompat.isDesktop_Dev()){
				//SPDSettings.iceTestCoin(20260000);
			}
		}

		// 困难模式相关（藏品模式）
		if(Dungeon.isDLC(Conducts.Conduct.HARD)){
			// 发一个藏品袋及随机一个A、B藏品
			new PropBag().quantity(1).identify().collect();
			Prop.randomPropA(0,false).collect();
			Prop.randomPropB(0,false).collect();
		}

		// 初始化一个对应的英雄实体
		switch (this) {
			case WARRIOR:
				initWarrior( hero );
				break;

			case MAGE:
				initMage( hero );
				break;

			case ROGUE:
				initRogue( hero );
				break;

			case HUNTRESS:
				initHuntress( hero );
				break;

			case DUELIST:
				initDuelist( hero );
				break;

			case SPELLSWORD:
				initSpellsword( hero );
				break;
		}
	}

	public Badges.Badge masteryBadge() {
		switch (this) {
			case WARRIOR:
				return Badges.Badge.MASTERY_WARRIOR;
			case MAGE:
				return Badges.Badge.MASTERY_MAGE;
			case ROGUE:
				return Badges.Badge.MASTERY_ROGUE;
			case HUNTRESS:
				return Badges.Badge.MASTERY_HUNTRESS;
		}
		return null;
	}

	// 各个职业的初始化操作
	private static void initWarrior( Hero hero ) {
		(hero.belongings.weapon = new WornShortsword()).identify();
		ThrowingStone stones = new ThrowingStone();
		stones.quantity(3).collect();
		Dungeon.quickslot.setSlot(0, stones);
		new PotionOfHealing().quantity(1).identify().collect();
		if (hero.belongings.armor != null){
			hero.belongings.armor.affixSeal(new BrokenSeal());
			Catalog.setSeen(BrokenSeal.class); //as it's not added to the inventory
		}

		new PotionOfHealing().identify();
		new ScrollOfRage().identify();
	}

	private static void initMage( Hero hero ) {
		MagesStaff staff;

		staff = new MagesStaff(new WandOfMagicMissile());
		staff.upgrade();
		(hero.belongings.weapon = staff).identify().level(1);
		hero.belongings.weapon.activate(hero);

		Dungeon.quickslot.setSlot(0, staff);

		new ScrollOfUpgrade().identify();
		new PotionOfLiquidFlame().quantity(1).identify().collect();
	}

	private static void initRogue( Hero hero ) {
		(hero.belongings.weapon = new Dagger()).identify();

		CloakOfShadows cloak = new CloakOfShadows();
		(hero.belongings.artifact = cloak).identify();
		hero.belongings.artifact.activate( hero );

		ThrowingKnife knives = new ThrowingKnife();
		knives.quantity(3).collect();

		Dungeon.quickslot.setSlot(0, cloak);
		Dungeon.quickslot.setSlot(1, knives);

		new ScrollOfMagicMapping().identify();

		new PotionOfInvisibility().quantity(1).identify().collect();
	}

	private static void initHuntress( Hero hero ) {

		(hero.belongings.weapon = new Gloves()).identify();
		SpiritBow bow = new SpiritBow();
		bow.identify().collect();

		Dungeon.quickslot.setSlot(0, bow);

		new PotionOfMindVision().quantity(1).identify().collect();

		new ScrollOfLullaby().identify();
	}

	private static void initDuelist( Hero hero ) {

		(hero.belongings.weapon = new Rapier()).identify();
		hero.belongings.weapon.activate(hero);

		ThrowingSpike spikes = new ThrowingSpike();
		spikes.quantity(2).collect();

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.quickslot.setSlot(1, spikes);

		new PotionOfStrength().identify();
		new ScrollOfMirrorImage().quantity(1).identify().collect();
	}

	private static void initSpellsword( Hero hero ) {
		// 赋予职业初始武器
		(hero.belongings.weapon = new ImperialExorcism()).identify();
		MagicFlyBlade magicFlyBlade = new MagicFlyBlade();
		magicFlyBlade.quantity(1).collect();

		Dungeon.quickslot.setSlot(0, hero.belongings.weapon);
		Dungeon.quickslot.setSlot(1, magicFlyBlade);

		// 赋予魔力
		Buff.affect(hero, MagicPower.class).set(20f,20f);

		// 开局“已鉴定”的物品只解锁图鉴，不放入背包
		new PotionOfFrost().identify();
		new ScrollOfRecharging().identify();
		new ScrollOfIdentify().identify();
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public String desc(){
		return Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return Messages.get(HeroClass.class, name()+"_desc_short");
	}

	public HeroSubClass[] subClasses() {
		return subClasses;
	}

	// 盔甲技能
	public ArmorAbility[] armorAbilities(){
		switch (this) {
			case WARRIOR: default:
				return new ArmorAbility[]{new HeroicLeap(), new Shockwave(), new Endure()};
			case MAGE:
				return new ArmorAbility[]{new ElementalBlast(), new WildMagic(), new WarpBeacon()};
			case ROGUE:
				return new ArmorAbility[]{new SmokeBomb(), new DeathMark(), new ShadowClone()};
			case HUNTRESS:
				return new ArmorAbility[]{new SpectralBlades(), new NaturesPower(), new SpiritHawk()};
			case DUELIST:
				return new ArmorAbility[]{new Challenge(), new ElementalStrike(), new Feint()};
			case SPELLSWORD:
				return new ArmorAbility[]{new TenThousandFrosts(), new DimensionalRift(), new DemonicWill()};
		}
	}

	public String spritesheet() {
		switch (this) {
			case WARRIOR: default:
				return Assets.Sprites.WARRIOR;
			case MAGE:
				return Assets.Sprites.MAGE;
			case ROGUE:
				return Assets.Sprites.ROGUE;
			case HUNTRESS:
				return Assets.Sprites.HUNTRESS;
			case DUELIST:
				return Assets.Sprites.DUELIST;
			case SPELLSWORD:
				return Assets.Sprites.SPELLSWORD;
		}
	}

	// 角色解锁相关
	public boolean isUnlocked(){
		//always unlock on debug builds
		if(this == SPELLSWORD && !(DeviceCompat.isDesktop_Dev())){
			return false;
		}

		if (DeviceCompat.isDebug()) return true;

		switch (this){
			case WARRIOR: default:
				return true;
			case MAGE:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_MAGE);
			case ROGUE:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_ROGUE);
			case HUNTRESS:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_HUNTRESS);
			case SPELLSWORD:
				return Badges.isUnlocked(Badges.Badge.UNLOCK_SPELLSWORD);
		}
	}
	
	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get(HeroClass.class, name()+"_unlock");
	}

	public String GetSkinAssest(){
		switch (this) {
			case MAGE:
				return Assets.Sprites.AVATARS_MAGE;
			case ROGUE:
				return Assets.Sprites.AVATARS_ROGUE;
			case HUNTRESS:
				return Assets.Sprites.AVATARS_HUNTRESS;
			case DUELIST:
				return Assets.Sprites.AVATARS_DUELIST;
			case SPELLSWORD:
				return Assets.Sprites.AVATARS_SPELLSWORD;
			case WARRIOR: default:
				return Assets.Sprites.AVATARS_WARRIOR;
		}
	}

	private static boolean onlyMode = false;

	public void SetSkin(int skinIndex){
		boolean isSkinUnlock = false;
		Image img = new Image(this.GetSkinAssest());
		int skinCount = img.texture.width/64;

		// 注册的特殊皮肤可能超出图集宽度，循环上限需包含它们
		int maxIndex = skinCount;
		for (int registered : HeroSkins.registeredSkins(this)) {
			if (registered >= maxIndex) maxIndex = registered + 1;
		}

		if(skinIndex==0){
			isSkinUnlock = true;
		}else {
			while ( skinIndex < maxIndex ) {
				switch (this) {
					case WARRIOR:
					default:
						isSkinUnlock = SPDSettings.isItemUnlock("avatars_warrior_" + skinIndex);
						break;
					case MAGE:
						isSkinUnlock = SPDSettings.isItemUnlock("avatars_mage_" + skinIndex);
						break;
					case ROGUE:
						isSkinUnlock = SPDSettings.isItemUnlock("avatars_rogue_" + skinIndex);
						break;
					case HUNTRESS:
						isSkinUnlock = SPDSettings.isItemUnlock("avatars_huntress_" + skinIndex);
						break;
					case DUELIST:
						isSkinUnlock = SPDSettings.isItemUnlock("avatars_duelist_" + skinIndex);
						break;
					case SPELLSWORD:
						isSkinUnlock = SPDSettings.isItemUnlock("avatars_spellsword_" + skinIndex);
							break;
				}
				if(!isSkinUnlock){
					skinIndex++;
				}else {
					break;
				}
			}
		}

		if(!isSkinUnlock){
			skinIndex=0;
			if(!onlyMode){
				ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(HeroClass.class,"switch_skin2")));
				onlyMode = true;
			}
		}


		SPDSettings.setHeroSkin(this.ordinal(),skinIndex);
	}

	public int GetSkin(){
		return SPDSettings.getHeroSkin(this.ordinal());
	}
}
