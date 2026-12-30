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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.GameAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.props.Monocular;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;


//长末优化 手电 2024-2-24
abstract public class MissileWeapon extends Weapon {

	{
		stackable = true;
		levelKnown = true;

		bones = true;

		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	protected boolean sticky = true;

	public static final float MAX_DURABILITY = 100;
	protected float durability = MAX_DURABILITY;
	protected float baseUses = 10;

	public boolean holster;

	//used to reduce durability from the source weapon stack, rather than the one being thrown.
	protected MissileWeapon parent;

	public int tier;

	@Override
	public boolean isSimilar(Item item) {
		if (item instanceof MissileWeapon && item.getClass() == getClass()) {
			MissileWeapon mitem = (MissileWeapon) item;
			Enchantment en = mitem.getEnchantment();
			//诅咒状态不同不能视为同组，避免拾取时把诅咒/非诅咒投掷物静默合并
			if (en != null && enchantment != null) {
				return level == item.level() && cursed == item.cursed && enchantment.getClass() == en.getClass();
			} else if (en != null || enchantment != null) {
				return false;
			} else {
				return level() == item.level() && cursed == item.cursed;
			}
		}
		return super.isSimilar(item);
	}

	@Override
	public boolean quickslotSimilar(Item item) {
		//快捷栏占位符回填只看种类：带等级/附魔的投掷武器用完后，拾取同类武器也应自动回填快捷栏
		return item instanceof MissileWeapon && item.getClass() == getClass();
	}

	public Enchantment getEnchantment() {
		return enchantment;
	}

	@Override
	public int min() {
		if (Dungeon.hero != null) {
			return Math.max(0, min(buffedLvl() + RingOfSharpshooting.levelDamageBonus(Dungeon.hero))) + gildDamageBonus;
		} else {
			return Math.max(0, min(buffedLvl())) + gildDamageBonus;
		}
	}

	@Override
	public int min(int lvl) {
		return 2 * tier +                      //base
				(tier == 1 ? lvl : 2 * lvl);      //level scaling
	}

	@Override
	public int max() {
		if (Dungeon.hero != null) {
			return Math.max(0, max(buffedLvl() + RingOfSharpshooting.levelDamageBonus(Dungeon.hero))) + gildDamageBonus;
		} else {
			return Math.max(0, max(buffedLvl())) + gildDamageBonus;
		}
	}

	@Override
	public int max(int lvl) {
		return 5 * tier +                      //base
				(tier == 1 ? 2 * lvl : tier * lvl); //level scaling
	}


	public int STRReq(int lvl) {
		return STRReq(tier, lvl) - 1; //1 less str than normal for their tier
	}

	//use the parent item if this has been thrown from a parent
	public int buffedLvl() {
		if (parent != null) {
			return parent.buffedLvl();
		} else {
			return super.buffedLvl();
		}
	}

	@Override
	public Item upgrade(boolean enchant) {
		if (bundleRestoring) {
			//读档时调用父类方法，只加等级，不做合并/补耐久
			return super.upgrade(enchant);
		}

		//走的还是 Weapon 那套掉附魔/解诅咒逻辑
		Item result = super.upgrade(enchant);
		//升级补满整组耐久
		durability = MAX_DURABILITY;

		if (Dungeon.hero != null && Dungeon.hero.belongings != null) {
			Bag backpack = Dungeon.hero.belongings.backpack;
			Item similar = Dungeon.hero.belongings.getSimilar(this);
			if (similar != null && backpack.contains(this)) {
				detachAll(backpack);
				result = similar.merge(this);
			}
		}

		updateQuickslot();
		return result;
	}

