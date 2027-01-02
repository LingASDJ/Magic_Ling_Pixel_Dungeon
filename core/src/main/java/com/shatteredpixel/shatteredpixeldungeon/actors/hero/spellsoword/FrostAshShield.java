package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * 霜烬：由恶魔之血凝成的奥术护盾，每回合自然消退1点。
 */
public class FrostAshShield extends ShieldBuff {

    {
        type = buffType.POSITIVE;
    }

    @Override
    public boolean act() {
        if (!target.isAlive()) {
            detach();
            return true;
        }
        if (shielding() > 0) {
            decShield(SwordMoves.FROST_ASH_SHIELD_DECAY);
        }
        if (shielding() <= 0) {
            detach();
            return true;
        }
        spend(TICK);
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.ARMOR;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", shielding(), SwordMoves.FROST_ASH_SHIELD_DECAY);
    }
}
