/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2023 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MarigoldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Pasty extends Food {

	{
		reset();

		energy = Hunger.STARVING;

		bones = true;
	}

	@Override
    public void reset() {
        super.reset();

        if (RegularLevel.chinaHoliday != RegularLevel.ChinaHoliday.NONE) {
            switch (RegularLevel.chinaHoliday) {
                case ZQJ:
                    image = ItemSpriteSheet.MOONCAKE;
                    break;
                case CJ:
                    image = ItemSpriteSheet.Fish_A;
                    break;
                case QMJ:
                    image = ItemSpriteSheet.QKA;
                    break;
                case CYJ:
                    image = ItemSpriteSheet.RICE_C;
                    break;
                default:
                    // 其它中国节日（如 MEJ）在圣诞/万圣期间不覆盖西方节日外观
                    image = holidayImage();
                    break;
            }
        } else {
            image = holidayImage();
        }
    }

    private int holidayImage() {
        switch (RegularLevel.holiday) {
            case HWEEN:
                return ItemSpriteSheet.PUMPKIN_PIE;
            case XMAS:
                return ItemSpriteSheet.CANDY_CANE;
            default:
                return ItemSpriteSheet.PASTY;
        }
    }

	@Override
    protected void satisfy(Hero hero) {
        super.satisfy(hero);

        if (RegularLevel.chinaHoliday != RegularLevel.ChinaHoliday.NONE) {
            switch (RegularLevel.chinaHoliday) {
                case ZQJ:
                    Buff.affect(hero, Healing.class).setHeal((int) (0.2f * hero.HT + 14), 0.25f, 0);
                    Buff.affect(hero, Haste.class, 10f);
                    ScrollOfRecharging.charge(hero);
                    GLog.p(Messages.get(this, "moonling"));
                    return;
                case CJ:
                    //...but it also awards an extra item that restores 150 hunger
                    FishLeftover left = new FishLeftover();
                    Dungeon.level.drop(left, hero.pos).sprite.drop();
                    hero.belongings.charge(0.5f); //2 turns worth
                    ScrollOfRecharging.charge(hero);
                    Buff.affect(hero, Haste.class, 4f);
                    Buff.affect(Dungeon.hero, ArtifactRecharge.class).prolong(hero.HT / 10f);
                    return;
                case QMJ:
                    //...but it also awards an extra item that restores 150 hunger
                    QingKong lings = new QingKong();
                    Dungeon.level.drop(lings, hero.pos).sprite.drop();
                    hero.belongings.charge(0.5f); //2 turns worth
                    ScrollOfRecharging.charge(hero);
                    Buff.affect(hero, Barrier.class).setShield(8);
                    Buff.affect(hero, MindVision.class, 8f);
                    return;
                case CYJ:
                    Buff.affect(hero, MarigoldBuff.class, 12f);
                    return;
                default:
                    // 其它中国节日回退到西方节日效果（圣诞/万圣）
                    break;
            }
        }

        switch (RegularLevel.holiday) {
            case NONE:
                break; //do nothing extra
            case HWEEN:
                //heals for 10% max hp
                hero.heal(hero.HT / 10);
                hero.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
                break;
            case XMAS:
                Buff.affect( hero, Recharging.class, 2f ); //half of a charge
                ScrollOfRecharging.charge( hero );
                break;
        }
    }

	@Override
    public String name() {
        if (RegularLevel.chinaHoliday != RegularLevel.ChinaHoliday.NONE) {
            switch (RegularLevel.chinaHoliday) {
                case ZQJ:
                    return Messages.get(this, "moon");
                case CJ:
                    return Messages.get(this, "fish_name");
                case QMJ:
                    return Messages.get(this, "qk_name");
                case CYJ:
                    return Messages.get(this, "rice");
                default:
                    // 其它中国节日不覆盖圣诞/万圣名称
                    return holidayName();
            }
        } else {
            return holidayName();
        }
    }

    private String holidayName() {
        switch (RegularLevel.holiday) {
            case HWEEN:
                return Messages.get(this, "pie");
            case XMAS:
                return Messages.get(this, "cane");
            default:
                return Messages.get(this, "pasty");
        }
    }

	@Override
    public String info() {
        if (RegularLevel.chinaHoliday != RegularLevel.ChinaHoliday.NONE) {
            switch (RegularLevel.chinaHoliday) {
                case ZQJ:
                    return Messages.get(this, "moon_desc", Dungeon.hero == null ? "" : Dungeon.hero.name());
                case CJ:
                    return Messages.get(this, "fish_desc");
                case QMJ:
                    return Messages.get(this, "qk_desc");
                case CYJ:
                    return Messages.get(this, "cyj_desc");
                default:
                    // 其它中国节日不覆盖圣诞/万圣描述
                    return holidayInfo();
            }
        } else {
            return holidayInfo();
        }
    }

    private String holidayInfo() {
        switch (RegularLevel.holiday) {
            case HWEEN:
                return Messages.get(this, "pie_desc");
            case XMAS:
                return Messages.get(this, "cane_desc");
            default:
                return Messages.get(this, "pasty_desc");
        }
    }

	public static class FishLeftover extends Food {

		{
			image = ItemSpriteSheet.Fish_B;
			energy = Hunger.HUNGRY/2;
		}

	}

	public static class QingKong extends Food {

		{
			image = ItemSpriteSheet.QKB;
			energy = Hunger.HUNGRY/2;
		}

		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			Buff.affect(hero, Barrier.class).setShield(8);
			Buff.affect(hero, MindVision.class, 5f);
		}

	}

	public static class RiceLiquor extends Food {
		{
			image = ItemSpriteSheet.RICE_LIQUOR;
			energy = Hunger.HUNGRY;
		}

		@Override
		protected void satisfy(Hero hero) {
			super.satisfy(hero);
			hero.heal(hero.HT / 10);
			hero.sprite.emitter().burst( Speck.factory( Speck.HEALING ), 1 );
			Buff.affect( hero, Recharging.class, 2f );
			ScrollOfRecharging.charge( hero );
		}
	}

	@Override
	public int value() {
		return 20 * quantity;
	}
}