	/*
	@Override
	//FIXME some logic here assumes the items are in the player's inventory. Might need to adjust
	public Item upgrade() {
		if (!bundleRestoring) {
			durability = MAX_DURABILITY;
			if (quantity > 1) {
				MissileWeapon upgraded = (MissileWeapon) split(1);
				upgraded.parent = null;

				upgraded = (MissileWeapon) upgraded.upgrade();


				//try to put the upgraded into inventory, if it didn't already merge
				if (upgraded.quantity() == 1 && !upgraded.collect()) {
					Dungeon.level.drop(upgraded, Dungeon.hero.pos);
				}
				updateQuickslot();
				return upgraded;
			} else {
				super.upgrade();

				Item similar = Dungeon.hero.belongings.getSimilar(this);
				if (similar != null) {
					detach(Dungeon.hero.belongings.backpack);
					Item result = similar.merge(this);
					updateQuickslot();
					return result;
				}
				updateQuickslot();
				return this;
			}

		} else {
			return super.upgrade();


		}
	}
	 */


	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_EQUIP);
		return actions;
	}

	@Override
	public boolean collect(Bag container) {
		if (container instanceof MagicalHolster) holster = true;
		return super.collect(container);
	}

	@Override
	public int throwPos(Hero user, int dst) {

		boolean projecting = hasEnchant(Projecting.class, user);
		if (!projecting && Random.Int(3) < user.pointsInTalent(Talent.SHARED_ENCHANTMENT)) {
			if (this instanceof Dart && ((Dart) this).crossbowHasEnchant(Dungeon.hero)) {
				//do nothing
			} else {
				SpiritBow bow = Dungeon.hero.belongings.getItem(SpiritBow.class);
				if (bow != null && bow.hasEnchant(Projecting.class, user)) {
					projecting = true;
				}
			}
		}

		if (projecting
				&& (Dungeon.level.passable[dst] || Dungeon.level.avoid[dst] || Actor.findChar(dst) != null)
				&& Dungeon.level.distance(user.pos, dst) <= Math.round(4 * Enchantment.genericProcChanceMultiplier(user))) {
			return dst;
		} else {
			return super.throwPos(user, dst);
		}
	}

	public float monocularAccBonus = 1.0f;
	public int distanceAccBonus = 0;

	@Override
	public float accuracyFactor(Char owner, Char target) {
		float accFactor = super.accuracyFactor(owner, target);

		// 原有动量加成
		if (owner instanceof Hero && owner.buff(Momentum.class) != null && owner.buff(Momentum.class).freerunning()) {
			accFactor *= 1f + 0.2f * ((Hero) owner).pointsInTalent(Talent.PROJECTILE_MOMENTUM);
		}

		accFactor *= adjacentAccFactor(owner, target);

		float distanceAccMultiplier = 1.0f + (0.1f * distanceAccBonus);
		accFactor *= monocularAccBonus * distanceAccMultiplier;

		return accFactor;
	}

	protected float adjacentAccFactor(Char owner, Char target) {
		if (Dungeon.level.adjacent(owner.pos, target.pos)) {
			if (owner instanceof Hero) {
				return (0.4f + 0.3f * ((Hero) owner).pointsInTalent(Talent.POINT_BLANK));
			} else {
				return 0.5f;
			}
		} else {
			return 1.5f;
		}
	}

	@Override
	public void doThrow(Hero hero) {
		parent = null; //reset parent before throwing, just incase
		super.doThrow(hero);
	}

	@Override
	protected void onThrow(int cell) {
		Char enemy = Actor.findChar(cell);
		if (enemy == null || enemy == curUser) {
			parent = null;

			//metamorphed seer shot logic
			if (curUser.hasTalent(Talent.SEER_SHOT)
					&& curUser.heroClass != HeroClass.HUNTRESS
					&& curUser.buff(Talent.SeerShotCooldown.class) == null) {
				if (Actor.findChar(cell) == null) {
					RevealedArea a = Buff.affect(curUser, RevealedArea.class, 5 * curUser.pointsInTalent(Talent.SEER_SHOT));
					a.depth = Dungeon.depth;
					a.pos = cell;
					Buff.affect(
							curUser,
							Talent.SeerShotCooldown.class,
							Talent.SeerShotCooldown.duration(curUser)
					);
				}
			}

			super.onThrow(cell);
		} else {
			if (!curUser.shoot(enemy, this)) {
				rangedMiss(cell);
			} else {

				rangedHit(enemy, cell);

			}
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker == Dungeon.hero && Random.Int(3) < Dungeon.hero.pointsInTalent(Talent.SHARED_ENCHANTMENT)) {
			if (this instanceof Dart && ((Dart) this).crossbowHasEnchant(Dungeon.hero)) {
				//do nothing
			} else {
				SpiritBow bow = Dungeon.hero.belongings.getItem(SpiritBow.class);
				if (bow != null && bow.enchantment != null && Dungeon.hero.buff(MagicImmune.class) == null) {
					damage = bow.enchantment.proc(this, attacker, defender, damage);
				}
			}
		}

		return super.proc(attacker, defender, damage);
	}

	@Override
	protected void rollLevelAndEffects(){
		//飞镖等不可升级的投掷武器保持白板：不参与等级/诅咒/附魔随机
		if (!isUpgradable()) return;

		// n取值：0/1/2/3
		// Random.Int(k) 返回 [0,k-1]整数，等于0为roll成功
		// 20%概率进入分支，进入后依次独立roll两次，每成功一次n+1
		int n = 0;
		if (Random.Int(5) == 0) {
			n++;
			if (Random.Int(7) == 0) {
				n++;
			}
			if (Random.Int(9) == 0) {
				n++;
			}
		}
		level(n);

		// 独立RNG，附魔/诅咒随机不影响等级roll结果
		Random.pushGenerator(Random.Long());

		/**
		 * 调整附魔 / 诅咒概率（无羊皮纸倍率 = 1 时）：
		 * - 诅咒：15%
		 * - 正向附魔：7%
		 * - 白板：78%
		 * 诅咒优先判定，诅咒与正向附魔互斥；等级随机与附魔随机使用独立 RNG，互不干扰。
		 * 等级概率不变：+0=80.00%，+1≈15.24%，+2≈4.44%，+3≈0.32%
		 */
		float effectRoll = Random.Float();
		if (effectRoll < 0.15f * ParchmentScrap.curseChanceMultiplier()) {
			enchant(Enchantment.randomCurse());
			cursed = true;
			//投掷武器视为已鉴定（isIdentified恒为true），被诅咒应立即显示，
			//避免“无诅咒显示但伤害/命中异常”的隐蔽诅咒问题
			cursedKnown = true;
		} else if (effectRoll >= 1f - (0.07f * ParchmentScrap.enchantChanceMultiplier())){
			enchant();
		}

		// 剩余情况：白板，无诅咒无附魔
		Random.popGenerator();
	}


	@Override
	public Item random() {
		rollLevelAndEffects();
		MissileWeapon item = this;
		if (!stackable) {
			GameAPI.CodeCallback_OnItemCreation(item);
			return item;
		}

		//2: 66.67% (2/3)
		//3: 26.67% (4/15)
		//4: 6.67%  (1/15)
		quantity = 2;
		if (Random.Int(3) == 0) {
			quantity++;
			if (Random.Int(5) == 0) {
				quantity++;
			}
		}


		GameAPI.CodeCallback_OnItemCreation(item);
		return item;
	}

	public String status() {
		//show quantity even when it is 1
		return Integer.toString(quantity);
	}

	@Override
	public float castDelay(Char user, int dst) {
		return delayFactor(user);
	}

	protected void rangedHit(Char enemy, int cell) {
		// 没骨倒钩（被其他职业获得）：投掷武器命中后有概率立刻召回
		if (enemy != null && curUser instanceof Hero) {
			Hero hero = (Hero) curUser;
			int points = hero.pointsInTalent(Talent.BONELESS_BARB);
			if (points > 0 && hero.heroClass != HeroClass.SPELLSWORD
					&& Random.Float() < 0.05f * points) {
				if (collect()) {
					return;
				}
			}
		}
		decrementDurability();
		if (durability > 0) {
			//attempt to stick the missile weapon to the enemy, just drop it if we can't.
			if (sticky && enemy != null && enemy.isAlive() && enemy.alignment != Char.Alignment.ALLY) {
				PinCushion p = Buff.affect(enemy, PinCushion.class);
				if (p.target == enemy) {
					p.stick(this);
					return;
				}
			}
			Dungeon.level.drop(this, cell).sprite.drop();
		}
	}

	protected void rangedMiss(int cell) {
		parent = null;
		super.onThrow(cell);
	}

	public float durabilityLeft() {
		return durability;
	}

	public void repair(float amount) {
		durability += amount;
		durability = Math.min(durability, MAX_DURABILITY);
	}

	public float durabilityPerUse() {
		//classes that override durabilityPerUse can turn rounding off, to do their own rounding after more logic
		return durabilityPerUse(true);
	}

	protected final float durabilityPerUse(boolean rounded) {
		float usages = baseUses * (float) (Math.pow(1.5f, level()));

		//+50%/75% durability
		if (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.DURABLE_PROJECTILES)) {
			usages *= 1.25f + (0.25f * Dungeon.hero.pointsInTalent(Talent.DURABLE_PROJECTILES));
		}
		if (holster) {
			usages *= MagicalHolster.HOLSTER_DURABILITY_FACTOR;
		}

		if (Dungeon.hero != null) usages *= RingOfSharpshooting.durabilityMultiplier(Dungeon.hero);

		//at 100 uses, items just last forever.
		if (usages >= 100f) return 0;

		if (rounded) {
			usages = Math.round(usages);
			//add a tiny amount to account for rounding error for calculations like 1/3
			return (MAX_DURABILITY / usages) + 0.001f;
		} else {
			//rounding can be disabled for classes that override durability per use
			return MAX_DURABILITY / usages;
		}
	}

	protected void decrementDurability() {
		//if this weapon was thrown from a source stack, degrade that stack.
		//unless a weapon is about to break, then break the one being thrown
		if (parent != null) {
			if (parent.durability <= parent.durabilityPerUse()) {
				durability = 0;
				parent.durability = MAX_DURABILITY;
			} else {
				parent.durability -= parent.durabilityPerUse();
				if (parent.durability > 0 && parent.durability <= parent.durabilityPerUse()) {
					if (level() <= 0) GLog.w(Messages.get(this, "about_to_break"));
					else GLog.n(Messages.get(this, "about_to_break"));
				}
			}
			parent = null;
		} else {
			durability -= durabilityPerUse();
			if (durability > 0 && durability <= durabilityPerUse()) {
				if (level() <= 0) GLog.w(Messages.get(this, "about_to_break"));
				else GLog.n(Messages.get(this, "about_to_break"));
			}
		}
	}

	@Override
	public int damageRoll(Char owner) {
		int damage = augment.damageFactor(super.damageRoll(owner));

		if (owner instanceof Hero) {
			int exStr = ((Hero) owner).STR() - STRReq();
			if (exStr > 0) {
				damage += Hero.heroDamageIntRange(0, exStr);
			}
			if (owner.buff(Momentum.class) != null && owner.buff(Momentum.class).freerunning()) {
				damage = Math.round(damage * (1f + 0.15f * ((Hero) owner).pointsInTalent(Talent.PROJECTILE_MOMENTUM)));
			}

			if (((Hero) owner).belongings.getItem(Monocular.class) != null) {
				Char enemy = ((Hero) owner).enemy();
				if (enemy != null) {
					int distance = owner.distance(enemy);
					int bonusDmg = 0;
					while (distance > 1) {
						bonusDmg += Random.Int(1, 4);
						distance -= 1;
					}
					damage += bonusDmg;
				}
			}
		}


		return damage;
	}

	@Override
	public void reset() {
		super.reset();
		durability = MAX_DURABILITY;
	}

	@Override
	public Item merge(Item other) {
		super.merge(other);
		if (isSimilar(other)) {
			durability += ((MissileWeapon) other).durability;
			durability -= MAX_DURABILITY;
			while (durability <= 0) {
				quantity -= 1;
				durability += MAX_DURABILITY;
			}
		}
		return this;
	}

	@Override
	public Item split(int amount) {
		bundleRestoring = true;
		Item split = super.split(amount);
		bundleRestoring = false;

		//unless the thrown weapon will break, split off a max durability item and
		//have it reduce the durability of the main stack. Cleaner to the player this way
		if (split != null) {
			MissileWeapon m = (MissileWeapon) split;
			m.durability = MAX_DURABILITY;
			m.parent = this;
		}

		return split;
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		parent = null;
		return super.doPickUp(hero, pos);
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String info() {

		String info = super.info();

		info += "\n\n" + Messages.get(MissileWeapon.class, "stats",
				tier,
				Math.round(augment.damageFactor(min())),
				Math.round(augment.damageFactor(max())),
				STRReq());

		if (Dungeon.hero != null) {
			if (STRReq() > Dungeon.hero.STR()) {
				info += " " + Messages.get(Weapon.class, "too_heavy");
			} else if (Dungeon.hero.STR() > STRReq()) {
				info += " " + Messages.get(Weapon.class, "excess_str", Dungeon.hero.STR() - STRReq());
			}
		}

		if (enchantment != null && (cursedKnown || !enchantment.curse())) {
			info += "\n\n" + Messages.get(Weapon.class, "enchanted", enchantment.name());
			info += " " + Messages.get(enchantment, "desc");
		}

		if (cursed && isEquipped(Dungeon.hero)) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed_worn");
		} else if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown) {
			info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
		}

		info += "\n\n" + Messages.get(this, "distance");

		info += "\n\n" + Messages.get(this, "durability");

		if (durabilityPerUse() > 0) {
			info += " " + Messages.get(this, "uses_left",
					(int) Math.ceil(durability / durabilityPerUse()),
					(int) Math.ceil(MAX_DURABILITY / durabilityPerUse()));
		} else {
			info += " " + Messages.get(this, "unlimited_uses");
		}


		return info;
	}

	@Override
	public int value() {
		return 6 * tier * quantity * (level() + 1);
	}

	public int iceCoinValue() {
		return (6 * tier * quantity * (level() + 1)) / 2;
	}

	private static final String DURABILITY = "durability";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(DURABILITY, durability);
	}

	private static boolean bundleRestoring = false;

	@Override
	public void restoreFromBundle(Bundle bundle) {
		bundleRestoring = true;
		super.restoreFromBundle(bundle);
		bundleRestoring = false;
		durability = bundle.getFloat(DURABILITY);
	}

	public static class PlaceHolder extends MissileWeapon {

		{
			image = ItemSpriteSheet.MISSILE_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			return item instanceof MissileWeapon;
		}

		@Override
		public String info() {
			return "";
		}
	}
}