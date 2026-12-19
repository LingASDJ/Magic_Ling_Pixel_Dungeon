package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 古墓大厅背景（{@code environment/custom_tiles/palace_apse_bzmder.png}）常驻动态紫光。
 *
 * <p>紫色/品红区域上的动态：
 * <ul>
 *   <li><b>明暗/色相呼吸</b>：原紫色在“暗紫 ↔ 亮紫红”之间随全局呼吸（约 3s 周期）变化；</li>
 *   <li><b>两套斜向流光带</b>：宽亮带/暗带沿贴图像素坐标扫过（约 2~2.5s 周期）；</li>
 *   <li><b>紫色光晕外溢</b>：采样周围 4 个紫色像素，在紫焰边缘向外叠一圈呼吸式紫色光晕（透明/暗区也可见）。</li>
 *   <li>不含任何白色闪点/闪点效果（按需求移除）。</li>
 * </ul>
 * 只作用于紫色像素及其邻近外溢光晕，灰黑地板保持原样；alpha 原样保留（外溢光晕处额外补 alpha）。
 *
 * <p><b>时间基准</b>：调用方必须传 {@code Game.timeTotal}（游戏内累计秒，从小到大），
 * 不能传 {@code Game.realTime / 1000f}（毫秒时间戳约 1.7e9 秒，乘上频率后远超 float 精度，
 * 会导致 sin 相位错乱、动画看起来卡住/不变化）。
 *
 * <p>由 {@code AbyssBzmdrBossLevel.townBehind / townAbove} 的 {@code Tilemap.script()} 使用，
 * 作为关卡地形常驻（开场/战斗/战后都在）。
 *
 * <p>GLSL 1.20 / Web GLSL 3.00 双端兼容；需要手动采样周围像素，沿用 {@code #if __VERSION__ >= 300} 宏；
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrPalaceGlowShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uTexSize;

	public BzmdrPalaceGlowShader() {
		super();
		uTime = customUniform( "uTime" );
		uTexSize = customUniform( "uTexSize" );
	}

	public static BzmdrPalaceGlowShader get() {
		return Script.use( BzmdrPalaceGlowShader.class );
	}

	/** 秒；传 {@code Game.timeTotal}（不要传 realTime/1000）。 */
	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 背景贴图像素尺寸（palace_apse_bzmder.png = 400 x 464）。 */
	public void setTextureSize( float width, float height ) {
		uTexSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform vec2 uTexSize;\n" +
			"\n" +
			"#if __VERSION__ >= 300\n" +
			"#define PG_SAMPLE texture\n" +
			"#else\n" +
			"#define PG_SAMPLE texture2D\n" +
			"#endif\n" +
			"\n" +
			"// 紫色/品红区域判定：min(R,B)-G 越大越紫；alpha 极低处不算\n" +
			"float pgPurple(vec4 c) {\n" +
			"  return smoothstep(0.02, 0.16, min(c.r, c.b) - c.g) * smoothstep(0.0, 0.08, c.a);\n" +
			"}\n" +
			"\n" +
			"// 采样某处是否为紫色（用于光晕外溢）；uv 越界时夹紧\n" +
			"float pgPurpleAt(vec2 uv) {\n" +
			"  return pgPurple(PG_SAMPLE(uTex, clamp(uv, vec2(0.0), vec2(1.0))));\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  float tm = uTime;\n" +
			"  vec2 ip = local; // Tilemap 顶点本地像素坐标（整张背景图 400x480，贴图有效 400x464）\n" +
			"  float purple = pgPurple(texel);\n" +
			"\n" +
			"  // 周围紫色外溢（4 个斜向邻居，5px）\n" +
			"  vec2 off = vec2(5.0) / max(uTexSize, vec2(1.0));\n" +
			"  float m1 = pgPurpleAt(uv + vec2( off.x,  off.y));\n" +
			"  float m2 = pgPurpleAt(uv + vec2(-off.x,  off.y));\n" +
			"  float m3 = pgPurpleAt(uv + vec2( off.x, -off.y));\n" +
			"  float m4 = pgPurpleAt(uv + vec2(-off.x, -off.y));\n" +
			"  float halo = (m1 + m2 + m3 + m4) * 0.25;\n" +
			"  if (purple <= 0.001 && halo <= 0.001) return texel;\n" +
			"\n" +
			"  // 呼吸（全局 + 空间波）+ 两套斜向流光带（约 2~3 秒周期）\n" +
			"  float pulse = 0.5 + 0.5 * sin(tm * 2.0 + ip.x * 0.012 + ip.y * 0.016);\n" +
			"  float w1 = 0.5 + 0.5 * sin(ip.x * 0.055 + ip.y * 0.045 - tm * 3.2);\n" +
			"  float w2 = 0.5 + 0.5 * sin(ip.x * 0.032 - ip.y * 0.058 + tm * 2.4);\n" +
			"  float b1 = w1 * w1; b1 *= b1;\n" +
			"  float b2 = w2 * w2; b2 *= b2;\n" +
			"  float band = b1 * 0.80 + b2 * 0.60;\n" +
			"\n" +
			"  // 紫色在“暗紫 ↔ 原亮度紫红”间切换：亮端不超过原图亮度，避免整片洗白\n" +
			"  vec3 darkTint = texel.rgb * vec3(0.58, 0.46, 0.78);\n" +
			"  vec3 lightTint = mix(texel.rgb, vec3(0.92, 0.55, 1.0), 0.15);\n" +
			"  float level = clamp(0.12 + 0.38 * pulse + 0.38 * band, 0.0, 1.0);\n" +
			"  vec3 purpleCol = mix(darkTint, lightTint, level);\n" +
			"\n" +
			"  // 光晕颜色\n" +
			"  vec3 glowCol = mix(vec3(0.42, 0.14, 0.85), vec3(0.78, 0.42, 1.0), w1);\n" +
			"\n" +
			"  vec3 col = mix(texel.rgb, purpleCol, purple);\n" +
			"  // 外溢光晕：只在紫色区域外侧加，低幅度呼吸紫光\n" +
			"  float haloOut = halo * (1.0 - purple);\n" +
			"  col += glowCol * haloOut * (0.10 + 0.18 * pulse);\n" +
			"\n" +
			"  float alpha = max(texel.a, clamp(haloOut * (0.10 + 0.20 * pulse), 0.0, 1.0));\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n";
}
