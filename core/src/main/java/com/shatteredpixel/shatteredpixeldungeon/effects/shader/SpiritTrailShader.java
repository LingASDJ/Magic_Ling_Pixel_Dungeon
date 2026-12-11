package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 群星契约 SpiritBow 箭矢的“幻蓝星空”拖尾 shader。
 *
 * <p>画面完全程序化生成，不依赖额外素材：</p>
 * <ul>
 *   <li>中心到边缘的幻蓝渐变（白蓝高光 → 天蓝 → 深蓝），并按椭圆分布压出彗尾形状；</li>
 *   <li>两层缓慢流动的星云噪声；</li>
 *   <li>两组带抖动与闪烁的星点，随 {@code uTime} 变化；</li>
 *   <li>{@code uLife} 控制整枚碎片的明暗，配合精灵自身的淡出实现尾迹消散。</li>
 * </ul>
 */
public class SpiritTrailShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSeed;
	private final Uniform uLife;

	public SpiritTrailShader() {
		super();

		uTime = customUniform( "uTime" );
		uSeed = customUniform( "uSeed" );
		uLife = customUniform( "uLife" );
	}

	/** 取得（必要时编译并绑定）拖尾 shader。 */
	public static SpiritTrailShader get() {
		return Script.use( SpiritTrailShader.class );
	}

	public void setTime( float time ) {
		uTime.value1f( time );
	}

	/** 每个碎片一个随机种子，避免所有星图完全一致。 */
	public void setSeed( float seed ) {
		uSeed.value1f( seed );
	}

	/** 1 = 刚生成，0 = 完全消散。 */
	public void setLife( float life ) {
		uLife.value1f( life );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uSeed;\n" +
			"uniform float uLife;\n" +
			"\n" +
			"float trailHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"float trailNoise(vec2 p) {\n" +
			"  vec2 i = floor(p);\n" +
			"  vec2 f = fract(p);\n" +
			"  f = f * f * (3.0 - 2.0 * f);\n" +
			"  float a = trailHash(i);\n" +
			"  float b = trailHash(i + vec2(1.0, 0.0));\n" +
			"  float c = trailHash(i + vec2(0.0, 1.0));\n" +
			"  float d = trailHash(i + vec2(1.0, 1.0));\n" +
			"  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
			"}\n" +
			"\n" +
			"float trailStar(vec2 p, float density, float seed) {\n" +
			"  vec2 cell = floor(p);\n" +
			"  vec2 f = fract(p) - 0.5;\n" +
			"  float h = trailHash(cell + seed);\n" +
			"  vec2 o = vec2(fract(h * 13.73), fract(h * 7.31)) - 0.5;\n" +
			"  float d = length(f - o * 0.6);\n" +
			"  float on = step(1.0 - density, h);\n" +
			"  float twinkle = 0.55 + 0.45 * sin(uTime * (2.0 + h * 3.0) + h * 6.2831);\n" +
			"  float core = 1.0 - smoothstep(0.0, 0.22, d);\n" +
			"  float halo = 1.0 - smoothstep(0.0, 0.40, d);\n" +
			"  return (core + halo * 0.32) * on * twinkle;\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  // 以 uv 中心为原点，横向拉长、纵向压扁，得到彗尾形状\n" +
			"  vec2 p = vec2((uv.x - 0.5) * 2.0, (uv.y - 0.5) * 3.0);\n" +
			"  float r = length(p);\n" +
			"\n" +
			"  vec3 glow  = vec3(0.85, 0.97, 1.00);\n" +
			"  vec3 sky   = vec3(0.32, 0.62, 1.00);\n" +
			"  vec3 abyss = vec3(0.05, 0.10, 0.55);\n" +
			"\n" +
			"  vec3 col = mix(glow, sky, smoothstep(0.0, 0.55, r));\n" +
			"  col = mix(col, abyss, smoothstep(0.55, 1.05, r));\n" +
			"\n" +
			"  // 缓慢流动的星云\n" +
			"  vec2 nP = vec2(uv.x * 3.0 - uTime * 0.55, uv.y * 2.0 - uTime * 0.22) + uSeed * 6.0;\n" +
			"  float neb = trailNoise(nP) * 0.62 + trailNoise(nP * 2.1) * 0.38;\n" +
			"  col += vec3(0.14, 0.22, 0.55) * neb;\n" +
			"\n" +
			"  // 两层闪烁星点：格子偏大，保证在 22x9 的小图上也至少占 1~2 像素\n" +
			"  vec2 sP = vec2(uv.x * 2.2 - uTime * 0.7, uv.y * 1.3) + uSeed * 5.0;\n" +
			"  float stars = trailStar(sP, 0.35, 0.0) + trailStar(sP * 1.5, 0.25, 3.7) * 0.9;\n" +
			"  col += stars * vec3(1.0, 1.0, 1.0);\n" +
			"\n" +
			"  // 箭身附近的高光\n" +
			"  col += vec3(0.30, 0.55, 1.0) * (1.0 - smoothstep(0.0, 0.55, r)) * 0.85;\n" +
			"\n" +
			"  // 柔和的椭圆衰减：相邻碎片能自然叠成连续的彗尾\n" +
			"  float alpha = (1.0 - smoothstep(0.0, 1.0, r)) * (0.30 + 0.70 * uLife);\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n";
}
