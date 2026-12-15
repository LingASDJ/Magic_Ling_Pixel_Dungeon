package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * 恶魔旨意：被冰澪恶魔侵蚀，每回合随机承受1种负面效果。
 */
public class DemonicPossession extends FlavourBuff {

    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    /// 每种负面效果的持续时间（由天赋决定）
    public int effectTurns = 2;
    /// 生机掠夺天赋等级
    public int drainPoints = 0;
    /// 恶魔旨意总持续时间
    public int turnsLeft = 0;

    private static final Class<?>[] DEBUFFS = {
            Weakness.class, BrokenArmor.class, Blindness.class,
            Cripple.class, Vertigo.class, Slow.class
    };

    public void setup(int durationTurns, int effectTurns, int drainPoints) {
        this.turnsLeft = durationTurns;
        this.effectTurns = effectTurns;
        this.drainPoints = drainPoints;
    }

    @Override
    public boolean act() {
        if (target == null || !target.isAlive() || turnsLeft <= 0) {
            detach();
            return true;
        }

        if (target.buff(DemonicPossession.class) == this) {
            Class<?> cls = DEBUFFS[Random.Int(DEBUFFS.length)];
            Buff.affect(target, (Class) cls, effectTurns);
        }

        if (drainPoints > 0) {
            int drain = 2 * drainPoints;
            target.damage(drain, this, Char.DamageType.REAL);
            Hero hero = Dungeon.hero;
            if (hero != null) {
                int heal = drainPoints <= 2 ? 1 : 2;
                hero.HP = Math.min(hero.HT, hero.HP + heal);
            }
        }

        if (!target.isAlive()) {
            detach();
            return true;
        }

        turnsLeft--;
        if (turnsLeft <= 0) {
            detach();
            return true;
        }

        spend(TICK);
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.HEX;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", effectTurns, Math.max(0, turnsLeft));
    }

    @Override
    public String iconTextDisplay() {
        return Integer.toString(Math.max(0, turnsLeft));
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("effectturns", effectTurns);
        bundle.put("drain", drainPoints);
        bundle.put("turnsleft", turnsLeft);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        effectTurns = bundle.getInt("effectturns");
        drainPoints = bundle.getInt("drain");
        turnsLeft = bundle.contains("turnsleft") ? bundle.getInt("turnsleft") : 8;
    }
}
