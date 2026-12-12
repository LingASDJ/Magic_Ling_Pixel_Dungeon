package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 群星契约：被 SpiritBow 击杀时的“灵魂星尘”特效 shader。
 *
 * <ul>
 *   <li>0 = 汇聚/爆发闪光：青白到蓝的柔光，用于敌人被星尘吞没的一瞬；</li>
 *   <li>1 = 星尘粒子：金白星心 + 蓝色光晕，带闪烁。</li>
 * </ul>
 */
public class StarAscensionShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uLife;
	private final Uniform uMode;

	public StarAscensionShader() {
		super();

		uTime = customUniform( "uTime" );
		uLife = customUniform( "uLife" );
		uMode = customUniform( "uMode" );
	}

	public static StarAscensionShader get() {
		return Script.use( StarAscensionShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setLife( float value ) { uLife.value1f( value ); }
	public void setMode( int value ) { uMode.value1f( value ); }

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uLife;\n" +
			"uniform float uMode;\n" +
			"\n" +
			"float saHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"// 爆发闪光：白心 + 青蓝辉光\n" +
			"vec4 saFlash(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.30, r);\n" +
			"  float glow = 1.0 - smoothstep(0.0, 1.00, r);\n" +
			"\n" +
			"  vec3 col = mix(vec3(0.45, 0.72, 1.0), vec3(1.0), core);\n" +
			"  float alpha = (core + glow * 0.45) * uLife;\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 星尘粒子：金白星心 + 蓝色光晕\n" +
			"vec4 saParticle(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.50, r);\n" +
			"  float halo = 1.0 - smoothstep(0.0, 1.00, r);\n" +
			"  float twinkle = 0.60 + 0.40 * sin(uTime * 9.0 + saHash(floor(p * 8.0)) * 6.2831);\n" +
			"\n" +
			"  vec3 col = mix(vec3(0.45, 0.68, 1.0), vec3(1.0, 0.96, 0.78), core);\n" +
			"  float alpha = (core + halo * 0.55) * twinkle * uLife;\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (uMode > 0.5) {\n" +
			"    return saParticle(uv);\n" +
			"  }\n" +
			"  return saFlash(uv);\n" +
			"}\n";
}
