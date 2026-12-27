package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 奥义：剑意达到最大值时可用。开启时刷新所有剑招冷却，
 * 然后在（剑意/2）回合内将剑意锁定为最大值并激活剑招的奥义效果。
 * 结束后清空剑意并获得（剑意/3）点魔力。
 */
public class ArcaneSwordSaintUltimate extends FlavourBuff {

    /// 奥义强化下“澪一”还能连续使用的次数
    private int mioUses = SwordMoves.MIO_USES;

    {
        type = buffType.POSITIVE;
        announced = true;
    }

    public int mioUses(){
        return mioUses;
    }

    public void useMio(){
        if (mioUses > 0) mioUses--;
    }

    public void refreshMio(){
        mioUses = SwordMoves.MIO_USES;
    }

    @Override
    public int icon() {
        return BuffIndicator.SWORD_ULTIMATE;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", (int)Math.ceil(visualcooldown()), mioUses);
    }

    @Override
    public void detach() {
        Char ch = target;
        super.detach();
        if (ch != null) {
            SwordWill will = ch.buff(SwordWill.class);
            if (will != null) {
                int maxWill = (int) will.getWill();
                float stored = will.spendAll();

                MagicPower mp = ch.buff(MagicPower.class);
                if (mp != null && stored > 0) {
                    mp.getCountMagic(stored / 3f, true);}
                SwordCooldowns cds = ch.buff(SwordCooldowns.class);
                if (cds != null) {
                    cds.set(SwordMoves.ULTIMATE, SwordMoves.ultimateCooldown(maxWill));
                }
            }
            SwordMoves.fxUltimateOff(ch);
        }
    }

    private static final String MIO = "miouses";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(MIO, mioUses);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        mioUses = bundle.getInt(MIO);
    }
}
