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
        return EFFECT_SOURCE;
    }

    private static final String EFFECT_SOURCE =
            "uniform float uTime;\n" +
            "uniform vec2 uSize;\n" +
            "uniform float uRefined;\n" +
            "\n" +
            "float scBand(float value, float target, float width) {\n" +
            "  return 1.0 - smoothstep(width, width + 0.012, abs(value - target));\n" +
            "}\n" +
            "\n" +
            "float scHash(vec2 p) {\n" +
            "  p = fract(p * vec2(123.34, 456.21));\n" +
            "  p += dot(p, p + 45.32);\n" +
            "  return fract(p.x * p.y);\n" +
            "}\n" +
            "\n" +
            "float scNoise(vec2 p) {\n" +
            "  vec2 i = floor(p);\n" +
            "  vec2 f = fract(p);\n" +
            "  f = f * f * (3.0 - 2.0 * f);\n" +
            "  float a = scHash(i);\n" +
            "  float b = scHash(i + vec2(1.0, 0.0));\n" +
            "  float c = scHash(i + vec2(0.0, 1.0));\n" +
            "  float d = scHash(i + vec2(1.0, 1.0));\n" +
            "  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
            "}\n" +
            "\n" +
            "vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
            "  float aspect = uSize.x / max(1.0, uSize.y);\n" +
            "  vec2 p = (uv - 0.5) * vec2(aspect, 1.0) * 2.0;\n" +
            "  float r = length(p);\n" +
            "  float angle = atan(p.y, p.x);\n" +
            "\n" +
            "  float outer = scBand(r, 0.92, 0.018);\n" +
            "  float inner = scBand(r, 0.56, 0.012);\n" +
            "  float middle = scBand(r, 0.73, 0.008);\n" +
            "\n" +
            "  float spikes = smoothstep(0.88, 1.0, abs(sin(angle * 8.0 + uTime * 0.38)));\n" +
            "  spikes *= smoothstep(0.58, 0.65, r) * (1.0 - smoothstep(0.82, 0.90, r));\n" +
            "\n" +
            "  float runes = smoothstep(0.86, 1.0, abs(sin(angle * 18.0 - uTime * 0.62)));\n" +
            "  runes *= smoothstep(0.76, 0.79, r) * (1.0 - smoothstep(0.86, 0.89, r));\n" +
            "\n" +
            "  float brokenArc = smoothstep(0.80, 1.0,\n" +
            "      abs(sin(angle * 3.0 + uTime * 0.21)));\n" +
            "  brokenArc *= scBand(r, 0.43, 0.022);\n" +
            "\n" +
            "  float ember = (1.0 - smoothstep(0.0, 0.30, r));\n" +
            "  ember *= 0.18 + 0.10 * sin(uTime * 1.7 + r * 18.0);\n" +
            "\n" +
            "  float ghostCloud = scNoise(p * 4.0 + vec2(uTime * 0.13, -uTime * 0.27));\n" +
            "  ghostCloud = smoothstep(0.58, 0.92, ghostCloud);\n" +
            "  ghostCloud *= smoothstep(0.12, 0.50, r) * (1.0 - smoothstep(0.82, 1.08, r));\n" +
            "\n" +
            "  float wanderingSoul = sin(angle * 5.0 - uTime * 0.55\n" +
            "      + scNoise(p * 5.0 + uTime * 0.11) * 5.0);\n" +
            "  wanderingSoul = smoothstep(0.72, 1.0, wanderingSoul);\n" +
            "  wanderingSoul *= smoothstep(0.30, 0.68, r)\n" +
            "      * (1.0 - smoothstep(0.88, 1.04, r));\n" +
            "\n" +
            "  vec3 rawColor = vec3(0.31, 0.025, 0.055);\n" +
            "  vec3 servantColor = vec3(0.24, 0.055, 0.36);\n" +
            "  vec3 ghostColor = vec3(0.16, 0.18, 0.23);\n" +
            "  vec3 color = mix(rawColor, servantColor, uRefined);\n" +
            "  color = mix(color, ghostColor, ghostCloud * 0.38 + wanderingSoul * 0.26);\n" +
            "\n" +
            "  float alpha = outer * 0.72 + inner * 0.52 + middle * 0.36;\n" +
            "  alpha += spikes * 0.28 + runes * 0.46 + brokenArc * 0.30 + ember * 0.20;\n" +
            "  alpha += ghostCloud * 0.20 + wanderingSoul * 0.16;\n" +
            "  alpha *= 1.0 - smoothstep(0.98, 1.10, r);\n" +
            "\n" +
            "  return vec4(color * (0.68 + alpha * 0.22), clamp(alpha, 0.0, 0.72));\n" +
            "}\n";
}
