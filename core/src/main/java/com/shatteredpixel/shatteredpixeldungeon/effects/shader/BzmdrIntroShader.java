package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 开场特效着色器：{@code BzmdrIntroFx} 全屏底幕专用。
 *
 * <p>主题：Bzmdr 是“维系者”，掌管死亡；玩家死亡后的重生由他维系。
 * 视觉时间线（{@code uProgress} 0→1）：
 * <ul>
 *   <li>0.00~0.14：暗紫黑幕渐入，紫黑色魂流从四周向中心汇聚；</li>
 *   <li>0.06~0.56：死亡之环（命运纺轮）向中心收缩，内环刻度反向旋转（死亡降临）；</li>
 *   <li>0.56~0.70：环收至最小，中心化为深渊/瞳孔（死亡）；</li>
 *   <li>0.26~0.34：暗幕变薄（0.90→0.28），露出场景与现身的 Bzmdr；环/魂流/魂柱等紫色特效继续保留；</li>
 *   <li>0.34~0.474：标题被斩开/仅标题消失（由 BzmdrIntroFx 处理），本底幕的紫环、魂流、中心魂柱
 *       （死亡维系者：向上升腾的亡魂流）继续显示；</li>
 *   <li>0.474~0.825：Bzmdr 落地、血条显示、落地拔刀（2.0s）；底幕的死亡之环与魂柱/魂流继续环绕 Boss，
 *       不再于拔刀时触发脉冲/闪白，保证拔刀动画清晰可见；</li>
 *   <li>0.78~0.98：拔刀完成后（0.825 起）重生脉冲自中心炸开，环向外扩张，紫黑转血红再转苍白，射线与魂尘迸发；</li>
 *   <li>0.90~1.00：Boss 拔刀完成后停留约 1s，底幕（含环/魂流/脉冲）整体淡出，交回场景正式开战。</li>
 * </ul>
 * 颜色与一阶段（紫黑）/二阶段（红黑）Boss 配色保持一致。
 *
 * <p>实现约束：与项目其它 {@link ShaderScript} 一致，GLSL 1.20 / GLSL ES 3.00 双端兼容，
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}；{@code local} 为全屏
 * {@code Image} 的本地像素坐标，{@code uSize} 为其像素宽高。
 */
