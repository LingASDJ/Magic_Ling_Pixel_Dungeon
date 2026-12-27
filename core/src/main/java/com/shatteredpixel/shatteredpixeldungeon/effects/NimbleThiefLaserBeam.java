package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.NimbleThiefLaserShader;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 古墓当铺防御系统的着色器光束。
 *
 * <p>life 小于等于 0 时光束持续存在，由调用方主动移除；
 * life 大于 0 时光束会在该时间内逐渐淡出，用于最终发射的激光。</p>
 */
public class NimbleThiefLaserBeam extends Image {

    private final float life;
    private float age = 0f;
    private float time = 0f;
    private final float seed = Random.Float( 100f );

    /**
     * @param s         光束起点
     * @param e         光束终点
     * @param thickness 光束宽度（像素）
     * @param life      存活时间；小于等于 0 表示持续存在
     */
    public NimbleThiefLaserBeam( PointF s, PointF e, float thickness, float life ) {
        super( Assets.Interfaces.WHITE_RECT );

        float dx = e.x - s.x;
        float dy = e.y - s.y;
        float length = Math.max( 1f, (float) Math.sqrt( dx * dx + dy * dy ) );

        width = length;
        height = Math.max( 1f, thickness );
        updateVertices();

        origin.set( 0, height / 2f );
        x = s.x;
        y = s.y - height / 2f;
        angle = (float) (Math.atan2( dy, dx ) * 180.0 / Math.PI);

        this.life = life;
        alpha( 1f );
    }

    @Override
    public void update() {
        super.update();
        time += Game.elapsed;

        if (life > 0f) {
            age += Game.elapsed;
            float progress = Math.min( 1f, age / life );
            alpha( 1f - progress );
            if (progress >= 1f) {
                killAndErase();
            }
        }
    }

    @Override
    public void draw() {
        Blending.setLightMode();
        super.draw();
        Blending.setNormalMode();
    }

    @Override
    protected NoosaScript script() {
        NimbleThiefLaserShader shader = NimbleThiefLaserShader.get();

        //ShaderScript 的相机缓存不会被 Game 每帧自动重置
        shader.resetCamera();
        shader.setTime( time );
        shader.setSeed( seed );

        return shader;
    }
}
