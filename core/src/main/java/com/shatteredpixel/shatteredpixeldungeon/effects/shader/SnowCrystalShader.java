package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 雪夜猎礼专属雪花粒子：纯代码绘制的六角冰晶雪花（蓝白动态渐变）。
 */
public class SnowCrystalShader extends ShaderScript {

    private final Uniform uTime;

    public SnowCrystalShader() {
        super();
        uTime = customUniform("uTime");
    }

    public static SnowCrystalShader get() {
        return Script.use(SnowCrystalShader.class);
    }

    public void setTime(float value) {
        uTime.value1f(value);
    }

    @Override
    protected String effectSource() {
        return loadEffect("shaders/snow_crystal.glsl");
    }
}
