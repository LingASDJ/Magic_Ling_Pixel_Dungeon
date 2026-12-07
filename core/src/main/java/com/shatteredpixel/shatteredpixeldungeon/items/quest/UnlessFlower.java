package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.Conducts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class UnlessFlower extends Ankh {

    {
        image = ItemSpriteSheet.UNLESSFLOWER;
        unique = true;
        spankh = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        if (Dungeon.isDLC(Conducts.Conduct.DEV)) {
            return super.actions(hero);
        }
        return new ArrayList<>();
    }


    public static class UnlessFlowerTime extends Buff implements Hero.Doom {

        {
            type = buffType.POSITIVE;
            actPriority = HERO_PRIO + 1;
        }

        private int level = 0;
        private int interval = 1;
        private int hpLimit = -1;

        public static boolean blocksHealing(Char ch) {
            return ch != null
                    && ch.buff(UnlessFlowerTime.class) != null;
        }

        @Override
        public boolean attachTo(Char target) {
            if (super.attachTo(target)) {
                // Buff restoration happens before attachTo, so initialize here.
                if (hpLimit < 0) {
                    hpLimit = target.HP;
                }
                return true;
            }

            return false;
        }

        @Override
        public boolean act() {
            if (target.isAlive()) {
                // Only damage may lower this limit; healing may not raise it.
                if (target.HP > hpLimit) {
                    target.HP = hpLimit;
                } else {
                    hpLimit = target.HP;
                }

                spend( interval );
                if (--level <= 0) {
                    detach();
                }
                target.damage(1,this, Char.DamageType.REAL);

                if (target.HP < hpLimit) {
                    hpLimit = target.HP;
                }
            } else {
                detach();
            }

            if (level <= 0) {
                detach();
            }

            return true;
        }

        public int level() {
            return level;
        }

        public void set( int value, int time ) {
            if (level <= value) {
                level = value;
                interval = time;
                hpLimit = target.HP;
                spend(time - cooldown() - 1);
            }
        }

        @Override
        public int icon() {
            return BuffIndicator.UNLESS;
        }

        @Override
        public float iconFadePercent() {
            if (target instanceof Hero){
                float max = ((Hero) target).lvl;
                return Math.max(0, (max-level)/max);
            }
            return 0;
        }

        @Override
        public String iconTextDisplay() {
            return Integer.toString(level);
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", level, dispTurns(visualcooldown()));
        }

        private static final String LEVEL	    = "level";
        private static final String INTERVAL    = "interval";
        private static final String HP_LIMIT    = "hp_limit";

        @Override
        public void storeInBundle( Bundle bundle ) {
            super.storeInBundle( bundle );
            bundle.put( INTERVAL, interval );
            bundle.put( LEVEL, level );
            bundle.put( HP_LIMIT, hpLimit );
        }

        @Override
        public void restoreFromBundle( Bundle bundle ) {
            super.restoreFromBundle( bundle );
            interval = bundle.getInt( INTERVAL );
            level = bundle.getInt( LEVEL );
            hpLimit = bundle.contains(HP_LIMIT)
                    ? bundle.getInt(HP_LIMIT)
                    : -1;
        }


        @Override
        public void onDeath() {
            Dungeon.fail( this );
            GLog.n( Messages.get(this, "ondeath") );
        }

    }

}

