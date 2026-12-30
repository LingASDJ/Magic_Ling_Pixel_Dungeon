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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.ElementalStrike;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.CustomWeapon;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.GameAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Explosion;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfArcana;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfFuror;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Annoying;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Dazzling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Displacing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Exhausting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Explosive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Fragile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Friendly;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Polarized;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Sacrificial;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Wayward;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blooming;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Chilling;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Corrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crushing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.ExplosionX;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.HaloBlazing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Kinetic;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Lucky;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Shocking;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.TimeReset;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Unstable;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Vampiric;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ImperialExorcism;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.KingSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SDBSword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.spdtomlpd.DenorScythe;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

abstract public class Weapon extends KindOfWeapon {
	// 一个暂时没有用处的开关属性
	public boolean isShining=false;
	// 辉耀增辉（镀金铁锤）
	public int gildCount = 0;
	public int gildDamageBonus = 0;
	public float gildAccBonus = 0f;
	public int gildStrReduction = 0;
	public ArrayList<Enchantment> gildEnchantments = new ArrayList<>();
	public Fragile gildCrystalCurse = null;
	// 命中率倍率
	public float    ACC = 1f;	// Accuracy modifier
	// 攻击间隔倍率
	public float	DLY	= 1f;	// Speed modifier
	// 攻击距离
	public int      RCH = 1;    // Reach modifier (only applies to melee hits)

	@Override
	public float speedFactor( Char owner ) {

		// 吃力值,表示力量需求超出力量属性多少点,只对玩家生效
		int encumbrance = 0;
		if (owner instanceof Hero) {
			encumbrance = STRReq() - ((Hero)owner).STR();
		}
		// 攻击间隔修正系数(来自武器强化)
		float DLY = augment.delayFactor(this.DLY);
		// 狂怒戒指攻速倍率
		DLY /= RingOfFuror.attackSpeedMultiplier(owner);
		// 武器吃力负重惩罚,攻击间隔变为1.2^吃力值倍
		return (encumbrance > 0 ? (float)(DLY * Math.pow( 1.2, encumbrance )) : DLY);
	}

    public enum Augment {
		// 攻速特化强化
		SPEED   (0.7f, 2/3f),
		// 伤害特化强化
		DAMAGE  (1.5f, 5/3f),
		// 无强化
		NONE	(1.0f, 1f);

		private float damageFactor;
		private float delayFactor;

		Augment(float dmg, float dly){
			damageFactor = dmg;
			delayFactor = dly;
		}

		public int damageFactor(int dmg){
			return Math.round(dmg * damageFactor);
		}

		public float delayFactor(float dly){
			return dly * delayFactor;
		}
	}
	
	public Augment augment = Augment.NONE;
	
	private static final int USES_TO_ID = 20;
	private float usesLeftToID = USES_TO_ID;
	private float availableUsesToID = USES_TO_ID/2f;
	
	public Enchantment enchantment;
	public boolean enchantHardened = false;
	public boolean curseInfusionBonus = false;
	public boolean masteryPotionBonus = false;
	/// 御前除魔转移后，整把魔剑被收进宿主武器体内（参考破损纹章），特效随剑走
	private ImperialExorcism imperialBlade;

	public boolean hasImperialBlade(){
		return imperialBlade != null;
	}

	public ImperialExorcism imperialBlade(){
		return imperialBlade;
	}

	public void embedImperialBlade( ImperialExorcism blade ){
		imperialBlade = blade;
	}

	public ImperialExorcism removeImperialBlade(){
		ImperialExorcism blade = imperialBlade;
		imperialBlade = null;
		return blade;
	}

