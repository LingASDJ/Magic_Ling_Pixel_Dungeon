package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 雪夜猎礼浮空时的暴风雪拖尾：程序化雪雾 + 流动风雪 + 亮雪点。
 */
public class SnowStormShader extends ShaderScript {

    private final Uniform uTime;
    private final Uniform uLife;

    public SnowStormShader() {
        super();
        uTime = customUniform("uTime");
        uLife = customUniform("uLife");
    }

    public static SnowStormShader get() {
        return Script.use(SnowStormShader.class);
    }

    public void setTime(float value) { uTime.value1f(value); }
    public void setLife(float value) { uLife.value1f(value); }

    @Override
    protected String effectSource() {
        return loadEffect("shaders/snow_storm.glsl");
    }
}
