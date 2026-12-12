package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * 识破：2回合内闪避下1次攻击，成功识破会使周围（其实是全世界）的时间凝滞。
 */
public class SwordInsight extends FlavourBuff {

    {
        type = buffType.POSITIVE;
        announced = true;
    }

    @Override
    public int icon() {
        return BuffIndicator.FORESIGHT;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }
}
