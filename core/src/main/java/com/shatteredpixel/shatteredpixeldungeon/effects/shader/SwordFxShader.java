package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 奥法剑圣剑招的程序化特效 shader，按 uMode 切换：
 * <ul>
 *   <li>mode 0：月牙形剑气弹体（青白发光月牙，开口朝后）；</li>
 *   <li>mode 1：蓝紫色斜向斩击（两端收尖的弧形光刃，uProgress 控制从左到右的挥砍揭示）；</li>
 *   <li>mode 2：红色冲击波（霜烬，uProgress 控制扩散半径）。</li>
 * </ul>
 * 全部用 uv 程序化生成，不依赖额外贴图。
 */
public class SwordFxShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uMode;
	private final Uniform uSize;

	public SwordFxShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uMode = customUniform( "uMode" );
		uSize = customUniform( "uSize" );
	}

	public static SwordFxShader get() {
		return Script.use( SwordFxShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 0..1，斩击挥砍进度 / 冲击波扩散进度 */
	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	/** 0 月牙，1 斩击，2 红色冲击波 */
	public void setMode( int value ) {
		uMode.value1f( value );
	}

	/** 画布的像素宽高，用于把月牙/斩击吸附到游戏像素上 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uProgress;\n" +
			"uniform float uMode;\n" +
			"uniform vec2 uSize;\n" +
			"\n" +
			"// 把 uv 吸附到游戏像素中心，保持像素画风\n" +
			"vec2 swordPixel(vec2 uv) {\n" +
			"  return (floor(uv * uSize) + 0.5) / uSize;\n" +
			"}\n" +
			"\n" +
			"// 月牙：外圆减去向左偏移的内圆，形成开口朝后（朝向 +x 飞行）的月牙\n" +
			"vec4 swordMoon(vec2 uv) {\n" +
			"  vec2 q = swordPixel(uv);\n" +
			"  vec2 p = (q - 0.5) * 2.0;\n" +
			"  float outer = length(p) - 0.88;\n" +
			"  float inner = 0.80 - length(p + vec2(0.30, 0.0));\n" +
			"  float sd = max(outer, inner);\n" +
			"  float body = 1.0 - smoothstep(-0.03, 0.015, sd);\n" +
			"  float glow = 1.0 - smoothstep(0.0, 0.32, sd);\n" +
			"\n" +
			"  // 靠近内凹弧边的部分更亮，像刀刃的高光\n" +
			"  float innerDist = length(p + vec2(0.30, 0.0)) - 0.80;\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.16, innerDist);\n" +
			"  vec3 cyan = vec3(0.22, 0.76, 1.00);\n" +
			"  vec3 light = vec3(0.92, 0.99, 1.00);\n" +
			"  vec3 col = mix(cyan, light, core);\n" +
			"  col *= 0.90 + 0.10 * sin(uTime * 18.0 + p.y * 4.0);\n" +
			"\n" +
			"  float alpha = max(body, glow * 0.30);\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 蓝紫色斩击：两端收尖的弧形光刃\n" +
			"vec4 swordSlash(vec2 uv) {\n" +
			"  vec2 q = swordPixel(uv);\n" +
			"  vec2 p = (q - 0.5) * 2.0;\n" +
			"  float x = p.x;\n" +
			"  float y = p.y;\n" +
			"\n" +
			"  float curve = 0.30 * (1.0 - x * x);\n" +
			"  float d = abs(y - curve);\n" +
			"  float taper = clamp(1.0 - x * x, 0.0, 1.0);\n" +
			"  float halfW = 0.08 + 0.24 * taper;\n" +
			"\n" +
			"  float body = 1.0 - smoothstep(halfW * 0.55, halfW, d);\n" +
			"  float glow = 1.0 - smoothstep(0.0, halfW * 2.8, d);\n" +
			"  float core = 1.0 - smoothstep(0.0, halfW * 0.8, d);\n" +
			"\n" +
			"  // 从左到右快速挥出\n" +
			"  float sweep = mix(-1.2, 1.2, clamp(uProgress * 1.8, 0.0, 1.0));\n" +
			"  float reveal = 1.0 - smoothstep(sweep - 0.15, sweep + 0.15, x);\n" +
			"  body *= reveal;\n" +
			"  glow *= reveal;\n" +
			"\n" +
			"  vec3 violet = vec3(0.40, 0.14, 0.95);\n" +
			"  vec3 blue = vec3(0.16, 0.42, 1.00);\n" +
			"  vec3 white = vec3(0.95, 0.93, 1.00);\n" +
			"  vec3 col = mix(violet, blue, 0.5 + 0.5 * x);\n" +
			"  col = mix(col, white, core * 0.65);\n" +
			"  col *= 0.85 + 0.15 * (0.5 + 0.5 * sin(x * 14.0));\n" +
			"\n" +
			"  float alpha = max(body, glow * 0.50);\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 红色冲击波（霜烬）\n" +
			"vec4 swordBurst(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  if (r > 1.0) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  float ringR = mix(0.08, 0.96, uProgress);\n" +
			"  float width = mix(0.20, 0.035, uProgress);\n" +
			"  float band = 1.0 - smoothstep(width * 0.35, width, abs(r - ringR));\n" +
			"  float ang = atan(p.y, p.x);\n" +
			"  float jag = 0.65 + 0.35 * abs(sin(ang * 7.0 + uTime * 2.5));\n" +
			"  band *= jag;\n" +
			"\n" +
			"  float glow = (1.0 - smoothstep(0.0, 0.95, r))\n" +
			"      * (1.0 - smoothstep(0.25, 0.95, uProgress)) * 0.55;\n" +
			"  float core = 1.0 - smoothstep(0.0, width, abs(r - ringR));\n" +
			"\n" +
			"  vec3 deep = vec3(0.35, 0.00, 0.02);\n" +
			"  vec3 red = vec3(0.90, 0.06, 0.10);\n" +
			"  vec3 bright = vec3(1.00, 0.55, 0.35);\n" +
			"  vec3 col = mix(deep, red, band);\n" +
			"  col = mix(col, bright, core * core * 0.6);\n" +
			"\n" +
			"  float alpha = clamp(band * 0.9 + glow, 0.0, 1.0);\n" +
			"  return vec4(col, alpha);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (uMode < 0.5) {\n" +
			"    return swordMoon(uv);\n" +
			"  }\n" +
			"  if (uMode < 1.5) {\n" +
			"    return swordSlash(uv);\n" +
			"  }\n" +
			"  return swordBurst(uv);\n" +
			"}\n";
}
