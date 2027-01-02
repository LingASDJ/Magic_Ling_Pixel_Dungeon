package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 剑意：奥法剑圣专属资源。
 * 只能用于施展剑招；每9回合自然积累1点。
 */
public class SwordWill extends Buff {

    {
        type = buffType.POSITIVE;
    }

    public static final int BASE_MAX = 10;
    /// 每积累1点剑意所需回合
    public static final int TURN_GAIN = 9;

    private float will = 0;

    public float getWill(){
        return will;
    }

    public int maxWill(){
        int max = BASE_MAX;
        if (Dungeon.hero != null) {
            // 剑意凌霄
            int ascension = Dungeon.hero.pointsInTalent(Talent.SWORD_WILL_ASCENSION);
            if (ascension == 1) max += 2;
            else if (ascension == 2) max += 6;
            else if (ascension >= 3) max += 10;
        }
        return max;
    }

    /// 剑意凌霄：自然积累间隔由9回合降至8/7/6回合
    public int gainInterval(){
        int interval = TURN_GAIN;
        if (Dungeon.hero != null) {
            interval -= Math.min(3, Dungeon.hero.pointsInTalent(Talent.SWORD_WILL_ASCENSION));
        }
        return Math.max(1, interval);
    }

    /// 奥义期间剑意锁定为开启奥义时的数值
    public boolean isLocked(){
        return Dungeon.hero != null && Dungeon.hero.buff(ArcaneSwordSaintUltimate.class) != null;
    }

    private int lockedWill(){
        if (Dungeon.hero == null) return maxWill();
        ArcaneSwordSaintUltimate ult = Dungeon.hero.buff(ArcaneSwordSaintUltimate.class);
        if (ult == null || ult.lockedWill() < 0) return maxWill();
        return Math.min(ult.lockedWill(), maxWill());
    }

    public void addWill(float value){
        if (value <= 0 || isLocked()) return;
        will = Math.min(will + value, maxWill());
        BuffIndicator.refreshHero();
    }

    /// 锁定期间不改变当前值，返回 0 表示本次没有消耗
    public float spendAll(){
        if (isLocked()) {
            will = lockedWill();
            BuffIndicator.refreshHero();
            return 0;
        }
        float spent = will;
        will = 0;
        BuffIndicator.refreshHero();
        return spent;
    }

    @Override
    public boolean act() {
        if (!target.isAlive()) {
            detach();
            return true;
        }
        if (isLocked()) {
            will = lockedWill();
            BuffIndicator.refreshHero();
            spend(gainInterval());
            return true;
        }
        if (will < maxWill()) {
            addWill(1);
            if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
                Dungeon.hero.sprite.showStatus(0xA0E8FF, "+1 剑意");
            }
        }
        spend(gainInterval());
        return true;
    }

    @Override
    public int icon() {return BuffIndicator.SWORD_WILL;}

    @Override
    public String iconTextDisplay() {
        return String.valueOf(will);
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", will, maxWill(), gainInterval());
    }

    private static final String WILL = "will";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(WILL, will);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        will = bundle.getInt(WILL);
    }
}
