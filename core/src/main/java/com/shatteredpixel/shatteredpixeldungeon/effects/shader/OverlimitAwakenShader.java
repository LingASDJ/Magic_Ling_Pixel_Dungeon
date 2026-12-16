package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 超限魔武：角色变身为“武装形态”的着色器。
 *
 * <p>直接读取当前角色精灵帧的像素，按亮度重映射成蓝白武装配色：
 * 暗部 → 深蓝装甲，中间调 → 亮蓝能量，亮部 → 冰白高光；
 * 再叠加流动的能量条纹和零星火花。通过 uMorph 从原色平滑过渡到武装形态。</p>
 */
public class OverlimitAwakenShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uMorph;
	private final Uniform uAlpha;

	public OverlimitAwakenShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uMorph = customUniform( "uMorph" );
		uAlpha = customUniform( "uAlpha" );
	}

	public static OverlimitAwakenShader get() {
		return Script.use( OverlimitAwakenShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	/** 0 = 原色，1 = 完全武装形态 */
	public void setMorph( float value ) {
		uMorph.value1f( value );
	}

	public void setAlpha( float value ) {
		uAlpha.value1f( value );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform vec2 uSize;\n" +
			"uniform float uMorph;\n" +
			"uniform float uAlpha;\n" +
			"\n" +
			"float owHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (texel.a < 0.02) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  // 原像素亮度决定武装化的配色层次\n" +
			"  float lum = dot(texel.rgb, vec3(0.299, 0.587, 0.114));\n" +
			"\n" +
			"  // 按像素取整，保持像素画风\n" +
			"  vec2 lp = floor(local) + 0.5;\n" +
			"\n" +
			"  vec3 deep = vec3(0.03, 0.06, 0.20);\n" +
			"  vec3 mid = vec3(0.16, 0.46, 1.00);\n" +
			"  vec3 light = vec3(0.86, 0.97, 1.00);\n" +
			"\n" +
			"  vec3 armor = mix(deep, mid, smoothstep(0.05, 0.55, lum));\n" +
			"  armor = mix(armor, light, smoothstep(0.55, 0.95, lum));\n" +
			"\n" +
			"  // 流动能量条纹\n" +
			"  float flow = 0.5 + 0.5 * sin((lp.x * 0.9 + lp.y * 0.6) - uTime * 5.0);\n" +
			"  armor += vec3(0.20, 0.50, 1.00) * flow * 0.18;\n" +
			"\n" +
			"  // 从原色过渡到武装形态\n" +
			"  vec3 col = mix(texel.rgb, armor, uMorph);\n" +
			"\n" +
			"  return vec4(col, texel.a * uAlpha);\n" +
			"}\n";
}
