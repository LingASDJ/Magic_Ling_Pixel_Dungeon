package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 破绽：受影响单位的防御和闪避减半，受到的所有伤害增加 8% × 层数。
 * 每经过 5 回合，或受到任意伤害后，减少 1 层。
 */
public class Expose extends Buff {

    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    private int layers = 0;
    private int turnCounter = 0;

    private static final int TURN_INTERVAL = 5;
    private static final String LAYERS = "layers";
    private static final String TURN_COUNTER = "turnCounter";

    public int layers() {
        return layers;
    }

    public void addLayers(int amount) {
        if (amount > 0) {
            layers += amount;
        }
    }

    @Override
    public boolean act() {
        if (target == null || !target.isAlive() || layers <= 0) {
            detach();
            return true;
        }
        turnCounter++;
        if (turnCounter >= TURN_INTERVAL) {
            turnCounter = 0;
            layers--;
            if (layers <= 0) {
                detach();
                return true;
            }
        }
        spend(TICK);
        return true;
    }

    /** 受到任意伤害后减少 1 层。 */
    public void onDamaged() {
        if (layers <= 0) return;
        layers--;
        if (layers <= 0) {
            detach();
        }
    }

    @Override
    public int icon() {
        return BuffIndicator.VULNERABLE;
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", layers, layers * 8);
    }

    @Override
    public String iconTextDisplay() {
        return Integer.toString(layers);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(LAYERS, layers);
        bundle.put(TURN_COUNTER, turnCounter);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        layers = bundle.getInt(LAYERS);
        turnCounter = bundle.getInt(TURN_COUNTER);
    }
}
