package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

/**
 * 精神集中：超魔武装每持续10回合获得，同时只存在一层。
 * 效果与怪物身上的“精神集中”一致：格挡下一次物理攻击，格挡后消失并重新计时。
 * 名称与图标沿用项目里已有的“精神集中”（actors.mobs.shieldhuntsman$focus / monk$focus）。
 */
public class OverlimitFocus extends Buff {

    {
        type = buffType.POSITIVE;
        announced = true;
    }

    @Override
    public int icon() {
        return BuffIndicator.MIND_VISION;
    }

    @Override
    public void tintIcon(Image icon) {
        icon.hardlight(0.25f, 1.5f, 1f);
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }
}
