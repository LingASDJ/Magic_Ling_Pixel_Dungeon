package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 剑招冷却计时器。每个奥法剑圣只有一份，随回合递减。
 */
public class SwordCooldowns extends Buff {

    public static final int COUNT = 6;

    private int[] cooldowns = new int[COUNT];

    {
        type = buffType.NEUTRAL;
    }

    public int get(int index){
        if (index < 0 || index >= COUNT) return 0;
        return cooldowns[index];
    }

    public void set(int index, int value){
        if (index < 0 || index >= COUNT) return;
        cooldowns[index] = Math.max(0, value);
        BuffIndicator.refreshHero();
    }

    public void clearAll(){
        for (int i = 0; i < COUNT; i++) cooldowns[i] = 0;
        BuffIndicator.refreshHero();
    }

    @Override
    public boolean act() {
        boolean changed = false;
        for (int i = 0; i < COUNT; i++) {
            if (cooldowns[i] > 0) {
                cooldowns[i]--;
                changed = true;
            }
        }
        if (changed) BuffIndicator.refreshHero();
        spend(TICK);
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.NONE;
    }

    private static final String CDS = "cooldowns";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(CDS, cooldowns);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        int[] stored = bundle.getIntArray(CDS);
        if (stored != null) {
            for (int i = 0; i < COUNT && i < stored.length; i++) cooldowns[i] = stored[i];
        }
    }
}
