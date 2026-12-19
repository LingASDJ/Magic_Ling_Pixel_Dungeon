package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 开场标题 PNG 的“赛博故障”着色器（{@code BzmdrIntroFx.GlitchTitle} 用）。
 *
 * <p>针对标题图片做：
 * <ul>
 *   <li>RGB 通道错位（红/蓝分离，故障色边）；</li>
 *   <li>水平切片错位（按贴图行随机整行抖动，时间驱动，突发性“赛博故障”）；</li>
 *   <li>扫描线 + 2px 颗粒；</li>
 *   <li>被 Bzmdr 斩开：沿一条斜线出现紫白刀光，标题被分成两半向两侧分离并淡出（{@code uCut} 0→1）。</li>
 * </ul>
 * 文字本身不再由 {@code RenderedTextBlock} 渲染（{@code intro_title} 文本已移除），
 * 副标题仍由原纯文本渲染（不经过本 shader）。
 *
 * <p>需要手动多次采样纹理，沿用项目 {@code #if __VERSION__ >= 300} 的 texture/texture2D 宏；
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrGlitchShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uGlitch;
	private final Uniform uCut;
	private final Uniform uFade;

	public BzmdrGlitchShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uGlitch = customUniform( "uGlitch" );
		uCut = customUniform( "uCut" );
		uFade = customUniform( "uFade" );
	}

	public static BzmdrGlitchShader get() {
		return Script.use( BzmdrGlitchShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	/** 0~1 故障强度（越大切片错位/RGB 分离越强）。 */
	public void setGlitch( float value ) { uGlitch.value1f( value ); }
	/** 0~1 被斩开进度（0=完整；0→0.15 出现刀光；0.15→0.7 两半分离；0.62→1 淡出）。 */
	public void setCut( float value ) { uCut.value1f( value ); }
	/** 整体透明度 0~1。 */
	public void setFade( float value ) { uFade.value1f( value ); }

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform vec2 uSize;\n" +
			"uniform float uGlitch;\n" +
			"uniform float uCut;\n" +
			"uniform float uFade;\n" +
			"\n" +
			"#if __VERSION__ >= 300\n" +
			"#define BZ_SAMPLE texture\n" +
			"#else\n" +
			"#define BZ_SAMPLE texture2D\n" +
			"#endif\n" +
			"\n" +
			"float glHash(vec2 p) {\n" +
			"  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);\n" +
			"}\n" +
			"\n" +
			"vec4 glSample(vec2 uv) {\n" +
			"  if (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) return vec4(0.0);\n" +
			"  return BZ_SAMPLE(uTex, uv);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  float tm = uTime;\n" +
			"  float g = clamp(uGlitch, 0.0, 1.0);\n" +
			"  float cut = clamp(uCut, 0.0, 1.0);\n" +
			"\n" +
			"  // ---------- 赛博故障：水平切片错位 ----------\n" +
			"  float rows = max(4.0, uSize.y / 12.0);\n" +
			"  float row = floor(uv.y * rows);\n" +
			"  float frame = floor(tm * 16.0);\n" +
			"  float rnd = glHash(vec2(row, frame));\n" +
			"  float sliceOn = step(1.0 - 0.55 * g, rnd);\n" +
			"  float sliceShift = (glHash(vec2(row + 17.0, frame)) - 0.5) * 0.10 * g * sliceOn;\n" +
			"\n" +
			"  // ---------- 被斩开：沿斜线分两半并分离 ----------\n" +
			"  vec2 n = normalize(vec2(0.62, 0.78));\n" +
			"  float cv = dot(uv - 0.5, n);\n" +
			"  float side = (cv > 0.0) ? 1.0 : -1.0;\n" +
			"  float sep = smoothstep(0.12, 0.70, cut) * 0.30;\n" +
			"  vec2 baseUv = uv + vec2(sliceShift, 0.0) + n * side * sep;\n" +
			"\n" +
			"  // ---------- RGB 错位采样 ----------\n" +
			"  float split = 0.003 + 0.014 * g + 0.010 * smoothstep(0.0, 0.3, cut);\n" +
			"  vec4 c = glSample(baseUv);\n" +
			"  float rr = glSample(baseUv + vec2(split, 0.0)).r;\n" +
			"  float gg = c.g;\n" +
			"  float bb = glSample(baseUv - vec2(split, 0.0)).b;\n" +
			"  vec3 rgb = vec3(rr, gg, bb);\n" +
			"\n" +
			"  // ---------- 扫描线 / 颗粒 ----------\n" +
			"  float scan = 0.82 + 0.18 * sin(local.y * 1.5 + tm * 38.0);\n" +
			"  float grain = 0.88 + 0.12 * glHash(floor(local / 2.0) + floor(tm * 20.0));\n" +
			"  rgb *= scan * grain;\n" +
			"\n" +
			"  // ---------- 斩击刀光 ----------\n" +
			"  float lineW = 0.010 + 0.014 * (1.0 - smoothstep(0.0, 0.35, cut));\n" +
			"  float slash = exp(-(cv * cv) / (lineW * lineW))\n" +
			"              * smoothstep(0.0, 0.18, cut)\n" +
			"              * (1.0 - smoothstep(0.70, 1.0, cut));\n" +
			"  rgb += vec3(0.88, 0.74, 1.0) * slash * 1.6;\n" +
			"\n" +
			"  // 故障扫描亮带（偶发）\n" +
			"  float bandPos = glHash(vec2(floor(tm * 12.0), 9.0));\n" +
			"  float bandD = (uv.y - bandPos) / 0.06;\n" +
			"  float band = step(0.92, glHash(vec2(floor(tm * 12.0), 3.0)))\n" +
			"             * exp(-bandD * bandD) * 0.35 * g;\n" +
			"  rgb += vec3(0.7, 0.55, 1.0) * band;\n" +
			"\n" +
			"  float alpha = c.a * scan;\n" +
			"  alpha = max(alpha, slash);\n" +
			"  alpha *= 1.0 - smoothstep(0.62, 1.0, cut);\n" +
			"  alpha *= clamp(uFade, 0.0, 1.0);\n" +
			"  return vec4(clamp(rgb, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n";
}
