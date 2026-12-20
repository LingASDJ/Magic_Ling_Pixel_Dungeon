package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 万魂幡灵魂空间中的囚魂法阵。
 * 生魂使用暗红色，已炼化的奴仆使用深紫色。环、骨刺、符文带、幽魂雾
 * 和缓慢游动的魂火全部由片元着色器绘制。
 */
public class SoulCircleShader extends ShaderScript {

    private final Uniform uTime;
    private final Uniform uSize;
    private final Uniform uRefined;

    public SoulCircleShader() {
        super();
        uTime = customUniform("uTime");
        uSize = customUniform("uSize");
        uRefined = customUniform("uRefined");
    }

    public static SoulCircleShader get() {
        return Script.use(SoulCircleShader.class);
    }

    public void setTime(float value) {
        uTime.value1f(value);
    }

    public void setSize(float width, float height) {
        uSize.value2f(width, height);
    }

    public void setRefined(boolean value) {
        uRefined.value1f(value ? 1f : 0f);
    }

    @Override
    protected String effectSource() {
        return loadEffect( SHADER_PATH );
    }

    private static final String SHADER_PATH = "shaders/soul_circle.glsl";
}
