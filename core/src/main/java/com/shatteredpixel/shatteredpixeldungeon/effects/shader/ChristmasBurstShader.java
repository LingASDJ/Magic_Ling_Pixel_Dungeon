package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 雪夜猎礼：被 SpiritBow 击败时的圣诞节“雪光与灯火”特效 shader。
 *
 * <ul>
 *   <li>0 = 中心闪光：暖金色到白色的径向爆发；</li>
 *   <li>1 = 雪花：白色 / 淡蓝六角雪花，可旋转；</li>
 *   <li>2 = 灯火与铃音：暖金色四角星 + 光晕，闪烁；</li>
 *   <li>3 = 绯红缎带：红白条纹长条，金边，可旋转。</li>
 * </ul>
 */
public class ChristmasBurstShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSeed;
	private final Uniform uRot;
	private final Uniform uLife;
	private final Uniform uMode;

	public ChristmasBurstShader() {
		super();

		uTime = customUniform( "uTime" );
		uSeed = customUniform( "uSeed" );
		uRot = customUniform( "uRot" );
		uLife = customUniform( "uLife" );
		uMode = customUniform( "uMode" );
	}

	public static ChristmasBurstShader get() {
		return Script.use( ChristmasBurstShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setSeed( float value ) { uSeed.value1f( value ); }
	public void setRot( float value ) { uRot.value1f( value ); }
	public void setLife( float value ) { uLife.value1f( value ); }
	public void setMode( int value ) { uMode.value1f( value ); }

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uSeed;\n" +
			"uniform float uRot;\n" +
			"uniform float uLife;\n" +
			"uniform float uMode;\n" +
			"\n" +
			"float cbStar4(vec2 p) {\n" +
			"  float r = length(p);\n" +
			"  float cross = min(abs(p.x), abs(p.y));\n" +
			"  float arm = 1.0 - smoothstep(0.0, 0.10, cross);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.50, r);\n" +
			"  return max(arm * core, core * core * 0.8);\n" +
			"}\n" +
			"\n" +
			"float cbSnowflake(vec2 p) {\n" +
			"  float r = length(p);\n" +
			"  float d = min(abs(p.x), abs(p.y));\n" +
			"  d = min(d, abs(p.x * 0.8660254 - p.y * 0.5));\n" +
			"  d = min(d, abs(p.x * 0.5 + p.y * 0.8660254));\n" +
			"  float arm = 1.0 - smoothstep(0.0, 0.10, d);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.55, r);\n" +
			"  return arm * core;\n" +
			"}\n" +
			"\n" +
			"vec4 cbFlash(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.35, r);\n" +
			"  float glow = 1.0 - smoothstep(0.0, 1.0, r);\n" +
			"  vec3 gold = vec3(1.0, 0.86, 0.42);\n" +
			"  vec3 white = vec3(1.0, 0.98, 0.90);\n" +
			"  vec3 col = mix(gold, white, core);\n" +
			"  float a = (core + glow * 0.45) * uLife;\n" +
			"  return vec4(col, clamp(a, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 cbSnow(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float c = cos(uRot), s = sin(uRot);\n" +
			"  p = mat2(c, -s, s, c) * p;\n" +
			"  float f = cbSnowflake(p * 1.6);\n" +
			"  vec3 col = mix(vec3(0.60, 0.80, 1.00), vec3(0.96, 0.99, 1.00), f);\n" +
			"  return vec4(col, clamp(f * uLife, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 cbBell(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float star = cbStar4(p * 1.5);\n" +
			"  float glow = 1.0 - smoothstep(0.0, 1.0, r);\n" +
			"  float tw = 0.60 + 0.40 * sin(uTime * 6.0 + uSeed * 6.2831);\n" +
			"  vec3 col = mix(vec3(1.0, 0.86, 0.45), vec3(1.0, 0.98, 0.85), star);\n" +
			"  float a = (star + glow * 0.35) * tw * uLife;\n" +
			"  return vec4(col, clamp(a, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 cbRibbon(vec2 uv) {\n" +
			"  vec2 p = uv - 0.5;\n" +
			"  float c = cos(uRot), s = sin(uRot);\n" +
			"  p = mat2(c, -s, s, c) * p;\n" +
			"\n" +
			"  float d = max(abs(p.x) - 0.28, abs(p.y) - 0.16);\n" +
			"  float shape = 1.0 - smoothstep(0.0, 0.03, d);\n" +
			"  float edge = 1.0 - smoothstep(0.0, 0.02, abs(d - 0.025));\n" +
			"\n" +
			"  float stripe = step(0.5, fract((p.x + p.y) * 10.0 + uSeed * 3.0));\n" +
			"  vec3 red = vec3(0.80, 0.12, 0.16);\n" +
			"  vec3 gold = vec3(1.0, 0.84, 0.42);\n" +
			"  vec3 snow = vec3(0.96, 0.98, 1.0);\n" +
			"  vec3 col = mix(red, snow, stripe * 0.45);\n" +
			"  col = mix(col, gold, edge * 0.8);\n" +
			"  return vec4(col, clamp(shape * uLife, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (uMode > 2.5) {\n" +
			"    return cbRibbon(uv);\n" +
			"  }\n" +
			"  if (uMode > 1.5) {\n" +
			"    return cbBell(uv);\n" +
			"  }\n" +
			"  if (uMode > 0.5) {\n" +
			"    return cbSnow(uv);\n" +
			"  }\n" +
			"  return cbFlash(uv);\n" +
			"}\n";
}
