package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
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
    public int center = -1;
    public int rectW = 0;
    public int rectH = 0;
    public int depth = -1;

    public void setArea(int center, int rectW, int rectH) {
        this.center = center;
        this.rectW = rectW;
        this.rectH = rectH;
        this.depth = Dungeon.depth;
    }

    public boolean covers(Char target) {
        if (target == null || center < 0 || Dungeon.level == null
                || Dungeon.depth != depth) {
            return false;
        }

        Blizzard blizzard = Dungeon.hero == null
                ? null : Dungeon.hero.buff(Blizzard.class);
        if (blizzard == null || blizzard.left <= 0
                || blizzard.center != center
                || blizzard.rectW != rectW
                || blizzard.rectH != rectH) {
            return false;
        }

        int w = Dungeon.level.width();
        int cx = center % w;
        int cy = center / w;
        int tx = target.pos % w;
        int ty = target.pos / w;

        return Math.abs(tx - cx) <= rectW / 2
                && Math.abs(ty - cy) <= rectH / 2;
    }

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
        bundle.put("center", center);
        bundle.put("rectw", rectW);
        bundle.put("recth", rectH);
        bundle.put("depth", depth);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        points = bundle.getInt("points");
        center = bundle.getInt("center");
        rectW = bundle.getInt("rectw");
        rectH = bundle.getInt("recth");
        depth = bundle.getInt("depth");
    }
}
