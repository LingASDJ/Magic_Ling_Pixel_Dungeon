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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.MagicPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MageHand;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.thanks.CelestialBrush;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

public enum Talent {

	//Warrior T1
	HEARTY_MEAL(0), VETERANS_INTUITION(1), PROVOKED_ANGER(2), IRON_WILL(3),
	//T1 EX
	LIGHT_ATTACK(160),
	//Warrior T2
	IRON_STOMACH(4), LIQUID_WILLPOWER(5), RUNIC_TRANSFERENCE(6), LETHAL_MOMENTUM(7), IMPROVISED_PROJECTILES(8),
	//Warrior T3
	HOLD_FAST(9, 3), BLOODLINE_BOON(177, 3),
	//Berserker T3
	ENDLESS_RAGE(11, 3), FURIOUS_RETALIATION(12, 3), RAMPAGE_ARMOR(13, 3),  STRONGMAN(10, 3),
	//Gladiator T3
	CLEAVE(14, 3), LETHAL_DEFENSE(15, 3),FINAL_STRIKE(16, 3),COMBO_PREMEDITATION(178, 3),
	//Heroic Leap T4
	BODY_SLAM(17, 4), IMPACT_WAVE(18, 4), DOUBLE_JUMP(19, 4),
	//Shockwave T4
	EXPANDING_WAVE(20, 4), STRIKING_WAVE(21, 4), SHOCK_FORCE(22, 4),
	//Endure T4
	SUSTAINED_RETRIBUTION(23, 4), SHRUG_IT_OFF(24, 4), EVEN_THE_ODDS(25, 4),

	//Mage T1
	EMPOWERING_MEAL(32), SCHOLARS_INTUITION(33), TESTED_HYPOTHESIS(34), BACKUP_BARRIER(35),
	//Mage T2
	ENERGIZING_MEAL(36), INSCRIBED_POWER(37), WAND_PRESERVATION(38), ARCANE_VISION(39), SHIELD_BATTERY(40),
	//Mage T3
	DESPERATE_POWER(41, 3), ALLY_WARP(42, 3),
	//Battlemage T3
	PSIONIC_STRIDE(43, 3), RECURRING_CYCLE(44, 3), DOUBLE_EXISTENCE(45, 3),PSIONIC_ACCELERATION(60,3),
	//Battlemage T3-Old
	REPOWER_ATTACK(220,3),CHARGE_MAGIC(221,3), SHIELDING_BLOCK(222,3),ARCANE_CORRECTION(223, 3),

	//Warlock T3
	SOUL_EATER(46, 3), SOUL_SIPHON(47, 3), NECROMANCERS_MINIONS(48, 3),DEMON_PLAGUE(179, 3),
	//Elemental Blast T4
	BLAST_RADIUS(49, 4), ELEMENTAL_POWER(50, 4), REACTIVE_BARRIER(51, 4),
	//Wild Magic T4
	WILD_POWER(52, 4), FIRE_EVERYTHING(53, 4), CONSERVED_MAGIC(54, 4),
	//Warp Beacon T4
	TELEFRAG(55, 4), REMOTE_BEACON(56, 4), LONGRANGE_WARP(57, 4),

	//Rogue T1
	CACHED_RATIONS(64), THIEFS_INTUITION(65), SUCKER_PUNCH(66), PROTECTIVE_SHADOWS(67),
	//Rogue T2
	MYSTICAL_MEAL(68), INSCRIBED_STEALTH(69), WIDE_SEARCH(70), SILENT_STEPS(71), ROGUES_FORESIGHT(72),
	//Rogue T3
	ENHANCED_RINGS(73, 3), LIGHT_CLOAK(74, 3),
	//Assassin T3
	ENHANCED_LETHALITY(75, 3), ASSASSINS_REACH(76, 3), BOUNTY_HUNTER(77, 3),
	//Freerunner T3
	EVASIVE_ARMOR(78, 3), PROJECTILE_MOMENTUM(79, 3), SPEEDY_STEALTH(80, 3),
	//PHANTOM_HUNTER T3
	PHANTOM_WALK(172, 3), PHANTOM_FLASH(173, 3), BLOOD_MIST(174, 3),FIEND_CHOKE(175, 3),
	//Smoke Bomb T4
	HASTY_RETREAT(81, 4), BODY_REPLACEMENT(82, 4), SHADOW_STEP(83, 4),
	//Death Mark T4
	FEAR_THE_REAPER(84, 4), DEATHLY_DURABILITY(85, 4), DOUBLE_MARK(86, 4),
	//Shadow Clone T4
	SHADOW_BLADE(87, 4), CLONED_ARMOR(88, 4), PERFECT_COPY(89, 4),

	//Huntress T1
	NATURES_BOUNTY(96), SURVIVALISTS_INTUITION(97), FOLLOWUP_STRIKE(98), NATURES_AID(99),
	//Huntress T2
	INVIGORATING_MEAL(100), LIQUID_NATURE(101), REJUVENATING_STEPS(102), HEIGHTENED_SENSES(103), DURABLE_PROJECTILES(104),
	//Huntress T3
	POINT_BLANK(105, 3), SEER_SHOT(106, 3),
	//Sniper T3
	FARSIGHT(107, 3), SHARED_ENCHANTMENT(108, 3), SHARED_UPGRADES(109, 3),
	//Warden T3
	DURABLE_TIPS(110, 3), BARKSKIN(111, 3), SHIELDING_DEW(112, 3),GROWING_SHOT(176,3),
	//Spectral Blades T4
	FAN_OF_BLADES(113, 4), PROJECTING_BLADES(114, 4), SPIRIT_BLADES(115, 4),
	//Natures Power T4
	GROWING_POWER(116, 4), NATURES_WRATH(117, 4), WILD_MOMENTUM(118, 4),
	//Spirit Hawk T4
	EAGLE_EYE(119, 4), GO_FOR_THE_EYES(120, 4), SWIFT_SPIRIT(121, 4),

	//Duelist T1
	STRENGTHENING_MEAL(128), ADVENTURERS_INTUITION(129), PATIENT_STRIKE(130), AGGRESSIVE_BARRIER(131),
	//Duelist T2
	FOCUSED_MEAL(132), LIQUID_AGILITY(133), WEAPON_RECHARGING(134), LETHAL_HASTE(135), SWIFT_EQUIP(136),
	//Duelist T3
	PRECISE_ASSAULT(137, 3), DEADLY_FOLLOWUP(138, 3),
	//Champion T3
	SECONDARY_CHARGE(139, 3), TWIN_UPGRADES(140, 3), COMBINED_LETHALITY(141, 3),
	//Monk T3
	UNENCUMBERED_SPIRIT(142, 3), MONASTIC_VIGOR(143, 3), COMBINED_ENERGY(144, 3),
	//Challenge T4
	CLOSE_THE_GAP(145, 4), INVIGORATING_VICTORY(146, 4), ELIMINATION_MATCH(147, 4),
	//Elemental Strike T4
	ELEMENTAL_REACH(148, 4), STRIKING_FORCE(149, 4), DIRECTED_POWER(150, 4),
	//Duelist A3 T4
	FEIGNED_RETREAT(151, 4), EXPOSE_WEAKNESS(152, 4), COUNTER_ABILITY(153, 4),

	//SpellSword T1
	MAGIC_COMPRESSION(192),MAGICDAMAGE_MELEE(193),ICE_LIBERATION(194),COLD_HARDY_CONSTITUTION(195),MALICIOUS_SPECULATION(196),

	//SpellSword T2
	MAGICPOWER_FOOD(197),HIGHMAGIC_ANKH(199),BLOOD_RIVER(200),SHIELD_POWER(201),
	BONELESS_BARB(198),

	//SpellSword T3（通用）
	MANA_NUTRITION(202, 3), MANA_RECYCLE(203, 3),
	//SpellSword 奥法剑圣 T3
	SWORD_MOMENTUM(204, 3), SWORD_MIND(205, 3), SWORD_WILL_ASCENSION(206, 3),
	//SpellSword 超限魔武 T3
	ENCHANTED_BODY(207, 3), MAGIC_POWER_BURST(208, 3), SPIRIT_TOUCH(209, 3),

	//SpellSword T4（三个护甲技能的天赋）
	WIDE_STORM(92, 4), BONE_CHILL(93, 4), MILLENNIUM_FROST(94, 4),
	SWIFT_RIFT(124, 4), CURVED_RIFT(125, 4), KINETIC_CHARGE(126, 4),
	DEMONIC_ENDLESS(156, 4), DEMONIC_VITALITY(157, 4), DEMONIC_WRATH(158, 4),

	//universal T4
	HEROIC_ENERGY(26, 4), //See icon() and title() for special logic for this one
	//Ratmogrify T4
	RATSISTANCE(215, 4), RATLOMACY(216, 4), RATFORCEMENTS(217, 4);

