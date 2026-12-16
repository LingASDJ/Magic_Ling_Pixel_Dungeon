package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 恶魔旨意：冰澪恶魔侵蚀着色器。
 *
 * <ul>
 *   <li>mode 0：被侵蚀目标身上的寒气覆盖；</li>
 *   <li>mode 1：蓝色恶魔头标记（贴图来自 demon.png 的头部像素，重新着色）；</li>
 *   <li>mode 2：施放/扩散时的一次性寒气冲击波；</li>
 *   <li>mode 3：目标脚下的蓝白雪花的诅咒法阵（六重对称，自动旋转）。</li>
 * </ul>
 */
public class DemonicWillShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uRot;
	private final Uniform uAlpha;
	private final Uniform uProgress;
	private final Uniform uMode;

	public DemonicWillShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uRot = customUniform( "uRot" );
		uAlpha = customUniform( "uAlpha" );
		uProgress = customUniform( "uProgress" );
		uMode = customUniform( "uMode" );
	}

	public static DemonicWillShader get() {
		return Script.use( DemonicWillShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	public void setRotation( float value ) {
		uRot.value1f( value );
	}

	public void setAlpha( float value ) {
		uAlpha.value1f( value );
	}

	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	public void setMode( int value ) {
		uMode.value1f( value );
	}

	@Override
	protected String effectSource() {
		return EFFECT_SOURCE;
	}

	private static final String EFFECT_SOURCE =
			"uniform float uTime;\n" +
			"uniform vec2 uSize;\n" +
			"uniform float uRot;\n" +
			"uniform float uAlpha;\n" +
			"uniform float uProgress;\n" +
			"uniform float uMode;\n" +
			"\n" +
			"float dwHash(vec2 p) {\n" +
			"  p = fract(p * vec2(123.34, 456.21));\n" +
			"  p += dot(p, p + 45.32);\n" +
			"  return fract(p.x * p.y);\n" +
			"}\n" +
			"\n" +
			"float dwNoise(vec2 p) {\n" +
			"  vec2 i = floor(p);\n" +
			"  vec2 f = fract(p);\n" +
			"  f = f * f * (3.0 - 2.0 * f);\n" +
			"  float a = dwHash(i);\n" +
			"  float b = dwHash(i + vec2(1.0, 0.0));\n" +
			"  float c = dwHash(i + vec2(0.0, 1.0));\n" +
			"  float d = dwHash(i + vec2(1.0, 1.0));\n" +
			"  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n" +
			"}\n" +
			"\n" +
			"// 点到线段的距离\n" +
			"float dwSeg(vec2 p, vec2 a, vec2 b) {\n" +
			"  vec2 pa = p - a;\n" +
			"  vec2 ba = b - a;\n" +
			"  float h = clamp(dot(pa, ba) / max(0.0001, dot(ba, ba)), 0.0, 1.0);\n" +
			"  return length(pa - ba * h);\n" +
			"}\n" +
			"\n" +
			"// 被侵蚀的角色覆盖：按原像素亮度换成墨蓝/冰蓝/冰白\n" +
			"vec4 dwOverlay(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (texel.a < 0.02) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  float lum = dot(texel.rgb, vec3(0.299, 0.587, 0.114));\n" +
			"  vec2 lp = floor(local) + 0.5;\n" +
			"\n" +
			"  vec3 shadow = vec3(0.02, 0.03, 0.08);\n" +
			"  vec3 ice = vec3(0.12, 0.22, 0.42);\n" +
			"  vec3 frost = vec3(0.85, 0.97, 1.00);\n" +
			"  vec3 demon = vec3(0.35, 0.20, 0.55);\n" +
			"\n" +
			"  vec3 col = mix(shadow, ice, smoothstep(0.05, 0.55, lum));\n" +
			"  col = mix(col, frost, smoothstep(0.55, 0.95, lum));\n" +
			"\n" +
			"  // 流动的寒气与恶魔暗紫纹路\n" +
			"  float n = dwNoise(lp * 0.5 + vec2(uTime * 0.8, -uTime * 1.2));\n" +
			"  float crack = smoothstep(0.55, 0.85, n);\n" +
			"  col = mix(col, demon, crack * 0.35);\n" +
			"\n" +
			"  float flow = 0.5 + 0.5 * sin(lp.x * 0.8 + lp.y * 0.5 - uTime * 5.0);\n" +
			"  col += ice * flow * 0.45;\n" +
			"\n" +
			"  // 零星冰白火花\n" +
			"  float spark = step(0.93, dwHash(floor(lp / 2.0) + floor(uTime * 4.0)));\n" +
			"  col += frost * spark * 0.6;\n" +
			"\n" +
			"  return vec4(col, texel.a * uAlpha);\n" +
			"}\n" +
			"\n" +
			"// 蓝色恶魔头标记：直接读取 demon.png 的头部像素，重新着色为冰蓝\n" +
			"vec4 dwHead(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (texel.a < 0.02) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  float lum = dot(texel.rgb, vec3(0.299, 0.587, 0.114));\n" +
			"\n" +
			"  // 原本的绿色眼睛变成发光的冰白\n" +
			"  float eye = smoothstep(0.12, 0.35, texel.g - max(texel.r, texel.b));\n" +
			"\n" +
			"  vec3 deep = vec3(0.02, 0.04, 0.12);\n" +
			"  vec3 mid = vec3(0.14, 0.40, 0.80);\n" +
			"  vec3 light = vec3(0.70, 0.92, 1.00);\n" +
			"\n" +
			"  vec3 col = mix(deep, mid, smoothstep(0.04, 0.35, lum));\n" +
			"  col = mix(col, light, smoothstep(0.35, 0.75, lum));\n" +
			"\n" +
			"  float pulse = 0.70 + 0.30 * sin(uTime * 5.0 + local.x * 0.8 + local.y * 0.5);\n" +
			"  col = mix(col, vec3(0.92, 1.00, 1.00), eye * pulse);\n" +
			"\n" +
			"  return vec4(col, texel.a * uAlpha);\n" +
			"}\n" +
			"\n" +
			"// 诅咒法阵：蓝白像素雪花（六重对称）\n" +
			"vec4 dwSigil(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  if (r > 1.0) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  // 把角度折叠到 60° 扇区，只算半边\n" +
			"  float ang = atan(p.y, p.x) + uRot;\n" +
			"  float seg = 1.0471976;\n" +
			"  float a = mod(ang + seg * 0.5, seg) - seg * 0.5;\n" +
			"  vec2 s = vec2(r * cos(a), abs(r * sin(a)));\n" +
			"\n" +
			"  float d = 1e5;\n" +
			"\n" +
			"  // 中心六边形轮廓\n" +
			"  float hx = abs(r * cos(a));\n" +
			"  float hy = abs(r * sin(a));\n" +
			"  float hex = max(hx, hx * 0.5 + hy * 0.8660254);\n" +
			"  d = min(d, abs(hex - 0.20) - 0.020);\n" +
			"\n" +
			"  // 主枝\n" +
			"  d = min(d, dwSeg(s, vec2(0.0, 0.0), vec2(0.80, 0.0)) - 0.022);\n" +
			"\n" +
			"  // 两组侧枝\n" +
			"  d = min(d, dwSeg(s, vec2(0.34, 0.0), vec2(0.46, 0.19)) - 0.016);\n" +
			"  d = min(d, dwSeg(s, vec2(0.56, 0.0), vec2(0.68, 0.16)) - 0.016);\n" +
			"\n" +
			"  // 侧枝末端菱形\n" +
			"  vec2 qa = s - vec2(0.52, 0.22);\n" +
			"  d = min(d, abs(abs(qa.x) + abs(qa.y) - 0.10) - 0.016);\n" +
			"  vec2 qb = s - vec2(0.75, 0.19);\n" +
			"  d = min(d, abs(abs(qb.x) + abs(qb.y) - 0.08) - 0.015);\n" +
			"\n" +
			"  // 主枝末端菱形\n" +
			"  vec2 qe = s - vec2(0.82, 0.0);\n" +
			"  d = min(d, abs(abs(qe.x) + abs(qe.y) - 0.12) - 0.018);\n" +
			"\n" +
			"  // 内部小菱形\n" +
			"  vec2 qc = s - vec2(0.32, 0.0);\n" +
			"  d = min(d, abs(abs(qc.x) + abs(qc.y) - 0.14) - 0.016);\n" +
			"\n" +
			"  float body = 1.0 - smoothstep(0.006, 0.024, d);\n" +
			"  float glow = 1.0 - smoothstep(0.020, 0.075, d);\n" +
			"\n" +
			"  float pulse = 0.85 + 0.15 * sin(uTime * 2.5);\n" +
			"  float alpha = (body * 0.90 + glow * 0.15) * pulse * uAlpha;\n" +
			"\n" +
			"  // 由中心的白/冰白向外过渡到蓝\n" +
			"  vec3 white = vec3(1.00, 1.00, 1.00);\n" +
			"  vec3 ice = vec3(0.82, 0.95, 1.00);\n" +
			"  vec3 blue = vec3(0.35, 0.70, 1.00);\n" +
			"\n" +
			"  float grad = smoothstep(0.0, 0.9, r);\n" +
			"  vec3 col = mix(ice, blue, grad);\n" +
			"  col = mix(col, white, body * (1.0 - grad) * 0.5);\n" +
			"  col += blue * glow * 0.18;\n" +
			"\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"// 一次性寒气冲击波\n" +
			"vec4 dwBurst(vec2 uv) {\n" +
			"  vec2 p = (uv - 0.5) * 2.0;\n" +
			"  float r = length(p);\n" +
			"  if (r > 1.0) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  float ringR = mix(0.06, 0.94, uProgress);\n" +
			"  float width = mix(0.16, 0.03, uProgress);\n" +
			"  float band = 1.0 - smoothstep(width * 0.3, width, abs(r - ringR));\n" +
			"\n" +
			"  float ang = atan(p.y, p.x);\n" +
			"  float jag = abs(sin(ang * 9.0 + uTime * 3.0));\n" +
			"  band *= mix(0.6, 1.0, jag);\n" +
			"\n" +
			"  float glow = (1.0 - smoothstep(0.0, 0.9, r)) * (1.0 - smoothstep(0.2, 0.9, uProgress)) * 0.35;\n" +
			"  float alpha = band * 0.85 + glow;\n" +
			"  alpha *= uAlpha;\n" +
			"\n" +
			"  vec3 col = mix(vec3(0.10, 0.14, 0.32), vec3(0.50, 0.85, 1.00), band * 0.8);\n" +
			"  return vec4(col, clamp(alpha, 0.0, 1.0));\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  if (uMode < 0.5) {\n" +
			"    return dwOverlay(texel, uv, local);\n" +
			"  }\n" +
			"  if (uMode < 1.5) {\n" +
			"    return dwHead(texel, uv, local);\n" +
			"  }\n" +
			"  if (uMode < 2.5) {\n" +
			"    return dwBurst(uv);\n" +
			"  }\n" +
			"  return dwSigil(uv);\n" +
			"}\n";
}
