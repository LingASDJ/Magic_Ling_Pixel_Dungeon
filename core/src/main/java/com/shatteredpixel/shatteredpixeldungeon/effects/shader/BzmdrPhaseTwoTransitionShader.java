package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 二阶段转换的全屏叠加层着色器（{@code BzmdrPhaseTwoFx} 用，屏幕坐标）。
 *
 * <p>叠加在场景之上，按 uEnergy / uDistort / uShock 三个强度参数绘制：
 * <ul>
 *   <li><b>汇聚死灵能量</b>（uEnergy）：绕屏幕中心的向心魂流、收缩光环、中心魂柱与光核；</li>
 *   <li><b>画面扭曲</b>（uDistort）：覆盖整个屏幕的波浪条纹、涟漪、横向故障切片（紫色/淡紫半透明叠层；
 *       同时 Fx 还会让世界镜头缩放抖动，形成整屏“扭曲”观感）；</li>
 *   <li><b>落地冲击波</b>（uShock 0→1）：从中心向外扩散的紫色冲击环、次级环与局部爆闪（不是全屏白闪）。</li>
 * </ul>
 *
 * <p>颜色使用 Bzmdr 紫色系（base/light/accent），只做紫色主题，不做大面积白色。
 * GLSL 1.20 / Web GLSL 3.00 双端兼容；只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrPhaseTwoTransitionShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uEnergy;
	private final Uniform uDistort;
	private final Uniform uShock;
	private final Uniform uColors;
	private final Uniform uColors2;
	private final Uniform uColors3;

	public BzmdrPhaseTwoTransitionShader() {
		super();
		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uEnergy = customUniform( "uEnergy" );
		uDistort = customUniform( "uDistort" );
		uShock = customUniform( "uShock" );
		uColors = customUniform( "uColors" );
		uColors2 = customUniform( "uColors2" );
		uColors3 = customUniform( "uColors3" );
	}

	public static BzmdrPhaseTwoTransitionShader get() {
		return Script.use( BzmdrPhaseTwoTransitionShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	public void setEnergy( float value ) { uEnergy.value1f( value ); }
	public void setDistort( float value ) { uDistort.value1f( value ); }
	public void setShock( float value ) { uShock.value1f( value ); }

	/** 主色（紫）、高光（淡紫）、强调色（紫红）。 */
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
			"uniform vec2 uSize;\n" +
			"uniform float uEnergy;\n" +
			"uniform float uDistort;\n" +
			"uniform float uShock;\n" +
			"uniform vec4 uColors;\n" +
			"uniform vec4 uColors2;\n" +
			"uniform vec4 uColors3;\n" +
			"\n" +
			"float p2Hash(vec2 p) {\n" +
			"  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  float tm = uTime;\n" +
			"  float e = clamp(uEnergy, 0.0, 1.0);\n" +
			"  float d = clamp(uDistort, 0.0, 1.0);\n" +
			"  float sh = clamp(uShock, 0.0, 1.0);\n" +
			"  vec2 p = (local - uSize * 0.5) / max(min(uSize.x, uSize.y), 1.0);\n" +
			"  float r = length(p);\n" +
			"  float ang = atan(p.y, p.x);\n" +
			"  float up = -p.y;\n" +
			"  vec3 base = uColors.rgb;\n" +
			"  vec3 light = uColors2.rgb;\n" +
			"  vec3 accent = uColors3.rgb;\n" +
			"\n" +
			"  // ---------- 1) 执政死亡的权能：死灵符文环 + 向心魂流 + 上升亡魂/鬼火 + 魂柱/光核 ----------\n" +
			"  float s1 = max(0.0, 0.5 + 0.5 * sin(ang * 9.0 + r * 13.0 + tm * 4.0));\n" +
			"  float s2 = max(0.0, 0.5 + 0.5 * sin(ang * 15.0 - r * 8.0 - tm * 3.0));\n" +
			"  float s3 = max(0.0, 0.5 + 0.5 * sin(ang * 23.0 + r * 17.0 + tm * 5.0));\n" +
			"  float streams = s1 * s1 * s1 + 0.6 * s2 * s2 * s2 * s2 + 0.35 * s3 * s3 * s3;\n" +
			"  // 中心留空，避免能量叠层把 Boss 自身盖住\n" +
			"  streams *= smoothstep(0.10, 0.22, r) * (1.0 - smoothstep(0.38, 0.68, r));\n" +
			"  float rings = 0.0;\n" +
			"  for (int i = 0; i < 3; i++) {\n" +
			"    float fi = float(i);\n" +
			"    float ph = fract(tm * 0.55 + fi * 0.33);\n" +
			"    float R = mix(0.62, 0.07, ph);\n" +
			"    float w = 0.010 + 0.008 * (1.0 - ph);\n" +
			"    rings += (1.0 - smoothstep(0.0, w, abs(r - R))) * (1.0 - ph) * (1.0 - fi * 0.2);\n" +
			"  }\n" +
			"  // 两圈反向旋转的死灵符文/刻度环（执政死亡的权柄象征）\n" +
			"  float runeR1 = 0.36 + 0.02 * sin(tm * 1.7);\n" +
			"  float runeBand1 = 1.0 - smoothstep(0.0, 0.011 + 0.004 * sin(tm * 3.0), abs(r - runeR1));\n" +
			"  float runeTick1 = step(0.50, fract(ang * 18.0 + tm * 0.8));\n" +
			"  float rune1 = runeBand1 * runeTick1;\n" +
			"  float runeR2 = 0.46 + 0.015 * sin(tm * 1.2 + 1.0);\n" +
			"  float runeBand2 = 1.0 - smoothstep(0.0, 0.008, abs(r - runeR2));\n" +
			"  float runeTick2 = step(0.62, fract(ang * 30.0 - tm * 1.2));\n" +
			"  float rune2 = runeBand2 * runeTick2;\n" +
			"  // 往上升腾的亡魂/鬼火（扭曲上行的幽魂）\n" +
			"  float wAng = ang + 0.35 * sin(r * 6.0 - tm * 2.0);\n" +
			"  float w1 = max(0.0, 0.5 + 0.5 * sin(wAng * 8.0 + r * 4.0 - tm * 5.0));\n" +
			"  float w2 = max(0.0, 0.5 + 0.5 * sin(wAng * 13.0 - r * 3.0 + tm * 4.0));\n" +
			"  float soulsUp = w1 * w1 * w1 + 0.6 * w2 * w2 * w2 * w2;\n" +
			"  soulsUp *= smoothstep(-0.55, -0.15, p.y) * (1.0 - smoothstep(0.15, 0.45, p.y));\n" +
			"  soulsUp *= smoothstep(0.14, 0.28, r) * (1.0 - smoothstep(0.62, 0.86, r));\n" +
			"  // 苍白幽灵环（围绕中心的死灵气息）\n" +
			"  float ghost = exp(-((r - 0.30) * (r - 0.30)) / 0.030)\n" +
			"              * (0.5 + 0.5 * sin(ang * 11.0 - tm * 6.0));\n" +
			"  // 稀疏鬼火/死灵微粒（像素点阵，明灭闪烁）\n" +
			"  vec2 gp = p * 22.0;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float eh = p2Hash(gi + floor(tm * 8.0));\n" +
			"  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.86, eh);\n" +
			"  ember *= smoothstep(0.12, 0.30, r) * (1.0 - smoothstep(0.56, 0.86, r));\n" +
			"  ember *= 0.5 + 0.5 * sin(tm * 9.0 + eh * 30.0);\n" +
			"  float beamW = 0.055;\n" +
			"  float beam = exp(-(p.x * p.x) / (beamW * beamW));\n" +
			"  beam *= smoothstep(-0.45, 0.15, up) * (1.0 - smoothstep(0.25, 0.80, up));\n" +
			"  float core = exp(-(r * r) / 0.012) * smoothstep(0.04, 0.13, r);\n" +
			"  float eA = clamp((streams * 0.55 + rings * 0.55 + rune1 * 0.65 + rune2 * 0.45\n" +
			"                    + soulsUp * 0.50 + ghost * 0.28 + ember * 0.45\n" +
			"                    + beam * 0.22 + core * 0.70) * e, 0.0, 0.85);\n" +
			"  eA *= 0.78 + 0.22 * sin(tm * 7.0);\n" +
			"  vec3 bone = vec3(0.95, 0.88, 1.0);\n" +
			"  vec3 eCol = mix(base, light, clamp(streams * 0.45 + rings * 0.3 + rune1 * 0.55\n" +
			"                    + soulsUp * 0.35 + core * 0.8 + ember * 0.5, 0.0, 1.0));\n" +
			"  eCol = mix(eCol, bone, clamp(rune2 * 0.35 + ember * 0.45 + ghost * 0.3, 0.0, 1.0));\n" +
			"  eCol = mix(eCol, accent, clamp(core * 0.25 + rune1 * 0.15, 0.0, 1.0));\n" +
			"\n" +
			"  // ---------- 2) 全屏画面扭曲叠层：波浪条带 + 涟漪 + 横向故障切片 ----------\n" +
			"  float wave = sin(p.y * 38.0 + sin(p.x * 8.0 + tm * 5.0) * 2.0 + tm * 11.0);\n" +
			"  float rip = sin(r * 48.0 - tm * 14.0);\n" +
			"  float slice = floor((p.y + 0.5) * 26.0);\n" +
			"  float shf = p2Hash(vec2(slice, floor(tm * 18.0)));\n" +
			"  float glitch = step(0.82, shf);\n" +
			"  float dA = d * clamp(0.035 + 0.085 * abs(wave) + 0.055 * glitch\n" +
			"                    + 0.075 * smoothstep(0.86, 1.0, rip), 0.0, 0.34);\n" +
			"  vec3 dCol = mix(base, light, 0.55 + 0.45 * rip);\n" +
			"\n" +
			"  // ---------- 3) 落地冲击波：向外扩散的双环 + 局部爆闪 ----------\n" +
			"  float sA = 0.0;\n" +
			"  vec3 sCol = light;\n" +
			"  if (sh > 0.001 && sh < 1.0) {\n" +
			"    float R = mix(0.05, 1.25, sh);\n" +
			"    float w = mix(0.050, 0.016, sh);\n" +
			"    float ring1 = (1.0 - smoothstep(0.0, w, abs(r - R))) * (1.0 - sh);\n" +
			"    float ring2 = (1.0 - smoothstep(0.0, w * 0.7, abs(r - R * 0.72))) * (1.0 - sh) * 0.55;\n" +
			"    float blast = exp(-(r * r) / 0.012) * (1.0 - smoothstep(0.0, 0.25, sh)) * 0.8;\n" +
			"    // 落地裂地纹（放射状骨白裂痕）\n" +
			"    float crackAng = atan(p.y, p.x);\n" +
			"    float crackSeed = p2Hash(vec2(floor(crackAng * 12.0), 5.0));\n" +
			"    float crack = step(0.55, crackSeed)\n" +
			"                * smoothstep(0.10, 0.24, r) * (1.0 - smoothstep(R * 0.90, R * 1.02, r))\n" +
			"                * (1.0 - smoothstep(0.45, 0.95, sh));\n" +
			"    crack *= 0.6 + 0.4 * sin(crackAng * 40.0 + tm * 8.0);\n" +
			"    sA = clamp(ring1 + ring2 + blast + crack * 0.65, 0.0, 1.0);\n" +
			"    sCol = mix(light, vec3(1.0, 0.95, 1.0),\n" +
			"            clamp(ring1 * 0.6 + blast * 0.5 + crack * 0.5, 0.0, 1.0));\n" +
			"  }\n" +
			"\n" +
			"  // 加权合成（普通混合；不产生全屏白闪）\n" +
			"  vec3 col = eCol * eA + dCol * dA + sCol * sA;\n" +
			"  float alpha = eA + dA + sA;\n" +
			"  if (alpha <= 0.001) return vec4(0.0);\n" +
			"  col /= max(alpha, 0.001);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n";
}
