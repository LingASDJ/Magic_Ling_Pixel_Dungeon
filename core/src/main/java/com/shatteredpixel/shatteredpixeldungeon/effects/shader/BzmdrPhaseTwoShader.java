package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 二阶段转换·场景内特效着色器（{@code BzmdrPhaseTwoFx} 用；世界坐标，非全屏）。
 *
 * <p>Boss 闪现到 212 后，以它为中心展开一圈紫色/紫红色“死亡之环”与向上升腾的魂流/光柱，
 * 不做全屏暗幕或全屏闪：只覆盖 Boss 周围约 11×11 格，转场结束即淡出，场景其余部分保持可见。
 * 颜色从紫色（与开场同色系）在转场后段过渡到紫红/洋红，呼应 Boss 二阶段红黑外观。
 *
 * <p>元素保持简洁：向外扩散的细环、中心光柱、向上升腾的魂流、地面柔环、中心爆闪；
 * 无大面积填充、无刻线/眼/裂纹等杂纹；带轻微 2px 颗粒感。
 *
 * <p>GLSL 1.20 / Web GLSL 3.00 双端兼容，只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrPhaseTwoShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;
	private final Uniform uCell;
	private final Uniform uColors;
	private final Uniform uColors2;
	private final Uniform uColors3;

	public BzmdrPhaseTwoShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
		uCell = customUniform( "uCell" );
		uColors = customUniform( "uColors" );
		uColors2 = customUniform( "uColors2" );
		uColors3 = customUniform( "uColors3" );
	}

	public static BzmdrPhaseTwoShader get() {
		return Script.use( BzmdrPhaseTwoShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setProgress( float value ) { uProgress.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	public void setCell( float value ) { uCell.value1f( value ); }

	/** 主色（紫）、高光（淡紫）、二阶段强调色（紫红/洋红），均为 0xRRGGBB。 */
	public void setColors( int base, int light, int accent ) {
		uColors.value4f(
				((base >> 16) & 0xFF) / 255f,
				((base >> 8) & 0xFF) / 255f,
				(base & 0xFF) / 255f,
				1f );
		uColors2.value4f(
				((light >> 16) & 0xFF) / 255f,
				((light >> 8) & 0xFF) / 255f,
				(light & 0xFF) / 255f,
				1f );
		uColors3.value4f(
				((accent >> 16) & 0xFF) / 255f,
				((accent >> 8) & 0xFF) / 255f,
				(accent & 0xFF) / 255f,
				1f );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uProgress;\n" +
			"uniform vec2 uSize;\n" +
			"uniform float uCell;\n" +
			"uniform vec4 uColors;\n" +
			"uniform vec4 uColors2;\n" +
			"uniform vec4 uColors3;\n" +
			"\n" +
			"float ptHash(vec2 p) {\n" +
			"  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  float tm = uTime;\n" +
			"  float t = clamp(uProgress, 0.0, 1.0);\n" +
			"  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);\n" +
			"  float rE = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float up = -q.y;\n" +
			"\n" +
			"  // 1) 向外扩散的细环（3 圈错开）\n" +
			"  float ring = 0.0;\n" +
			"  for (int i = 0; i < 3; i++) {\n" +
			"    float fi = float(i);\n" +
			"    float tt = clamp(t * 1.4 - fi * 0.18, 0.0, 1.0);\n" +
			"    float R = 0.8 + 4.6 * tt;\n" +
			"    float w = 0.16 + 0.10 * (1.0 - tt);\n" +
			"    float d = rE - R;\n" +
			"    ring += exp(-(d * d) / (w * w)) * (1.0 - smoothstep(0.75, 1.0, tt)) * (1.0 - fi * 0.22);\n" +
			"  }\n" +
			"\n" +
			"  // 2) 中心光柱：从 Boss 脚下向上升起\n" +
			"  float beamW = 0.22 + 0.10 * t;\n" +
			"  float beam = exp(-(q.x * q.x) / (beamW * beamW));\n" +
			"  beam *= smoothstep(-0.2, 0.6, up) * (1.0 - smoothstep(2.2, 5.4, up));\n" +
			"  beam *= 0.55 + 0.45 * smoothstep(0.0, 0.35, t);\n" +
			"\n" +
			"  // 3) 向上升腾的魂流（环绕 Boss）\n" +
			"  float s1 = max(0.0, 0.5 + 0.5 * sin(ang * 7.0 + rE * 3.5 - tm * 4.0 + up * 2.2));\n" +
			"  float s2 = max(0.0, 0.5 + 0.5 * sin(ang * 13.0 - rE * 2.0 + tm * 3.0 - up * 3.0));\n" +
			"  float stream = s1 * s1 * s1 + 0.6 * s2 * s2 * s2 * s2;\n" +
			"  stream *= smoothstep(0.5, 1.4, rE) * (1.0 - smoothstep(2.8, 4.2, rE));\n" +
			"  stream *= smoothstep(-3.8, 0.5, up) * (1.0 - smoothstep(1.2, 3.5, up));\n" +
			"  stream *= 0.55 + 0.45 * smoothstep(0.15, 0.55, t);\n" +
			"\n" +
			"  // 4) 地面柔环 + 中心核 + 转场爆闪\n" +
			"  float g1 = exp(-((rE - 2.6) * (rE - 2.6)) / 0.16);\n" +
			"  float g2 = exp(-((rE - 4.0) * (rE - 4.0)) / 0.20);\n" +
			"  float ground = (g1 * 0.55 + g2 * 0.35);\n" +
			"  float core = exp(-(rE * rE) / 0.55);\n" +
			"  float fd = (t - 0.62) / 0.10;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"\n" +
			"  float fadeIn = smoothstep(0.0, 0.10, t);\n" +
			"  float fadeOut = 1.0 - smoothstep(0.80, 1.0, t);\n" +
			"  float warm = smoothstep(0.45, 0.80, t);\n" +
			"\n" +
			"  vec3 base = mix(uColors.rgb, uColors3.rgb, warm * 0.55);\n" +
			"  vec3 light = mix(uColors2.rgb, vec3(1.0, 0.86, 0.95), warm * 0.5);\n" +
			"  vec3 col = base * (ring * 0.75 + stream * 0.55 + ground * 0.40 + beam * 0.55 + core * 0.40 * flash)\n" +
			"           + light * (beam * 0.35 + core * 0.90 * flash + ring * 0.25 * flash + stream * 0.25);\n" +
			"  float a = clamp(ring * 0.85 + stream * 0.60 + ground * 0.35 + beam * 0.55 + core * 0.45\n" +
			"                  + flash * (ring * 0.40 + core * 0.70), 0.0, 1.0);\n" +
			"  a *= fadeIn * fadeOut;\n" +
			"  a *= 0.90 + 0.10 * ptHash(floor(local / 2.0));\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));\n" +
			"}\n";
}
