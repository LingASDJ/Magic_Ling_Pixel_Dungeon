package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ElementalBuff.BaseBuff.ScaryBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.bosses.DwarfGeneral;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class TimeReset extends Weapon.Enchantment {

    private static ItemSprite.Glowing BLUEISH = new ItemSprite.Glowing(Window.BLUE_COLOR);

    private ArrayList<Mob> mobs = new ArrayList<>();
    private ArrayList<Integer> mobpos = new ArrayList<>();

    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage ) {
        int level = Math.max( 0, weapon.buffedLvl() );
        float power = procChanceMultiplier(attacker);

        int scaryMin = Math.max(1, (int)(2f * power));
        int scaryMax = Math.max(scaryMin + 1, (int)(6f * power));

        Buff.affect(defender, ScaryBuff.class).set((100), 1);
        ScaryBuff existingX = defender.buff(ScaryBuff.class);
        if (existingX != null) {
            existingX.damgeScary(Random.Int(scaryMin, scaryMax) * Math.max(1, level));
        }

        if (mobs.isEmpty()) {
            recordVisibleEnemies();
            return damage;
        }

        for (int i = mobs.size() - 1; i >= 0; i--) {
            Mob mob = mobs.get(i);
            Integer oldPos = mobpos.get(i);

            if (mob == null || oldPos == null || !mob.isAlive()
                    || mob.pos < 0 || !Dungeon.level.heroFOV[mob.pos]) {
                continue;
            }

            int currentPos = mob.pos;
            if (oldPos >= 0 && oldPos < Dungeon.level.length() && oldPos != currentPos && Actor.findChar(oldPos) == null) {
                appear(mob, oldPos);
            } else {
                Ballistica trajectory = new Ballistica(currentPos, currentPos + (currentPos - attacker.pos), Ballistica.MAGIC_BOLT);
                WandOfBlastWave.throwChar(mob, trajectory, 2, false, false, this);
            }

            if (mob != defender) {
                Buff.affect(mob, ScaryBuff.class).set((100), 1);
                ScaryBuff existing = mob.buff(ScaryBuff.class);
                if (existing != null) {
                    existing.damgeScary(Math.max(1, Math.round(Random.Int(3, 5) * (power / 2f))));
                }
            }
        }

        recordVisibleEnemies();
        return damage;
    }

    private void recordVisibleEnemies() {
        mobs.clear();
        mobpos.clear();

        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob.alignment == Char.Alignment.ENEMY && mob.isAlive() && mob.pos >= 0 && Dungeon.level.heroFOV[mob.pos]) {
                mobs.add(mob);
                mobpos.add(mob.pos);
            }
        }
    }

    public void appear(Char ch, int pos) {
        if (ch.invisible != 0 || ch.sprite == null) {
            return;
        }

        int fromPos = ch.pos;
        try {
            ch.sprite.interruptMotion();
            ch.move(pos);
            ch.sprite.place(pos);
            ch.sprite.alpha(0);

            int oppositeAdjacent = pos + (pos - fromPos);
            Ballistica trajectory = new Ballistica(
                    pos, oppositeAdjacent, Ballistica.MAGIC_BOLT);
            WandOfBlastWave.throwChar(
                    ch, trajectory, 2, false, false, this);

            if (ch.sprite.parent != null) {
                ch.sprite.parent.add(
                        new AlphaTweener(ch.sprite, 1, 0.4f));
            }
        } catch (Exception e) {
                //
        }

    }

    @Override
    public ItemSprite.Glowing glowing() {
        return BLUEISH;
    }


    public static class MobsWither extends DwarfGeneral.Wither {

        {
            type = buffType.NEGATIVE;
            announced = true;
        }

        public static final float DURATION	= 30f;
        private float damageInc = 0;
        @Override
        public boolean act() {
            if (target.isAlive()) {

                if(hero.belongings.weapon != null){
                    Weapon altWeapon = (Weapon) hero.belongings.weapon;
                    if (altWeapon.enchantment instanceof TimeReset){
                        damageInc = Random.Int(2,3)*altWeapon.enchantment.procChanceMultiplier(hero);
                    }
                }


                target.damage((int)damageInc+1, this);
                damageInc -= (int)damageInc;

                spend(1f);
                if (--level <= 0) {
                    detach();
                }
                if (target == hero && !target.isAlive()){
                    GLog.n(Messages.get(DwarfGeneral.Wither.class, "on_kill"));
                }


            } else {
                detach();
            }

            return true;
        }

        @Override
        public int icon() {
            return BuffIndicator.POISON;
        }

        public static final String DAMAGE = "damage_inc";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(DAMAGE, damageInc);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            damageInc = bundle.getFloat(DAMAGE);
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(1f, 0f, 0f);
        }

    }
}
