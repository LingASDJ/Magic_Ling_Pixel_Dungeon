package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.noosa.ShaderScript;

/**
 * 切换皮肤时“从天而降”的圣诞雪橇车：像素风程序化绘制。
 */
public class SleighShader extends ShaderScript {

    public SleighShader() {
        super();
    }

    public static SleighShader get() {
        return Script.use(SleighShader.class);
    }

    @Override
    protected String effectSource() {
        return loadEffect("shaders/sleigh.glsl");
    }
}
