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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

abstract public class KindOfWeapon extends EquipableItem {
	
	protected static final float TIME_TO_EQUIP = 1f;

	protected String hitSound = Assets.Sounds.HIT;
	protected float hitSoundPitch = 1f;

	// 命中后调用（此时 defender.damage() 已经结算完毕）
	public void onAttackHit(Char attacker, Char defender, int damageDealt) { }
	// 未命中（闪避/无敌/被格挡）后调用
	public void onAttackMissed(Char attacker, Char defender) { }

	@Override
	public void execute(Hero hero, String action) {
		if (hero.subClass == HeroSubClass.CHAMPION && action.equals(AC_EQUIP)){
			usesTargeting = false;
			String primaryName = Messages.titleCase(hero.belongings.weapon != null ? hero.belongings.weapon.trueName() : Messages.get(KindOfWeapon.class, "empty"));
			String secondaryName = Messages.titleCase(hero.belongings.secondWep != null ? hero.belongings.secondWep.trueName() : Messages.get(KindOfWeapon.class, "empty"));
			if (primaryName.length() > 18) primaryName = primaryName.substring(0, 15) + "...";
			if (secondaryName.length() > 18) secondaryName = secondaryName.substring(0, 15) + "...";
			GameScene.show(new WndOptions(
					new ItemSprite(this),
					Messages.titleCase(name()),
					Messages.get(KindOfWeapon.class, "which_equip_msg"),
					Messages.get(KindOfWeapon.class, "which_equip_primary", primaryName),
					Messages.get(KindOfWeapon.class, "which_equip_secondary", secondaryName)
			){
				@Override
				protected void onSelect(int index) {
					super.onSelect(index);
					if (index == 0 || index == 1){
						//与Equipableltem.execute()相同的作用
						ArrayList<Integer> slots =
								Dungeon.quickslot.getSlots(KindOfWeapon.this);

						String[] savedActions = new String[slots.size()];

						for (int i = 0; i < slots.size(); i++) {
							savedActions[i] =
									Dungeon.quickslot.getSlotAction(slots.get(i));
						}

						slotOfUnequipped = -1;

						if (index == 0) {
							doEquip(hero);
						} else {
							equipSecondary(hero);
						}
						//
						if (!slots.isEmpty()) {

							for (int i = 0; i < slots.size(); i++) {
								Dungeon.quickslot.setSlotWithAction(
										slots.get(i),
										KindOfWeapon.this,
										savedActions[i]
								);
							}

							updateQuickslot();

						} else if (slotOfUnequipped != -1
								&& defaultAction() != null) {

							Dungeon.quickslot.setSlot(
									slotOfUnequipped,
									KindOfWeapon.this
							);
							updateQuickslot();
						}
					}
				}
			});
		} else {
			super.execute(hero, action);
		}
	}

	@Override
	public boolean isEquipped( Hero hero ) {
		if(hero != null){
			return hero.belongings.weapon() == this || hero.belongings.secondWep() == this;
		}
        return false;
    }
	
	@Override
	public boolean doEquip( Hero hero ) {
		// 恶意揣测：穿上前拦截未知诅咒
		if (Talent.maliciousSpeculationBlock(hero, this)) {
			hero.spendAndNext( TIME_TO_EQUIP );
			return false;
		}
		boolean wasInInv = hero.belongings.contains(this);
		detachAll( hero.belongings.backpack );
		
		if (hero.belongings.weapon == null || hero.belongings.weapon.doUnequip( hero, true )) {
			
			hero.belongings.weapon = this;
			activate( hero );
			Talent.onItemEquipped(hero, this);
			//Badges.validateDuelistUnlock();
			ActionIndicator.refresh();
			updateQuickslot();

			cursedKnown = true;
			if (cursed) {
				equipCursed( hero );
				GLog.n( Messages.get(KindOfWeapon.class, "equip_cursed") );
			}

			if (wasInInv && hero.hasTalent(Talent.SWIFT_EQUIP)) {
				if (hero.buff(Talent.SwiftEquipCooldown.class) == null){
					hero.spendAndNext(-hero.cooldown());
					Buff.affect(hero, Talent.SwiftEquipCooldown.class, 19f)
							.secondUse = hero.pointsInTalent(Talent.SWIFT_EQUIP) == 2;
					GLog.i(Messages.get(this, "swift_equip"));
				} else if (hero.buff(Talent.SwiftEquipCooldown.class).hasSecondUse()) {
					hero.spendAndNext(-hero.cooldown());
					hero.buff(Talent.SwiftEquipCooldown.class).secondUse = false;
					GLog.i(Messages.get(this, "swift_equip"));
				} else {
					hero.spendAndNext(TIME_TO_EQUIP);
				}
			} else {
				hero.spendAndNext(TIME_TO_EQUIP);
			}
			return true;
			
		} else {
			
			collect( hero.belongings.backpack );
			return false;
		}
	}

