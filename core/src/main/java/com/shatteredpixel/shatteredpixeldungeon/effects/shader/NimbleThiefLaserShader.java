package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 古墓当铺四柱能量/激光束的着色器。
 *
 * <p>画面完全由 shader 生成：中间是白蓝色高亮核心，两侧是青蓝色柔光；
 * 能量光团沿着光束方向不断向汇聚点流动。{@code uTime} 控制流动动画，
 * {@code uSeed} 让四根柱子的光束具有不同相位。</p>
 */
public class NimbleThiefLaserShader extends ShaderScript {

    private final Uniform uTime;
    private final Uniform uSeed;

    public NimbleThiefLaserShader() {
        super();

        uTime = customUniform( "uTime" );
        uSeed = customUniform( "uSeed" );
    }

    public static NimbleThiefLaserShader get() {
        return Script.use( NimbleThiefLaserShader.class );
    }

    public void setTime( float time ) {
        uTime.value1f( time );
    }

    public void setSeed( float seed ) {
        uSeed.value1f( seed );
    }

    @Override
    protected String effectSource() {
        return EFFECT_SOURCE;
    }

    private static final String EFFECT_SOURCE =
            "uniform float uTime;\n" +
            "uniform float uSeed;\n" +
            "\n" +
            "vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
            "  // uv.x 为光束方向（柱子 -> 汇聚点/目标），uv.y 为光束宽度方向\n" +
            "  float across = abs(uv.y - 0.5) * 2.0;\n" +
            "  float core = 1.0 - smoothstep(0.0, 0.32, across);\n" +
            "  float halo = 1.0 - smoothstep(0.0, 1.0, across);\n" +
            "  halo *= halo;\n" +
            "  float ends = smoothstep(0.0, 0.05, uv.x) * (1.0 - smoothstep(0.95, 1.0, uv.x));\n" +
            "\n" +
            "  // 沿光束向汇聚点移动的能量脉冲\n" +
            "  float flow1 = 0.5 + 0.5 * sin((uv.x * 7.0 - uTime * 3.2 + uSeed) * 6.2831853);\n" +
            "  float flow2 = 0.5 + 0.5 * sin((uv.x * 13.0 - uTime * 5.0 + uSeed * 1.7) * 6.2831853);\n" +
            "  float packets = pow(flow2, 4.0);\n" +
            "\n" +
            "  float head = smoothstep(0.82, 1.0, uv.x);\n" +
            "  float breathe = 0.90 + 0.10 * sin(uTime * 4.5 + uSeed * 2.0);\n" +
            "\n" +
            "  vec3 deep = vec3(0.08, 0.28, 0.72);\n" +
            "  vec3 glow = vec3(0.28, 0.78, 1.00);\n" +
            "  vec3 white = vec3(0.88, 1.00, 1.00);\n" +
            "\n" +
            "  vec3 col = mix(deep, glow, halo);\n" +
            "  col = mix(col, white, core * (0.55 + 0.45 * flow1));\n" +
            "  col += white * packets * 0.55;\n" +
            "  col += glow * head * 0.35;\n" +
            "\n" +
            "  float alpha = ends * (core * (0.65 + 0.35 * flow1) + halo * 0.30 + packets * 0.25);\n" +
            "  alpha = clamp(alpha + ends * core * head * 0.15, 0.0, 1.0);\n" +
            "  return vec4(col * breathe, alpha);\n" +
            "}\n";
}
