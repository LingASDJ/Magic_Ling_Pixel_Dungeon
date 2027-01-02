package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 奥义：开启时按当前剑意减少所有剑招冷却，
 * 然后在（当前剑意/2）回合内将剑意锁定为开启时的数值并激活剑招的奥义效果。
 * 结束后清空剑意并获得（当前剑意/2）点魔力。
 */
public class ArcaneSwordSaintUltimate extends FlavourBuff {

    /// 奥义强化下“澪一”还能连续使用的次数
    private int mioUses = SwordMoves.MIO_USES;
    private int lockedWill = -1;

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

    public int lockedWill(){
        return lockedWill;
    }

    public void setLockedWill(int value){
        lockedWill = Math.max(0, value);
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
                int willAtEnd = (int) will.getWill();
                float stored = will.spendAll();

                MagicPower mp = ch.buff(MagicPower.class);
                if (mp != null && stored > 0) {
                    mp.getCountMagic(stored / 2f, true);
                }
                SwordCooldowns cds = ch.buff(SwordCooldowns.class);
                if (cds != null) {
                    cds.set(SwordMoves.ULTIMATE, SwordMoves.ultimateCooldown(willAtEnd));
                }
            }
            SwordMoves.fxUltimateOff(ch);
        }
    }

    private static final String MIO = "miouses";
    private static final String LOCKED_WILL = "locked_will";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(MIO, mioUses);
        bundle.put(LOCKED_WILL, lockedWill);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        mioUses = bundle.getInt(MIO);
        lockedWill = bundle.contains(LOCKED_WILL)
                ? bundle.getInt(LOCKED_WILL)
                : -1;
    }
}
