package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 群星契约“星空塔罗牌翻面变身”特效 shader。
 *
 * <p>牌面参考极简塔罗牌：圆角粗边框、左上/右下两个圆点、中央圆环，
 * 圆内按形态绘制六角星 / 弯月；线条用冷蓝与淡金的星空质感，
 * 不使用任何美术素材，也不含任何文字。</p>
 *
 * <p>只用一个 program，通过 {@code uMode} 分支绘制两种东西：</p>
 * <ul>
 *   <li>0 = 塔罗牌：翻面时切换正反牌面，并对牌面内容加正弦扭曲；</li>
 *   <li>1 = 空间扭曲光场：同心旋转的扭曲带 + 角向星尘 + 色散，加色混合。</li>
 * </ul>
 */
public class TarotTransformShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uFlip;
	private final Uniform uLife;
	private final Uniform uFormA;
	private final Uniform uFormB;
	private final Uniform uMode;
	private final Uniform uSize;

	public TarotTransformShader() {
		super();

		uTime = customUniform( "uTime" );
		uFlip = customUniform( "uFlip" );
		uLife = customUniform( "uLife" );
		uFormA = customUniform( "uFormA" );
		uFormB = customUniform( "uFormB" );
		uMode = customUniform( "uMode" );
		uSize = customUniform( "uSize" );
	}

	public static TarotTransformShader get() {
		return Script.use( TarotTransformShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	/** 0 = 正面（当前形态），0.5 = 翻到侧面，1 = 背面（目标形态）。 */
	public void setFlip( float value ) { uFlip.value1f( value ); }
	public void setLife( float value ) { uLife.value1f( value ); }
	public void setFormA( float value ) { uFormA.value1f( value ); }
	public void setFormB( float value ) { uFormB.value1f( value ); }
	public void setMode( int value ) { uMode.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uFlip;\n" +
			"uniform float uLife;\n" +
			"uniform float uFormA;\n" +
			"uniform float uFormB;\n" +
			"uniform float uMode;\n" +
			"uniform vec2 uSize;\n" +
			"\n" +
			"float thHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"float thNoise(vec2 p) {\n" +
			"  vec2 i = floor(p);\n" +
			"  vec2 f = fract(p);\n" +
			"  f = f * f * (3.0 - 2.0 * f);\n" +
			"  float a = thHash(i);\n" +
			"  float b = thHash(i + vec2(1.0, 0.0));\n" +
			"  float c = thHash(i + vec2(0.0, 1.0));\n" +
			"  float d = thHash(i + vec2(1.0, 1.0));\n" +
			"  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
			"}\n" +
			"\n" +
			"float thStar(vec2 p, float density, float seed) {\n" +
			"  vec2 cell = floor(p);\n" +
			"  vec2 f = fract(p) - 0.5;\n" +
			"  float h = thHash(cell + seed);\n" +
			"  vec2 o = vec2(fract(h * 13.73), fract(h * 7.31)) - 0.5;\n" +
			"  float d = length(f - o * 0.55);\n" +
			"  float on = step(1.0 - density, h);\n" +
			"  float tw = 0.55 + 0.45 * sin(uTime * (2.0 + h * 3.0) + h * 6.2831);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.20, d);\n" +
			"  float halo = 1.0 - smoothstep(0.0, 0.38, d);\n" +
			"  return (core + halo * 0.30) * on * tw;\n" +
			"}\n" +
			"\n" +
			"// 圆角矩形线框（inset 控制内缩，避免线正好落在纹理边缘上）\n" +
			"float thRoundBox(vec2 uv, float inset, float radius, float width) {\n" +
			"  vec2 q = abs(uv - 0.5) * 2.0;\n" +
			"  vec2 d = q - vec2(inset - radius);\n" +
			"  float sdf = length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - radius;\n" +
			"  return 1.0 - smoothstep(0.0, width, abs(sdf));\n" +
			"}\n" +
			"\n" +
			"// 等边三角形线框（三条边的距离场取最小）\n" +
			"float thTriFrame(vec2 p, float R, float rot) {\n" +
			"  float a0 = rot + 1.5708;\n" +
			"  float a1 = a0 + 2.0944;\n" +
			"  float a2 = a0 + 4.1888;\n" +
			"  vec2 n0 = vec2(cos(a0), sin(a0));\n" +
			"  vec2 n1 = vec2(cos(a1), sin(a1));\n" +
			"  vec2 n2 = vec2(cos(a2), sin(a2));\n" +
			"  float d0 = dot(p, n0) - 0.5 * R;\n" +
			"  float d1 = dot(p, n1) - 0.5 * R;\n" +
			"  float d2 = dot(p, n2) - 0.5 * R;\n" +
			"  float d = min(abs(d0), min(abs(d1), abs(d2)));\n" +
			"  float inside = step(d0, 0.03) * step(d1, 0.03) * step(d2, 0.03);\n" +
			"  return (1.0 - smoothstep(0.0, 0.020, d)) * inside;\n" +
			"}\n" +
			"\n" +
			"// 正反两个三角形叠成六角星\n" +
			"float thHexagram(vec2 p, float R) {\n" +
			"  return max(thTriFrame(p, R, 0.0), thTriFrame(p, R, 1.0472));\n" +
			"}\n" +
			"\n" +
			"// 弯月：大圆内、偏移小圆外\n" +
			"float thCrescent(vec2 p, float R) {\n" +
			"  float outer = length(p) - R;\n" +
			"  float inner = R * 0.75 - length(p - vec2(0.10, 0.02));\n" +
			"  float sdf = max(outer, inner);\n" +
			"  return 1.0 - smoothstep(0.0, 0.022, abs(sdf));\n" +
			"}\n" +
			"\n" +
			"vec3 thCardFace(vec2 uv, float form) {\n" +
			"  // 蓝色星空底\n" +
			"  vec2 p = uv * vec2(1.0, 1.55);\n" +
			"  vec3 sky = mix(vec3(0.015, 0.03, 0.12), vec3(0.05, 0.11, 0.36),\n" +
			"                 thNoise(p * 3.0 + vec2(uTime * 0.03, 0.0)));\n" +
			"  float pulse = 0.72 + 0.28 * sin(uTime * 2.1);\n" +
			"  float stars = thStar(p * 7.0 + uTime * 0.04, 0.30, 1.0) * pulse\n" +
			"              + thStar(p * 13.0, 0.16, 7.0) * 0.6\n" +
			"              + thStar(p * 4.0 - uTime * 0.06, 0.10, 3.0) * 1.4 * pulse;\n" +
			"  sky += stars * vec3(0.75, 0.90, 1.0);\n" +
			"\n" +
			"  // 圆角外框 + 两个角点\n" +
			"  float frame = thRoundBox(uv, 0.90, 0.08, 0.045);\n" +
			"  float dotA = 1.0 - smoothstep(0.0, 0.032, length(uv - vec2(0.16, 0.16)));\n" +
			"  float dotB = 1.0 - smoothstep(0.0, 0.032, length(uv - vec2(0.84, 0.84)));\n" +
			"\n" +
			"  // 中央圆\n" +
			"  float aspect = uSize.x / max(1.0, uSize.y);\n" +
			"  vec2 c = (uv - 0.5) * vec2(aspect, 1.0);\n" +
			"  float circle = 1.0 - smoothstep(0.0, 0.022, abs(length(c) - 0.30));\n" +
			"\n" +
			"  // 形态符号：有弓 = 六角星，无弓 = 弯月\n" +
			"  float sig;\n" +
			"  if (form < 0.5) {\n" +
			"    sig = thHexagram(c, 0.19);\n" +
			"  } else {\n" +
			"    sig = thCrescent(c, 0.22);\n" +
			"  }\n" +
			"\n" +
			"  // 符号的星空质感\n" +
			"  vec3 symSky = mix(vec3(0.22, 0.42, 1.0), vec3(0.92, 0.98, 1.0),\n" +
			"                    thNoise(c * 15.0 + vec2(uTime * 0.35, -uTime * 0.25)));\n" +
			"  float symStars = thStar(c * 18.0 + uTime * 0.4, 0.30, 11.0);\n" +
			"  symSky += symStars * vec3(1.0) + vec3(0.25, 0.45, 1.0) * 0.2;\n" +
			"\n" +
			"  vec3 line = vec3(0.62, 0.80, 1.0);\n" +
			"  vec3 gold = vec3(0.92, 0.84, 0.55);\n" +
			"\n" +
			"  vec3 col = sky;\n" +
			"  col = mix(col, line, frame * 0.95);\n" +
			"  col = mix(col, gold, max(dotA, dotB) * 0.9);\n" +
			"  col = mix(col, line, circle * 0.9);\n" +
			"  col = mix(col, symSky, clamp(sig, 0.0, 1.0));\n" +
			"  return col;\n" +
			"}\n" +
			"\n" +
			"vec4 thCard(vec2 uv) {\n" +
			"  float flip = uFlip;\n" +
			"\n" +
			"  // 翻面最剧烈时，牌面内容被空间扭曲\n" +
			"  float warp = sin(3.14159 * flip);\n" +
			"  vec2 p = uv;\n" +
			"  p.x += sin(uv.y * 14.0 + uTime * 7.0) * 0.018 * warp;\n" +
			"  p.y += cos(uv.x * 10.0 - uTime * 5.0) * 0.014 * warp;\n" +
			"\n" +
			"  vec3 a = thCardFace(p, uFormA);\n" +
			"  vec3 b = thCardFace(p, uFormB);\n" +
			"  vec3 col = mix(a, b, step(0.5, flip));\n" +
			"\n" +
			"  // 翻面侧向时压暗，模拟背光\n" +
			"  col *= 1.0 - 0.45 * warp;\n" +
			"\n" +
			"  // 翻转边缘的冷色高光\n" +
			"  vec2 d = abs(uv - 0.5) * 2.0;\n" +
			"  float m = max(d.x, d.y);\n" +
			"  col += vec3(0.45, 0.75, 1.0) * smoothstep(0.88, 1.0, m) * warp * 0.8;\n" +
			"\n" +
			"  return vec4(col, uLife);\n" +
			"}\n" +
			"\n" +
			"vec4 thWarp(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  float ang = atan(p.y, p.x);\n" +
			"\n" +
			"  // 同心扭曲带：模拟空间被卡牌搅动的透镜感\n" +
			"  float swirl = sin(r * 18.0 - uTime * 9.0 + thNoise(p * 3.0 + uTime * 0.2) * 2.4);\n" +
			"  float band = smoothstep(0.15, 1.0, swirl) * (1.0 - smoothstep(0.45, 1.0, r));\n" +
			"\n" +
			"  // 角向拉伸的星尘条纹\n" +
			"  float rays = abs(sin(ang * 6.0 + uTime * 1.5));\n" +
			"  band += smoothstep(0.75, 1.0, rays) * (1.0 - smoothstep(0.2, 0.9, r)) * 0.35;\n" +
			"\n" +
			"  vec3 col = mix(vec3(0.12, 0.30, 1.0), vec3(0.90, 0.97, 1.0), clamp(band, 0.0, 1.0));\n" +
			"\n" +
			"  // 色散\n" +
			"  float ca = abs(sin(ang * 4.0 + uTime * 2.5)) * 0.35 * band;\n" +
			"  col += vec3(0.30, 0.10, 0.65) * ca;\n" +
			"\n" +
			"  float alpha = clamp(band, 0.0, 1.0) * uLife * (1.0 - smoothstep(0.75, 1.0, r));\n" +
			"  return vec4(col, alpha);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (uMode > 0.5) {\n" +
			"    return thWarp(uv);\n" +
			"  }\n" +
			"  return thCard(uv);\n" +
			"}\n";
}
