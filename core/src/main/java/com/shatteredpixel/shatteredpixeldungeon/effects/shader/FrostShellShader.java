package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 永冻的薄冰外壳着色器。
 *
 * <p>画面完全程序化生成，不依赖额外素材：</p>
 * <ul>
 *   <li>六角冰晶外形，轮廓用噪声轻微起伏；</li>
 *   <li>坐标量化到游戏像素，边缘呈像素阶梯，和地牢的像素画风一致；</li>
 *   <li>六条通向顶点的淡棱线、柔和的边缘、斜向高光；</li>
 *   <li>表面有一层细碎的霜花；</li>
 *   <li>整体只是很薄的一层冰，中心几乎透明，被冻住的敌人清晰可见。</li>
 * </ul>
 */
public class FrostShellShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;

	public FrostShellShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
	}

	/** 取得（必要时编译并绑定）冰壳 shader。 */
	public static FrostShellShader get() {
		return Script.use( FrostShellShader.class );
	}

	public void setTime( float time ) {
		uTime.value1f( time );
	}

	/** 冰壳的像素尺寸，用于修正比例并做像素量化。 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform vec2 uSize;\n" +
			"\n" +
			"float frostHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"float frostNoise(vec2 p) {\n" +
			"  vec2 i = floor(p);\n" +
			"  vec2 f = fract(p);\n" +
			"  f = f * f * (3.0 - 2.0 * f);\n" +
			"  float a = frostHash(i);\n" +
			"  float b = frostHash(i + vec2(1.0, 0.0));\n" +
			"  float c = frostHash(i + vec2(0.0, 1.0));\n" +
			"  float d = frostHash(i + vec2(1.0, 1.0));\n" +
			"  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  // 量化到游戏像素，让冰壳边缘是像素台阶而不是平滑矢量边\n" +
			"  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;\n" +
			"\n" +
			"  float aspect = uSize.x / max(1.0, uSize.y);\n" +
			"  vec2 p = (quv - 0.5) * vec2(aspect, 1.0) * 2.0;\n" +
			"\n" +
			"  // 竖直略长的冰壳\n" +
			"  vec2 e = p / vec2(0.92, 0.98);\n" +
			"  float er = length(e);\n" +
			"  float ang = atan(e.y, e.x);\n" +
			"\n" +
			"  // 六角冰晶轮廓\n" +
			"  float seg = 6.2831853 / 6.0;\n" +
			"  float aa = mod(ang + seg * 0.5, seg) - seg * 0.5;\n" +
			"  float hexr = 0.8660254 / cos(aa);\n" +
			"\n" +
			"  // 轮廓轻微起伏，像自然长出的冰，而不是规整的六边形\n" +
			"  float wob = (frostNoise(e * 3.4 + 3.7) - 0.5) * 0.06;\n" +
			"  float shape = er / hexr + wob;\n" +
			"  float body = 1.0 - smoothstep(0.78, 1.00, shape);\n" +
			"\n" +
			"  // 六条通向顶点的淡棱线\n" +
			"  float vertexLine = smoothstep(0.40, 0.52, abs(aa));\n" +
			"  vertexLine = vertexLine * smoothstep(0.10, 0.95, shape) * body;\n" +
			"\n" +
			"  // 边缘\n" +
			"  float rim = smoothstep(0.74, 1.0, shape) * body;\n" +
			"  float inner = smoothstep(0.0, 1.0, shape);\n" +
			"\n" +
			"  // 左上方照过来的高光（屏幕坐标 y 向下，所以是负的 y）\n" +
			"  float shine = smoothstep(0.10, 0.95, dot(e, vec2(-0.52, -0.85))) * body;\n" +
			"\n" +
			"  // 细碎的霜花，主要长在外圈，不糊住中心的敌人\n" +
			"  float frost = frostNoise(e * 6.5 + 1.3);\n" +
			"  frost = smoothstep(0.60, 0.86, frost) * smoothstep(0.45, 0.90, shape) * body;\n" +
			"\n" +
			"  // 缓慢呼吸，冰壳不会死板\n" +
			"  float pulse = 0.97 + 0.03 * sin(uTime * 1.4);\n" +
			"\n" +
			"  vec3 center = vec3(0.68, 0.93, 1.00);\n" +
			"  vec3 deep   = vec3(0.36, 0.72, 1.00);\n" +
			"  vec3 white  = vec3(0.92, 1.00, 1.00);\n" +
			"\n" +
			"  vec3 col = mix(center, deep, smoothstep(0.15, 1.05, shape));\n" +
			"  col = mix(col, white, clamp(rim * 0.45 + vertexLine * 0.35, 0.0, 1.0));\n" +
			"  col += white * (shine * 0.12 + frost * 0.16);\n" +
			"\n" +
			"  // 薄薄一层：中心几乎透明，越靠边缘才稍微厚一点\n" +
			"  float alpha = body * (0.18 + 0.22 * inner * inner + rim * 0.16 + vertexLine * 0.05 + frost * 0.10);\n" +
			"  alpha = clamp(alpha, 0.0, 0.52);\n" +
			"\n" +
			"  return vec4(col * pulse, alpha);\n" +
			"}\n";
}