public class BzmdrIntroShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;

	public BzmdrIntroShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
	}

	public static BzmdrIntroShader get() {
		return Script.use( BzmdrIntroShader.class );
	}

	/** 持续动画时间（秒）。 */
	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 开场总进度 0~1。 */
	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	/** 全屏区域的像素宽高（用于归一化 {@code local}）。 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform float uProgress;\n" +
			"uniform vec2 uSize;\n" +
			"\n" +
			"// 稳定 hash / 值噪声（用于死气微粒与星尘）\n" +
			"float biHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"vec2 biNorm(vec2 local, vec2 size) {\n" +
			"  vec2 q = (local / max(size, vec2(1.0)) - 0.5) * 2.0;\n" +
			"  // 以屏幕短边为 1.0，保证圆环在横竖屏都不被拉扁\n" +
			"  q *= size / max(size.x, size.y);\n" +
			"  return q;\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  float t = clamp(uProgress, 0.0, 1.0);\n" +
			"  float tm = uTime;\n" +
			"  vec2 size = max(uSize, vec2(1.0));\n" +
			"  vec2 q = biNorm(local, size);\n" +
			"  float r = length(q);\n" +
			"  float ang = atan(q.y, q.x);\n" +
			"\n" +
			"  // ---------- 基础淡入/淡出 ----------\n" +
			"  float fadeIn = smoothstep(0.0, 0.13, t);\n" +
			"  // 斩击后只让标题消失；底幕的环/魂流/脉冲持续显示，直到 Boss 落地后再整体淡出\n" +
			"  float fadeOut = 1.0 - smoothstep(0.90, 1.0, t);\n" +
			"  float vis = fadeIn * fadeOut;\n" +
			"\n" +
			"  // ---------- 死亡之环：收缩（死亡）→ 扩张（重生） ----------\n" +
			"  float shrink = smoothstep(0.06, 0.56, t);\n" +
			"  float rebirth = smoothstep(0.78, 0.98, t);\n" +
			"  float R = mix(1.12, 0.30, shrink) + 0.60 * rebirth;\n" +
			"  float ringW = mix(0.050, 0.018, smoothstep(0.0, 0.62, t)) + 0.016 * rebirth;\n" +
			"  float ring = 1.0 - smoothstep(0.0, ringW, abs(r - R));\n" +
			"  float halo = exp(-pow(max(0.0, abs(r - R) - ringW) / 0.16, 2.0)) * 0.55;\n" +
			"\n" +
			"  // 内环与反向旋转的刻度（命运纺轮）\n" +
			"  float R2 = R * 0.73;\n" +
			"  float ring2 = 1.0 - smoothstep(0.0, 0.014, abs(r - R2));\n" +
			"  float ticks = step(0.52, fract((ang - tm * 0.85) * 3.8197));\n" +
			"  ticks *= 1.0 - smoothstep(0.0, 0.10, abs(r - R2));\n" +
			"  float ticks2 = step(0.62, fract((ang + tm * 1.35) * 7.6394));\n" +
			"  ticks2 *= 1.0 - smoothstep(0.0, 0.07, abs(r - R2 * 0.55));\n" +
			"\n" +
			"  // ---------- 魂流：向心汇聚的死亡气息 ----------\n" +
			"  float flow = pow(0.5 + 0.5 * sin(ang * 7.0 + r * 11.0 - tm * 3.0), 3.0);\n" +
			"  flow *= smoothstep(0.18, 0.92, r) * (1.0 - smoothstep(0.98, 1.30, r));\n" +
			"  flow += 0.55 * pow(0.5 + 0.5 * sin(ang * 13.0 - r * 7.0 + tm * 2.2), 4.0)\n" +
			"        * smoothstep(0.10, 0.75, r) * (1.0 - smoothstep(0.80, 1.15, r));\n" +
			"  flow *= (0.35 + 0.65 * (1.0 - smoothstep(0.42, 0.72, t)));\n" +
			"\n" +
			"  // ---------- 死亡的维系者：中心魂柱 + 环绕上腾的亡魂流（贯穿斩击/落地/停驻阶段）----------\n" +
			"  float up = -q.y;\n" +
			"  float pillar = exp(-(q.x * q.x) / 0.035);\n" +
			"  pillar *= smoothstep(-0.08, 0.18, up) * (1.0 - smoothstep(0.55, 1.05, up));\n" +
			"  pillar *= 0.35 + 0.65 * smoothstep(0.30, 0.62, t);\n" +
			"  float s1 = max(0.0, 0.5 + 0.5 * sin(ang * 9.0 + r * 8.0 - tm * 3.5 + up * 3.0));\n" +
			"  float s2 = max(0.0, 0.5 + 0.5 * sin(ang * 15.0 - r * 5.0 + tm * 2.2 - up * 4.0));\n" +
			"  float souls = s1 * s1 * s1 + 0.6 * s2 * s2 * s2 * s2;\n" +
			"  souls *= smoothstep(0.10, 0.35, r) * (1.0 - smoothstep(0.55, 0.95, r));\n" +
			"  souls *= smoothstep(-0.02, 0.22, up) * (1.0 - smoothstep(0.50, 0.92, up));\n" +
			"  souls *= 0.55 + 0.45 * smoothstep(0.30, 0.62, t);\n" +
			"\n" +
			"  // ---------- 中心深渊（死亡）→ 重生脉冲 ----------\n" +
			"  // 注意：pow 负底数在 GLSL 中未定义，这里用乘法代替平方\n" +
			"  float pulseD = (t - 0.825) / 0.075;\n" +
			"  float pulse = exp(-pulseD * pulseD);\n" +
			"  float coreRadius = mix(0.30, 0.20, rebirth) + 0.06 * pulse;\n" +
			"  float core = 1.0 - smoothstep(0.0, coreRadius, r);\n" +
			"  float shockR = 0.18 + 1.15 * smoothstep(0.80, 0.98, t);\n" +
			"  float shock = 1.0 - smoothstep(0.0, 0.045, abs(r - shockR));\n" +
			"  shock *= smoothstep(0.80, 0.85, t) * (1.0 - smoothstep(0.94, 1.0, t));\n" +
			"  float rays = pow(max(0.0, cos(ang * 9.0 + tm * 0.55)), 12.0);\n" +
			"  rays *= smoothstep(0.06, 0.55, r) * (1.0 - smoothstep(0.65, 1.15, r));\n" +
			"  rays *= 0.22 + 0.55 * pulse + 0.35 * rebirth;\n" +
			"\n" +
			"  // ---------- 死气微粒 / 星尘 ----------\n" +
			"  vec2 gp = q * 5.5;\n" +
			"  vec2 gi = floor(gp);\n" +
			"  vec2 gf = fract(gp) - 0.5;\n" +
			"  float dust = 0.0;\n" +
			"  for (int i = 0; i < 3; i++) {\n" +
			"    vec2 off = vec2(float(i) * 1.73, float(i) * 2.31);\n" +
			"    float h = biHash(gi + off);\n" +
			"    vec2 c = gf - (vec2(biHash(gi + off + 5.1), biHash(gi + off + 9.7)) - 0.5) * 0.7;\n" +
			"    float tw = 0.45 + 0.55 * sin(tm * 3.1 + h * 20.0);\n" +
			"    dust += (1.0 - smoothstep(0.0, 0.085, length(c))) * step(0.80, h) * tw;\n" +
			"  }\n" +
			"  dust *= (0.45 + 0.9 * pulse);\n" +
			"\n" +
			"  // ---------- 配色：紫黑（一阶段）→ 血红 → 苍白 ----------\n" +
			"  vec3 cDeath = vec3(0.34, 0.10, 0.56);\n" +
			"  vec3 cBlood = vec3(0.86, 0.10, 0.17);\n" +
			"  vec3 cPale  = vec3(1.00, 0.93, 0.96);\n" +
			"  vec3 cDeep  = vec3(0.012, 0.006, 0.026);\n" +
			"  float warm = smoothstep(0.50, 0.82, t);\n" +
			"  vec3 ringCol = mix(cDeath, cBlood, warm);\n" +
			"  ringCol = mix(ringCol, cPale, clamp(pulse * 0.85 + rebirth * 0.35, 0.0, 1.0));\n" +
			"\n" +
			"  // ---------- 合成 ----------\n" +
			"  vec3 col = cDeep;\n" +
			"  // 暗幕内的紫色死气底纹\n" +
			"  float haze = 0.5 + 0.5 * sin(q.x * 3.2 + tm * 0.7) * sin(q.y * 2.7 - tm * 0.9);\n" +
			"  col += cDeath * (0.10 + 0.08 * haze) * (0.35 + 0.65 * (1.0 - smoothstep(0.2, 0.9, r)));\n" +
			"  // 环、刻度、魂流\n" +
			"  col += ringCol * (ring * 1.65 + halo * 0.95 + ring2 * 0.65);\n" +
			"  col += ringCol * (ticks * 0.65 + ticks2 * 0.55);\n" +
			"  col += mix(cDeath, cBlood, 0.45) * flow * 0.70;\n" +
			"  // 死亡的维系者：中心魂柱与上升亡魂流（在斩击/落地/停驻阶段持续显露）\n" +
			"  col += mix(cDeath, cPale, 0.35) * souls * 0.90;\n" +
			"  col += mix(cDeath, cBlood, 0.30) * pillar * 0.55;\n" +
			"  col += cPale * pillar * (0.20 + 0.35 * pulse) * 0.80;\n" +
			"  // 重生脉冲、冲击波、射线、星尘\n" +
			"  col += cPale * pulse * (0.95 + 0.85 * exp(-pow(r / 0.30, 2.0)));\n" +
			"  col += cPale * shock * 0.95;\n" +
			"  col += mix(cBlood, cPale, 0.55) * rays;\n" +
			"  col += cPale * dust * 0.75;\n" +
			"  // 中心：黑暗深渊 → 重生时亮起\n" +
			"  vec3 coreCol = mix(vec3(0.004, 0.0, 0.008), cPale, clamp(pulse * 0.9, 0.0, 1.0));\n" +
			"  col = mix(col, coreCol, core * (0.88 - 0.55 * pulse));\n" +
			"  col = clamp(col, 0.0, 1.0);\n" +
			"\n" +
			"  // ---------- 透明度：暗幕基本遮住场景，亮部覆盖其上 ----------\n" +
			"  float bright = clamp(ring + halo + ring2 + ticks * 0.8 + ticks2 * 0.7 + flow * 0.7\n" +
			"                     + pulse * 1.4 + shock + rays * 0.8 + dust * 0.8 + core * 0.35\n" +
			"                     + pillar * 0.9 + souls * 0.75, 0.0, 1.0);\n" +
			"  // 暗幕在 Boss 现身前变薄（0.26~0.34：0.90→0.28），让斩开标题的 Bzmdr 可见；\n" +
			"  // 环/魂流/魂柱/脉冲（bright）不受影响继续显示，直到 0.90~1.0 才整体淡出\n" +
			"  float bgAlpha = 0.90 - 0.62 * smoothstep(0.26, 0.34, t);\n" +
			"  float alpha = max(bgAlpha, bright);\n" +
			"  alpha *= vis;\n" +
			"  // 刚进入的第一帧/淡出末尾归零，避免残留\n" +
			"  alpha = clamp(alpha, 0.0, 1.0);\n" +
			"  return vec4(col, alpha);\n" +
			"}\n";
}