	public static class ImprovisedProjectileCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.15f, 0.2f, 0.5f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LanterCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.NONE; }
		public void tintIcon(Image icon) { icon.hardlight(0.15f, 0.2f, 0.5f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
		public String toString() { return Messages.get(this, "name"); }
		public String desc() { return Messages.get(this, "desc", dispTurns(visualcooldown())); }
	};



	public static class LethalMomentumTracker extends FlavourBuff{};
	public static class StrikingWaveTracker extends FlavourBuff{};
	public static class WandPreservationCounter extends CounterBuff{{revivePersists = true;}};
	public static class EmpoweredStrikeTracker extends FlavourBuff{
		//blast wave on-hit doesn't resolve instantly, so we delay detaching for it
		public boolean delayedDetach = false;
	};
	public static class ProtectiveShadowsTracker extends Buff {
		float barrierInc = 0.5f;

		@Override
		public boolean act() {
			//barrier every 2/1 turns, to a max of 3/5
			if (((Hero)target).hasTalent(Talent.PROTECTIVE_SHADOWS) && target.invisible > 0){
				Barrier barrier = Buff.affect(target, Barrier.class);
				if (barrier.shielding() < 1 + 2*((Hero)target).pointsInTalent(Talent.PROTECTIVE_SHADOWS)) {
					barrierInc += 0.5f * ((Hero) target).pointsInTalent(Talent.PROTECTIVE_SHADOWS);
				}
				if (barrierInc >= 1){
					barrierInc = 0;
					barrier.incShield(1);
				} else {
					barrier.incShield(0); //resets barrier decay
				}
			} else {
				detach();
			}
			spend( TICK );
			return true;
		}

		private static final String BARRIER_INC = "barrier_inc";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put( BARRIER_INC, barrierInc);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			barrierInc = bundle.getFloat( BARRIER_INC );
		}
	}
	//灵能步伐冷却实现
	public static class PsionicStrideHeroCooldown extends FlavourBuff {
		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public float iconFadePercent() {
			float cooldown = 30f - 5f *
					Dungeon.hero.pointsInTalent(PSIONIC_STRIDE);
			return GameMath.gate(0, visualcooldown() / cooldown, 1);
		}
	}

	public static class PsionicStrideHandCooldown extends PsionicStrideHeroCooldown {
	}
	//灵能步伐效果实现
	public static void onBattlemageSpellCast(Char caster) {
		Hero owner = Dungeon.hero;

		if (owner == null
				|| owner.subClass != HeroSubClass.BATTLEMAGE
				|| caster == null) {
			return;
		}

		int points = owner.pointsInTalent(PSIONIC_STRIDE);
		if (points <= 0) {
			return;
		}

		float cooldown = 30f - 5f * points;

		if (caster == owner) {
			if (owner.buff(PsionicStrideHeroCooldown.class) != null) {
				return;
			}
			Buff.affect(owner, PsionicStrideHeroCooldown.class, cooldown);
		} else if (caster instanceof MageHand) {
			if (owner.buff(PsionicStrideHandCooldown.class) != null) {
				return;
			}
			Buff.affect(owner, PsionicStrideHandCooldown.class, cooldown);
		} else {
			return;
		}

		Buff.affect(owner, Haste.class, points + 1f);

		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob instanceof MageHand) {
				Buff.affect(mob, Haste.class, points + 1f);
				break;
			}
		}
	}
	//循环往复的施法计数器
	public static class RecurringCycleCounter extends CounterBuff {
		{
			revivePersists = true;
		}
	}
	//循环往复的魔力护盾计数器
	public static void onMageHandChargeLost(int amount) {
		Hero owner = Dungeon.hero;

		if (owner == null
				|| owner.subClass != HeroSubClass.BATTLEMAGE
				|| amount <= 0) {
			return;
		}

		int points = owner.pointsInTalent(RECURRING_CYCLE);
		if (points <= 0) {
			return;
		}

		RecurringCycleCounter counter =
				Buff.affect(owner, RecurringCycleCounter.class);

		counter.countUp(amount);

		while (counter.count() >= 4f) {
			counter.countDown(4f);
			Buff.affect(owner, Recharging.class, 2f * points);
		}
	}
	//双重存在
	public static void onMageHandSpellCast(MageHand hand) {
		Hero owner = Dungeon.hero;

		if (owner == null || owner.subClass != HeroSubClass.BATTLEMAGE || hand == null) {
			return;
		}
		int doubleExistencePoints = owner.pointsInTalent(DOUBLE_EXISTENCE);

		if (doubleExistencePoints >= 1) {
			DoubleExistenceTracker tracker =
					Buff.affect(owner, DoubleExistenceTracker.class);
			// 已经准备好时不继续累计，避免储存多次免费施法
			if (!tracker.isReady()) {
				tracker.countUp(1f);
			}
		}
	}
	//双重存在buff实现
	public static class DoubleExistenceTracker extends CounterBuff {
		{
			revivePersists = true;
			type = buffType.POSITIVE;
		}

		public int threshold() {
			return 1;
		}

		public boolean isReady() {
			return count() >= threshold();
		}

		@Override
		public int icon() {
			return BuffIndicator.DOUBLE_EXISTENCE;
		}

		@Override
		public String desc() {
			if (isReady()) {
				return Messages.get(
						this,
						"desc_ready"
				);
			} else {
				return Messages.get(
						this,
						"desc_progress",
						(int) count(),
						threshold()
				);
			}
		}
	}
	//双重存在buff消耗
	public static boolean consumeDoubleExistence() {
		Hero owner = Dungeon.hero;

		if (owner == null
				|| owner.pointsInTalent(DOUBLE_EXISTENCE) <= 0) {
			return false;
		}

		DoubleExistenceTracker tracker =
				owner.buff(DoubleExistenceTracker.class);

		if (tracker == null || !tracker.isReady()) {
			return false;
		}

		tracker.detach();
		return true;
	}
	//双重存在+2效果
	public static void onMageHandCooldownStarted(float cooldown) {
		Hero hero = Dungeon.hero;

		if (hero == null
				|| cooldown <= 0f
				|| hero.pointsInTalent(DOUBLE_EXISTENCE) < 2) {
			return;
		}

		float wandCharge = 0.15f * cooldown;
		restoreChargesToCarriedWands(hero, wandCharge);

		int shield = Math.round(3f * cooldown);
		Buff.affect(hero, Barrier.class).incShield(shield);
	}
	private static void restoreChargesToCarriedWands(Hero hero, float amount) {
		ArrayList<Wand> restored = new ArrayList<>();

		// 背包和普通法杖装备位
		for (Wand wand : hero.belongings.getAllItems(Wand.class)) {
			restoreWandChargeOnce(restored, wand, amount);
		}

		// 主手、副手以及背包中的老魔杖
		for (MagesStaff staff : hero.belongings.getAllItems(MagesStaff.class)) {
			if (staff.wand != null) {
				restoreWandChargeOnce(restored, staff.wand, amount);
			}
		}
	}

	private static void restoreWandChargeOnce(
			ArrayList<Wand> restored,
			Wand wand,
			float amount
	) {
		if (wand == null) {
			return;
		}

		for (Wand existing : restored) {
			if (existing == wand) {
				return;
			}
		}

		restored.add(wand);
		restoreWandCharge(wand, amount);
	}
	private static void restoreWandCharge(Wand wand, float amount) {
		if (wand == null || wand.curCharges >= wand.maxCharges) {
			return;
		}

		wand.partialCharge += amount;

		while (wand.partialCharge >= 1f
				&& wand.curCharges < wand.maxCharges) {
			wand.partialCharge -= 1f;
			wand.curCharges++;
		}

		if (wand.curCharges >= wand.maxCharges) {
			wand.partialCharge = 0f;
		}

		wand.updateQuickslot();
	}
	//灵能加速的施法标记
	public static class PsionicAccelerationCoverBuff extends Buff {
		{
			type = buffType.POSITIVE;
		}
	}
	public static void onMageHandCoveredHero() {
		Hero hero = Dungeon.hero;

		if (hero == null
				|| hero.pointsInTalent(PSIONIC_ACCELERATION) < 2) {
			return;
		}

		Buff.affect(hero, PsionicAccelerationCoverBuff.class);
	}
	// 恶魔瘟疫的强化次数存储
	public static class DemonPlagueTracker extends CounterBuff {
		public static final float MAX_STACKS = 2f;

		{
			revivePersists = true;
			type = buffType.POSITIVE;
		}

		public int stacks() {
			return Math.min((int) MAX_STACKS, (int) count());
		}

		public void addStack() {
			if (count() < MAX_STACKS) {
				countUp(1f);
			}
		}

		public boolean consumeStack() {
			if (count() < 1f) {
				return false;
			}
			countDown(1f);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.DEATH;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.65f, 0.2f, 1f);
		}

		@Override
		public String desc() {
			return Messages.get(
					this,
					"desc",
					Math.round(demonPlagueMultiplier(Dungeon.hero) * 100f),
					stacks()
			);
		}
	}

	public static float demonPlagueMultiplier(Hero owner) {
		if (owner == null) {
			return 1f;
		}

		int points = owner.pointsInTalent(DEMON_PLAGUE);
		return points <= 0 ? 1f : 1f + 0.5f * points;
	}

	public static int demonPlagueEffectCount(float multiplier) {
		return multiplier <= 1f ? 1 : (int) Math.ceil(multiplier);
	}

	// 消耗一次存储，返回本次应使用的倍率。没有存储时返回1倍。
	public static float consumeDemonPlagueMultiplier(Hero owner) {
		if (owner == null
				|| owner.subClass != HeroSubClass.WARLOCK
				|| !owner.hasTalent(DEMON_PLAGUE)) {
			return 1f;
		}

		DemonPlagueTracker tracker =
				owner.buff(DemonPlagueTracker.class);

		if (tracker == null || !tracker.consumeStack()) {
			return 1f;
		}

		float multiplier = demonPlagueMultiplier(owner);

		// 最后一层用完后移除图标
		if (tracker.stacks() <= 0) {
			tracker.detach();
		}

		return multiplier;
	}

	// 标记单位死亡后，扩散标记并储存一次强化
	public static void onDemonPlagueMarkedDeath(Hero owner, int deathPos) {
		if (owner == null || owner.subClass != HeroSubClass.WARLOCK || deathPos < 0) {
			return;
		}
		int points = owner.pointsInTalent(DEMON_PLAGUE);
		if (points <= 0) {
			return;
		}
		Buff.affect(owner, DemonPlagueTracker.class).addStack();
		int radius = points;
		int width = Dungeon.level.width();
		int height = Dungeon.level.height();
		int centerX = deathPos % width;
		int centerY = deathPos / width;
		for (int y = Math.max(0, centerY - radius);
			 y <= Math.min(height - 1, centerY + radius);
			 y++) {

			for (int x = Math.max(0, centerX - radius);
				 x <= Math.min(width - 1, centerX + radius);
				 x++) {

				Char ch = Actor.findChar(y * width + x);
				if (ch != null && ch.isAlive()) {SoulMark.prolong(ch, SoulMark.class, SoulMark.DURATION);
				}
			}
		}
	}
	// 魔能矫正
	public static class ArcaneCorrection extends FlavourBuff {
		private int accuracyBonus = 0;
		{
			type = buffType.POSITIVE;
		}

		public int accuracyBonus() {
			return accuracyBonus;
		}

		public void gainStacks(Hero owner, int times) {
			int points = owner.pointsInTalent(ARCANE_CORRECTION);
			if (points <= 0 || times <= 0) {
				return;
			}
			int perStack = 10 * points;
			int cap = 20 * points;
			accuracyBonus = Math.min(cap, accuracyBonus + perStack * times);
			// 4/6/8回合，重复触发时刷新而不是延长
			float duration = 2f + 2f * points;
			timeToNow();
			spendConstant(duration * target.resist(getClass()));
		}

		private static final String ACCURACY_BONUS =
				"accuracy_bonus";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(ACCURACY_BONUS, accuracyBonus);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			accuracyBonus = bundle.getInt(ACCURACY_BONUS);
		}
		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(137 / 255f, 0f, 1f);
		}
		@Override
		public String desc() {
			return Messages.get(
					this,
					"desc",
					accuracyBonus,
					dispTurns()
			);
		}
	}

	public static void onArcaneCorrectionWandUsed(Hero owner, boolean castFromMagesStaff) {
		if (owner == null || owner.subClass != HeroSubClass.OLDBATTLEMAGE) {
			return;
		}
		int points = owner.pointsInTalent(ARCANE_CORRECTION);
		if (points <= 0) {
			return;
		}
		ArcaneCorrection buff = Buff.affect(owner, ArcaneCorrection.class);
		// 普通法杖叠1次，老魔杖施法额外叠加1次
		buff.gainStacks(owner, castFromMagesStaff ? 2 : 1);
	}

	public static int arcaneCorrectionAccuracy(Hero owner) {
		if (owner == null) {
			return 0;
		}
		ArcaneCorrection buff = owner.buff(ArcaneCorrection.class);
		return buff == null ? 0 : buff.accuracyBonus();
	}
	/**
	 * 片影惊鸿的延迟结算标记。
	 * 击杀发生在攻击伤害结算过程中，而普通攻击随后还会执行显形清算。
	 * 如果当场发放隐身，这次攻击可能马上把刚获得的隐身解除。
	 * 因此击杀时只记录天赋等级，等Invisibility.dispel()执行完毕后再统一发放奖励。
	 * 一回合的持续时间是兜底，用于处理没有经过显形清算的特殊击杀路径。
	 */
	public static class PhantomFlashTracker extends FlavourBuff {
		// 本次击杀登记的天赋等级，决定是否额外获得极速和净化屏障。
		int points = 0;

		@Override
		public boolean act() {
			applyPendingPhantomFlash(target);
			return true;
		}

		private static final String POINTS = "points";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POINTS, points);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			points = bundle.getInt(POINTS);
		}
	}
	//血雾掩身
	//继承ShieldBuff，它会优先吸收伤害，并在耗尽时自动移除。
	public static class BloodMistShield extends ShieldBuff {

		{
			type = buffType.POSITIVE;
		}
		// 天赋等级1/2/3分别对应护盾上限15/20/25。
		public static int cap(Hero hero) {
			return 10 + 5 * hero.pointsInTalent(BLOOD_MIST);
		}
		// 裁剪护盾增量，避免当前护盾值超过血雾掩身上限
		@Override
		public void incShield(int amount) {
			if (target instanceof Hero) {
				int room = Math.max(0, cap((Hero) target) - shielding());
				amount = Math.min(amount, room);
			}

			if (amount > 0) {
				super.incShield(amount);
			}
		}
		//图标，染色与文本
		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.9f, 0.15f, 0.15f);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(shielding());
		}

		@Override
		public String name() {
			return Messages.get(Talent.class, "blood_mist.shield_name");
		}

		@Override
		public String desc() {
			return Messages.get(
					Talent.class,
					"blood_mist.shield_desc",
					shielding()
			);
		}
	}
	/**
	 * 血雾掩身的伏击击杀入口。
	 * overkill是扣除护甲和护盾后、生命值被限制到0之前的真实溢出伤害。
	 * 只有英雄处于伏击状态并亲手击杀敌人时，才会把溢出伤害转化为护盾。
	 */
	public static void onAmbushKill(
			Hero hero,
			Mob enemy,
			int overkill
	) {
		if (hero == null
				|| !hero.isAlive()
				|| hero.subClass != HeroSubClass.PHANTOM_HUNTER
				|| overkill <= 0) {
			return;
		}

		int points = hero.pointsInTalent(BLOOD_MIST);

		if (points <= 0 || !enemy.surprisedBy(hero)) {
			return;
		}

		BloodMistShield shield =
				Buff.affect(hero, BloodMistShield.class);
		// incShield()会按护盾上限裁剪，因此实际获得量可能小于溢出伤害。
		int before = shield.shielding();
		shield.incShield(overkill);
		int gained = shield.shielding() - before;

		if (gained > 0) {
			hero.sprite.showStatusWithIcon(
					CharSprite.POSITIVE,
					Integer.toString(gained),
					FloatingText.SHIELDING
			);
		}
	}
	/**
	 * 厉鬼扼喉：修正伏击时的武器基础伤害区间。
	 * +1/+2/+3时：
	 * - 伏击修正分别提高10%/15%/20%；
	 * rolled是武器原本随机出的伤害值。
	 * 通过它原本在[min,max]区间中的位置，把本次掷点等比例映射到新区间，
	 * 因此不会改变武器原有随机分布。
	 */
	public static int ghostGripDamageRoll(
			Hero hero,
			int rolled,
			int min,
			int max
	) {
		int points = hero.pointsInTalent(FIEND_CHOKE);

		if (hero.subClass != HeroSubClass.PHANTOM_HUNTER
				|| points <= 0
				|| rolled <= 0) {
			return rolled;
		}

		// 1/2/3点分别对应+10%/15%/20%。
		float lowerBonus = 0.05f * (points + 1);
		float upperBonus = 0.05f * (points + 1);

		int newMin = Math.round(min * (1f + lowerBonus));
		int newMax = Math.round(max * (1f + upperBonus));

		// 区间很短时，下限加成可能超过上限加成，此时两者取相同值。
		newMin = Math.min(newMin, newMax);

		// 武器伤害区间只有单一数值时，直接应用固定10%的上限加成。
		if (max <= min) {
			return Math.round(rolled * (1f + upperBonus));
		}

		// 计算本次伤害在原始区间中的相对位置。
		float position = (rolled - min) / (float) (max - min);

		// 把相同位置映射到修正后的区间。
		return Math.round(newMin + position * (newMax - newMin));
	}
	public static class BountyHunterTracker extends FlavourBuff{};
	public static class RejuvenatingStepsCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.35f, 0.15f); }
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / (15 - 5*Dungeon.hero.pointsInTalent(REJUVENATING_STEPS)), 1); }
	};
	public static class RejuvenatingStepsFurrow extends CounterBuff{{revivePersists = true;}};
	public static class SeerShotCooldown extends FlavourBuff{
		/**
		 * 根据探地之矢等级返回冷却时间。
		 * +1：30 - 5 × 1 = 25
		 * +2：30 - 5 × 2 = 20
		 * +3：30 - 5 × 3 = 15
		 */
		public static float duration(Hero hero) {return 30f - 5f * hero.pointsInTalent(SEER_SHOT);}
		public int icon() { return target.buff(RevealedArea.class) != null ? BuffIndicator.NONE : BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.7f, 0.4f, 0.7f); }
		@Override
		public float iconFadePercent() {
			float cooldown = duration(Dungeon.hero);
			return Math.max(0, visualcooldown() / cooldown);
		}
	};
	public static class SpiritBladesTracker extends FlavourBuff{};
	/**
	 * “生息之矢”的冷却 Buff。
	 * 天赋点数越高，冷却越短：
	 * 1点 = 25回合
	 * 2点 = 20回合
	 * 3点 = 15回合
	 */
	public static class GrowingShotCooldown extends FlavourBuff {
		//图标
		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}
		//绿色染色
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.25f, 0.8f, 0.25f);
		}
		//返回图标的透明度衰减比例。
		//冷却开始时 visualcooldown() 较大，图标接近完全显示；随着冷却时间减少，图标逐渐变淡。
		@Override
		public float iconFadePercent() {
			float cooldown = 30f
					- 5f * Dungeon.hero.pointsInTalent(GROWING_SHOT);
			// 将比例限制在 0~1 之间，避免图标透明度超出正常范围。
			return GameMath.gate(0, visualcooldown() / cooldown, 1);
		}
	}


	public static class BloodRiverDealy extends FlavourBuff{
		@Override
		public void detach() {
			super.detach();
			MagicPower magicPower = Dungeon.hero.buff(MagicPower.class);
			if(magicPower != null){
				// 血液涌动：1级回 2 魔力，2级回 3 魔力（不能超过魔力上限）
				int mp = hero.pointsInTalent(BLOOD_RIVER) == 1 ? 2 : 3;
				magicPower.getCountMagic(mp, false);
			} else {
				// 其他职业：延迟后回复 3/5 生命
				int heal = hero.pointsInTalent(BLOOD_RIVER) >= 2 ? 5 : 3;
				hero.HP = Math.min(hero.HT, hero.HP + heal);
			}
		}
	};

	// 魔力一餐（其他职业）：进食后获得 8/12 点不衰减护盾
	public static class MagicMealShield extends ShieldBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public boolean act() {
			if (target != null && target.isAlive()) {
				spend(TICK);
				return true;
			}
			detach();
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", shielding());
		}
	}

	// 废能利用（其他职业）的冷却
	public static class ArcaneWasteCooldown extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public String toString() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns(visualcooldown()));
		}
	}

	public static class PatientStrikeTracker extends Buff {
		public int pos;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		@Override
		public boolean act() {
			if (pos != target.pos) {
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}
		private static final String POS = "pos";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(POS, pos);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			pos = bundle.getInt(POS);
		}
	};
	public static class AggressiveBarrierCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 50); }
	};
	public static class LiquidAgilEVATracker extends FlavourBuff{};
	public static class LiquidAgilACCTracker extends FlavourBuff{
		public int uses;

		{ type = buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }

		private static final String USES = "uses";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USES, uses);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			uses = bundle.getInt(USES);
		}
	};
	public static class LethalHasteCooldown extends FlavourBuff{
		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) { icon.hardlight(0.35f, 0f, 0.7f); }
		public float iconFadePercent() { return Math.max(0, visualcooldown() / 100); }
	};
	public static class SwiftEquipCooldown extends FlavourBuff{
		public boolean secondUse;
		public boolean hasSecondUse(){
			return secondUse;
		}

		public int icon() { return BuffIndicator.TIME; }
		public void tintIcon(Image icon) {
			if (hasSecondUse()) icon.hardlight(0.85f, 0f, 1.0f);
			else                icon.hardlight(0.35f, 0f, 0.7f);
		}
		public float iconFadePercent() { return GameMath.gate(0, visualcooldown() / 20f, 1); }

		private static final String SECOND_USE = "second_use";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SECOND_USE, secondUse);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			secondUse = bundle.getBoolean(SECOND_USE);
		}
	};
	public static class DeadlyFollowupTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0.5f, 0f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	}
	public static class PreciseAssaultTracker extends FlavourBuff{
		{ type = buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(1f, 1f, 0.0f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	};
	public static class CombinedLethalityAbilityTracker extends FlavourBuff{
		public MeleeWeapon weapon;
	};
	public static class CombinedEnergyAbilityTracker extends FlavourBuff{
		public boolean monkAbilused = false;
		public boolean wepAbilUsed = false;

		private static final String MONK_ABIL_USED  = "monk_abil_used";
		private static final String WEP_ABIL_USED   = "wep_abil_used";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(MONK_ABIL_USED, monkAbilused);
			bundle.put(WEP_ABIL_USED, wepAbilUsed);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			monkAbilused = bundle.getBoolean(MONK_ABIL_USED);
			wepAbilUsed = bundle.getBoolean(WEP_ABIL_USED);
		}
	}
	public static class CounterAbilityTacker extends FlavourBuff{};

	int icon;
	int maxPoints;

	// tiers 1/2/3/4 start at levels 2/7/13/21
	public static int[] tierLevelThresholds = new int[]{0, 2, 7, 13, 21, 31};

	Talent( int icon ){
		this(icon, 2);
	}

	Talent( int icon, int maxPoints ){
		this.icon = icon;
		this.maxPoints = maxPoints;
	}

	public int icon(){
		if (this == HEROIC_ENERGY){
			if (Ratmogrify.useRatroicEnergy){
				return 218;
			}
			HeroClass cls = Dungeon.hero != null ? Dungeon.hero.heroClass : GamesInProgress.selectedClass;
			switch (cls){
				case WARRIOR: default:
					return 26;
				case MAGE:
					return 58;
				case ROGUE:
					return 90;
				case HUNTRESS:
					return 122;
				case DUELIST:
					return 154;
				case SPELLSWORD:
					return 62;
			}
		} else {
			return icon;
		}
	}

	public int maxPoints(){
		return maxPoints;
	}

	public String title(){
		if (this == HEROIC_ENERGY && Ratmogrify.useRatroicEnergy){
			return Messages.get(this, name() + ".rat_title");
		}
		return Messages.get(this, name() + ".title");
	}

	public final String desc(){
		return desc(false);
	}

	public String desc(boolean metamorphed){
		if (metamorphed){
			String metaDesc = Messages.get(this, name() + ".meta_desc");
			if (!metaDesc.startsWith("Ms:")){
				return Messages.get(this, name() + ".desc") + "\n\n" + metaDesc;
			}
		}
		return Messages.get(this, name() + ".desc");
	}

	public static void onTalentUpgraded( Hero hero, Talent talent ){
		//for metamorphosis
		if (talent == IRON_WILL && hero.heroClass != HeroClass.WARRIOR){
			Buff.affect(hero, BrokenSeal.WarriorShield.class);
		}

		// 其他职业通过蜕变秘卷获得血脉加护时，附加独立的恢复护盾。
		if (talent == BLOODLINE_BOON
				&& hero.heroClass != HeroClass.WARRIOR) {
			Buff.affect(hero, BloodlineBoonShield.class);
		}

		if (talent == VETERANS_INTUITION && hero.pointsInTalent(VETERANS_INTUITION) == 2){
			if (hero.belongings.armor() != null && !ShardOfOblivion.passiveIDDisabled())  {
				hero.belongings.armor.identify();
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (hero.belongings.ring instanceof Ring && !ShardOfOblivion.passiveIDDisabled()) {
				hero.belongings.ring.identify();
			}
			if (hero.belongings.misc instanceof Ring && !ShardOfOblivion.passiveIDDisabled()) {
				hero.belongings.misc.identify();
			}
			for (Item item : Dungeon.hero.belongings){
				if (item instanceof Ring){
					((Ring) item).setKnown();
				}
			}
		}
		if (talent == THIEFS_INTUITION && hero.pointsInTalent(THIEFS_INTUITION) == 1){
			if (hero.belongings.ring instanceof Ring) hero.belongings.ring.setKnown();
			if (hero.belongings.misc instanceof Ring) ((Ring) hero.belongings.misc).setKnown();
		}
		if (talent == ADVENTURERS_INTUITION && hero.pointsInTalent(ADVENTURERS_INTUITION) == 2){
			if (hero.belongings.weapon() != null && !ShardOfOblivion.passiveIDDisabled()){
				hero.belongings.weapon().identify();
			}
		}

		if (talent == PROTECTIVE_SHADOWS && hero.invisible > 0){
			Buff.affect(hero, Talent.ProtectiveShadowsTracker.class);
		}

		if (talent == LIGHT_CLOAK && hero.heroClass == HeroClass.ROGUE){
			for (Item item : Dungeon.hero.belongings.backpack){
				if (item instanceof CloakOfShadows){
					if (hero.buff(LostInventory.class) == null || item.keptThroughLostInventory()) {
						((CloakOfShadows) item).activate(Dungeon.hero);
					}
				}
			}
		}

		if (talent == HEIGHTENED_SENSES || talent == FARSIGHT){
			Dungeon.observe();
		}

		if (talent == SECONDARY_CHARGE || talent == TWIN_UPGRADES || talent == DESPERATE_POWER){
			Item.updateQuickslot();
		}

		if (talent == UNENCUMBERED_SPIRIT && hero.pointsInTalent(talent) == 3){
			Item toGive = new ClothArmor().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
			toGive = new Gloves().identify();
			if (!toGive.collect()){
				Dungeon.level.drop(toGive, hero.pos).sprite.drop();
			}
		}
	}
	//血脉加护护盾
	public static class BloodlineBoonShield extends ShieldBuff {

		@Override
		public boolean act() {
			Hero hero = (Hero) target;
			int points = hero.pointsInTalent(BLOODLINE_BOON);

			if (points <= 0) {
				detach();
				return true;
			}

			int cap = 4 + 2 * points; // 6 / 8 / 10

			if (shielding() > cap) {
				decShield(shielding() - cap);
			}

			if (shielding() < cap) {
				incShield(1);
			}

			spend(TICK);
			return true;
		}

		@Override
		public int absorbDamage(int dmg) {
			if (shielding() <= 0) {
				return dmg;
			}

			if (shielding() >= dmg) {
				decShield(dmg);
				return 0;
			}

			int remaining = dmg - shielding();
			decShield(shielding());
			return remaining;
		}

	}
	//巨力buff
	public static class MightyStrength extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.45f, 0.15f);
		}
	}

	public static class CachedRationsDropped extends CounterBuff{{revivePersists = true;}};
	public static class NatureBerriesDropped extends CounterBuff{{revivePersists = true;}};

	public static void onFoodEaten( Hero hero, float foodVal, Item foodSource ){
		if (hero.hasTalent(HEARTY_MEAL)){
			if (hero.HP <= hero.HT/2) {
				//2/3 HP healed, when hero is below 50% health
				int healing = 1 + hero.pointsInTalent(HEARTY_MEAL);
				//3/5 HP healed, when hero is below 25% health
				if (hero.HP <= hero.HT/4) healing = 1 + 2 * hero.pointsInTalent(HEARTY_MEAL);

				int healed = hero.heal(healing);
				if (healed > 0) {
					hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(healed), FloatingText.HEALING);
				}

			}
		}
		if (hero.hasTalent(IRON_STOMACH)){
			if (hero.cooldown() > 0) {
				Buff.affect(hero, WarriorFoodImmunity.class, hero.cooldown());
			}
		}
		if (hero.hasTalent(EMPOWERING_MEAL)){
			//2/3 bonus wand damage for next 3 zaps
			Buff.affect( hero, WandEmpower.class).set(1 + hero.pointsInTalent(EMPOWERING_MEAL), 3);
			ScrollOfRecharging.charge( hero );
		}
		if (hero.hasTalent(ENERGIZING_MEAL)){
			//5/8 turns of recharging
			Buff.prolong( hero, Recharging.class, 2 + 3*(hero.pointsInTalent(ENERGIZING_MEAL)) );
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, SpellSprite.CHARGE);
		}
		if (hero.hasTalent(MYSTICAL_MEAL)){
			//3/5 turns of recharging
			ArtifactRecharge buff = Buff.affect( hero, ArtifactRecharge.class);
			if (buff.left() < 1 + 2*(hero.pointsInTalent(MYSTICAL_MEAL))){
				Buff.affect( hero, ArtifactRecharge.class).set(1 + 2*(hero.pointsInTalent(MYSTICAL_MEAL))).ignoreHornOfPlenty = foodSource instanceof HornOfPlenty;
			}
			ScrollOfRecharging.charge( hero );
			SpellSprite.show(hero, SpellSprite.CHARGE, 0, 1, 1);
		}
		if (hero.hasTalent(INVIGORATING_MEAL)){
			//effectively 1/2 turns of haste
			Buff.prolong( hero, Haste.class, 0.67f+hero.pointsInTalent(INVIGORATING_MEAL));
		}
		if (hero.hasTalent(STRENGTHENING_MEAL)){
			//3 bonus physical damage for next 2/3 attacks
			Buff.affect( hero, PhysicalEmpower.class).set(3, 1 + hero.pointsInTalent(STRENGTHENING_MEAL));
		}
		if (hero.hasTalent(FOCUSED_MEAL)){
			if (hero.heroClass == HeroClass.DUELIST){
				//1/1.5 charge for the duelist
				Buff.affect( hero, MeleeWeapon.Charger.class ).gainCharge(0.5f*(hero.pointsInTalent(FOCUSED_MEAL)+1));
			} else {
				// lvl/3 / lvl/2 bonus dmg on next hit for other classes
				Buff.affect( hero, PhysicalEmpower.class).set(Math.round(hero.lvl / (4f - hero.pointsInTalent(FOCUSED_MEAL))), 1);
			}
		}

		if (hero.hasTalent(MAGICPOWER_FOOD)) {
			int points = hero.pointsInTalent(MAGICPOWER_FOOD);
			MagicPower magicPower = hero.buff(MagicPower.class);
			if (magicPower != null) {
				if (magicPower.getMagic() <= magicPower.maxMagic()) {
					magicPower.getCountMagic(2 + 2 * points, true);
				}
			} else if (hero.buff(MagicMealShield.class) == null) {
				// 其他职业：8/12 点不衰减护盾
				int shield = points >= 2 ? 12 : 8;
				Buff.affect(hero, MagicMealShield.class).setShield(shield);
			}
		}
	}

	public static class WarriorFoodImmunity extends FlavourBuff{
		{ actPriority = HERO_PRIO+1; }

		public int proc(int damage, Char attacker, Char defender){

			try {
				int deflected = 9;
				int deflectedHigh = 12;

				if(defender.isAlive()){
					if (hero.pointsInTalent(Talent.IRON_STOMACH) == 1){
						attacker.damage(deflected, this);
					} else if(hero.pointsInTalent(Talent.IRON_STOMACH) == 2) {
						attacker.damage(deflectedHigh, this);
					}
				}
			} catch (Exception e) {
				return 0;
			}

			return damage;
		}

	}

	public static float itemIDSpeedFactor( Hero hero, Item item ){
		// 1.75x/2.5x speed with Huntress talent
		float factor = 1f + 0.75f*hero.pointsInTalent(SURVIVALISTS_INTUITION);

		// Affected by both Warrior(1.75x/2.5x) and Duelist(2.5x/inst.) talents
		if (item instanceof MeleeWeapon){
			factor *= 1f + 1.5f*hero.pointsInTalent(ADVENTURERS_INTUITION); //instant at +2 (see onItemEquipped)
			factor *= 1f + 0.75f*hero.pointsInTalent(VETERANS_INTUITION);
		}
		// Affected by both Warrior(2.5x/inst.) and Duelist(1.75x/2.5x) talents
		if (item instanceof Armor){
			factor *= 1f + 0.75f*hero.pointsInTalent(ADVENTURERS_INTUITION);
			factor *= 1f + hero.pointsInTalent(VETERANS_INTUITION); //instant at +2 (see onItemEquipped)
		}
		// 恶意揣测：武器（含投掷武器）与护甲的鉴定速度 125%/150%
		if (item instanceof Weapon || item instanceof Armor){
			factor *= 1f + 0.25f * hero.pointsInTalent(MALICIOUS_SPECULATION);
		}
		// 3x/instant for Mage (see Wand.wandUsed())
		if (item instanceof Wand){
			factor *= 1f + 2.0f*hero.pointsInTalent(SCHOLARS_INTUITION);
		}
		// 2x/instant for Rogue (see onItemEqupped), also id's type on equip/on pickup
		if (item instanceof Ring){
			factor *= 1f + hero.pointsInTalent(THIEFS_INTUITION);
		}

		// CelestialBrush天界画笔诅咒效果
		if (CelestialBrush.isEquippedAndCursed()) {
			factor *= 0.5f;
		}

		return factor;
	}

	public static void onPotionUsed( Hero hero, int cell, float factor ){
		if (hero.hasTalent(LIQUID_WILLPOWER)){
			if (hero.heroClass == HeroClass.WARRIOR) {
				BrokenSeal.WarriorShield shield = hero.buff(BrokenSeal.WarriorShield.class);
				if (shield != null) {
					// 50/75% of total shield
					int shieldToGive = Math.round(factor * shield.maxShield() * 0.25f * (1 + hero.pointsInTalent(LIQUID_WILLPOWER)));
					hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
					shield.supercharge(shieldToGive);
				}
			}
		}
		if (hero.hasTalent(LIQUID_NATURE)){
			ArrayList<Integer> grassCells = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS9){
				grassCells.add(cell+i);
			}
			Random.shuffle(grassCells);
			for (int grassCell : grassCells){
				Char ch = Actor.findChar(grassCell);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY){
					//1/2 turns of roots
					Buff.affect(ch, Roots.class, factor * hero.pointsInTalent(LIQUID_NATURE));
				}
				if (Dungeon.level.map[grassCell] == Terrain.EMPTY ||
						Dungeon.level.map[grassCell] == Terrain.EMBERS ||
						Dungeon.level.map[grassCell] == Terrain.EMPTY_DECO){
					Level.set(grassCell, Terrain.GRASS);
					GameScene.updateMap(grassCell);
				}
				CellEmitter.get(grassCell).burst(LeafParticle.LEVEL_SPECIFIC, 4);
			}
			// 4/6 cells total
			int totalGrassCells = (int) (factor * (2 + 2 * hero.pointsInTalent(LIQUID_NATURE)));
			while (grassCells.size() > totalGrassCells){
				grassCells.remove(0);
			}
			for (int grassCell : grassCells){
				int t = Dungeon.level.map[grassCell];
				if ((t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMBERS
						|| t == Terrain.GRASS || t == Terrain.FURROWED_GRASS)
						&& Dungeon.level.plants.get(grassCell) == null){
					Level.set(grassCell, Terrain.HIGH_GRASS);
					GameScene.updateMap(grassCell);
				}
			}
			Dungeon.observe();
		}
		if (hero.hasTalent(LIQUID_AGILITY)){
			Buff.prolong(hero, LiquidAgilEVATracker.class, hero.cooldown() + Math.max(0, factor-1));
			if (factor >= 0.5f){
				Buff.prolong(hero, LiquidAgilACCTracker.class, 5f).uses = Math.round(factor);
			}
		}
	}

	public static void onScrollUsed( Hero hero, int pos, float factor ){
		if (hero.hasTalent(INSCRIBED_POWER)){
			// 2/3 empowered wand zaps
			Buff.affect(hero, ScrollEmpower.class).reset((int) (factor * (1 + hero.pointsInTalent(INSCRIBED_POWER))));
		}
		if (hero.hasTalent(INSCRIBED_STEALTH)){
			// 3/5 turns of stealth
			Buff.affect(hero, Invisibility.class, factor * (1 + 2*hero.pointsInTalent(INSCRIBED_STEALTH)));
			Sample.INSTANCE.play( Assets.Sounds.MELD );
		}
	}

	public static void onUpgradeScrollUsed( Hero hero ){
		if (hero.hasTalent(INSCRIBED_POWER)){
			if (hero.heroClass == HeroClass.MAGE) {
				MagesStaff staff = hero.belongings.getItem(MagesStaff.class);
				if (staff != null) {
					staff.gainCharge(2 + 2 * hero.pointsInTalent(INSCRIBED_POWER), true);
					ScrollOfRecharging.charge(Dungeon.hero);
					SpellSprite.show(hero, SpellSprite.CHARGE);
				}
			} else {
				Buff.affect(hero, Recharging.class, 4 + 8 * hero.pointsInTalent(INSCRIBED_POWER));
			}
		}
	}



	public static void onArtifactUsed( Hero hero ){
		if (hero.hasTalent(ENHANCED_RINGS)){
			Buff.prolong(hero, EnhancedRings.class, 3f*hero.pointsInTalent(ENHANCED_RINGS));
		}
	}

	/**
	 * 恶意揣测：装备前的拦截。
	 * 发现未鉴定的诅咒时阻止本次穿戴、揭示诅咒并消耗一次触发机会。
	 * @return true 表示本次穿戴应被撤销
	 */
	public static boolean maliciousSpeculationBlock( Hero hero, Item item ){
		if (hero == null || item == null) return false;
		int points = hero.pointsInTalent(MALICIOUS_SPECULATION);
		if (points <= 0) return false;
		if (!item.cursed || item.cursedKnown) return false;

		boolean applicable = item instanceof Weapon || item instanceof Armor;
		if (points >= 2 && (item instanceof Ring || item instanceof Artifact)){
			applicable = true;
		}
		if (!applicable) return false;

		MaliciousSpeculationTracker tracker = Buff.affect(hero, MaliciousSpeculationTracker.class);
		int max = points >= 2 ? 6 : 3;
		if (tracker.uses >= max){
			return false;
		}
		tracker.uses++;

		item.cursedKnown = true;

		String curse = null;
		if (item instanceof Weapon){
			Weapon w = (Weapon) item;
			if (w.enchantment != null) curse = w.enchantment.name();
		} else if (item instanceof Armor){
			Armor a = (Armor) item;
			if (a.glyph != null) curse = a.glyph.name();
		}
		if (curse == null) curse = Messages.get(Talent.class, "er_curse");

		GameScene.show(new WndTitledMessage(new ItemSprite(item.image),
				Messages.get(Talent.class, "er_id"),
				Messages.get(Talent.class, "er_ik", item.name(), curse)));
		return true;
	}

	public static class MaliciousSpeculationTracker extends Buff {
		{
			type = buffType.NEUTRAL;
		}

		public int uses;

		private static final String USES = "uses";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle(bundle);
			bundle.put(USES, uses);
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle(bundle);
			uses = bundle.getInt(USES);
		}
	}

	public static void onItemEquipped( Hero hero, Item item ){
		boolean identify = false;
		if (hero.pointsInTalent(VETERANS_INTUITION) == 2 && item instanceof Armor){
			identify = true;
		}
		if (hero.hasTalent(THIEFS_INTUITION) && item instanceof Ring){
			if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
				identify = true;
			}
			((Ring) item).setKnown();
		}
		if (hero.pointsInTalent(ADVENTURERS_INTUITION) == 2 && item instanceof Weapon){
			identify = true;
		}

		if (identify && !ShardOfOblivion.passiveIDDisabled()){
			item.identify();
		}

	}

	public static void onItemCollected( Hero hero, Item item ){
		if (hero.pointsInTalent(THIEFS_INTUITION) == 2){
			if (item instanceof Ring) ((Ring) item).setKnown();
		}
	}

	//note that IDing can happen in alchemy scene, so be careful with VFX here
	public static void onItemIdentified( Hero hero, Item item ){}

	public static int onAttackProc( Hero hero, Char enemy, int dmg ){
		if (hero.hasTalent(Talent.SUCKER_PUNCH)
				&& enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)
				&& enemy.buff(SuckerPunchTracker.class) == null){
			dmg += Random.IntRange(hero.pointsInTalent(Talent.SUCKER_PUNCH) , 2);
			Buff.affect(enemy, SuckerPunchTracker.class);
		}

		if (hero.hasTalent(Talent.PROVOKED_ANGER)
				&& hero.buff(ProvokedAngerTracker.class) != null){
			dmg += 1 + hero.pointsInTalent(Talent.PROVOKED_ANGER);
			hero.buff(ProvokedAngerTracker.class).detach();
		}

		if (hero.hasTalent(Talent.FOLLOWUP_STRIKE) && enemy.isAlive() && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				Buff.prolong(hero, FollowupStrikeTracker.class, 5f).object = enemy.id();
			} else if (hero.buff(FollowupStrikeTracker.class) != null
					&& hero.buff(FollowupStrikeTracker.class).object == enemy.id()){
				dmg += 1 + hero.pointsInTalent(FOLLOWUP_STRIKE);
				hero.buff(FollowupStrikeTracker.class).detach();
			}
		}

		if (hero.buff(Talent.SpiritBladesTracker.class) != null
				&& Random.Int(10) < 3*hero.pointsInTalent(Talent.SPIRIT_BLADES)){
			SpiritBow bow = hero.belongings.getItem(SpiritBow.class);
			if (bow != null) dmg = bow.proc( hero, enemy, dmg );
			hero.buff(Talent.SpiritBladesTracker.class).detach();
		}

		if (hero.hasTalent(PATIENT_STRIKE)){
			if (hero.buff(PatientStrikeTracker.class) != null
					&& !(hero.belongings.attackingWeapon() instanceof MissileWeapon)){
				hero.buff(PatientStrikeTracker.class).detach();
				dmg += Random.IntRange(hero.pointsInTalent(Talent.PATIENT_STRIKE), 2);
			}
		}

		if (hero.hasTalent(DEADLY_FOLLOWUP) && enemy.alignment == Char.Alignment.ENEMY) {
			if (hero.belongings.attackingWeapon() instanceof MissileWeapon) {
				if (!(hero.belongings.attackingWeapon() instanceof SpiritBow.SpiritArrow)) {
					Buff.prolong(hero, DeadlyFollowupTracker.class, 5f).object = enemy.id();
				}
			} else if (hero.buff(DeadlyFollowupTracker.class) != null
					&& hero.buff(DeadlyFollowupTracker.class).object == enemy.id()){
				dmg = Math.round(dmg * (1.0f + .1f*hero.pointsInTalent(DEADLY_FOLLOWUP)));
			}
		}

		return dmg;
	}
	/**
	 * 登记一次符合条件的近战或投掷武器击杀。
	 * 但这里不直接发放效果，只保存片影惊鸿等级，
	 * 避免随后进行的显形结算清除刚获得的隐身。
	 */
	public static void onEnemyKilledByHero(Hero hero) {

		if (hero == null) {
			return;
		}

		if (hero.subClass != HeroSubClass.PHANTOM_HUNTER) {
			return;
		}

		int points = hero.pointsInTalent(PHANTOM_FLASH);

		if (points <= 0) {
			return;
		}

		PhantomFlashTracker tracker =
				Buff.affect(hero, PhantomFlashTracker.class, 1f);
		// 同一回合多次击杀时保留较高等级，避免低等级数据覆盖已经登记的奖励。
		tracker.points = Math.max(tracker.points, points);
	}

	/**
	 * 魔力回收：只要最后一击属于该英雄就触发，不限武器、法杖、技能或持续伤害。
	 */
	public static void onManaRecycleKill(Hero hero) {
		if (hero == null) {
			return;
		}

		int recycle = hero.pointsInTalent(MANA_RECYCLE);
		if (recycle <= 0) {
			return;
		}

		MagicPower magicPower = hero.buff(MagicPower.class);
		if (magicPower != null) {
			magicPower.getCountMagic(2 * recycle, false);
		} else {
			for (Artifact artifact : hero.belongings.getAllItems(Artifact.class)) {
				artifact.charge(hero, recycle);
			}
		}
	}
	/**
	 * 在显形清算结束后发放片影惊鸿奖励。
	 * 标记读取后立即移除，确保一次击杀只结算一次。
	 */
	public static void applyPendingPhantomFlash(Char ch) {

		if (!(ch instanceof Hero)) {
			return;
		}

		Hero hero = (Hero) ch;
		PhantomFlashTracker tracker =
				hero.buff(PhantomFlashTracker.class);

		if (tracker == null) {
			return;
		}

		int points = tracker.points;
		tracker.detach();

		if (points <= 0) {
			return;
		}

		Buff.prolong(hero, Invisibility.class, 2f);

		if (points >= 2) {
			Buff.prolong(hero, Haste.class, 2f);
		}

		if (points >= 3) {
			Buff.prolong(hero, BlobImmunity.class, 10f);
		}
	}
	//片影惊鸿的全伤害加成buff
	public static class PhantomFlashDamage extends FlavourBuff {

		private static final int MAX_STACKS = 3;

		float damageBonus = 0f;

		public void addStack(int points) {
			float stackBonus = 0.03f * (points + 2);
			float maxBonus = stackBonus * MAX_STACKS;
			boolean wasFull = damageBonus >= maxBonus - 0.0001f;
			damageBonus = Math.min(damageBonus + stackBonus, maxBonus);
			if (wasFull) {
				// 已满三层：将持续时间刷新为 15 回合
				spend(15f - cooldown());
			} else {
				// 尚未满层：每次触发增加 5 回合
				spend(5f);
			}
		}

		private float effectiveDamageBonus() {
			int points = target instanceof Hero
					? ((Hero)target).pointsInTalent(PHANTOM_FLASH)
					: 1;
			float maxBonus = 0.03f * (points + 2) * MAX_STACKS;
			return Math.min(damageBonus, maxBonus);
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAPON;
		}
		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.55f, 0.25f, 0.85f);
		}
		@Override
		public String desc() {
			return Messages.get(
					this,
					"desc",
					Math.round(effectiveDamageBonus() * 100f),
					dispTurns()
			);
		}

		private static final String DAMAGE_BONUS = "damage_bonus";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DAMAGE_BONUS, damageBonus);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			damageBonus = bundle.getFloat(DAMAGE_BONUS);
		}
	}

	public static Hero phantomFlashDamageSource(Object src) {
		if (src instanceof Hero) {
			return (Hero) src;
		}
		if (src instanceof Wand
				&& ((Wand) src).caster() instanceof Hero) {
			return (Hero) ((Wand) src).caster();
		}

		return null;
	}

	public static float phantomFlashDamageMultiplier(Hero hero) {
		if (hero == null || hero.subClass != HeroSubClass.PHANTOM_HUNTER) {
			return 1f;
		}

		PhantomFlashDamage buff =
				hero.buff(PhantomFlashDamage.class);

		if (buff == null) {
			return 1f;
		}

		return 1f + buff.effectiveDamageBonus();
	}
	//片影惊鸿的击杀判定方法
	public static void onPhantomFlashKill(Hero hero) {
		if (hero == null
				|| hero.subClass != HeroSubClass.PHANTOM_HUNTER) {
			return;
		}

		int points = hero.pointsInTalent(PHANTOM_FLASH);

		if (points <= 0) {
			return;
		}

		PhantomFlashDamage buff =
				Buff.affect(hero, PhantomFlashDamage.class);

		buff.addStack(points);
	}

	public static boolean isHeroKillSource(Hero hero, Object cause) {
		if (cause == hero) {
			return true;
		}

		if (cause instanceof Wand) {
			return ((Wand) cause).caster() == hero;
		}

		return cause instanceof MeleeWeapon
				|| cause instanceof MissileWeapon;
	}

	public static class ProvokedAngerTracker extends FlavourBuff{
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.WEAPON; }
		public void tintIcon(Image icon) { icon.hardlight(1.43f, 1.43f, 1.43f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
	}
	public static class RestoredAgilityTracker extends FlavourBuff{};
	public static class SuckerPunchTracker extends Buff{};
	public static class FollowupStrikeTracker extends FlavourBuff{
		public int object;
		{ type = Buff.buffType.POSITIVE; }
		public int icon() { return BuffIndicator.INVERT_MARK; }
		public void tintIcon(Image icon) { icon.hardlight(0f, 0.75f, 1f); }
		public float iconFadePercent() { return Math.max(0, 1f - (visualcooldown() / 5)); }
		private static final String OBJECT    = "object";
		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(OBJECT, object);
		}
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			object = bundle.getInt(OBJECT);
		}
	};

	public static final int MAX_TALENT_TIERS = 4;

	public static void initClassTalents( Hero hero ){
		initClassTalents( hero.heroClass, hero.talents, hero.metamorphedTalents );
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents){
		initClassTalents( cls, talents, new LinkedHashMap<>());
	}

	public static void initClassTalents( HeroClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents, LinkedHashMap<Talent, Talent> replacements ){
		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 1
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HEARTY_MEAL, VETERANS_INTUITION, PROVOKED_ANGER, IRON_WILL);
				break;
			case MAGE:
				Collections.addAll(tierTalents, EMPOWERING_MEAL, SCHOLARS_INTUITION, TESTED_HYPOTHESIS, BACKUP_BARRIER);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, CACHED_RATIONS, THIEFS_INTUITION, SUCKER_PUNCH, PROTECTIVE_SHADOWS);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, NATURES_BOUNTY, SURVIVALISTS_INTUITION, FOLLOWUP_STRIKE, NATURES_AID);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, STRENGTHENING_MEAL, ADVENTURERS_INTUITION, PATIENT_STRIKE, AGGRESSIVE_BARRIER);
				break;
			case SPELLSWORD:
				if(DeviceCompat.isDebug()) {
					Collections.addAll(tierTalents, MAGIC_COMPRESSION, MAGICDAMAGE_MELEE, ICE_LIBERATION, COLD_HARDY_CONSTITUTION, MALICIOUS_SPECULATION);
				}
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(0).put(talent, 0);
		}
		tierTalents.clear();

		//tier 2
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, IRON_STOMACH, LIQUID_WILLPOWER, RUNIC_TRANSFERENCE, LETHAL_MOMENTUM, IMPROVISED_PROJECTILES);
				break;
			case MAGE:
				Collections.addAll(tierTalents, ENERGIZING_MEAL, INSCRIBED_POWER, WAND_PRESERVATION, ARCANE_VISION, SHIELD_BATTERY);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, MYSTICAL_MEAL, INSCRIBED_STEALTH, WIDE_SEARCH, SILENT_STEPS, ROGUES_FORESIGHT);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, INVIGORATING_MEAL, LIQUID_NATURE, REJUVENATING_STEPS, HEIGHTENED_SENSES, DURABLE_PROJECTILES);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, FOCUSED_MEAL, LIQUID_AGILITY, WEAPON_RECHARGING, LETHAL_HASTE, SWIFT_EQUIP);
				break;
			case SPELLSWORD:
				if(DeviceCompat.isDebug()) {
					Collections.addAll(tierTalents, MAGICPOWER_FOOD, BONELESS_BARB, HIGHMAGIC_ANKH, BLOOD_RIVER, SHIELD_POWER);
				}
				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(1).put(talent, 0);
		}
		tierTalents.clear();

		//tier 3
		switch (cls){
			case WARRIOR: default:
				Collections.addAll(tierTalents, HOLD_FAST, BLOODLINE_BOON);
				break;
			case MAGE:
				Collections.addAll(tierTalents, DESPERATE_POWER, ALLY_WARP);
				break;
			case ROGUE:
				Collections.addAll(tierTalents, ENHANCED_RINGS, LIGHT_CLOAK);
				break;
			case HUNTRESS:
				Collections.addAll(tierTalents, POINT_BLANK, SEER_SHOT);
				break;
			case DUELIST:
				Collections.addAll(tierTalents, PRECISE_ASSAULT, DEADLY_FOLLOWUP);
				break;
			case SPELLSWORD:
				if(DeviceCompat.isDebug()) {
					Collections.addAll(tierTalents, MANA_NUTRITION, MANA_RECYCLE);
				}

				break;
		}
		for (Talent talent : tierTalents){
			if (replacements.containsKey(talent)){
				talent = replacements.get(talent);
			}
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

		//tier4
		//TBD
	}

	public static void initSubclassTalents( Hero hero ){
		initSubclassTalents( hero.subClass, hero.talents );
	}

	public static void initSubclassTalents( HeroSubClass cls, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (cls == HeroSubClass.NONE) return;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		ArrayList<Talent> tierTalents = new ArrayList<>();

		//tier 3
		switch (cls){
			case BERSERKER: default:
				Collections.addAll(tierTalents, ENDLESS_RAGE, FURIOUS_RETALIATION, RAMPAGE_ARMOR, STRONGMAN);
				break;
			case GLADIATOR:
				Collections.addAll(tierTalents, CLEAVE, LETHAL_DEFENSE, FINAL_STRIKE,COMBO_PREMEDITATION);
				break;
			case BATTLEMAGE:
				Collections.addAll(tierTalents, PSIONIC_STRIDE, RECURRING_CYCLE, DOUBLE_EXISTENCE, PSIONIC_ACCELERATION);
				break;
			case OLDBATTLEMAGE:
				Collections.addAll(tierTalents, REPOWER_ATTACK,CHARGE_MAGIC,SHIELDING_BLOCK,ARCANE_CORRECTION);
				break;
			case WARLOCK:
				Collections.addAll(tierTalents, SOUL_EATER, SOUL_SIPHON, NECROMANCERS_MINIONS,DEMON_PLAGUE);
				break;
			case ASSASSIN:
				Collections.addAll(tierTalents, ENHANCED_LETHALITY, ASSASSINS_REACH, BOUNTY_HUNTER);
				break;
			case FREERUNNER:
				Collections.addAll(tierTalents, EVASIVE_ARMOR, PROJECTILE_MOMENTUM, SPEEDY_STEALTH);
				break;
			case PHANTOM_HUNTER:
				Collections.addAll(tierTalents, PHANTOM_WALK, PHANTOM_FLASH, BLOOD_MIST,FIEND_CHOKE);
				break;
			case SNIPER:
				Collections.addAll(tierTalents, FARSIGHT, SHARED_ENCHANTMENT, SHARED_UPGRADES);
				break;
			case WARDEN:
				Collections.addAll(tierTalents, DURABLE_TIPS, BARKSKIN, SHIELDING_DEW,GROWING_SHOT);
				break;
			case CHAMPION:
				Collections.addAll(tierTalents, SECONDARY_CHARGE, TWIN_UPGRADES, COMBINED_LETHALITY);
				break;
			case MONK:
				Collections.addAll(tierTalents, UNENCUMBERED_SPIRIT, MONASTIC_VIGOR, COMBINED_ENERGY);
				break;
			case ARCANE_SWORD_SAINT:
				if(DeviceCompat.isDebug()) {
					Collections.addAll(tierTalents, SWORD_MOMENTUM, SWORD_MIND, SWORD_WILL_ASCENSION);
				}
				break;
			case OVERLIMIT_MAGIC_WARRIOR:
				if(DeviceCompat.isDebug()) {
					Collections.addAll(tierTalents, ENCHANTED_BODY, MAGIC_POWER_BURST, SPIRIT_TOUCH);
				}
				break;
		}
		for (Talent talent : tierTalents){
			talents.get(2).put(talent, 0);
		}
		tierTalents.clear();

	}

	public static void initArmorTalents( Hero hero ){
		initArmorTalents( hero.armorAbility, hero.talents);
	}
	public static ArrayList<LinkedHashMap<Talent, Integer>> initArmorTalents(ArmorAbility abil){
		return initArmorTalents(abil, new ArrayList());
	}
	public static ArrayList<LinkedHashMap<Talent, Integer>> initArmorTalents(ArmorAbility abil, ArrayList<LinkedHashMap<Talent, Integer>> talents ){
		if (abil == null) return talents;

		while (talents.size() < MAX_TALENT_TIERS){
			talents.add(new LinkedHashMap<>());
		}

		for (Talent t : abil.talents()){
			talents.get(3).put(t, 0);
		}
		return talents;
	}

	private static final String TALENT_TIER = "talents_tier_";

	public static void storeTalentsInBundle( Bundle bundle, Hero hero ){
		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = new Bundle();

			for (Talent talent : tier.keySet()){
				if (tier.get(talent) > 0){
					tierBundle.put(talent.name(), tier.get(talent));
				}
				if (tierBundle.contains(talent.name())){
					tier.put(talent, Math.min(tierBundle.getInt(talent.name()), talent.maxPoints()));
				}
			}
			bundle.put(TALENT_TIER+(i+1), tierBundle);
		}

		Bundle replacementsBundle = new Bundle();
		for (Talent t : hero.metamorphedTalents.keySet()){
			replacementsBundle.put(t.name(), hero.metamorphedTalents.get(t));
		}
		bundle.put("replacements", replacementsBundle);
	}

	private static final HashSet<String> removedTalents = new HashSet<>();
	static{
		//v2.2.0
		removedTalents.add("EMPOWERING_SCROLLS");
	}

	private static final HashMap<String, String> renamedTalents = new HashMap<>();
	static{
		renamedTalents.put("MYSTICAL_CHARGE",           "RECURRING_CYCLE");
		renamedTalents.put("EXCESS_CHARGE",             "DOUBLE_EXISTENCE");
		renamedTalents.put("MAGIC_ABSORB",              "PSIONIC_ACCELERATION");
		renamedTalents.put("FANATICISM_MAGIC",          "RAMPAGE_ARMOR");
		//v2.2.0
		renamedTalents.put("RESTORED_WILLPOWER",        "LIQUID_WILLPOWER");
		renamedTalents.put("ENERGIZING_UPGRADE",        "INSCRIBED_POWER");
		renamedTalents.put("MYSTICAL_UPGRADE",          "INSCRIBED_STEALTH");
		renamedTalents.put("RESTORED_NATURE",           "LIQUID_NATURE");
		renamedTalents.put("RESTORED_AGILITY",          "LIQUID_AGILITY");
		//v2.1.0
		renamedTalents.put("LIGHTWEIGHT_CHARGE",        "PRECISE_ASSAULT");
		//v2.0.0 BETA
		renamedTalents.put("LIGHTLY_ARMED",             "UNENCUMBERED_SPIRIT");
		//v2.0.0
		renamedTalents.put("ARMSMASTERS_INTUITION",     "VETERANS_INTUITION");
	}

	public static void restoreTalentsFromBundle( Bundle bundle, Hero hero ){
		if (bundle.contains("replacements")){
			Bundle replacements = bundle.getBundle("replacements");
			for (String key : replacements.getKeys()){
				String value = replacements.getString(key);
				if (renamedTalents.containsKey(key)) key = renamedTalents.get(key);
				if (renamedTalents.containsKey(value)) value = renamedTalents.get(value);
				if (!removedTalents.contains(key) && !removedTalents.contains(value)){
					try {
						hero.metamorphedTalents.put(Talent.valueOf(key), Talent.valueOf(value));
					} catch (Exception e) {
						ShatteredPixelDungeon.reportException(e);
					}
				}
			}
		}

		if (hero.heroClass != null)     initClassTalents(hero);
		if (hero.subClass != null)      initSubclassTalents(hero);
		if (hero.armorAbility != null)  initArmorTalents(hero);

		for (int i = 0; i < MAX_TALENT_TIERS; i++){
			LinkedHashMap<Talent, Integer> tier = hero.talents.get(i);
			Bundle tierBundle = bundle.contains(TALENT_TIER+(i+1)) ? bundle.getBundle(TALENT_TIER+(i+1)) : null;

			if (tierBundle != null){
				for (String tName : tierBundle.getKeys()){
					int points = tierBundle.getInt(tName);
					if (renamedTalents.containsKey(tName)) tName = renamedTalents.get(tName);
					if (!removedTalents.contains(tName)) {
						try {
							Talent talent = Talent.valueOf(tName);
							if (tier.containsKey(talent)) {
								tier.put(talent, Math.min(points, talent.maxPoints()));
							}
						} catch (Exception e) {
							ShatteredPixelDungeon.reportException(e);
						}
					}
				}
			}
		}
	}

}
