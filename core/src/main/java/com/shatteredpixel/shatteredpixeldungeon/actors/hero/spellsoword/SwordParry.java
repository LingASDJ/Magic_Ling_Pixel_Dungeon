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
        // 在英雄下一次行动前到期：只覆盖释放当回合的敌方行动，
        // 到下一回合就该失效，不能继续持续下去
        actPriority = HERO_PRIO + 1;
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
