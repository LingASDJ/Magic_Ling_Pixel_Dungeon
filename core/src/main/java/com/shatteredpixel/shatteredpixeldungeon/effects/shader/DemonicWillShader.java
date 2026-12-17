package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 恶魔旨意：冰澪恶魔侵蚀着色器。
 *
 * <ul>
 *   <li>mode 0：被侵蚀怪物立绘外围的红色发光描边（立绘本体不重绘）；</li>
 *   <li>mode 2：施放/扩散时的一次性寒气冲击波；</li>
 *   <li>mode 3：目标脚下的蓝白雪花的诅咒法阵（六重对称，自动旋转）。</li>
 * </ul>
 *
 * <p>mode 0 的描边做法参照 {@link OverlimitAwakenShader}：覆盖层的四边形比角色帧
 * 四周多出一圈，着色器按像素读取图集中的角色帧并检查周围是否有不透明的立绘像素，
 * 以此判断离轮廓有多远；所有采样都限制在当前帧内，避免读到图集里相邻帧的内容。</p>
 */
public class DemonicWillShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uTexSize;
	private final Uniform uFrame;
	private final Uniform uFlip;
	private final Uniform uRot;
	private final Uniform uAlpha;
	private final Uniform uProgress;
	private final Uniform uMode;

	public DemonicWillShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uTexSize = customUniform( "uTexSize" );
		uFrame = customUniform( "uFrame" );
		uFlip = customUniform( "uFlip" );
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

	/** 角色当前动画帧的像素宽高（mode 0 描边用） */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	/** 角色精灵图集的像素宽高（mode 0 描边用） */
	public void setTextureSize( float width, float height ) {
		uTexSize.value2f( width, height );
	}

	/** 当前帧在图集中的 UV 范围（mode 0 描边用） */
	public void setFrame( float left, float top, float right, float bottom ) {
		uFrame.value4f( left, top, right, bottom );
	}

	/** 1 = 角色朝左（画面镜像），采样时需把帧内 x 坐标反过来（mode 0 描边用） */
	public void setFlip( float value ) {
		uFlip.value1f( value );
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
			"uniform vec2 uTexSize;\n" +
			"uniform vec4 uFrame;\n" +
			"uniform float uFlip;\n" +
			"uniform float uRot;\n" +
			"uniform float uAlpha;\n" +
			"uniform float uProgress;\n" +
			"uniform float uMode;\n" +
			"\n" +
			"#if __VERSION__ >= 300\n" +
			"#define DW_SAMPLE texture\n" +
			"#else\n" +
			"#define DW_SAMPLE texture2D\n" +
			"#endif\n" +
			"\n" +
			"// 点到线段的距离\n" +
			"float dwSeg(vec2 p, vec2 a, vec2 b) {\n" +
			"  vec2 pa = p - a;\n" +
			"  vec2 ba = b - a;\n" +
			"  float h = clamp(dot(pa, ba) / max(0.0001, dot(ba, ba)), 0.0, 1.0);\n" +
			"  return length(pa - ba * h);\n" +
			"}\n" +
			"\n" +
			"// 读取当前帧里的某个像素（p 为帧内像素坐标，越界视为透明）\n" +
			"vec4 dwPixel(vec2 p) {\n" +
			"  vec2 q = floor(p);\n" +
			"  if (q.x < 0.0 || q.y < 0.0 || q.x >= uSize.x || q.y >= uSize.y) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"  // 角色朝左时，屏幕上的 x 对应图集里该帧镜像后的位置\n" +
			"  float x = (uFlip > 0.5) ? (uSize.x - 1.0 - q.x) : q.x;\n" +
			"  vec2 uv = uFrame.xy + (vec2(x, q.y) + 0.5) / uTexSize;\n" +
			"  return DW_SAMPLE(uTex, uv);\n" +
			"}\n" +
			"\n" +
			"// 被侵蚀的怪物：立绘本体不重绘，只在轮廓外画一圈红色发光描边\n" +
			"vec4 dwOutline(vec2 local) {\n" +
			"  vec2 p = floor(local);\n" +
			"  vec4 self = dwPixel(p);\n" +
			"\n" +
			"  // 立绘本体保持透明，露出原本的角色\n" +
			"  if (self.a > 0.1) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  // 立绘外围：找离当前像素最近的立绘像素\n" +
			"  float dist = 99.0;\n" +
			"  for (int dy = -2; dy <= 2; dy++) {\n" +
			"    for (int dx = -2; dx <= 2; dx++) {\n" +
			"      vec2 d = vec2(float(dx), float(dy));\n" +
			"      if (dwPixel(p + d).a > 0.1) {\n" +
			"        dist = min(dist, length(d));\n" +
			"      }\n" +
			"    }\n" +
			"  }\n" +
			"\n" +
			"  if (dist > 2.0) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  // 紧贴立绘的一圈实心红描边，外侧再带一点很淡的光晕\n" +
			"  float core = 1.0 - smoothstep(1.1, 1.5, dist);\n" +
			"  float glow = 1.0 - smoothstep(1.5, 2.1, dist);\n" +
			"  float pulse = 0.85 + 0.15 * sin(uTime * 4.0);\n" +
			"\n" +
			"  vec3 red = vec3(0.95, 0.14, 0.12);\n" +
			"  vec3 light = vec3(1.00, 0.62, 0.48);\n" +
			"  vec3 col = mix(red, light, 0.35 * core) * pulse;\n" +
			"\n" +
			"  float alpha = max(core, glow * 0.30);\n" +
			"  alpha *= uAlpha;\n" +
			"\n" +
			"  return vec4(col, alpha);\n" +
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
			"    return dwOutline(local);\n" +
			"  }\n" +
			"  if (uMode < 2.5) {\n" +
			"    return dwBurst(uv);\n" +
			"  }\n" +
			"  return dwSigil(uv);\n" +
			"}\n";
}
