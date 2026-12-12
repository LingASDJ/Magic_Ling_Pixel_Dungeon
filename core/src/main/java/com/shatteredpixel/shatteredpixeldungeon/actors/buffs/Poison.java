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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Poison extends Buff implements Hero.Doom, DotBuff {
	public static final float DURATION = 4f;
	protected float left;
	private int sourceHeroId = -1;

	public float GetPoisonLevel(){
		return left;
	}
	
	private static final String LEFT	= "left";
	private static final String SOURCE_HERO_ID = "source_hero_id";

	{
		type = buffType.NEGATIVE;
		announced = true;
	}


	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
		bundle.put(SOURCE_HERO_ID, sourceHeroId);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getFloat( LEFT );
		sourceHeroId = bundle.getInt(SOURCE_HERO_ID);
	}

	public void set( float duration ) {
		this.left = Math.max(duration, left);
	}

	public void setWithHero(float duration, Hero sourceHero) {
		float previousLeft = left;
		set(duration);

		// 只有这次毒更强、实际覆盖了旧毒时才替换来源。
		if (left > previousLeft && sourceHero != null) {
			sourceHeroId = sourceHero.id();
		}
	}

	public void extend( float duration ) {
		this.left += duration;
	}

	/**
	 * Adds duration on every application and updates attribution to the latest hero source.
	 */
	public void extendWithHero(float duration, Hero sourceHero) {
		extend(duration);

		if (sourceHero != null) {
			sourceHeroId = sourceHero.id();
		}
	}
	
	@Override
	public int icon() {
		return BuffIndicator.POISON;
	}
	
	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.6f, 0.2f, 0.6f);
	}

	public String iconTextDisplay(){
		return Integer.toString((int) left);
	}

	@Override
	public int dotTickDamage() {
		return (int) (left / 3) + 1;
	}

	@Override
	public float dotLeftTurns() {
		return left;
	}

	@Override
	public void dotShrinkTurns(float turns) {
		left -= turns;
		if (left <= 0) detach();
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns(left));
	}

	@Override
	public boolean attachTo(Char target) {
		if (super.attachTo(target) && target.sprite != null){
			CellEmitter.center(target.pos).burst( PoisonParticle.SPLASH, 5 );
			return true;
		} else
			return false;
	}

	@Override
	public boolean act() {
		if (target.isAlive()) {

			Hero sourceHero = null;

			if (sourceHeroId > 0) {
				Actor source = Actor.findById(sourceHeroId);

				if (source instanceof Hero) {
					sourceHero = (Hero) source;
				}
			}

			target.damageWithSource((int) (left / 3) + 1, this, Char.DamageType.Element, sourceHero);
			spend(TICK);
			//苦难：巫妖在场且携带失魂时，中毒的持续时间不再减少
			if (!agonyFrozen() && (left -= TICK) <= 0) {
				detach();
			}
		} else {
			detach();
		}

		return true;
		}

	@Override
	public void onDeath() {
		Badges.validateDeathFromPoison();
		
		Dungeon.fail( this );
		GLog.n( Messages.get(this, "ondeath") );
	}
}