	public boolean equipSecondary( Hero hero ){
		// 恶意揣测：穿上前拦截未知诅咒
		if (Talent.maliciousSpeculationBlock(hero, this)) {
			hero.spendAndNext( TIME_TO_EQUIP );
			return false;
		}
		boolean wasInInv = hero.belongings.contains(this);
		detachAll( hero.belongings.backpack );

		if (hero.belongings.secondWep == null || hero.belongings.secondWep.doUnequip( hero, true )) {

			hero.belongings.secondWep = this;
			activate( hero );
			Talent.onItemEquipped(hero, this);
			//Badges.validateDuelistUnlock();
			ActionIndicator.refresh();
			updateQuickslot();

			cursedKnown = true;
			if (cursed) {
				equipCursed( hero );
				GLog.n( Messages.get(KindOfWeapon.class, "equip_cursed") );
			}

			if (wasInInv && hero.hasTalent(Talent.SWIFT_EQUIP)) {
				if (hero.buff(Talent.SwiftEquipCooldown.class) == null){
					hero.spendAndNext(-hero.cooldown());
					Buff.affect(hero, Talent.SwiftEquipCooldown.class, 19f)
							.secondUse = hero.pointsInTalent(Talent.SWIFT_EQUIP) == 2;
					GLog.i(Messages.get(this, "swift_equip"));
				} else if (hero.buff(Talent.SwiftEquipCooldown.class).hasSecondUse()) {
					hero.spendAndNext(-hero.cooldown());
					hero.buff(Talent.SwiftEquipCooldown.class).secondUse = false;
					GLog.i(Messages.get(this, "swift_equip"));
				} else {
					hero.spendAndNext(TIME_TO_EQUIP);
				}
			} else {
				hero.spendAndNext(TIME_TO_EQUIP);
			}
			return true;

		} else {

			collect( hero.belongings.backpack );
			return false;
		}
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		boolean second = hero.belongings.secondWep == this;

		if (second){
			//do this first so that the item can go to a full inventory
			hero.belongings.secondWep = null;
		}

		if (super.doUnequip( hero, collect, single )) {

			if (!second){
				hero.belongings.weapon = null;
			}
			return true;

		} else {

			if (second){
				hero.belongings.secondWep = this;
			}
			return false;

		}
	}

	public int min(){
		int gild = this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon
				? ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) this).gildDamageBonus : 0;
		return min(buffedLvl()) + gild;
	}

	public int max(){
		int gild = this instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon
				? ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon) this).gildDamageBonus : 0;
		return max(buffedLvl()) + gild;
	}

	abstract public int min(int lvl);
	abstract public int max(int lvl);

	public int damageRoll( Char owner ) {
		if (owner instanceof Hero){
			return Hero.heroDamageIntRange(min(), max());
		} else {
			return Random.NormalIntRange(min(), max());
		}
	}
	
	public float accuracyFactor( Char owner, Char target ) {
		return 1f;
	}
	
	public float delayFactor( Char owner ) {
		return 1f;
	}

	public int reachFactor( Char owner ){
		return 1;
	}
	
	public boolean canReach( Char owner, int target){
		return canReach(owner, target, false);
	}

	/**
	 * @param ignoreChars true 时不把其他角色视为路径阻挡（用于连斩等已经开始的连续攻击判定，
	 *                    避免新召唤物/怨灵卡住后续连击；墙体等地形仍然生效）。
	 */
	public boolean canReach( Char owner, int target, boolean ignoreChars){
		int reach = reachFactor(owner);
		if (Dungeon.level.distance( owner.pos, target ) > reach){
			return false;
		} else {
			boolean[] passable = BArray.not(Dungeon.level.solid, null);
			if (!ignoreChars) {
				for (Char ch : Actor.chars()) {
					if (ch != owner) passable[ch.pos] = false;
				}
			}

			PathFinder.buildDistanceMap(target, passable, reach);

			return PathFinder.distance[owner.pos] <= reach;
		}
	}

	// 旧 · 武器的护甲增幅API
	public int defenseFactor( Char owner ) {
		return 0;
	}

	// 装备时提供的护甲下限，默认 0
	public int DRMin(Char owner){ return 0; }

	// 装备时提供的护甲上限，默认沿用旧 API
	public int DRMax(Char owner){ return defenseFactor(owner); }

	// 统一掷点入口：所有读取武器护甲的地方都调它
	public int defenseRoll(Char owner){
		int min = Math.max(0, DRMin(owner));
		int max = Math.max(0, DRMax(owner));
		return Random.NormalIntRange(Math.min(min, max), max);
	}

	// 统一的武器护甲文案，武器在 statsInfo() 里调用即可
	public String armorStatsInfo(int min, int max){
		return Messages.get(KindOfWeapon.class, "stats_armor_desc", Math.max(0, min), Math.max(0, max));
	}

	// 按当前英雄的实际状态取护甲区间
	public String armorStatsInfo(){
		Char ch = Dungeon.hero;
		if (ch == null) return armorStatsInfo(0, 0);
		return armorStatsInfo(DRMin(ch), DRMax(ch));
	}

    public abstract float speedFactor(Char owner);

    public int proc(Char attacker, Char defender, int damage ) {
		return damage;
	}

	public void hitSound( float pitch ){
		Sample.INSTANCE.play(hitSound, 1, pitch * hitSoundPitch);
	}
	
}
