package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 蚀骨寒意：处于暴风雪中时受到的伤害提高 10%/15%/20%/25%。
 * 数值在施加时由暴风雪写入。
 */
public class FrostBite extends FlavourBuff {

    {
        type = buffType.NEGATIVE;
    }

    public int points = 1;

    public float bonusDamage() {
        return 0.05f + 0.05f * points;
    }

    @Override
    public int icon() {
        return BuffIndicator.FROST;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", (int)(bonusDamage() * 100));
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("points", points);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        points = bundle.getInt("points");
    }
}
