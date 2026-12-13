/*
 * 魔灵像素地牢
 *
 * 天赋：动力蓄能
 * 每移动一定格数，额外回复 1% 护甲技能充能。
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/**
 * 动力蓄能：每移动 25/23/20/18 格额外回复 1% 护甲技能充能。
 * 计数挂在常驻 buff 上（每次移动 +1），达到阈值就清空计数并 +1% 充能。
 */
public class KineticCharge extends Buff {

    {
        type = buffType.POSITIVE;
    }

    public int tiles = 0;

    public static int distanceNeeded(int points) {
        switch (points) {
            case 1: return 25;
            case 2: return 23;
            case 3: return 20;
            case 4: default: return 18;
        }
    }

    /** 英雄每移动一格调用一次。 */
    public static void onMove(Hero hero) {
        if (hero == null) return;
        int points = hero.pointsInTalent(Talent.KINETIC_CHARGE);
        if (points <= 0) return;
        KineticCharge tracker = Buff.affect(hero, KineticCharge.class);
        tracker.tiles++;
        int need = distanceNeeded(points);
        if (tracker.tiles >= need) {
            tracker.tiles -= need;
            ClassArmor armor = hero.belongings.armor() instanceof ClassArmor
                    ? (ClassArmor) hero.belongings.armor() : null;
            if (armor != null) {
                armor.charge = Math.min(100f, armor.charge + 1f);
                armor.updateQuickslot();
                if (hero.sprite != null) {
                    hero.sprite.showStatus(Window.SKYBULE_COLOR, "+1%");
                }
            }
        }
        BuffIndicator.refreshHero();
    }

    @Override
    public boolean act() {
        spend(TICK);
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.NONE;
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", tiles);
    }

    private static final String TILES = "tiles";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(TILES, tiles);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        tiles = bundle.getInt(TILES);
    }
}