	/// 取下/转移：参考破损纹章，宿主武器可以把体内的剑体取回背包，再转移到别的武器
	public static final String AC_DETACH_IMPERIAL = "DETACH_IMPERIAL";

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (hasImperialBlade()) actions.add( AC_DETACH_IMPERIAL );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );

		if (action.equals( AC_DETACH_IMPERIAL ) && imperialBlade != null){
			ImperialExorcism blade = removeImperialBlade();
			GLog.i( Messages.get(Weapon.class, "imperial_detached") );
			hero.sprite.operate( hero.pos );
			if (!blade.collect()) {
				Dungeon.level.drop( blade, hero.pos );
			}
			updateQuickslot();
		}
	}
	
	@Override
	public int proc( Char attacker, Char defender, int damage ) {

		// 御前除魔：目标处于冻伤或冻结状态时获得 +1~3(+lv) 伤害修正
		damage += ImperialExorcism.coldBonusDamage(this, defender);
		
		damage = procEnchantmentOnly(attacker, defender, damage);

		// 御前除魔嵌入宿主后，剑上携带的附魔与宿主自身附魔同时生效
		if (imperialBlade != null
			&& imperialBlade.enchantment != null
			&& attacker.buff(MagicImmune.class) == null) {
			damage = imperialBlade.enchantment.proc(this, attacker, defender, damage);
		}
		
		if (!levelKnown && attacker == hero) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					if (usesLeftToID > -1){
						GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
					}
					usesLeftToID = -1;
				} else {
					identify();
					GLog.p(Messages.get(Weapon.class, "identify"));
					Badges.validateItemLevelAquired(this);
				}
			}
		}

		return damage;
	}

	// 本次攻击无视目标护甲的点数(绝对值，0 表示不无视)，默认 0
	public int armorIgnore( Char enemy, Char.DamageType type ) {
		return 0;
	}

	@Override
	public String info() {
		String info = super.info();
		if (hasImperialBlade()) {
			info += "\n\n" + Messages.get(Weapon.class, "imperial_attached", buffedLvl());
			if (Dungeon.hero != null) {
				if (Dungeon.hero.subClass == HeroSubClass.ARCANE_SWORD_SAINT) {
					info += "\n\n" + Messages.get(Weapon.class, "imperial_attached_arcane");
				} else if (Dungeon.hero.subClass == HeroSubClass.OVERLIMIT_MAGIC_WARRIOR) {
					info += "\n\n" + Messages.get(Weapon.class, "imperial_attached_overlimit");
				}
			}
			if (imperialBlade.enchantment != null) {
				info += "\n" + Messages.get(Weapon.class, "imperial_enchanted", imperialBlade.enchantment.name());
			}
		}

		if (gildCount > 0 || gildDamageBonus > 0 || gildAccBonus > 0f || gildStrReduction > 0
				|| (gildEnchantments != null && !gildEnchantments.isEmpty()) || gildCrystalCurse != null) {
			info += "\n\n" + Messages.get(Weapon.class, "gild_header", gildCount);
			if (gildDamageBonus > 0) {
				info += "\n" + Messages.get(Weapon.class, "gild_damage", gildDamageBonus);
			}
			if (gildAccBonus > 0f) {
				info += "\n" + Messages.get(Weapon.class, "gild_accuracy", String.format(java.util.Locale.ROOT, "%.1f", gildAccBonus));
			}
			if (gildStrReduction > 0) {
				info += "\n" + Messages.get(Weapon.class, "gild_strength", gildStrReduction);
			}
			if (gildEnchantments != null) {
				for (Enchantment ench : gildEnchantments) {
					if (ench != null) {
						info += "\n" + Messages.get(Weapon.class, "gild_enchant", ench.name());
					}
				}
			}
			if (gildCrystalCurse != null) {
				info += "\n" + Messages.get(Weapon.class, "gild_crystal_curse");
			}
		}

		return info;
	}

	/**
	 * 只执行武器附魔，不执行具体武器重写的 proc 特效。
	 */
	public int procEnchantmentOnly(Char attacker, Char defender, int damage) {
		if (enchantment != null && attacker.buff(MagicImmune.class) == null) {
			damage = enchantment.proc(this, attacker, defender, damage);
		}
		// 辉耀额外附魔（不影响已有附魔、可共存）
		if (gildEnchantments != null && attacker.buff(MagicImmune.class) == null) {
			for (Enchantment ench : gildEnchantments) {
				if (ench != null) {
					damage = ench.proc(this, attacker, defender, damage);
				}
			}
		}
		// 镀金铁锤诅咒：晶化诅咒
		if (gildCrystalCurse != null && attacker.buff(MagicImmune.class) == null) {
			damage = gildCrystalCurse.proc(this, attacker, defender, damage);
		}

		return damage;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!levelKnown && isEquipped(hero) && availableUsesToID <= USES_TO_ID/2f) {
			//gains enough uses to ID over 0.5 levels
			availableUsesToID = Math.min(USES_TO_ID/2f, availableUsesToID + levelPercent * USES_TO_ID);
		}
	}
	
	private static final String USES_LEFT_TO_ID = "uses_left_to_id";
	private static final String AVAILABLE_USES  = "available_uses";
	private static final String ENCHANTMENT	    = "enchantment";
	private static final String ENCHANT_HARDENED = "enchant_hardened";
	private static final String CURSE_INFUSION_BONUS = "curse_infusion_bonus";
	private static final String MASTERY_POTION_BONUS = "mastery_potion_bonus";
	private static final String AUGMENT	        = "augment";
	private static final String IMPERIAL_BLADE = "imperial_blade";
	// 旧版只存了一个布尔标记，读档时迁移成一把真实的魔剑
	private static final String IMPERIAL_LEGACY = "imperial_legacy";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( ENCHANTMENT, enchantment );
		bundle.put( ENCHANT_HARDENED, enchantHardened );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( MASTERY_POTION_BONUS, masteryPotionBonus );
		bundle.put( AUGMENT, augment );
		bundle.put( IMPERIAL_BLADE, imperialBlade );
		bundle.put("is_shining",isShining);
		bundle.put("gild_count", gildCount);
		bundle.put("gild_damage", gildDamageBonus);
		bundle.put("gild_acc", gildAccBonus);
		bundle.put("gild_str", gildStrReduction);
		bundle.put("gild_enchantments", gildEnchantments);
		bundle.put("gild_crystal_curse", gildCrystalCurse);
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		usesLeftToID = bundle.getFloat( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getFloat( AVAILABLE_USES );
		enchantment = (Enchantment)bundle.get( ENCHANTMENT );
		enchantHardened = bundle.getBoolean( ENCHANT_HARDENED );
		curseInfusionBonus = bundle.getBoolean( CURSE_INFUSION_BONUS );
		masteryPotionBonus = bundle.getBoolean( MASTERY_POTION_BONUS );
		if (bundle.contains( IMPERIAL_BLADE )) {
			imperialBlade = (ImperialExorcism)bundle.get( IMPERIAL_BLADE );
		} else if (bundle.getBoolean( IMPERIAL_LEGACY )) {
			// 旧档迁移：此前只存了一个布尔标记，补一把 0 级魔剑
			imperialBlade = new ImperialExorcism();
		}

		augment = bundle.getEnum(AUGMENT, Augment.class);
		if (bundle.contains("is_shining")){
			isShining=bundle.getBoolean("is_shining");
		}
		gildCount = bundle.getInt("gild_count");
		gildDamageBonus = bundle.getInt("gild_damage");
		gildAccBonus = bundle.getFloat("gild_acc");
		gildStrReduction = bundle.getInt("gild_str");
		gildEnchantments = new ArrayList<>();
		if (bundle.contains("gild_enchantments")) {
			for (Bundlable b : bundle.getCollection("gild_enchantments")) {
				if (b instanceof Enchantment) {
					gildEnchantments.add((Enchantment) b);
				}
			}
		}
		if (bundle.contains("gild_crystal_curse")) {
			gildCrystalCurse = (Fragile) bundle.get("gild_crystal_curse");
		}
	}
	
	@Override
	public void reset() {
		super.reset();
		usesLeftToID = USES_TO_ID;
		availableUsesToID = USES_TO_ID/2f;
	}

	@Override
	public boolean collect(Bag container) {
		if(super.collect(container)){
			if (hero != null && hero.isAlive() && isIdentified() && enchantment != null){
				Catalog.setSeen(enchantment.getClass());
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public Item identify(boolean byHero) {
		if (enchantment != null && byHero && hero != null && hero.isAlive()){
			Catalog.setSeen(enchantment.getClass());
		}
		return super.identify(byHero);
	}

	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}
	
	@Override
	public float accuracyFactor(Char owner, Char target) {
		// 吃力值
		int encumbrance = 0;
		if( owner instanceof Hero ){
			encumbrance = STRReq() - ((Hero)owner).STR();
		}

		// 武器本身的命中值
		float ACC = this.ACC + gildAccBonus;

		// 妄为诅咒
		if (owner.buff(Wayward.WaywardBuff.class) != null && enchantment instanceof Wayward){
			ACC /= 5;
		}

		// 若吃力值大于0则将返回的命中值除以（1.5^吃力值），否则直接返回命中值
		return encumbrance > 0 ? (float)(ACC / Math.pow( 1.5, encumbrance )) : ACC;
	}
	
	@Override
	public float delayFactor( Char owner ) {
		return baseDelay(owner) * (1f/speedMultiplier(owner));
	}

	protected float baseDelay( Char owner ){
		float delay = augment.delayFactor(this.DLY);
		if (owner instanceof Hero) {
			int encumbrance = STRReq() - ((Hero)owner).STR();
			if (encumbrance > 0){
				delay *= Math.pow( 1.2, encumbrance );
			}
		}

		return delay;
	}

	protected float speedMultiplier(Char owner ){
		float multi = RingOfFuror.attackSpeedMultiplier(owner);

		if (owner.buff(Scimitar.SwordDance.class) != null){
			multi += 0.6f;
		}

		return multi;
	}

	protected boolean isBrawlerUnarmed(Char owner) {
		return owner instanceof Hero
				&& RingOfForce.fightingUnarmed((Hero) owner);
	}

	@Override
	public int reachFactor(Char owner) {
		boolean unarmed = isBrawlerUnarmed(owner);

		int reach = unarmed ? 1 : RCH;

		if (!unarmed && this instanceof SDBSword) {
			return 2;
		}

		if (!unarmed && Dungeon.branch == 1 && Dungeon.depth == 31) {
			reach = 1;
		}

		if (unarmed && !RingOfForce.unarmedGetsWeaponEnchantment((Hero) owner)) {
			return reach;
		}

		// 德诺尔的镰刀特判
		if (!unarmed && this instanceof DenorScythe){
			if (owner.buff(DenorScythe.ExtendedReach.class) != null){
				reach+=((DenorScythe)this).extraReach;
			}
		}
		if (hasEnchant(Projecting.class, owner)) {
			if (this instanceof CustomWeapon) {
				return reach + 1;
			}
			int bonus = 0;
			if (enchantment instanceof Projecting) {
				bonus += Math.round(enchantment.procChanceMultiplier(owner));
			}
			if (imperialBlade != null && imperialBlade.enchantment instanceof Projecting) {
				bonus += Math.round(imperialBlade.enchantment.procChanceMultiplier(owner));
			}
			if (gildEnchantments != null) {
				for (Enchantment ench : gildEnchantments) {
					if (ench instanceof Projecting) {
						bonus += Math.round(ench.procChanceMultiplier(owner));
					}
				}
			}
			return reach + bonus;
		}
		return reach;
	}

	public int STRReq(){
		return Math.max(0, STRReq(level()) - gildStrReduction);
	}

	public abstract int STRReq(int lvl);

	protected static int STRReq(int tier, int lvl){
		lvl = Math.max(0, lvl);

		//strength req decreases at +1,+3,+6,+10,etc.
		return (8 + tier * 2) - (int)(Math.sqrt(8 * lvl + 1) - 1)/2;
	}

	@Override
	public int level() {
		int level = super.level();
		if (curseInfusionBonus) level += 1 + level/6;
		return level;
	}
	
	@Override
	public Item upgrade() {
		return upgrade(false);
	}
	
	public Item upgrade(boolean enchant ) {

		// 辉耀：升级消除额外附魔，并返还对应的增辉次数
		if (gildEnchantments != null && !gildEnchantments.isEmpty()) {
			gildCount = Math.max(0, gildCount - gildEnchantments.size());
			gildEnchantments.clear();
		}

		if (enchant){
			if (enchantment == null){
				enchant(Enchantment.random());
			}
		} else if (enchantment != null) {
			//chance to lose harden buff is 10/20/40/80/100% when upgrading from +6/7/8/9/10
			if (enchantHardened){
				if (level() >= 6 && Random.Float(10) < Math.pow(2, level()-6)){
					enchantHardened = false;
				}

			//chance to remove curse is a static 33%
			} else if (hasCurseEnchant()) {
				if (Random.Int(3) == 0) enchant(null);

			//otherwise chance to lose enchant is 10/20/40/80/100% when upgrading from +4/5/6/7/8
			} else if (level() >= 4 && Random.Float(10) < Math.pow(2, level()-4)){
				enchant(null);
			}
		}
		
		cursed = false;

		return super.upgrade();
	}
	
	@Override
	public String name() {
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.name( super.name() ) : super.name();
	}
	
	@Override
	public Item random() {
		rollLevelAndEffects();
		GameAPI.CodeCallback_OnItemCreation( this );
		return this;
	}

	protected void rollLevelAndEffects(){
		//+0: 75% (3/4)
		//+1: 20% (4/20)
		//+2: 5%  (1/20)
		int n = 0;
		if (Random.Int(4) == 0) {
			n++;
			if (Random.Int(5) == 0) {
				n++;
			}
		}
		level(n);

		//we use a separate RNG here so that variance due to things like parchment scrap
		//does not affect levelgen
		Random.pushGenerator(Random.Long());

		//30% chance to be cursed
		//10% chance to be enchanted
		float effectRoll = Random.Float();
		if (effectRoll < 0.3f * ParchmentScrap.curseChanceMultiplier()) {
			enchant(Enchantment.randomCurse());
			cursed = true;
		} else if (effectRoll >= 1f - (0.1f * ParchmentScrap.enchantChanceMultiplier())){
			enchant();
		}

		Random.popGenerator();
	}
	
	public Weapon enchant( Enchantment ench ) {
		if (ench == null || !ench.curse()) curseInfusionBonus = false;
		enchantment = ench;
		updateQuickslot();
		if (ench != null && isIdentified() && hero != null
				&& hero.isAlive() && hero.belongings.contains(this)){
			Catalog.setSeen(ench.getClass());
		}
		return this;
	}

	public Weapon enchant() {

		Class<? extends Enchantment> oldEnchantment = enchantment != null ? enchantment.getClass() : null;
		Enchantment ench = Enchantment.random( oldEnchantment );

		return enchant( ench );
	}

	public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
		if (owner == null || owner.buff(MagicImmune.class) != null) {return false;}
		if (enchantment != null && enchantment.getClass() == type) {return true;}
		if (gildEnchantments != null) {
			for (Enchantment ench : gildEnchantments) {
				if (ench != null && ench.getClass() == type) return true;
			}
		}
		return imperialBlade != null && imperialBlade.enchantment != null && imperialBlade.enchantment.getClass() == type;
	}
	
	//these are not used to process specific enchant effects, so magic immune doesn't affect them
	public boolean hasGoodEnchant(){
		return enchantment != null && !enchantment.curse();
	}

	public boolean hasCurseEnchant(){
		return enchantment != null && enchantment.curse();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return enchantment != null && (cursedKnown || !enchantment.curse()) ? enchantment.glowing() : null;
	}

	public static abstract class Enchantment implements Bundlable {

		public static void comboProc(Enchantment enchantment, Armor.Glyph glyph, Char attacker, Char defender, int damage) {

			//giant explosion
			if (enchantment instanceof ExplosionX && glyph instanceof Explosion) {
				for (int ec : PathFinder.NEIGHBOURS8) {
					new Explosion().explode(ec, attacker);
				}
			}
		}


		public static final Class<?>[] common = new Class<?>[]{
				Blazing.class, Chilling.class, Kinetic.class, Shocking.class};

		public static final Class<?>[] uncommon = new Class<?>[]{
				Blocking.class, Blooming.class, Elastic.class,
				Lucky.class, Projecting.class, Unstable.class,
				HaloBlazing.class};

		public static final Class<?>[] rare = new Class<?>[]{
				Corrupting.class, Grim.class, Vampiric.class,
				Crushing.class, TimeReset.class,

		};

		public static final float[] typeChances = new float[]{
				50, //12.5% each
				40, //6.67% each
				10  //3.33% each
		};

		public static final Class<?>[] curses = new Class<?>[]{
				Annoying.class, Displacing.class, Dazzling.class, Explosive.class,
				Sacrificial.class, Wayward.class, Polarized.class, Friendly.class,
				Fragile.class, Exhausting.class
		};
		
			
		public abstract int proc( Weapon weapon, Char attacker, Char defender, int damage );

		public float procChanceMultiplier( Char attacker ){
			return genericProcChanceMultiplier( attacker );
		}

		public static float genericProcChanceMultiplier( Char attacker ){
			float multi = RingOfArcana.enchantPowerMultiplier(attacker);

			if (attacker.buff(KingSword.RunicSlashTracker.class) != null){
				multi += attacker.buff(KingSword.RunicSlashTracker.class).boost;
				attacker.buff(KingSword.RunicSlashTracker.class).detach();
			}

			if (attacker.buff(ElementalStrike.DirectedPowerTracker.class) != null){
				multi += attacker.buff(ElementalStrike.DirectedPowerTracker.class).enchBoost;
				attacker.buff(ElementalStrike.DirectedPowerTracker.class).detach();
			}

			if (attacker.buff(Talent.SpiritBladesTracker.class) != null
					&& ((Hero)attacker).pointsInTalent(Talent.SPIRIT_BLADES) == 4){
				multi += 0.1f;
			}
			if (attacker.buff(Talent.StrikingWaveTracker.class) != null
					&& ((Hero)attacker).pointsInTalent(Talent.STRIKING_WAVE) == 4){
				multi += 0.2f;
			}

			return multi;
		}

		public String name() {
			if (!curse())
				return name( Messages.get(this, "enchant"));
			else
				return name( Messages.get(Item.class, "curse"));
		}

		public String name( String weaponName ) {
			return Messages.get(this, "name", weaponName);
		}

		public String desc() {
			return Messages.get(this, "desc");
		}

		public boolean curse() {
			return false;
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
		}
		
		public abstract ItemSprite.Glowing glowing();
		
		@SuppressWarnings("unchecked")
		public static Enchantment random( Class<? extends Enchantment> ... toIgnore ) {
			switch(Random.chances(typeChances)){
				case 0: default:
					return randomCommon( toIgnore );
				case 1:
					return randomUncommon( toIgnore );
				case 2:
					return randomRare( toIgnore );
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomCommon( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(common));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomUncommon( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(uncommon));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}
		
		@SuppressWarnings("unchecked")
		public static Enchantment randomRare( Class<? extends Enchantment> ... toIgnore ) {
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(rare));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}

		@SuppressWarnings("unchecked")
		public static Enchantment randomCurse( Class<? extends Enchantment> ... toIgnore ){
			ArrayList<Class<?>> enchants = new ArrayList<>(Arrays.asList(curses));
			enchants.removeAll(Arrays.asList(toIgnore));
			if (enchants.isEmpty()) {
				return random();
			} else {
				return (Enchantment) Reflection.newInstance(Random.element(enchants));
			}
		}

	}
	@Override
	public int buffedLvl() {
		int lvl = super.buffedLvl();

		Hero hero = Dungeon.hero;

		boolean equipped =
				hero != null
						&& (hero.belongings.weapon() == this
						|| hero.belongings.secondWep() == this);

		if (equipped
				&& hero.subClass == HeroSubClass.BERSERKER) {
			Berserk berserk = hero.buff(Berserk.class);

			if (berserk != null) {
				lvl += berserk.equipmentBuffedLvl();
			}
		}

		return lvl;
	}
}
