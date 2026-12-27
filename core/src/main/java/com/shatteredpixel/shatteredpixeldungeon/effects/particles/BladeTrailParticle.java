package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * 飞刃飞行时的拖尾小粒子：短促亮点，带一点散开，随时间缩小并淡出。
 */
public class BladeTrailParticle extends PixelParticle {

    private float startSize;

    public BladeTrailParticle() {
        super();
    }

    public void reset(float x, float y, int color, float size) {
        revive();

        this.x = x;
        this.y = y;
        color(color);
        startSize = size;
        size(size);

        left = lifespan = Random.Float(0.18f, 0.32f);

        // 轻微散开，让拖尾看起来不那么死板
        speed.set(Random.Float(-12f, 12f), Random.Float(-8f, 16f));
        acc.set(0f, 0f);
        am = 0.9f;
    }

    @Override
    public void update() {
        super.update();

        float p = Math.max(0f, left / lifespan);
        size(startSize * p);
        am = 0.9f * p;
    }
}
