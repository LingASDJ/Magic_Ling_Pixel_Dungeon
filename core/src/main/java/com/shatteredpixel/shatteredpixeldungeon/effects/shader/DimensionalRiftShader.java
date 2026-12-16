package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 强魔裂空的空间撕裂着色器。
 *
 * <p>全部由程序生成：</p>
 * <ul>
 *   <li>mode 0：空间裂隙——中间深紫黑的空间空洞（带星屑），边缘亮紫白辉光，两侧有被撕开的空间条纹；</li>
 *   <li>mode 1：紫色冲击环，落地时向外扩散（内圈细环 + 外圈柔光）；</li>
 *   <li>mode 2：青色时间环，对应“曲速穿梭”落地后的时间气泡；</li>
 *   <li>mode 3：金色能量环，对应“动力蓄能”回复的护甲充能；</li>
 *   <li>mode 4：白紫中心闪光。</li>
 * </ul>
 */
public class DimensionalRiftShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uLife;
	private final Uniform uMode;
	private final Uniform uSeed;
	private final Uniform uProgress;
	private final Uniform uSize;

	public DimensionalRiftShader() {
		super();

		uTime = customUniform( "uTime" );
		uLife = customUniform( "uLife" );
		uMode = customUniform( "uMode" );
		uSeed = customUniform( "uSeed" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
	}

	public static DimensionalRiftShader get() {
		return Script.use( DimensionalRiftShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	public void setLife( float value ) {
		uLife.value1f( value );
	}

	public void setMode( int value ) {
		uMode.value1f( value );
	}

	public void setSeed( float value ) {
		uSeed.value1f( value );
	}

	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uLife;\n" +
			"uniform float uMode;\n" +
			"uniform float uSeed;\n" +
			"uniform float uProgress;\n" +
			"uniform vec2 uSize;\n" +
			"\n" +
			"float riftHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"float riftNoise(vec2 p) {\n" +
			"  vec2 i = floor(p);\n" +
			"  vec2 f = fract(p);\n" +
			"  f = f * f * (3.0 - 2.0 * f);\n" +
			"  float a = riftHash(i);\n" +
			"  float b = riftHash(i + vec2(1.0, 0.0));\n" +
			"  float c = riftHash(i + vec2(0.0, 1.0));\n" +
			"  float d = riftHash(i + vec2(1.0, 1.0));\n" +
			"  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
			"}\n" +
			"\n" +
			"vec4 riftTear(vec2 uv) {\n" +
			"  // 量化到游戏像素，保持像素风格\n" +
			"  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;\n" +
			"  vec2 p = quv - 0.5;\n" +
			"  float y = p.y * 2.0;\n" +
			"  float x = p.x * 2.0;\n" +
			"\n" +
			"  // 裂隙中心线：多频摆动 + 分段抖动\n" +
			"  float wobble = sin(y * 4.5 + uSeed * 5.0 + uTime * 3.0) * 0.10\n" +
			"               + sin(y * 11.0 - uSeed * 3.0 - uTime * 4.5) * 0.045;\n" +
			"  float seg = floor((y + 1.0) * 10.0);\n" +
			"  float jag = (riftHash(vec2(seg, uSeed + floor(uTime * 16.0))) - 0.5) * 0.15;\n" +
			"  float ad = abs(x - (wobble + jag));\n" +
			"\n" +
			"  // 宽度沿竖向收尖，整体随进度张开再闭合\n" +
			"  float taper = pow(max(0.0, 1.0 - y * y), 0.65);\n" +
			"  float open = sin(clamp(uProgress, 0.0, 1.0) * 3.14159);\n" +
			"  float w = 0.27 * taper * (0.12 + 0.88 * open);\n" +
			"\n" +
			"  // 内部暗核，带一点闪烁的星屑\n" +
			"  float core = 1.0 - smoothstep(w * 0.45, w, ad);\n" +
			"  float dust = riftHash(vec2(floor(x * 12.0 + uSeed * 3.0),\n" +
			"                             floor(y * 24.0 - uTime * 6.0)));\n" +
			"  dust = smoothstep(0.86, 1.0, dust) * core;\n" +
			"\n" +
			"  // 主辉光与外侧大光晕\n" +
			"  float edge = smoothstep(w * 0.45, w, ad)\n" +
			"             * (1.0 - smoothstep(w, w * 2.0 + 0.03, ad));\n" +
			"  float halo = (1.0 - smoothstep(0.0, 0.95, ad)) * taper * open;\n" +
			"  // 裂口边缘的一线极亮白光\n" +
			"  float rim = smoothstep(w * 0.92, w * 1.04, ad)\n" +
			"            * (1.0 - smoothstep(w * 1.04, w * 1.28, ad)) * taper * open;\n" +
			"\n" +
			"  // 两侧被撕开的空间条纹\n" +
			"  float sn = riftNoise(vec2((x + uSeed) * 3.0, y * 8.0 + uTime * 2.5));\n" +
			"  float streak = smoothstep(0.56, 0.9, sn);\n" +
			"  float side = smoothstep(w, w * 1.5 + 0.02, ad)\n" +
			"             * (1.0 - smoothstep(w * 3.2, w * 5.2 + 0.05, ad));\n" +
			"  side *= taper * open;\n" +
			"\n" +
			"  // 能量沿裂隙流动\n" +
			"  float flow = 0.6 + 0.4 * sin(y * 9.0 - uTime * 9.0 + uSeed * 6.0);\n" +
			"\n" +
			"  vec3 deep   = vec3(0.015, 0.0, 0.05);\n" +
			"  vec3 purple = vec3(0.38, 0.14, 0.92);\n" +
			"  vec3 bright = vec3(0.80, 0.52, 1.0);\n" +
			"  vec3 white  = vec3(1.0, 0.95, 1.0);\n" +
			"\n" +
			"  vec3 col = mix(deep, purple, smoothstep(w * 0.5, w * 0.95, ad));\n" +
			"  col += vec3(0.55, 0.35, 1.0) * dust * 0.9;\n" +
			"  col = mix(col, bright, edge * 0.85);\n" +
			"  col += white * (edge * edge * 0.55 * flow + rim * 1.1);\n" +
			"  col += purple * streak * side * 0.9;\n" +
			"  col += bright * halo * 0.22;\n" +
			"\n" +
			"  float alpha = core * 0.96 + dust * 0.8 + edge * 0.72 + rim * 0.7\n" +
			"              + halo * 0.20 + streak * side * 0.5;\n" +
			"  alpha = clamp(alpha, 0.0, 1.0) * uLife;\n" +
			"  return vec4(col, alpha);\n" +
			"}\n" +
			"\n" +
			"vec4 riftRing(vec2 uv, vec3 tint) {\n" +
			"  vec2 quv = (floor(uv * uSize) + 0.5) / uSize;\n" +
			"  vec2 p = (quv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float ang = atan(p.y, p.x);\n" +
			"\n" +
			"  float ringR = mix(0.10, 0.92, uProgress);\n" +
			"  float width = mix(0.15, 0.03, uProgress);\n" +
			"  float d = abs(r - ringR);\n" +
			"  float band = 1.0 - smoothstep(width * 0.3, width, d);\n" +
			"\n" +
			"  // 外层柔光\n" +
			"  float outer = (1.0 - smoothstep(width, width * 3.5 + 0.06, d))\n" +
			"              * (1.0 - band) * 0.55;\n" +
			"\n" +
			"  float spokes = 0.5 + 0.5 * sin(ang * 9.0 + uTime * 7.0 + uSeed * 3.0);\n" +
			"  float arc = smoothstep(0.55, 0.95, spokes) * band;\n" +
			"\n" +
			"  // 内圈细环\n" +
			"  float innerR = ringR * 0.62;\n" +
			"  float inner = (1.0 - smoothstep(0.012, 0.03, abs(r - innerR)))\n" +
			"              * (1.0 - smoothstep(0.3, 0.8, uProgress));\n" +
			"\n" +
			"  float glow = (1.0 - smoothstep(0.0, 0.95, r))\n" +
			"             * (1.0 - smoothstep(0.35, 0.85, uProgress)) * 0.35;\n" +
			"\n" +
			"  float alpha = band * 0.9 + outer * 0.5 + arc * 0.5 + inner * 0.35 + glow * 0.5;\n" +
			"  vec3 col = mix(tint, vec3(1.0),\n" +
			"                 clamp(band * 0.7 + arc * 0.5 + inner * 0.45, 0.0, 1.0));\n" +
			"  col += tint * outer * 0.25;\n" +
			"\n" +
			"  // 时间环附带旋转的螺旋刻度\n" +
			"  if (uMode > 1.5 && uMode < 2.5) {\n" +
			"    float spiral = 0.5 + 0.5 * sin(ang * 5.0 - r * 20.0 + uTime * 8.0);\n" +
			"    float line = smoothstep(0.75, 0.95, spiral)\n" +
			"               * smoothstep(0.15, 0.4, r) * (1.0 - smoothstep(0.7, 0.95, r));\n" +
			"    alpha += line * 0.4;\n" +
			"    col = mix(col, vec3(0.85, 1.0, 1.0), line * 0.5);\n" +
			"  }\n" +
			"\n" +
			"  // 动力蓄能附带放射光线\n" +
			"  if (uMode > 2.5 && uMode < 3.5) {\n" +
			"    float rays = abs(sin(ang * 12.0 + uSeed * 2.0));\n" +
			"    float line = smoothstep(0.88, 1.0, rays)\n" +
			"               * smoothstep(0.15, 0.35, r) * (1.0 - smoothstep(0.65, 0.95, r));\n" +
			"    alpha += line * 0.45;\n" +
			"    col = mix(col, vec3(1.0, 0.95, 0.75), line * 0.5);\n" +
			"  }\n" +
			"\n" +
			"  alpha *= uLife;\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 riftFlash(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.35, r);\n" +
			"  float halo = 1.0 - smoothstep(0.0, 1.0, r);\n" +
			"  vec3 col = mix(vec3(0.55, 0.30, 1.0), vec3(1.0, 0.92, 1.0), core);\n" +
			"  float alpha = (core + halo * 0.45) * uLife;\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (uMode < 0.5) {\n" +
			"    return riftTear(uv);\n" +
			"  }\n" +
			"  if (uMode < 1.5) {\n" +
			"    return riftRing(uv, vec3(0.62, 0.36, 1.0));\n" +
			"  }\n" +
			"  if (uMode < 2.5) {\n" +
			"    return riftRing(uv, vec3(0.30, 0.82, 1.0));\n" +
			"  }\n" +
			"  if (uMode < 3.5) {\n" +
			"    return riftRing(uv, vec3(1.0, 0.78, 0.28));\n" +
			"  }\n" +
			"  return riftFlash(uv);\n" +
			"}\n";
}
