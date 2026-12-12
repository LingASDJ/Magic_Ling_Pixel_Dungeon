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
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageContext;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Sacrificial;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class Bleeding extends Buff implements DotBuff {

	{
		type = buffType.NEGATIVE;
		announced = true;
	}


	protected float level;

	//used in specific cases where the source of the bleed is important for death logic
	private Class source;
	private int sourceHeroId = -1;

	public float level(){
		return level;
	}

	private static final String LEVEL	= "level";
	private static final String SOURCE	= "source";
	private static final String SOURCE_HERO_ID = "source_hero_id";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEVEL, level );
		bundle.put( SOURCE, source );
		bundle.put( SOURCE_HERO_ID, sourceHeroId );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		level = bundle.getFloat( LEVEL );
		source = bundle.getClass( SOURCE );
		sourceHeroId = bundle.contains( SOURCE_HERO_ID )
				? bundle.getInt( SOURCE_HERO_ID )
				: -1;
	}

	public void set( float level ) {
		set( level, null );
	}

	public void set( float level, Class source ){
		if (this.level < level) {
			this.level = Math.max(this.level, level);
			this.source = source;
			sourceHeroId = -1;
		}
	}

	public void setWithHero( float level, Hero sourceHero ) {
		setWithHero( level, null, sourceHero );
	}

	public void setWithHero( float level, Class source, Hero sourceHero ) {
		float previousLevel = this.level;
		set( level, source );

		if (this.level > previousLevel && sourceHero != null) {
			sourceHeroId = sourceHero.id();
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.BLEEDING;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(Math.round(level));
	}

	@Override
	public boolean act() {
		if (target == null){
			detach();
			return true;
		}

		if (target.isAlive()) {

			//苦难：巫妖在场且携带失魂时，流血不会随回合衰减
			if (!agonyFrozen()) {
				level = Random.NormalFloat(level / 2f, level);
			}
			int dmg = Math.round(level);

			if (dmg > 0) {

				target.damageWithSource(
						dmg,
						this,
						null,
						DamageContext.heroById( sourceHeroId )
				);
				if (target.sprite.visible) {
					Splash.at( target.sprite.center(), -PointF.PI / 2, PointF.PI / 6,
							target.sprite.blood(), Math.min( 10 * dmg / target.HT, 10 ) );
				}

				if (target == Dungeon.hero && !target.isAlive()) {
					if (source == Chasm.class){
						Badges.validateDeathFromFalling();
					} else if (source == Sacrificial.class){
						Badges.validateDeathFromFriendlyMagic();
					}
					Dungeon.fail( this );
					GLog.n( Messages.get(this, "ondeath") );
				}

				if (source == Sickle.HarvestBleedTracker.class && !target.isAlive()){
					MeleeWeapon.onAbilityKill(Dungeon.hero, target);
				}

				spend( TICK );
			} else {
				detach();
			}

		} else {

			detach();

		}

		return true;
	}

	@Override
	public int dotTickDamage() {
		return Math.max(1, Math.round(level));
	}

	@Override
	public float dotLeftTurns() {
		// 流血没有固定回合数，靠强度自然衰减
		return 0;
	}

	@Override
	public void dotShrinkTurns(float turns) {
		// 没有回合数，无需削减；额外触发只结算伤害
	}

	@Override
	public void dotAdvanceTickAfterProc() {
		if (!agonyFrozen()) {
			level = Random.NormalFloat(level / 2f, level);
		}

		if (level < 0.5f) {
			detach();
		}
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", Math.round(level));
	}
}
