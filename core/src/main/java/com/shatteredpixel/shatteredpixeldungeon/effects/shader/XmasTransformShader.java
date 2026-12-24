package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 雪夜猎礼转场 shader：程序化绘制圣诞树、飘雪、暖灯、装饰球与礼物盒。
 */
public class XmasTransformShader extends ShaderScript {

    private final Uniform uTime;
    private final Uniform uLife;

    public XmasTransformShader() {
        super();
        uTime = customUniform("uTime");
        uLife = customUniform("uLife");
    }

    public static XmasTransformShader get() {
        return Script.use(XmasTransformShader.class);
    }

    public void setTime(float value) { uTime.value1f(value); }
    public void setLife(float value) { uLife.value1f(value); }

    @Override
    protected String effectSource() {
        return loadEffect(SHADER_PATH);
    }

    private static final String SHADER_PATH = "shaders/xmas_transform.glsl";
}
