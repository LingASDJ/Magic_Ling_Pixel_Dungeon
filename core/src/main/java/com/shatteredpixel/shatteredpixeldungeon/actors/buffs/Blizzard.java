package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlizzardEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/**
 * 十地霜华：一片持续若干回合、每回合对范围内敌人施加冻伤的暴风雪。
 */
public class Blizzard extends Buff {

    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    public int center;
    public int rectW = 3;
    public int rectH = 3;
    public int left = 8;
    public int depth;

    /** 持续飘雪的特效，不参与存档，读档后会在 act() 里重新挂上 */
    private transient BlizzardEmitter fx;
    /** fx 是挂在哪个场景上的，场景被重建后要重新挂 */
    private transient GameScene fxScene;

    public void setup(int center, int rectW, int rectH, int duration) {
        this.center = center;
        this.rectW = rectW;
        this.rectH = rectH;
        this.left = duration;
        this.depth = Dungeon.depth;
    }

    /** 保证暴风雪特效一直存在（换层、场景重建后会自动补回） */
    public void spawnFx() {
        if (GameScene.scene == null) return;
        if (fx == null || fx.parent == null || fxScene != GameScene.scene) {
            fx = new BlizzardEmitter(this);
            fxScene = GameScene.scene;
            GameScene.effectGroup(fx);
        }
    }

    @Override
    public void detach() {
        //发射器会自己发现 buff 已经移除，停止补充雪花后自然收尾，这里只要断开引用
        fx = null;
        if (target != null) {
            super.detach();
        }
    }

    public int coldTalentLevel() {
        Hero hero = Dungeon.hero;
        return hero == null ? 0 : hero.pointsInTalent(Talent.BONE_CHILL);
    }

    @Override
    public boolean act() {
        if (Dungeon.depth != depth || left <= 0) {
            detach();
            return true;
        }

        //飘雪是一直在下的，不等每回合结算
        spawnFx();

        int w = Dungeon.level.width();
        int h = Dungeon.level.height();
        int cx = center % w;
        int cy = center / w;
        int halfW = rectW / 2;
        int halfH = rectH / 2;

        for (int y = Math.max(0, cy - halfH); y <= Math.min(h - 1, cy + halfH); y++) {
            for (int x = Math.max(0, cx - halfW); x <= Math.min(w - 1, cx + halfW); x++) {
                int cell = x + y * w;
                Char ch = Actor.findChar(cell);
                // 范围内所有目标（敌方、友方、中立）都会吃冻伤，只排除施法者自己
                if (ch == null || ch == Dungeon.hero) continue;

                Buff.affect(ch, Chill.class, 4f);

                int coldPts = coldTalentLevel();
                if (coldPts > 0) {
                    FrostBite bite = Buff.affect(ch, FrostBite.class, 2f);
                    bite.points = coldPts;
                    bite.setArea(center, rectW, rectH);
                }

                Chill chill = ch.buff(Chill.class);
                if (chill != null && chill.cooldown() >= 9
                        && ch.buff(EternalFrost.class) == null
                        && ch.buff(EternalFrost.FrostImmunity.class) == null) {
                    Buff.affect(ch, EternalFrost.class);
                    left -= 2;
                    Splash.at(cell, 0x9CC6EA, 5);
                }
            }
        }

        Splash.at(center, 0xA9CFEF, 3);
        left--;
        spend(TICK);
        if (left <= 0) detach();
        return true;
    }

    @Override
    public int icon() {
        return BuffIndicator.FROST;
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", left);
    }

    private static final String LEFT = "left";
    private static final String CENTER = "center";
    private static final String RECT_W = "rectw";
    private static final String RECT_H = "recth";
    private static final String DEPTH = "depth";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(LEFT, left);
        bundle.put(CENTER, center);
        bundle.put(RECT_W, rectW);
        bundle.put(RECT_H, rectH);
        bundle.put(DEPTH, depth);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        left = bundle.getInt(LEFT);
        center = bundle.getInt(CENTER);
        rectW = bundle.getInt(RECT_W);
        rectH = bundle.getInt(RECT_H);
        depth = bundle.getInt(DEPTH);
    }
}
