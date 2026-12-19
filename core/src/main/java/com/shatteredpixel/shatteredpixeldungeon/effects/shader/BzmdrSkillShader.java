package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 技能结算光效着色器：{@code BzmdrSkillFx} 专用（世界坐标，覆盖技能范围）。
 *
 * <p>风格与开场 {@link BzmdrIntroShader} 一致：紫色为主、细光痕 + 柔光晕 + 中心爆 + 扩散光环，
 * 不再画“半透明范围填充 + 亮边框”的贴纸式色块（那种多边形框不符合游戏像素/光效观感）。
 * 范围预警仍全部由游戏原始 {@code ColorTargetedCell} 色块负责，本 shader 只负责结算瞬间的紫光：
 * <ul>
 *   <li>十字：横竖两条细紫光 + 中心爆（十方斩/锁定十字）；</li>
 *   <li>X：两条对角细紫光 + 中心爆（锁定 X）；</li>
 *   <li>矩形：改为以区域中心为圆心的紫色爆裂 + 扩散细环（不画矩形框；气爆斩/5×5 审判等）；</li>
 *   <li>环/大阵：细紫光环 + 内环 + 向外扩散细环 + 中心爆（黄泉/开场杀/末日/临终）；</li>
 *   <li>射线：细紫射线（剑气/妖星）。</li>
 * </ul>
 * 只使用细线/高斯光晕/中心爆/扩散环，无大面积填充；带轻微 2px 颗粒感（灰阶抖动）贴近像素游戏。
 *
 * <p>GLSL 1.20 / Web GLSL 3.00 双端兼容，只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrSkillShader extends ShaderScript {

	private final Uniform uMode;
	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;
	private final Uniform uCell;
	private final Uniform uParams;
	private final Uniform uAim;
	private final Uniform uColors;
	private final Uniform uColors2;
	private final Uniform uRays;
	private final Uniform uRayLens;

	public BzmdrSkillShader() {
		super();

		uMode = customUniform( "uMode" );
		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
		uCell = customUniform( "uCell" );
		uParams = customUniform( "uParams" );
		uAim = customUniform( "uAim" );
		uColors = customUniform( "uColors" );
		uColors2 = customUniform( "uColors2" );
		uRays = customUniform( "uRays" );
		uRayLens = customUniform( "uRayLens" );
	}

	public static BzmdrSkillShader get() {
		return Script.use( BzmdrSkillShader.class );
	}

	public void setMode( int value ) { uMode.value1f( value ); }
	public void setTime( float value ) { uTime.value1f( value ); }
	public void setProgress( float value ) { uProgress.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	public void setCell( float value ) { uCell.value1f( value ); }
	public void setParams( float x, float y, float z, float w ) { uParams.value4f( x, y, z, w ); }
	public void setAim( float value ) { uAim.value1f( value ); }
	/** 剑气/射线实际角度（弧度，最多 4 道）。 */
	public void setRays( float a0, float a1, float a2, float a3 ) { uRays.value4f( a0, a1, a2, a3 ); }
	/** 剑气实际长度（格，最多 4 道）。 */
	public void setRayLens( float l0, float l1, float l2, float l3 ) { uRayLens.value4f( l0, l1, l2, l3 ); }

	/** 主色与高光色（0xRRGGBB；目前统一为紫色/淡紫）。 */
	public void setColors( int color, int accent ) {
		uColors.value4f(
				((color >> 16) & 0xFF) / 255f,
				((color >> 8) & 0xFF) / 255f,
				(color & 0xFF) / 255f,
				1f );
		uColors2.value4f(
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
			"uniform float uMode;\n" +
			"uniform float uTime;\n" +
			"uniform float uProgress;\n" +
			"uniform vec2 uSize;\n" +
			"uniform float uCell;\n" +
			"uniform vec4 uParams;\n" +
			"uniform float uAim;\n" +
			"uniform vec4 uColors;\n" +
			"uniform vec4 uColors2;\n" +
			"uniform vec4 uRays;\n" +
			"uniform vec4 uRayLens;\n" +
			"\n" +
			"float bzHash(vec2 p) {\n" +
			"  return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);\n" +
			"}\n" +
			"\n" +
			"float bzRiftNoise(vec2 p) {\n" +
			"  vec2 i = floor(p);\n" +
			"  vec2 f = fract(p);\n" +
			"  f = f * f * (3.0 - 2.0 * f);\n" +
			"  float a = bzHash(i);\n" +
			"  float b = bzHash(i + vec2(1.0, 0.0));\n" +
			"  float c = bzHash(i + vec2(0.0, 1.0));\n" +
			"  float d = bzHash(i + vec2(1.0, 1.0));\n" +
			"  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
			"}\n" +
			"\n" +
			"// 1.2 十方斩：强魔裂空（DimensionalRiftShader.riftTear）风格的紫色空间裂缝\n" +
			"// along=裂缝延伸方向（格），across=垂直裂缝方向（格），half=臂长（格），seed=随机种子\n" +
			"vec4 bzRiftTear(float along, float across, float half, float seed, float t, float tm) {\n" +
			"  float x = clamp(along / max(half, 0.001), -1.0, 1.0);\n" +
			"  float taper = sqrt(max(0.0, 1.0 - x * x));\n" +
			"  float open = sin(clamp(t, 0.0, 1.0) * 3.14159);\n" +
			"  if (open < 0.02) return vec4(0.0);\n" +
			"  // 裂缝中心线摆动 + 分段抖动\n" +
			"  float wobble = sin(along * 4.5 + seed * 5.0 + tm * 3.0) * 0.06\n" +
			"               + sin(along * 11.0 - seed * 3.0 - tm * 4.5) * 0.03;\n" +
			"  float seg = floor((x + 1.0) * 10.0);\n" +
			"  float jag = (bzHash(vec2(seg, seed + floor(tm * 16.0))) - 0.5) * 0.12;\n" +
			"  float ad = abs(across - (wobble + jag));\n" +
			"  float w = 0.22 * taper * (0.12 + 0.88 * open);\n" +
			"  // 暗核、星屑\n" +
			"  float core = 1.0 - smoothstep(w * 0.45, w, ad);\n" +
			"  float dust = bzHash(vec2(floor(along * 9.0 + seed * 3.0), floor(across * 18.0 - tm * 6.0)));\n" +
			"  dust = smoothstep(0.86, 1.0, dust) * core;\n" +
			"  // 亮边、外缘柔光、白色裂口边\n" +
			"  float edge = smoothstep(w * 0.45, w, ad) * (1.0 - smoothstep(w, w * 2.0 + 0.03, ad));\n" +
			"  float halo = (1.0 - smoothstep(0.0, 0.60, ad)) * taper * open;\n" +
			"  float rim = smoothstep(w * 0.92, w * 1.04, ad)\n" +
			"            * (1.0 - smoothstep(w * 1.04, w * 1.28, ad)) * taper * open;\n" +
			"  // 两侧被撕开的空间条纹\n" +
			"  float sn = bzRiftNoise(vec2((across + seed) * 3.0, along * 1.6 + tm * 2.5));\n" +
			"  float streak = smoothstep(0.56, 0.9, sn);\n" +
			"  float side = smoothstep(w, w * 1.5 + 0.02, ad)\n" +
			"             * (1.0 - smoothstep(w * 3.2, w * 5.2 + 0.05, ad)) * taper * open;\n" +
			"  float flow = 0.6 + 0.4 * sin(along * 6.0 - tm * 9.0 + seed * 6.0);\n" +
			"  // 紫色配色（与 Bzmdr 一致，亮边/高光偏淡紫白）\n" +
			"  vec3 deep = vec3(0.015, 0.0, 0.05);\n" +
			"  vec3 purple = uColors.rgb;\n" +
			"  vec3 bright = uColors2.rgb;\n" +
			"  vec3 white = vec3(1.0, 0.95, 1.0);\n" +
			"  vec3 col = mix(deep, purple, smoothstep(w * 0.5, w * 0.95, ad));\n" +
			"  col += vec3(0.55, 0.35, 1.0) * dust * 0.9;\n" +
			"  col = mix(col, bright, edge * 0.85);\n" +
			"  col += white * (edge * edge * 0.55 * flow + rim * 1.1);\n" +
			"  col += purple * streak * side * 0.9;\n" +
			"  col += bright * halo * 0.22;\n" +
			"  float alpha = core * 0.96 + dust * 0.8 + edge * 0.72 + rim * 0.7\n" +
			"              + halo * 0.20 + streak * side * 0.5;\n" +
			"  alpha = clamp(alpha, 0.0, 1.0) * (1.0 - smoothstep(0.72, 1.0, t)) * open;\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 命中处紫色重斩（Roger SwordSlashFx 风格强化版）：主斩 + 交叉副斩 + 刀锋拖尾 + 中心冲击 + 扩散环 + 放射碎光\n" +
			"vec4 bzSlashImpact(vec2 q, float ang, float t) {\n" +
			"  float fade = 1.0 - smoothstep(0.62, 1.0, t);\n" +
			"  if (fade <= 0.001) return vec4(0.0);\n" +
			"  float r = length(q);\n" +
			"\n" +
			"  // ---------- 主斩（第一刀，快速从一侧扫到另一侧，刀锋处最亮） ----------\n" +
			"  vec2 dir1 = vec2(cos(ang), sin(ang));\n" +
			"  float x1 = dot(q, dir1) / 1.10;\n" +
			"  float y1 = dot(q, vec2(-dir1.y, dir1.x)) / 0.62;\n" +
			"  float taper1 = clamp(1.0 - x1 * x1, 0.0, 1.0);\n" +
			"  float curve1 = 0.32 * taper1;\n" +
			"  float d1 = abs(y1 - curve1);\n" +
			"  float hw1 = 0.10 + 0.30 * taper1;\n" +
			"  float b1 = 1.0 - smoothstep(hw1 * 0.50, hw1, d1);\n" +
			"  float c1 = 1.0 - smoothstep(0.0, hw1 * 0.55, d1);\n" +
			"  float g1 = 1.0 - smoothstep(0.0, hw1 * 2.2, d1);\n" +
			"  float sw1 = mix(-1.25, 1.25, clamp(t * 2.4, 0.0, 1.0));\n" +
			"  float rv1 = 1.0 - smoothstep(sw1 - 0.18, sw1 + 0.10, x1);\n" +
			"  float ld1 = (x1 - sw1) / 0.07;\n" +
			"  float lead1 = exp(-ld1 * ld1) * rv1;\n" +
			"  b1 *= rv1; c1 *= rv1; g1 *= rv1;\n" +
			"\n" +
			"  // ---------- 副斩（第二刀，交叉角，稍晚出现，构成 X 形斩击） ----------\n" +
			"  float ang2 = ang + 0.95;\n" +
			"  vec2 dir2 = vec2(cos(ang2), sin(ang2));\n" +
			"  float x2 = dot(q, dir2) / 0.95;\n" +
			"  float y2 = dot(q, vec2(-dir2.y, dir2.x)) / 0.55;\n" +
			"  float taper2 = clamp(1.0 - x2 * x2, 0.0, 1.0);\n" +
			"  float curve2 = 0.28 * taper2;\n" +
			"  float d2 = abs(y2 - curve2);\n" +
			"  float hw2 = 0.08 + 0.26 * taper2;\n" +
			"  float b2 = 1.0 - smoothstep(hw2 * 0.50, hw2, d2);\n" +
			"  float c2 = 1.0 - smoothstep(0.0, hw2 * 0.55, d2);\n" +
			"  float g2 = 1.0 - smoothstep(0.0, hw2 * 2.0, d2);\n" +
			"  float sw2 = mix(-1.25, 1.25, clamp((t - 0.20) * 2.6, 0.0, 1.0));\n" +
			"  float rv2 = 1.0 - smoothstep(sw2 - 0.16, sw2 + 0.10, x2);\n" +
			"  float ld2 = (x2 - sw2) / 0.06;\n" +
			"  float lead2 = exp(-ld2 * ld2) * rv2;\n" +
			"  b2 *= rv2; c2 *= rv2; g2 *= rv2;\n" +
			"\n" +
			"  float body = max(b1, b2);\n" +
			"  float core = max(c1, c2);\n" +
			"  float glow = max(g1, g2);\n" +
			"  float lead = max(lead1, lead2);\n" +
			"  float trail = max(smoothstep(sw1 - 0.70, sw1, x1) * rv1,\n" +
			"                    smoothstep(sw2 - 0.60, sw2, x2) * rv2);\n" +
			"\n" +
			"  // ---------- 中心冲击闪 + 扩散冲击环 + 放射碎光 ----------\n" +
			"  float fd = (t - 0.10) / 0.10;\n" +
			"  float flash = exp(-fd * fd) * exp(-(r * r) / (0.70 * 0.70));\n" +
			"  float ringR = mix(0.22, 1.20, clamp(t * 1.7, 0.0, 1.0));\n" +
			"  float ring = (1.0 - smoothstep(0.0, 0.055, abs(r - ringR))) * (1.0 - smoothstep(0.50, 0.95, t));\n" +
			"  float angP = atan(q.y, q.x);\n" +
			"  float spokes = 0.5 + 0.5 * sin(angP * 9.0 + ang * 2.0);\n" +
			"  float rays = smoothstep(0.93, 1.0, spokes) * smoothstep(0.12, 0.32, r)\n" +
			"             * (1.0 - smoothstep(0.70, 1.20, r)) * (1.0 - smoothstep(0.35, 0.85, t));\n" +
			"\n" +
			"  // ---------- 配色：深紫暗边 + 主紫 + 淡紫白刀锋 ----------\n" +
			"  vec3 deep = vec3(0.020, 0.0, 0.060);\n" +
			"  vec3 purple = uColors.rgb;\n" +
			"  vec3 light = uColors2.rgb;\n" +
			"  vec3 white = vec3(1.0, 0.94, 1.0);\n" +
			"  vec3 col = deep;\n" +
			"  col = mix(col, purple, body);\n" +
			"  col = mix(col, light, core * 0.92);\n" +
			"  col += purple * (trail * 0.35 + ring * 0.85 + rays * 0.75);\n" +
			"  col += light * (glow * 0.22 + flash * 0.95);\n" +
			"  col += white * (core * core * 0.45 + lead * 1.0 + flash * 0.35);\n" +
			"\n" +
			"  float a = body * 0.98 + core * 0.10 + glow * 0.32 + lead * 0.65\n" +
			"          + ring * 0.55 + rays * 0.55 + flash * 0.85 + trail * 0.18;\n" +
			"  a = clamp(a, 0.0, 1.0) * fade;\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 1.4 剑气：水波状弧形剑气——一簇月牙波纹从 Boss 一路飞到地图边缘才消失\n" +
			"//（不是原地显示的直光束/竖线；长度 len 为到地图边缘的实际距离）\n" +
			"vec4 bzQiSlash(vec2 q, float ang, float len, float t) {\n" +
			"  if (len < 0.4) return vec4(0.0);\n" +
			"  vec2 dir = vec2(cos(ang), sin(ang));\n" +
			"  float s = dot(q, dir);\n" +
			"  float v = dot(q, vec2(-dir.y, dir.x));\n" +
			"  if (s < 0.05 || s > len + 0.5) return vec4(0.0);\n" +
			"  // 波前横向半宽（格）与弯曲程度\n" +
			"  float arcHalf = 0.72;\n" +
			"  float vn = v / arcHalf;\n" +
			"  if (abs(vn) > 1.0) return vec4(0.0);\n" +
			"  float bow = 0.55;\n" +
			"  float sBend = s - bow * (1.0 - vn * vn); // 中间向前凸出，形成月牙波前\n" +
			"  // 剑气球头：0~0.72 生命周期内从 Boss 飞到地图边缘（len 格），之后在边缘消失\n" +
			"  float head = len * smoothstep(0.0, 0.72, t);\n" +
			"  float trail = min(2.8, len);\n" +
			"  float d = sBend - head; // 负数在球头后方；0 为球头\n" +
			"  // 拖尾宽度：从球头向后尾逐渐淡出\n" +
			"  float trailMask = smoothstep(-trail, -trail + 0.45, d) * (1.0 - smoothstep(-0.10, 0.12, d));\n" +
			"  // 波前随球头一起飞：多个月牙波纹依次拖在球头后面\n" +
			"  float dist = abs(fract(d + 0.5) - 0.5);\n" +
			"  float lateral = 1.0 - smoothstep(0.70, 1.0, abs(vn));\n" +
			"  float along = smoothstep(0.06, 0.30, s) * trailMask;\n" +
			"  float w = 0.17 * (0.45 + 0.55 * lateral);\n" +
			"  float body = 1.0 - smoothstep(w * 0.55, w, dist);\n" +
			"  float core = 1.0 - smoothstep(0.0, w * 0.55, dist);\n" +
			"  float glow = 1.0 - smoothstep(0.0, w * 2.6, dist);\n" +
			"  body *= lateral * along; core *= lateral * along; glow *= lateral * along;\n" +
			"  // 到达边缘后消失；进场短暂淡入\n" +
			"  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.72, 1.0, t));\n" +
			"  // 紫色系：外暗紫 → 主紫 → 波峰淡紫高光\n" +
			"  vec3 cDark = uColors.rgb * 0.52;\n" +
			"  vec3 cMid = uColors.rgb;\n" +
			"  vec3 cLight = mix(uColors2.rgb, vec3(1.0), 0.10);\n" +
			"  vec3 col = mix(cDark, cMid, body);\n" +
			"  col = mix(col, cLight, core * 0.85);\n" +
			"  col *= 0.86 + 0.14 * (0.5 + 0.5 * sin(s * 9.0 - t * 18.0));\n" +
			"  float alpha = max(body, glow * 0.38) * fade;\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.0 劲爆开头杀：5x5 方形死亡法阵 + 向外冲击波 + 中心砸落 + 裂地 + 亡魂鬼火\n" +
			"vec4 bzIntroSlam(vec2 q, float R, float t, float tm) {\n" +
			"  float r = length(q);\n" +
			"  float ax = abs(q.x);\n" +
			"  float ay = abs(q.y);\n" +
			"  float sq = max(ax, ay);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  vec3 base = uColors.rgb;\n" +
			"  vec3 light = uColors2.rgb;\n" +
			"  vec3 bone = vec3(0.96, 0.90, 1.0);\n" +
			"\n" +
			"  // 5x5 方形边界（落点范围）\n" +
			"  float edgeD = abs(sq - R);\n" +
			"  float edge = exp(-(edgeD * edgeD) / 0.012);\n" +
			"  float edgeSoft = exp(-(edgeD * edgeD) / 0.12);\n" +
			"  float edgeTick = step(0.48, fract(ang * 13.0 + tm * 2.4));\n" +
			"  float edgeRune = edge * edgeTick;\n" +
			"\n" +
			"  // 内圈旋转死亡符环\n" +
			"  float ringR = R * 0.66;\n" +
			"  float ringD = abs(r - ringR);\n" +
			"  float ring = exp(-(ringD * ringD) / 0.010);\n" +
			"  float ringTick = step(0.52, fract(ang * 20.0 - tm * 3.0));\n" +
			"  float rune = ring * ringTick;\n" +
			"\n" +
			"  // 向外扩散的圆形 + 方形双冲击波\n" +
			"  float wave = clamp(t / 0.62, 0.0, 1.0);\n" +
			"  float shockR = R * (0.08 + 0.92 * wave);\n" +
			"  float shock = exp(-((r - shockR) * (r - shockR)) / 0.035)\n" +
			"               * (1.0 - smoothstep(0.62, 1.0, t));\n" +
			"  float sqShock = exp(-((sq - shockR) * (sq - shockR)) / 0.040)\n" +
			"                * (1.0 - smoothstep(0.62, 1.0, t));\n" +
			"\n" +
			"  // 中心砸落爆闪\n" +
			"  float fd = (t - 0.05) / 0.11;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / 0.22) * flash;\n" +
			"\n" +
			"  // 中心十字（死亡权能印记）\n" +
			"  float crossArm = (exp(-(q.y * q.y) / 0.018) + exp(-(q.x * q.x) / 0.018))\n" +
			"      * (1.0 - smoothstep(R * 0.86, R * 1.02, sq))\n" +
			"      * smoothstep(0.02, 0.30, t) * (1.0 - smoothstep(0.48, 0.92, t));\n" +
			"\n" +
			"  // 地面放射裂纹\n" +
			"  float crackLine = 1.0 - smoothstep(0.0, 0.055,\n" +
			"      abs(sin(ang * 7.0 + 0.35 * sin(ang * 15.0 + tm * 3.0))));\n" +
			"  float cracks = crackLine\n" +
			"      * smoothstep(0.15, 0.45, r) * (1.0 - smoothstep(R * 0.86, R, r))\n" +
			"      * (1.0 - smoothstep(0.35, 0.95, t));\n" +
			"\n" +
			"  // 亡魂鬼火（稀疏像素点阵）\n" +
			"  vec2 gp = q * 3.2;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float eh = bzHash(gi + vec2(floor(tm * 7.0), floor(tm * 4.0)));\n" +
			"  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.80, eh);\n" +
			"  ember *= smoothstep(0.15, 0.40, r) * (1.0 - smoothstep(R * 0.80, R, sq));\n" +
			"  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);\n" +
			"\n" +
			"  // 向上魂柱\n" +
			"  float pillar = exp(-(q.x * q.x) / 0.030)\n" +
			"      * smoothstep(-R, -R * 0.25, q.y)\n" +
			"      * (1.0 - smoothstep(-0.05, 0.30, q.y));\n" +
			"  pillar *= (1.0 - smoothstep(0.55, 0.95, t));\n" +
			"\n" +
			"  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.64, 1.0, t));\n" +
			"  vec3 col = base * (edge * 0.65 + edgeSoft * 0.18 + rune * 0.55\n" +
			"      + ring * 0.50 + shock * 0.55 + sqShock * 0.45 + crossArm * 0.45\n" +
			"      + cracks * 0.42 + ember * 0.30 + pillar * 0.35 + core * 0.35);\n" +
			"  col += light * (edgeRune * 0.65 + rune * 0.40 + shock * 0.55\n" +
			"      + sqShock * 0.45 + cracks * 0.30 + ember * 0.45 + core * 0.85);\n" +
			"  col += bone * (core * 0.45 + crossArm * 0.35 + shock * 0.18);\n" +
			"  float alpha = clamp(edge * 0.85 + edgeSoft * 0.22 + edgeRune * 0.55\n" +
			"      + rune * 0.45 + ring * 0.40 + shock * 0.70 + sqShock * 0.55\n" +
			"      + core * 0.95 + crossArm * 0.55 + cracks * 0.45 + ember * 0.45\n" +
			"      + pillar * 0.30, 0.0, 1.0);\n" +
			"  alpha *= fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.1 巡视：四象限闪现的传送特效，appear=0 消散 / appear=1 出现；紫色裂口 + 收缩/扩散环 + 符文 + 故障条 + 鬼火\n" +
			"vec4 bzPatrolWarp(vec2 q, float appear, float R, float t, float tm) {\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  vec3 base = uColors.rgb;\n" +
			"  vec3 light = uColors2.rgb;\n" +
			"  vec3 bone = vec3(0.95, 0.90, 1.0);\n" +
			"  // appear=1：环向外扩散；appear=0：环向中心收缩消散\n" +
			"  float k = mix(1.0 - t, t, step(0.5, appear));\n" +
			"  float rr = R * (0.12 + 0.88 * k);\n" +
			"  float d = abs(r - rr);\n" +
			"  float ring = exp(-(d * d) / 0.025);\n" +
			"  float innerD = abs(r - rr * 0.55);\n" +
			"  float ring2 = exp(-(innerD * innerD) / 0.020) * 0.55;\n" +
			"  // 垂直裂口（闪现的裂缝）\n" +
			"  float slit = exp(-(q.x * q.x) / 0.012) * (1.0 - smoothstep(R * 0.75, R, abs(q.y)));\n" +
			"  // 旋转死亡符文环（巡视的权柄印记）\n" +
			"  float ringRune = exp(-((r - R * 0.58) * (r - R * 0.58)) / 0.008)\n" +
			"                 * step(0.55, fract(ang * 12.0 + tm * 3.0));\n" +
			"  // 像素故障横条（呼应 Bzmdr 赛博故障风）\n" +
			"  float bars = 0.0;\n" +
			"  float slice = floor(q.y * 6.0 + tm * 12.0);\n" +
			"  float bar = step(0.78, bzHash(vec2(slice, floor(tm * 20.0))));\n" +
			"  bars = bar * exp(-(q.x * q.x) / 0.09) * (1.0 - smoothstep(R * 0.80, R, abs(q.y)));\n" +
			"  // 中心传送爆闪\n" +
			"  float fd = (t - 0.06) / 0.10;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / 0.14) * flash;\n" +
			"  // 稀疏鬼火\n" +
			"  vec2 gp = q * 3.0;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float eh = bzHash(gi + floor(tm * 7.0));\n" +
			"  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.84, eh);\n" +
			"  ember *= smoothstep(0.12, 0.30, r) * (1.0 - smoothstep(R * 0.80, R, r));\n" +
			"  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);\n" +
			"\n" +
			"  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.64, 1.0, t));\n" +
			"  vec3 col = base * (ring * 0.55 + ring2 * 0.45 + slit * 0.65 + ringRune * 0.45\n" +
			"      + bars * 0.35 + core * 0.30);\n" +
			"  col += light * (ring * 0.45 + slit * 0.55 + ringRune * 0.35 + bars * 0.25\n" +
			"      + ember * 0.35 + core * 0.85);\n" +
			"  col += bone * (core * 0.30 + slit * 0.15);\n" +
			"  float alpha = clamp(ring * 0.75 + ring2 * 0.50 + slit * 0.65 + ringRune * 0.40\n" +
			"      + bars * 0.30 + core * 0.90 + ember * 0.40, 0.0, 1.0);\n" +
			"  alpha *= fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.2 气爆斩：目标位置 3x5 矩形区域（横竖随机）的交叉气刃 + 矩形冲击波 + 长轴气浪 + 鬼火\n" +
			"vec4 bzQiBurst(vec2 q, float hx, float hy, float t, float tm) {\n" +
			"  hx = max(hx, 1.0);\n" +
			"  hy = max(hy, 1.0);\n" +
			"  vec2 n = q / vec2(hx, hy);\n" +
			"  float rn = max(abs(n.x), abs(n.y));\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float r = length(q);\n" +
			"  vec3 base = uColors.rgb;\n" +
			"  vec3 light = uColors2.rgb;\n" +
			"  vec3 bone = vec3(0.95, 0.90, 1.0);\n" +
			"  float inside = 1.0 - smoothstep(0.96, 1.04, rn);\n" +
			"\n" +
			"  // 3x5 矩形边界（横竖随机由 hx/hy 决定）\n" +
			"  float edgeD = rn - 1.0;\n" +
			"  float edge = exp(-(edgeD * edgeD) / 0.006);\n" +
			"  float edgeSoft = exp(-(edgeD * edgeD) / 0.06) * 0.35;\n" +
			"  float ticks = edge * step(0.55, fract(ang * 14.0 - tm * 2.6));\n" +
			"\n" +
			"  // 交叉双气刃（矩形内 X 形斩击）\n" +
			"  float d1 = abs(n.x - n.y);\n" +
			"  float d2 = abs(n.x + n.y);\n" +
			"  float blade = max(exp(-(d1 * d1) / 0.005), exp(-(d2 * d2) / 0.005)) * inside;\n" +
			"  float crossBand = (exp(-(n.x * n.x) / 0.020) + exp(-(n.y * n.y) / 0.020)) * inside * 0.55;\n" +
			"\n" +
			"  // 沿长轴推进的气浪\n" +
			"  float wave = clamp(t / 0.62, 0.0, 1.0);\n" +
			"  float longPos = mix(n.y, n.x, step(hy, hx));\n" +
			"  float sweepPos = mix(-0.95, 0.95, wave);\n" +
			"  float sweep = exp(-((longPos - sweepPos) * (longPos - sweepPos)) / 0.035) * inside;\n" +
			"\n" +
			"  // 矩形 + 圆形冲击波\n" +
			"  float sr = 0.18 + 0.88 * wave;\n" +
			"  float rectShock = exp(-((rn - sr) * (rn - sr)) / 0.022)\n" +
			"                  * (1.0 - smoothstep(0.62, 1.0, t));\n" +
			"  float maxHalf = max(hx, hy);\n" +
			"  float circleShock = exp(-((r - maxHalf * sr) * (r - maxHalf * sr)) / 0.025)\n" +
			"                    * (1.0 - smoothstep(0.62, 1.0, t)) * 0.55;\n" +
			"\n" +
			"  // 中心气爆闪\n" +
			"  float fd = (t - 0.05) / 0.11;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / 0.35) * flash * inside;\n" +
			"\n" +
			"  // 稀疏鬼火微粒\n" +
			"  vec2 gp = q * 3.0;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float eh = bzHash(gi + floor(tm * 7.0));\n" +
			"  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.82, eh);\n" +
			"  ember *= smoothstep(0.12, 0.30, r) * inside;\n" +
			"  ember *= 0.5 + 0.5 * sin(tm * 11.0 + eh * 25.0);\n" +
			"\n" +
			"  float slashFade = smoothstep(0.0, 0.06, t) * (1.0 - smoothstep(0.38, 0.78, t));\n" +
			"  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.64, 1.0, t));\n" +
			"  vec3 col = base * (edge * 0.60 + edgeSoft * 0.35 + blade * 0.75 * slashFade\n" +
			"      + crossBand * 0.55 * slashFade + sweep * 0.55 + rectShock * 0.55\n" +
			"      + circleShock * 0.35 + core * 0.25);\n" +
			"  col += light * (edge * 0.25 + ticks * 0.50 + blade * 0.65 * slashFade\n" +
			"      + crossBand * 0.40 * slashFade + sweep * 0.45 + rectShock * 0.50\n" +
			"      + circleShock * 0.30 + ember * 0.35 + core * 0.85);\n" +
			"  col += bone * (blade * 0.22 * slashFade + core * 0.35);\n" +
			"  float alpha = clamp(edge * 0.85 + edgeSoft * 0.35 + ticks * 0.50\n" +
			"      + blade * 0.85 * slashFade + crossBand * 0.50 * slashFade + sweep * 0.55\n" +
			"      + rectShock * 0.70 + circleShock * 0.35 + core * 0.90 + ember * 0.40,\n" +
			"      0.0, 1.0);\n" +
			"  alpha *= fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.3 流星：小陨石风格，屏幕空间从左上角斜向飞向目标点（local/size/target 均为屏幕 UI 像素）\n" +
			"// 不规则小型岩块 + 熔融裂纹 + 白热边缘 + 短尾焰 + 碎屑，全部由代码生成\n" +
			"vec4 bzMeteorFall(vec2 local, vec2 size, vec2 target, float t, float tm) {\n" +
			"  vec2 start = vec2(0.0, 0.0);\n" +
			"  vec2 d = target - start;\n" +
			"  float L = max(length(d), 1.0);\n" +
			"  vec2 dir = d / L;\n" +
			"  vec2 perp = vec2(-dir.y, dir.x);\n" +
			"  vec2 rel = local - start;\n" +
			"  float along = dot(rel, dir);\n" +
			"  float vRaw = dot(rel, perp);\n" +
			"  float headPos = L * clamp(t, 0.0, 1.0);\n" +
			"  float tailLen = min(L * 0.46, 150.0);\n" +
			"  float dHead = along - headPos; // 负值在头部后方\n" +
			"  // 正常直线陨石尾焰（不左右扭动）\n" +
			"  float v = abs(vRaw);\n" +
			"  float trail = smoothstep(-tailLen, -tailLen * 0.28, dHead)\n" +
			"              * (1.0 - smoothstep(-0.3, 0.5, dHead));\n" +
			"  float width = mix(1.2, 6.5, smoothstep(-tailLen, 0.0, dHead));\n" +
			"  float body = exp(-(v * v) / (width * width)) * trail;\n" +
			"  float flame = exp(-(v * v) / (width * width * 0.40)) * trail;\n" +
			"  float glow = exp(-(v * v) / (width * width * 9.0)) * trail;\n" +
			"  // 陨石头部：小型不规则岩块 + 熔融裂纹 + 白热边缘（不再用星形头部）\n" +
			"  vec2 hv = local - (start + dir * headPos);\n" +
			"  float hd = length(hv);\n" +
			"  float hang = atan(hv.y, hv.x);\n" +
			"  float rockR = 8.0 * (0.86 + 0.10 * sin(hang * 3.0)\n" +
			"               + 0.04 * sin(hang * 7.0));\n" +
			"  float rock = 1.0 - smoothstep(rockR * 0.82, rockR, hd);\n" +
			"  float rockEdge = smoothstep(rockR * 0.68, rockR * 0.95, hd)\n" +
			"                 * (1.0 - smoothstep(rockR * 0.95, rockR * 1.10, hd));\n" +
			"  float crack = 1.0 - smoothstep(0.0, 0.10,\n" +
			"               abs(sin(hv.x * 1.5 + hv.y * 0.7)));\n" +
			"  crack *= rock * smoothstep(rockR * 0.15, rockR * 0.60, hd);\n" +
			"  float halo = exp(-(hd * hd) / 70.0);\n" +
			"  float hotCore = exp(-(hd * hd) / 9.0);\n" +
			"  // 尾随小陨石碎块（不规则发光碎屑，不再是大星形流星）\n" +
			"  float fragments = 0.0;\n" +
			"  for (int i = 0; i < 3; i++) {\n" +
			"    float fi = float(i);\n" +
			"    float pos = headPos - tailLen * (0.22 + 0.18 * fi);\n" +
			"    float lat = (fi - 1.0) * 3.0;\n" +
			"    vec2 fp = start + dir * pos + perp * lat;\n" +
			"    float fd = length(local - fp);\n" +
			"    float fr = 1.8 + 0.7 * fi;\n" +
			"    float chunk = 1.0 - smoothstep(fr * 0.55, fr, fd);\n" +
			"    float edge = smoothstep(fr * 0.55, fr * 0.95, fd)\n" +
			"               * (1.0 - smoothstep(fr * 0.95, fr * 1.15, fd));\n" +
			"    fragments += chunk * (0.55 - 0.10 * fi) + edge * 0.35;\n" +
			"  }\n" +
			"  // 尾焰火花/碎屑（像素点阵）\n" +
			"  vec2 gp = local * 0.14;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float sh = bzHash(gi + floor(tm * 22.0));\n" +
			"  float sparks = (1.0 - smoothstep(0.0, 0.24, length(gf))) * step(0.80, sh);\n" +
			"  sparks *= exp(-(v * v) / (width * width * 4.0)) * trail;\n" +
			"  // 起点闪光与终点预热\n" +
			"  float startFlash = exp(-(dot(rel, rel)) / 180.0) * (1.0 - smoothstep(0.0, 0.22, t));\n" +
			"  vec2 gv = local - target;\n" +
			"  float targetGlow = exp(-(dot(gv, gv)) / 120.0) * smoothstep(0.72, 1.0, t) * 0.40;\n" +
			"  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.90, 1.0, t));\n" +
			"  // 完全参考示例图的青绿色流星配色：深青外晕、薄荷绿尾焰、白热星头\n" +
			"  vec3 rockDark = vec3(0.025, 0.10, 0.085);\n" +
			"  vec3 base = vec3(0.06, 0.46, 0.38);\n" +
			"  vec3 light = vec3(0.36, 1.0, 0.80);\n" +
			"  vec3 bone = vec3(1.0, 1.0, 1.0);\n" +
			"  vec3 hot = vec3(0.72, 1.0, 0.90);\n" +
			"  vec3 col = rockDark * rock\n" +
			"      + base * (body * 0.70 + glow * 0.35 + halo * 0.30\n" +
			"      + fragments * 0.20 + targetGlow * 0.50);\n" +
			"  col += light * (flame * 0.65 + body * 0.35 + halo * 0.45 + rockEdge * 0.75\n" +
			"      + crack * 0.70 + fragments * 0.45 + sparks * 0.55 + startFlash * 0.45);\n" +
			"  col += bone * (hotCore * 0.85 + crack * 0.45 + rockEdge * 0.40 + flame * 0.15\n" +
			"      + fragments * 0.30);\n" +
			"  col += hot * (flame * 0.22 + hotCore * 0.20 + crack * 0.25);\n" +
			"  float alpha = clamp(rock * 0.95 + body * 0.70 + flame * 0.35 + glow * 0.25\n" +
			"      + halo * 0.45 + hotCore * 0.85 + crack * 0.55 + rockEdge * 0.55\n" +
			"      + fragments * 0.55 + sparks * 0.50 + startFlash * 0.35 + targetGlow * 0.25,\n" +
			"      0.0, 1.0) * fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.3 流星落地冲击：紫色/骨白爆闪 + 冲击波 + 放射火花 + 裂地 + 鬼火\n" +
			"vec4 bzMeteorImpact(vec2 q, float R, float t, float tm) {\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  vec3 base = vec3(0.06, 0.46, 0.38);\n" +
			"  vec3 light = vec3(0.38, 1.0, 0.82);\n" +
			"  vec3 bone = vec3(1.0, 1.0, 1.0);\n" +
			"  float wave = clamp(t / 0.65, 0.0, 1.0);\n" +
			"  float sr = R * (0.12 + 0.95 * wave);\n" +
			"  float shock = exp(-((r - sr) * (r - sr)) / 0.020)\n" +
			"              * (1.0 - smoothstep(0.60, 1.0, t));\n" +
			"  float shock2 = exp(-((r - sr * 0.55) * (r - sr * 0.55)) / 0.016)\n" +
			"               * (1.0 - smoothstep(0.60, 1.0, t)) * 0.60;\n" +
			"  float fd = (t - 0.04) / 0.09;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / 0.16) * flash;\n" +
			"  // 放射火星/裂地\n" +
			"  float spokes = 1.0 - smoothstep(0.0, 0.07, abs(sin(ang * 9.0 + 0.25 * sin(tm * 6.0))));\n" +
			"  spokes *= smoothstep(0.10, 0.28, r) * (1.0 - smoothstep(R * 0.85, R, r))\n" +
			"          * (1.0 - smoothstep(0.30, 0.90, t));\n" +
			"  // 星形冲击\n" +
			"  float star = (exp(-(q.y * q.y) / 0.024) + exp(-(q.x * q.x) / 0.024))\n" +
			"             * (1.0 - smoothstep(R * 0.80, R * 1.02, max(abs(q.x), abs(q.y))))\n" +
			"             * smoothstep(0.02, 0.18, t) * (1.0 - smoothstep(0.38, 0.85, t));\n" +
			"  // 鬼火微粒\n" +
			"  vec2 gp = q * 3.2;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float eh = bzHash(gi + floor(tm * 9.0));\n" +
			"  float ember = (1.0 - smoothstep(0.0, 0.16, length(gf))) * step(0.80, eh);\n" +
			"  ember *= smoothstep(0.10, 0.30, r) * (1.0 - smoothstep(R * 0.82, R, r));\n" +
			"  ember *= 0.5 + 0.5 * sin(tm * 12.0 + eh * 25.0);\n" +
			"  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.68, 1.0, t));\n" +
			"  vec3 col = base * (shock * 0.55 + shock2 * 0.40 + spokes * 0.55 + star * 0.45\n" +
			"      + core * 0.30 + ember * 0.30);\n" +
			"  col += light * (shock * 0.55 + shock2 * 0.35 + spokes * 0.50 + star * 0.40\n" +
			"      + ember * 0.40 + core * 0.85);\n" +
			"  col += bone * (core * 0.45 + star * 0.30);\n" +
			"  float alpha = clamp(shock * 0.75 + shock2 * 0.50 + spokes * 0.60 + star * 0.55\n" +
			"      + core * 0.95 + ember * 0.40, 0.0, 1.0) * fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.6-2.9：强魔裂空风格紫色空间裂隙（基于 bzRiftTear）\n" +
			"vec4 bzMixRift(vec4 a, vec4 b) {\n" +
			"  float sum = a.a + b.a;\n" +
			"  if (sum < 0.001) return vec4(0.0);\n" +
			"  return vec4((a.rgb * a.a + b.rgb * b.a) / sum, clamp(sum, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 四芒星闪光：沿 dir 的长芒 + 垂直方向的短芒（用于妖星头部 / 星源）\n" +
			"float bzStar4(vec2 p, vec2 dir, float longA, float shortA) {\n" +
			"  float u = abs(dot(p, dir));\n" +
			"  float v = abs(dot(p, vec2(-dir.y, dir.x)));\n" +
			"  return exp(-sqrt(u / max(longA, 0.001)) * 1.35 - sqrt(v / max(shortA, 0.001)) * 1.35);\n" +
			"}\n" +
			"\n" +
			"// 2.6 上行妖星：150° 扇形 5 颗带紫色星轨的妖星（白热四芒星头 + 尾迹 + 星尘）\n" +
			"vec4 bzStarVolley(vec2 q, float len, float spread, float count, float aim, float t, float tm) {\n" +
			"  vec4 acc = vec4(0.0);\n" +
			"  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.72, 1.0, t));\n" +
			"  for (int i = 0; i < 5; i++) {\n" +
			"    float fi = float(i);\n" +
			"    if (fi < count) {\n" +
			"      // 每条星轨的实际长度：前 4 条在 uRayLens，第 5 条在 uParams.z；缺省回退 len\n" +
			"      float rl = len;\n" +
			"      if (i == 0) rl = uRayLens.x;\n" +
			"      if (i == 1) rl = uRayLens.y;\n" +
			"      if (i == 2) rl = uRayLens.z;\n" +
			"      if (i == 3) rl = uRayLens.w;\n" +
			"      if (i == 4) rl = uParams.z;\n" +
			"      if (rl < 0.6) rl = max(len, 0.6);\n" +
			"      float head = rl * smoothstep(0.0, 0.72, t);\n" +
			"      float a = aim - spread * 0.5 + spread * fi / max(count - 1.0, 1.0);\n" +
			"      vec2 dir = vec2(cos(a), sin(a));\n" +
			"      float along = dot(q, dir);\n" +
			"      float across = dot(q, vec2(-dir.y, dir.x));\n" +
			"      if (along > 0.05 && along < rl + 0.4) {\n" +
			"        float hd = along - head;\n" +
			"        float tailLen = rl * 0.75;\n" +
			"        float tail = smoothstep(-tailLen, -0.20, hd) * (1.0 - smoothstep(-0.05, 0.35, hd));\n" +
			"        float width = mix(0.10, 0.30, smoothstep(-tailLen, 0.0, hd));\n" +
			"        float beam = exp(-(across * across) / (width * width)) * tail;\n" +
			"        float star = bzStar4(vec2(hd, across), vec2(1.0, 0.0), 0.62, 0.34);\n" +
			"        float ray = exp(-(across * across) / 0.0025)\n" +
			"                  * smoothstep(0.05, 0.35, along)\n" +
			"                  * (1.0 - smoothstep(rl - 0.3, rl + 0.2, along));\n" +
			"        float dust = step(0.82, bzHash(vec2(floor(along * 5.0 + fi * 3.0),\n" +
			"                        floor(across * 12.0 + tm * 6.0 + fi))))\n" +
			"                   * exp(-(across * across) / (width * width * 3.0));\n" +
			"        float a0 = clamp((beam * 0.65 + star * 0.95 + ray * 0.30 + dust * 0.35) * fade,\n" +
			"                        0.0, 1.0);\n" +
			"        vec3 c0 = uColors.rgb * (beam * 0.55 + ray * 0.45 + dust * 0.25)\n" +
			"                + uColors2.rgb * (beam * 0.35 + star * 0.75 + dust * 0.45 + ray * 0.15)\n" +
			"                + vec3(1.0) * (star * 0.45);\n" +
			"        acc = bzMixRift(acc, vec4(c0, a0));\n" +
			"      }\n" +
			"    }\n" +
			"  }\n" +
			"  // Boss 脚下的妖星源\n" +
			"  float rr = length(q);\n" +
			"  float originFade = (1.0 - smoothstep(0.35, 0.95, t)) * fade;\n" +
			"  float originStar = bzStar4(q, vec2(0.0, 1.0), 1.0, 0.55);\n" +
			"  float originCore = exp(-(rr * rr) / 0.12) * originFade;\n" +
			"  vec3 originCol = mix(uColors.rgb, uColors2.rgb, 0.5) * originStar\n" +
			"                 + vec3(1.0) * originCore;\n" +
			"  float originA = clamp(originStar * 0.55 * originFade + originCore * 0.90, 0.0, 1.0);\n" +
			"  acc = bzMixRift(acc, vec4(originCol, originA));\n" +
			"  return acc;\n" +
			"}\n" +
			"\n" +
			"// 2.7 祸不单行：连续三次错位落下的 3x3 方形灾厄 + 中心十字震爆\n" +
			"vec4 bzAftershock(vec2 q, float R, float t, float tm) {\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);\n" +
			"  vec4 acc = vec4(0.0);\n" +
			"  for (int i = 0; i < 3; i++) {\n" +
			"    float fi = float(i);\n" +
			"    float tt = clamp((t - fi * 0.13) / 0.56, 0.0, 1.0);\n" +
			"    if (t > fi * 0.13 && tt < 1.0) {\n" +
			"      float rad = mix(0.50, 1.10, tt);\n" +
			"      float edge = exp(-((rn - rad) * (rn - rad)) / 0.020)\n" +
			"                  * (1.0 - smoothstep(0.55, 1.0, tt));\n" +
			"      float ticks = edge * step(0.52, fract(ang * (14.0 + fi * 5.0) + tm * 2.4 + fi * 0.7));\n" +
			"      float fd = (tt - 0.07) / 0.12;\n" +
			"      float flash = exp(-fd * fd);\n" +
			"      float core = exp(-(r * r) / (0.20 + fi * 0.04)) * flash;\n" +
			"      float armW = 0.045 + 0.015 * fi;\n" +
			"      float cross = (exp(-(q.y * q.y) / (armW * armW)) + exp(-(q.x * q.x) / (armW * armW)))\n" +
			"                  * (1.0 - smoothstep(R * 0.75, R * 1.05, max(abs(q.x), abs(q.y))))\n" +
			"                  * (1.0 - smoothstep(0.35, 0.9, tt));\n" +
			"      float a0 = clamp((edge * 0.85 + ticks * 0.40 + cross * 0.45 + core * 0.85)\n" +
			"                  * (1.0 - smoothstep(0.6, 1.0, tt)), 0.0, 1.0);\n" +
			"      vec3 c0 = uColors.rgb * (edge * 0.60 + ticks * 0.35 + cross * 0.30)\n" +
			"              + uColors2.rgb * (edge * 0.35 + ticks * 0.45 + cross * 0.55 + core * 0.85)\n" +
			"              + vec3(1.0) * (core * 0.35);\n" +
			"      acc = bzMixRift(acc, vec4(c0, a0));\n" +
			"    }\n" +
			"  }\n" +
			"  return acc;\n" +
			"}\n" +
			"\n" +
			"// 2.8 最终审判：5x5 大范围四向空间裂隙 + 方形符文边界 + 冲击波\n" +
			"// 2.8 最终审判：紫色审判之剑自上而下落进 5x5 法阵，符文边界与冲击波环绕\n" +
			"vec4 bzFinalJudgment(vec2 q, float R, float t, float tm) {\n" +
			"  float fall = smoothstep(0.0, 0.34, t);\n" +
			"  float y = q.y - mix(-R * 0.95, 0.0, fall);\n" +
			"  float bx = abs(q.x);\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.68, 1.0, t));\n" +
			"  // 审判之剑剑身（下端收尖）\n" +
			"  float bladeHalf = R * 0.15 * (1.0 - smoothstep(R * 0.20, R * 0.92, y));\n" +
			"  float bladeMask = smoothstep(-R * 0.95, -R * 0.72, y)\n" +
			"                  * (1.0 - smoothstep(R * 0.82, R * 1.0, y));\n" +
			"  float blade = (1.0 - smoothstep(bladeHalf * 0.70, bladeHalf, bx)) * bladeMask;\n" +
			"  float bladeCore = (1.0 - smoothstep(bladeHalf * 0.10, bladeHalf * 0.45, bx)) * bladeMask;\n" +
			"  // 护手与剑柄\n" +
			"  float gy = y + R * 0.55;\n" +
			"  float guardW = R * 0.62;\n" +
			"  float guard = (1.0 - smoothstep(R * 0.045, R * 0.10, abs(gy)))\n" +
			"              * (1.0 - smoothstep(guardW * 0.72, guardW, bx));\n" +
			"  float hilt = (1.0 - smoothstep(R * 0.045, R * 0.075, bx))\n" +
			"             * smoothstep(-R * 1.05, -R * 0.90, y)\n" +
			"             * (1.0 - smoothstep(-R * 0.62, -R * 0.50, y));\n" +
			"  float aura = (1.0 - smoothstep(0.0, R * 0.38, bx)) * bladeMask * 0.35;\n" +
			"  // 5x5 审判法阵边界 + 旋转符文\n" +
			"  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);\n" +
			"  float edge = exp(-((rn - 1.0) * (rn - 1.0)) / 0.014);\n" +
			"  float ticks = edge * step(0.55, fract(ang * 16.0 - tm * 2.8));\n" +
			"  float ringR = R * 0.82;\n" +
			"  float ring = exp(-((r - ringR) * (r - ringR)) / 0.025);\n" +
			"  float rune = ring * step(0.50, fract(ang * 20.0 + tm * 2.4));\n" +
			"  // 落剑冲击波\n" +
			"  float wave = clamp(t / 0.65, 0.0, 1.0);\n" +
			"  float sr = R * (0.12 + 0.94 * wave);\n" +
			"  float shock = exp(-((r - sr) * (r - sr)) / 0.030)\n" +
			"              * (1.0 - smoothstep(0.58, 1.0, t)) * 0.60;\n" +
			"  float fd = (t - 0.05) / 0.10;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / 0.28) * flash;\n" +
			"  vec3 deep = vec3(0.015, 0.0, 0.05);\n" +
			"  vec3 col = deep * blade * 0.85\n" +
			"           + uColors.rgb * (blade * 0.35 + aura * 0.45 + guard * 0.55 + hilt * 0.45\n" +
			"               + edge * 0.35 + ring * 0.30 + shock * 0.35 + rune * 0.25)\n" +
			"           + uColors2.rgb * (bladeCore * 0.95 + guard * 0.35 + hilt * 0.30\n" +
			"               + ticks * 0.45 + rune * 0.40 + shock * 0.35 + core * 0.85)\n" +
			"           + vec3(1.0) * (bladeCore * 0.45 + core * 0.40);\n" +
			"  float alpha = clamp(blade * 0.95 + aura * 0.40 + guard * 0.75 + hilt * 0.65\n" +
			"      + edge * 0.55 + ticks * 0.35 + ring * 0.30 + rune * 0.35 + shock * 0.50\n" +
			"      + core * 0.85, 0.0, 1.0) * fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.8 最终审判锁定打击：半径 2 的紫色审判刀光（十字 / X 形斩击）\n" +
			"vec4 bzFinalStrike(vec2 q, float R, float isX, float t, float tm) {\n" +
			"  vec2 a = q;\n" +
			"  if (isX > 0.5) {\n" +
			"    a = vec2(q.x + q.y, q.x - q.y) * 0.70710678;\n" +
			"  }\n" +
			"  float u = abs(a.x);\n" +
			"  float v = abs(a.y);\n" +
			"  float w = R * 0.11;\n" +
			"  float armH = exp(-(v * v) / (w * w))\n" +
			"             * (1.0 - smoothstep(R * 0.78, R * 1.03, u))\n" +
			"             * smoothstep(0.0, 0.25, u);\n" +
			"  float armV = exp(-(u * u) / (w * w))\n" +
			"             * (1.0 - smoothstep(R * 0.78, R * 1.03, v))\n" +
			"             * smoothstep(0.0, 0.25, v);\n" +
			"  float blade = max(armH, armV);\n" +
			"  float wc = R * 0.035;\n" +
			"  float coreH = exp(-(v * v) / (wc * wc)) * (1.0 - smoothstep(R * 0.72, R * 1.0, u));\n" +
			"  float coreV = exp(-(u * u) / (wc * wc)) * (1.0 - smoothstep(R * 0.72, R * 1.0, v));\n" +
			"  float bladeCore = max(coreH, coreV);\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float ring = exp(-((r - R * 0.85) * (r - R * 0.85)) / 0.020);\n" +
			"  float rune = ring * step(0.52, fract(ang * 18.0 - tm * 2.6));\n" +
			"  float wave = clamp(t / 0.60, 0.0, 1.0);\n" +
			"  float sr = R * (0.15 + 0.92 * wave);\n" +
			"  float shock = exp(-((r - sr) * (r - sr)) / 0.020)\n" +
			"              * (1.0 - smoothstep(0.55, 1.0, t));\n" +
			"  float fd = (t - 0.05) / 0.10;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float center = exp(-(r * r) / 0.14) * flash;\n" +
			"  float fade = smoothstep(0.0, 0.04, t) * (1.0 - smoothstep(0.62, 1.0, t));\n" +
			"  vec3 col = uColors.rgb * (blade * 0.55 + ring * 0.25 + shock * 0.35)\n" +
			"           + uColors2.rgb * (blade * 0.45 + bladeCore * 0.85 + rune * 0.35\n" +
			"               + shock * 0.35 + center * 0.80)\n" +
			"           + vec3(1.0) * (bladeCore * 0.55 + center * 0.40);\n" +
			"  float alpha = clamp(blade * 0.85 + bladeCore * 0.75 + ring * 0.30 + rune * 0.30\n" +
			"      + shock * 0.45 + center * 0.80, 0.0, 1.0) * fade;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.9 末日：紫色蚀日（黑日 + 日冕）+ 从天而降的末日光柱 + 冲击波 + 裂地\n" +
			"vec4 bzDoomsday(vec2 q, float hx, float hy, float t, float tm) {\n" +
			"  hx = max(hx, 0.5);\n" +
			"  hy = max(hy, 0.5);\n" +
			"  float nx = q.x / hx;\n" +
			"  float ny = q.y / hy;\n" +
			"  float rn = max(abs(nx), abs(ny));\n" +
			"  float inside = 1.0 - smoothstep(0.94, 1.01, rn);\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float R = min(hx, hy);\n" +
			"  // 紫蚀黑日\n" +
			"  float er = r / max(R * 0.58, 0.001);\n" +
			"  float blackSun = (1.0 - smoothstep(0.32, 0.62, er)) * inside;\n" +
			"  float eclipse = exp(-((er - 1.0) * (er - 1.0)) / 0.045) * inside;\n" +
			"  float coronaA = 0.5 + 0.5 * sin(ang * 9.0 + tm * 4.0);\n" +
			"  float corona = coronaA * coronaA * coronaA\n" +
			"               * exp(-((er - 1.18) * (er - 1.18)) / 0.22) * inside;\n" +
			"  // 三根末日光柱从上方落下\n" +
			"  float pillars = 0.0;\n" +
			"  for (int i = 0; i < 3; i++) {\n" +
			"    float fi = float(i);\n" +
			"    float xoff = (fi - 1.0) * hx * 0.58;\n" +
			"    float w = hx * (0.085 + 0.025 * fi);\n" +
			"    float fall = fract(t * 0.75 + fi * 0.23);\n" +
			"    float beam = exp(-((q.x - xoff) * (q.x - xoff)) / (w * w))\n" +
			"               * smoothstep(-hy, -hy * 0.35, q.y)\n" +
			"               * (1.0 - smoothstep(hy * 0.15, hy * 0.75, q.y));\n" +
			"    pillars += beam * (0.55 + 0.45 * fall);\n" +
			"  }\n" +
			"  pillars *= inside;\n" +
			"  // 末日冲击波\n" +
			"  float wave = clamp(t / 0.65, 0.0, 1.0);\n" +
			"  float sr = 0.12 + 0.95 * wave;\n" +
			"  float rr = length(vec2(nx, ny));\n" +
			"  float shock = exp(-((rr - sr) * (rr - sr)) / 0.025)\n" +
			"              * (1.0 - smoothstep(0.55, 1.0, t)) * 0.55;\n" +
			"  // 裂地\n" +
			"  float crack = 1.0 - smoothstep(0.0, 0.075,\n" +
			"      abs(sin(ang * 8.0 + 0.35 * sin(ang * 17.0 + tm * 2.5))));\n" +
			"  crack *= smoothstep(0.18, 0.42, r) * (1.0 - smoothstep(R * 0.75, R * 1.05, r))\n" +
			"         * (1.0 - smoothstep(0.38, 0.92, t)) * inside;\n" +
			"  float fd = (t - 0.05) / 0.10;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / (0.40 * R * R)) * flash;\n" +
			"  float fade = smoothstep(0.0, 0.05, t) * (1.0 - smoothstep(0.68, 1.0, t));\n" +
			"  vec3 deep = vec3(0.015, 0.0, 0.05);\n" +
			"  vec3 col = deep * blackSun * 0.90\n" +
			"           + uColors.rgb * (blackSun * 0.25 + eclipse * 0.65 + corona * 0.80\n" +
			"               + pillars * 0.55 + shock * 0.35 + crack * 0.35)\n" +
			"           + uColors2.rgb * (eclipse * 0.45 + corona * 0.55 + pillars * 0.65\n" +
			"               + shock * 0.40 + crack * 0.30 + core * 0.85);\n" +
			"  float alpha = clamp(blackSun * 0.85 + eclipse * 0.75 + corona * 0.60\n" +
			"      + pillars * 0.65 + shock * 0.45 + crack * 0.45 + core * 0.85,\n" +
			"      0.0, 1.0) * fade * inside;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 2.9 末日蓄力：原地死灵符环 + 向心魂流 + 上升魂柱\n" +
			"vec4 bzDoomsdayCharge(vec2 q, float R, float t, float tm) {\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float ringR = R * 0.72;\n" +
			"  float ring = exp(-((r - ringR) * (r - ringR)) / 0.015);\n" +
			"  float rune = ring * step(0.55, fract(ang * 16.0 + tm * 3.0));\n" +
			"  float pillar = exp(-(q.x * q.x) / 0.05)\n" +
			"      * smoothstep(-R, -R * 0.20, q.y)\n" +
			"      * (1.0 - smoothstep(-0.05, 0.35, q.y));\n" +
			"  float stream = max(0.0, 0.5 + 0.5 * sin(ang * 8.0 + r * 5.0 + tm * 4.0));\n" +
			"  stream = stream * stream * stream\n" +
			"      * smoothstep(0.10, 0.25, r) * (1.0 - smoothstep(R * 0.60, R * 0.95, r));\n" +
			"  float core = exp(-(r * r) / 0.10) * (0.5 + 0.5 * sin(tm * 8.0));\n" +
			"  float fade = smoothstep(0.0, 0.08, t) * (1.0 - smoothstep(0.85, 1.0, t));\n" +
			"  vec3 col = uColors.rgb * (ring * 0.50 + stream * 0.60 + pillar * 0.40 + core * 0.30)\n" +
			"      + uColors2.rgb * (rune * 0.50 + stream * 0.35 + pillar * 0.35 + core * 0.80);\n" +
			"  float alpha = clamp(ring * 0.55 + rune * 0.45 + stream * 0.55 + pillar * 0.40\n" +
			"      + core * 0.80, 0.0, 1.0) * fade;\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 3.0 临终礼物：全屏紫红危险预警 + 安全点绿色光印 + 5 回合倒计时点\n" +
			"vec4 bzLastGiftWarning(vec2 local, vec2 size, vec2 safePos, float safeR, float turns, float t, float tm) {\n" +
			"  vec2 c = local - size * 0.5;\n" +
			"  vec2 n = c / max(size.y, 1.0);\n" +
			"  float edge = max(abs(n.x), abs(n.y)) * 2.0;\n" +
			"  float pulse = 0.5 + 0.5 * sin(tm * 3.2);\n" +
			"  float danger = smoothstep(0.32, 1.05, edge) * (0.22 + 0.10 * pulse);\n" +
			"  float scan = 0.5 + 0.5 * sin(local.y * 0.11 + tm * 5.0);\n" +
			"  danger += smoothstep(0.55, 1.05, edge) * 0.05 * scan;\n" +
			"  float sd = length(local - safePos);\n" +
			"  safeR = max(safeR, 6.0);\n" +
			"  float safeIn = 1.0 - smoothstep(safeR * 0.55, safeR * 0.95, sd);\n" +
			"  float ring = exp(-((sd - safeR * 0.70) * (sd - safeR * 0.70)) / (safeR * safeR * 0.020));\n" +
			"  float core = exp(-(sd * sd) / (safeR * safeR * 0.18));\n" +
			"  float tick = step(0.55, fract(atan(local.y - safePos.y, local.x - safePos.x) * 8.0 + tm * 2.0));\n" +
			"  float safeRing = ring * (0.65 + 0.35 * tick);\n" +
			"  float safeAlpha = clamp(safeRing * 0.90 + core * 0.45, 0.0, 1.0);\n" +
			"  vec3 dangerCol = mix(vec3(0.22, 0.02, 0.20), vec3(0.48, 0.10, 0.56), pulse);\n" +
			"  vec3 safeCol = mix(vec3(0.35, 1.0, 0.60), vec3(0.92, 1.0, 0.95), ring);\n" +
			"  float dAlpha = danger * (1.0 - safeIn * 0.85);\n" +
			"  float sAlpha = safeAlpha;\n" +
			"  vec3 col = dangerCol * dAlpha + safeCol * sAlpha;\n" +
			"  float alpha = clamp(dAlpha + sAlpha, 0.0, 1.0);\n" +
			"  if (alpha < 0.003) return vec4(0.0);\n" +
			"  col /= max(alpha, 0.001);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), alpha);\n" +
			"}\n" +
			"\n" +
			"// 3.0 临终礼物结算：9x9 紫红死亡波 + 安全点绿色屏障\n" +
			"vec4 bzLastGiftBlast(vec2 q, float R, float sx, float sy, float t, float tm) {\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"  float rn = max(abs(q.x), abs(q.y)) / max(R, 0.001);\n" +
			"  float inside = 1.0 - smoothstep(0.96, 1.04, rn);\n" +
			"  float wave = clamp(t / 0.65, 0.0, 1.0);\n" +
			"  float sr = R * (0.10 + 0.92 * wave);\n" +
			"  float shock = exp(-((r - sr) * (r - sr)) / 0.06)\n" +
			"              * (1.0 - smoothstep(0.55, 1.0, t));\n" +
			"  float shock2 = exp(-((r - sr * 0.62) * (r - sr * 0.62)) / 0.04)\n" +
			"               * (1.0 - smoothstep(0.55, 1.0, t)) * 0.55;\n" +
			"  float fd = (t - 0.05) / 0.10;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float core = exp(-(r * r) / 0.60) * flash;\n" +
			"  float deathWave = smoothstep(0.0, 0.5, wave)\n" +
			"                  * (1.0 - smoothstep(0.60, 1.0, t)) * inside * 0.18;\n" +
			"  float ring = exp(-((r - R * 0.78) * (r - R * 0.78)) / 0.04)\n" +
			"             * (1.0 - smoothstep(0.60, 1.0, t));\n" +
			"  float ticks = ring * step(0.55, fract(ang * 18.0 + tm * 2.0));\n" +
			"  // 安全点屏障\n" +
			"  vec2 s = q - vec2(sx, sy);\n" +
			"  float sd = length(s);\n" +
			"  float ward = exp(-((sd - 0.62) * (sd - 0.62)) / 0.04);\n" +
			"  float wardCore = exp(-(sd * sd) / 0.24);\n" +
			"  float wardTick = ward * step(0.50, fract(atan(s.y, s.x) * 8.0 - tm * 2.5));\n" +
			"  float safeMask = 1.0 - smoothstep(0.55, 0.95, sd);\n" +
			"  vec3 dangerCol = mix(vec3(0.35, 0.05, 0.30), vec3(0.55, 0.12, 0.75),\n" +
			"                       0.5 + 0.5 * sin(tm * 5.0));\n" +
			"  vec3 safeCol = mix(vec3(0.30, 1.0, 0.60), vec3(0.95, 1.0, 0.95), ward);\n" +
			"  float dAlpha = clamp(shock * 0.70 + shock2 * 0.45 + core * 0.75\n" +
			"      + deathWave + ticks * 0.35, 0.0, 1.0) * (1.0 - safeMask * 0.80);\n" +
			"  float sAlpha = clamp(ward * 0.90 + wardCore * 0.35 + wardTick * 0.35, 0.0, 1.0);\n" +
			"  vec3 col = dangerCol * dAlpha + vec3(1.0) * core * 0.20 + safeCol * sAlpha;\n" +
			"  float alpha = clamp(dAlpha + sAlpha + core * 0.15, 0.0, 1.0);\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  col /= max(alpha, 0.001);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), alpha);\n" +
			"}\n" +
			"\n" +
			"// 3.0 临终礼物：全屏终结冲击（不白屏、不闪屏；紫黑暗角 + 冲击波 + 符文 + 安全点绿盾）\n" +
			"vec4 bzLastGiftBlastScreen(vec2 local, vec2 size, vec2 center, vec2 safePos, float safeR, float t, float tm) {\n" +
			"  vec2 c = local - center;\n" +
			"  float r = length(c);\n" +
			"  float maxR = length(size) * 0.65;\n" +
			"  vec2 n = (local - size * 0.5) / max(size.y, 1.0);\n" +
			"  float edge = max(abs(n.x), abs(n.y)) * 2.0;\n" +
			"  float wave = clamp(t, 0.0, 1.0);\n" +
			"  float sr = maxR * (0.05 + 0.95 * wave);\n" +
			"  float ring = exp(-((r - sr) * (r - sr)) / (maxR * maxR * 0.008))\n" +
			"             * (1.0 - smoothstep(0.60, 1.0, t));\n" +
			"  float ring2 = exp(-((r - sr * 0.62) * (r - sr * 0.62)) / (maxR * maxR * 0.005))\n" +
			"              * (1.0 - smoothstep(0.60, 1.0, t)) * 0.55;\n" +
			"  float glow = exp(-(r * r) / (maxR * maxR * 0.18))\n" +
			"              * (1.0 - smoothstep(0.55, 1.0, t)) * 0.65;\n" +
			"  float vignette = smoothstep(0.30, 1.05, edge) * (0.30 + 0.14 * sin(tm * 5.0));\n" +
			"  float ang = atan(c.y, c.x);\n" +
			"  float runes = smoothstep(0.55, 1.0, sin(ang * 12.0 + r * 0.08 + tm * 3.0) * 0.5 + 0.5)\n" +
			"              * exp(-(r * r) / (maxR * maxR * 0.25))\n" +
			"              * (1.0 - smoothstep(0.60, 1.0, t)) * 0.25;\n" +
			"  // 安全点绿色屏障\n" +
			"  vec2 s = local - safePos;\n" +
			"  float sd = length(s);\n" +
			"  safeR = max(safeR, 6.0);\n" +
			"  float safeMask = 1.0 - smoothstep(safeR * 0.55, safeR * 0.95, sd);\n" +
			"  float ward = exp(-((sd - safeR * 0.70) * (sd - safeR * 0.70)) / (safeR * safeR * 0.020));\n" +
			"  float wardCore = exp(-(sd * sd) / (safeR * safeR * 0.18));\n" +
			"  float wardTick = ward * step(0.50, fract(atan(s.y, s.x) * 8.0 + tm * 2.0));\n" +
			"  vec3 dangerCol = mix(vec3(0.28, 0.03, 0.24), vec3(0.55, 0.12, 0.78),\n" +
			"                       0.5 + 0.5 * sin(tm * 5.0));\n" +
			"  vec3 safeCol = mix(vec3(0.30, 1.0, 0.60), vec3(0.95, 1.0, 0.95), ward);\n" +
			"  float dAlpha = clamp(ring * 0.80 + ring2 * 0.50 + glow * 0.55 + vignette + runes,\n" +
			"      0.0, 1.0) * (1.0 - safeMask * 0.80) * (1.0 - smoothstep(0.78, 1.0, t));\n" +
			"  float sAlpha = clamp(ward * 0.90 + wardCore * 0.35 + wardTick * 0.35, 0.0, 1.0);\n" +
			"  float coreA = exp(-(r * r) / (maxR * maxR * 0.02))\n" +
			"              * (1.0 - smoothstep(0.20, 0.70, t)) * 0.50;\n" +
			"  vec3 col = dangerCol * dAlpha + vec3(0.55, 0.20, 0.80) * coreA + safeCol * sAlpha;\n" +
			"  float alpha = clamp(dAlpha + sAlpha + coreA * 0.40, 0.0, 1.0);\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  col /= max(alpha, 0.001);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), alpha);\n" +
			"}\n" +
			"\n" +
			"// 3.0 临终礼物：与地图融为一体的半透明全地图时钟（紫黑暗色背景、仅 5 个倒计时点）\n" +
			"vec4 bzLastGiftClock(vec2 local, vec2 size, float turns, float tm) {\n" +
			"  vec2 c = local - size * 0.5;\n" +
			"  float r = length(c);\n" +
			"  float R = min(size.x, size.y) * 0.40;\n" +
			"  float ang = atan(c.y, c.x);\n" +
			"  float ring = exp(-((r - R) * (r - R)) / (R * R * 0.0018));\n" +
			"  float inner = exp(-((r - R * 0.86) * (r - R * 0.86)) / (R * R * 0.0012)) * 0.50;\n" +
			"  // 只有 5 个倒计时点；随剩余回合变暗\n" +
			"  float dots = 0.0;\n" +
			"  for (int i = 0; i < 5; i++) {\n" +
			"    float fi = float(i);\n" +
			"    float a = -1.5707963 + fi * 1.25663706;\n" +
			"    vec2 dp = vec2(cos(a), sin(a)) * R * 0.72;\n" +
			"    float d = length(c - dp);\n" +
			"    float lit = (fi < turns - 0.5) ? 1.0 : 0.20;\n" +
			"    dots += exp(-(d * d) / (R * R * 0.0030)) * lit;\n" +
			"  }\n" +
			"  // 半透明表针（不是点，仅线条）\n" +
			"  float handA = -1.5707963 + turns * 1.25663706;\n" +
			"  vec2 hd = vec2(cos(handA), sin(handA));\n" +
			"  float along = dot(c, hd);\n" +
			"  float across = abs(dot(c, vec2(-hd.y, hd.x)));\n" +
			"  float hand = exp(-(across * across) / (R * R * 0.0006))\n" +
			"             * smoothstep(R * 0.05, R * 0.25, along)\n" +
			"             * (1.0 - smoothstep(R * 0.55, R * 0.62, along));\n" +
			"  float handA2 = -1.5707963 + turns * 0.6283185;\n" +
			"  vec2 hd2 = vec2(cos(handA2), sin(handA2));\n" +
			"  float along2 = dot(c, hd2);\n" +
			"  float across2 = abs(dot(c, vec2(-hd2.y, hd2.x)));\n" +
			"  float hand2 = exp(-(across2 * across2) / (R * R * 0.0007))\n" +
			"              * smoothstep(R * 0.04, R * 0.20, along2)\n" +
			"              * (1.0 - smoothstep(R * 0.34, R * 0.40, along2));\n" +
			"  // 像地图背景一样的暗紫色半透明表盘\n" +
			"  float face = (1.0 - smoothstep(R * 0.90, R, r)) * 0.16;\n" +
			"  float rune = ring * step(0.55, fract(ang * 20.0 + tm * 0.6)) * 0.35;\n" +
			"  vec3 mapDark = vec3(0.050, 0.030, 0.100);\n" +
			"  vec3 mapPurple = vec3(0.30, 0.19, 0.46);\n" +
			"  vec3 mapLight = vec3(0.58, 0.43, 0.82);\n" +
			"  vec3 col = mapDark * face\n" +
			"           + mapPurple * (ring * 0.55 + inner * 0.30 + rune * 0.30\n" +
			"               + hand * 0.45 + hand2 * 0.32)\n" +
			"           + mapLight * (dots * 0.55);\n" +
			"  float alpha = clamp(face * 0.55 + ring * 0.30 + inner * 0.18 + rune * 0.18\n" +
			"      + dots * 0.38 + hand * 0.22 + hand2 * 0.16, 0.0, 1.0) * 0.62;\n" +
			"  if (alpha < 0.004) return vec4(0.0);\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  float tm = uTime;\n" +
			"  float t = clamp(uProgress, 0.0, 1.0);\n" +
			"  vec2 q = (local - uSize * 0.5) / max(uCell, 1.0);\n" +
			"  float rE = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"\n" +
			"  if (uMode > 23.5) {\n" +
			"    // 3.0 全地图半透明时钟\n" +
			"    return bzLastGiftClock(local, uSize, uParams.x, t);\n" +
			"  }\n" +
			"  if (uMode > 22.5) {\n" +
			"    // 3.0 临终礼物全屏终结冲击\n" +
			"    return bzLastGiftBlastScreen(local, uSize, vec2(uParams.x, uParams.y),\n" +
			"        vec2(uParams.z, uParams.w), uAim, t, tm);\n" +
			"  }\n" +
			"  if (uMode > 21.5) {\n" +
			"    // 3.0 临终礼物：9x9 死亡波 + 安全点屏障\n" +
			"    return bzLastGiftBlast(q, max(uParams.x, 1.0), uParams.y, uParams.z, t, tm);\n" +
			"  }\n" +
			"  if (uMode > 20.5) {\n" +
			"    // 3.0 临终礼物：全屏预警 + 安全点\n" +
			"    return bzLastGiftWarning(local, uSize, vec2(uParams.x, uParams.y),\n" +
			"        uParams.z, uParams.w, t, tm);\n" +
			"  }\n" +
			"  if (uMode > 19.5) {\n" +
			"    // 2.9 末日蓄力\n" +
			"    return bzDoomsdayCharge(q, max(uParams.x, 0.8), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 18.5) {\n" +
			"    // 2.9 末日范围裂隙风暴\n" +
			"    return bzDoomsday(q, max(uParams.x, 0.5), max(uParams.y, 0.5), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 17.5) {\n" +
			"    // 2.8 最终审判锁定十字/X 打击\n" +
			"    return bzFinalStrike(q, max(uParams.x, 0.5), uParams.y, t, tm);\n" +
			"  }\n" +
			"  if (uMode > 16.5) {\n" +
			"    // 2.8 最终审判 5x5 大裂隙\n" +
			"    return bzFinalJudgment(q, max(uParams.x, 0.5), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 15.5) {\n" +
			"    // 2.7 祸不单行 3x3 十字裂隙\n" +
			"    return bzAftershock(q, max(uParams.x, 0.5), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 14.5) {\n" +
			"    // 2.6 上行妖星 5 条裂隙射线\n" +
			"    return bzStarVolley(q, max(uParams.x, 0.5), uParams.y, uParams.w, uAim, t, tm);\n" +
			"  }\n" +
			"  if (uMode > 13.5) {\n" +
			"    // 2.3 流星落地冲击\n" +
			"    return bzMeteorImpact(q, max(uParams.x, 0.8), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 12.5) {\n" +
			"    // 2.3 流星下落（屏幕空间，从左上角到目标点）\n" +
			"    return bzMeteorFall(local, uSize, vec2(uParams.x, uParams.y), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 11.5) {\n" +
			"    // 2.2 气爆斩：3x5 矩形区域交叉气刃 + 冲击波\n" +
			"    return bzQiBurst(q, max(uParams.x, 1.0), max(uParams.y, 1.0), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 10.5) {\n" +
			"    // 2.1 巡视：四象限轮巡闪现（消散/出现）\n" +
			"    return bzPatrolWarp(q, uParams.y, max(uParams.x, 1.0), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 9.5) {\n" +
			"    // 2.0 劲爆开头杀：5x5 范围震荡专用大阵（方形边界 + 冲击波 + 裂地 + 亡魂）\n" +
			"    return bzIntroSlam(q, max(uParams.x, 2.0), t, tm);\n" +
			"  }\n" +
			"  if (uMode > 8.5) {\n" +
			"    // 1.2 十方斩：强魔裂空风格紫色空间撕裂十字（横/竖两道裂缝）\n" +
			"    vec2 pqR = floor(local - uSize * 0.5) / max(uCell, 1.0);\n" +
			"    float armHalf = max(uParams.x, 0.5);\n" +
			"    vec4 hR = bzRiftTear(pqR.x, pqR.y, armHalf, uAim + 1.7, t, tm);\n" +
			"    vec4 vR = bzRiftTear(pqR.y, pqR.x, armHalf, uAim + 4.3, t, tm);\n" +
			"    float aR = max(hR.a, vR.a);\n" +
			"    if (aR < 0.01) return vec4(0.0);\n" +
			"    vec3 colR = (hR.rgb * hR.a + vR.rgb * vR.a) / max(hR.a + vR.a, 0.001);\n" +
			"    return vec4(clamp(colR, 0.0, 1.0), clamp(aR, 0.0, 1.0));\n" +
			"  }\n" +
			"  if (uMode > 7.5) {\n" +
			"    // 命中处短促紫色斩击弧光（Roger SwordSlashFx 风格）\n" +
			"    vec2 pq0 = (floor(q * uCell) + 0.5) / uCell;\n" +
			"    return bzSlashImpact(pq0, uAim, t);\n" +
			"  }\n" +
			"  if (uMode > 6.5) {\n" +
			"    // 1.4 剑气：3 道像素对齐的紫色弧形光刃，沿预警格的实际角度/长度\n" +
			"    // 像素对齐（1px 中心）与 Roger 的 SwordFxShader.swordPixel 一致\n" +
			"    vec2 pq = (floor(q * uCell) + 0.5) / uCell;\n" +
			"    vec4 q0 = bzQiSlash(pq, uRays.x, uRayLens.x, t);\n" +
			"    vec4 q1 = bzQiSlash(pq, uRays.y, uRayLens.y, t);\n" +
			"    vec4 q2 = bzQiSlash(pq, uRays.z, uRayLens.z, t);\n" +
			"    vec4 q3 = bzQiSlash(pq, uRays.w, uRayLens.w, t);\n" +
			"    float a = max(max(q0.a, q1.a), max(q2.a, q3.a));\n" +
			"    if (a < 0.01) return vec4(0.0);\n" +
			"    float sum = q0.a + q1.a + q2.a + q3.a;\n" +
			"    vec3 col = (q0.rgb * q0.a + q1.rgb * q1.a + q2.rgb * q2.a + q3.rgb * q3.a) / max(sum, 0.001);\n" +
			"    return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));\n" +
			"  }\n" +
			"\n" +
			"  // line/line2 = 细光痕（高斯核）；soft = 外围柔光；R = 该模式的爆发半径（格）\n" +
			"  float line = 0.0;\n" +
			"  float line2 = 0.0;\n" +
			"  float soft = 0.0;\n" +
			"  float R = 1.0;\n" +
			"  if (uMode < 0.5) {\n" +
			"    // 十字：横/竖两条细光（穿过中心，臂长 uParams.x）\n" +
			"    float h = uParams.x;\n" +
			"    float w = 0.06;\n" +
			"    float dH = max(abs(q.y) - w, abs(q.x) - h);\n" +
			"    float dV = max(abs(q.x) - w, abs(q.y) - h);\n" +
			"    float d = min(dH, dV);\n" +
			"    line = exp(-(d * d) / 0.0400);\n" +
			"    soft = exp(-(d * d) / 0.2000);\n" +
			"    R = h;\n" +
			"  } else if (uMode < 1.5) {\n" +
			"    // X：两条对角细光（穿过中心）\n" +
			"    float h = uParams.x * 1.42;\n" +
			"    float w = 0.06;\n" +
			"    vec2 a = vec2(q.x + q.y, q.x - q.y) * 0.70710678;\n" +
			"    float d1 = max(abs(a.y) - w, abs(a.x) - h);\n" +
			"    float d2 = max(abs(a.x) - w, abs(a.y) - h);\n" +
			"    float d = min(d1, d2);\n" +
			"    line = exp(-(d * d) / 0.0400);\n" +
			"    soft = exp(-(d * d) / 0.2000);\n" +
			"    R = h;\n" +
			"  } else if (uMode < 2.5) {\n" +
			"    // 矩形范围：改为圆形爆裂（不画矩形框）；半径取包围区域最大半宽\n" +
			"    R = max(uParams.x, uParams.y);\n" +
			"    float d = rE - R;\n" +
			"    line = exp(-(d * d) / 0.0900) * 0.65;\n" +
			"    soft = exp(-(d * d) / 0.3000) * 0.40;\n" +
			"  } else if (uMode < 3.5) {\n" +
			"    // 环：外环 + 一淡内环\n" +
			"    R = uParams.y;\n" +
			"    float d = rE - R;\n" +
			"    float d2 = rE - mix(uParams.x, uParams.y, 0.55);\n" +
			"    line = exp(-(d * d) / 0.0225);\n" +
			"    line2 = exp(-(d2 * d2) / 0.0225) * 0.55;\n" +
			"    soft = exp(-(d * d) / 0.3000) * 0.35;\n" +
			"  } else if (uMode < 4.5) {\n" +
			"    // 扇形（预留）：外弧细线 + 中心爆\n" +
			"    R = uParams.x;\n" +
			"    float d = rE - R;\n" +
			"    line = exp(-(d * d) / 0.0225);\n" +
			"  } else if (uMode < 5.5) {\n" +
			"    // 射线：细紫射线（宽度约 0.12 格）\n" +
			"    R = uParams.x;\n" +
			"    float best = 1000.0;\n" +
			"    float n = max(uParams.w, 1.0);\n" +
			"    float stepA = uParams.y / max(n - 1.0, 1.0);\n" +
			"    for (int i = 0; i < 8; i++) {\n" +
			"      float fi = float(i);\n" +
			"      if (fi < n) {\n" +
			"        float a = uAim - uParams.y * 0.5 + fi * stepA;\n" +
			"        float da = abs(mod(ang - a + 3.14159265, 6.2831853) - 3.14159265);\n" +
			"        best = min(best, da * max(rE, 0.35) - 0.06);\n" +
			"      }\n" +
			"    }\n" +
			"    float d = max(best, rE - uParams.x);\n" +
			"    line = exp(-(d * d) / 0.0400);\n" +
			"    soft = exp(-(d * d) / 0.2000);\n" +
			"  } else {\n" +
			"    // 大阵：外环 + 内环 + 中心爆（不填充整个圆）\n" +
			"    R = uParams.x;\n" +
			"    float d = rE - R;\n" +
			"    float d2 = rE - R * 0.55;\n" +
			"    line = exp(-(d * d) / 0.0225);\n" +
			"    line2 = exp(-(d2 * d2) / 0.0225) * 0.65;\n" +
			"    soft = exp(-(d * d) / 0.3000) * 0.35;\n" +
			"  }\n" +
			"\n" +
			"  // 向外扩散的细环（仅爆裂/环/大阵）\n" +
			"  float shock = 0.0;\n" +
			"  if ((uMode > 1.5 && uMode < 3.5) || uMode > 5.5) {\n" +
			"    float sr = R * (0.30 + 0.85 * t);\n" +
			"    float sd = rE - sr;\n" +
			"    shock = exp(-(sd * sd) / 0.0225) * (1.0 - smoothstep(0.35, 1.0, t));\n" +
			"  }\n" +
			"\n" +
			"  // 中心爆闪 + 淡入淡出 + 轻微像素颗粒\n" +
			"  float fd = (t - 0.08) / 0.12;\n" +
			"  float flash = exp(-fd * fd);\n" +
			"  float center = exp(-(rE * rE) / 0.4900) * flash;\n" +
			"  float fadeOut = 1.0 - smoothstep(0.40, 1.0, t);\n" +
			"  float fadeIn = smoothstep(0.0, 0.03, t);\n" +
			"  float pulse = 0.85 + 0.15 * sin(tm * 6.0 + rE * 2.0);\n" +
			"  float grain = 0.88 + 0.12 * bzHash(floor(local / 2.0));\n" +
			"\n" +
			"  // 紫色为主：lines/shock/soft 为紫，center 为淡紫白；无填充色块\n" +
			"  vec3 col = uColors.rgb * (line * 0.75 + line2 * 0.55 + shock * 0.45 + soft * 0.15)\n" +
			"           + uColors2.rgb * (line * 0.35 + center * 1.0 + shock * 0.15);\n" +
			"  float a = clamp((line * 0.95 + line2 * 0.65 + shock * 0.55 + soft * 0.15 + center * 0.95) * pulse, 0.0, 1.0);\n" +
			"  a *= fadeIn * fadeOut * grain;\n" +
			"  return vec4(clamp(col, 0.0, 1.0), clamp(a, 0.0, 1.0));\n" +
			"}\n";
}
