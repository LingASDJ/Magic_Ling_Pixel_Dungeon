package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/**
 * 振刀：格挡1回合。期间免疫近战伤害，受到近战攻击时反击。
 * 奥义状态下免疫所有伤害、反击伤害翻倍，远程攻击者被施加幻惑。
 */
public class SwordParry extends FlavourBuff {

    {
        type = buffType.POSITIVE;
        announced = true;
    }

    @Override
    public int icon() {
        return BuffIndicator.DUEL_GUARD;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }
}
