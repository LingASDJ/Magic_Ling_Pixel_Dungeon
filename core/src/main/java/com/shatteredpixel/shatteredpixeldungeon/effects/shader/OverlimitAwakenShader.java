package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 超限魔武：角色变身为“武装形态”的着色器。
 *
 * <p>只负责角色立绘外围的描边：立绘本体像素输出全透明，不重绘角色本身；
 * 轮廓外一圈画亮青色的像素描边，外侧再带一点很淡的光晕，颜色随时间
 * 轻微呼吸。通过 uMorph 让描边从无到有浮现。</p>
 *
 * <p>为了在立绘外围画描边，覆盖层的四边形要比角色帧四周多出一圈。
 * 着色器按像素逐个读取图集中的角色帧，并检查周围是否有不透明的立绘像素
 * 来判断该像素离轮廓有多远；所有采样都限制在当前帧内，避免读到图集里
 * 相邻帧的内容。</p>
 */
public class OverlimitAwakenShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uTexSize;
	private final Uniform uFrame;
	private final Uniform uFlip;
	private final Uniform uMorph;
	private final Uniform uAlpha;

	public OverlimitAwakenShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uTexSize = customUniform( "uTexSize" );
		uFrame = customUniform( "uFrame" );
		uFlip = customUniform( "uFlip" );
		uMorph = customUniform( "uMorph" );
		uAlpha = customUniform( "uAlpha" );
	}

	public static OverlimitAwakenShader get() {
		return Script.use( OverlimitAwakenShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 角色当前动画帧的像素宽高 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	/** 角色精灵图集的像素宽高 */
	public void setTextureSize( float width, float height ) {
		uTexSize.value2f( width, height );
	}

	/** 当前帧在图集中的 UV 范围 */
	public void setFrame( float left, float top, float right, float bottom ) {
		uFrame.value4f( left, top, right, bottom );
	}

	/** 1 = 角色朝左（画面镜像），采样时需把帧内 x 坐标反过来 */
	public void setFlip( float value ) {
		uFlip.value1f( value );
	}

	/** 0 = 描边未浮现，1 = 完全武装形态 */
	public void setMorph( float value ) {
		uMorph.value1f( value );
	}

	public void setAlpha( float value ) {
		uAlpha.value1f( value );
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
			"uniform float uMorph;\n" +
			"uniform float uAlpha;\n" +
			"\n" +
			"#if __VERSION__ >= 300\n" +
			"#define OW_SAMPLE texture\n" +
			"#else\n" +
			"#define OW_SAMPLE texture2D\n" +
			"#endif\n" +
			"\n" +
			"// 读取当前帧里的某个像素（p 为帧内像素坐标，越界视为透明）\n" +
			"vec4 owPixel(vec2 p) {\n" +
			"  vec2 q = floor(p);\n" +
			"  if (q.x < 0.0 || q.y < 0.0 || q.x >= uSize.x || q.y >= uSize.y) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"  // 角色朝左时，屏幕上的 x 对应图集里该帧镜像后的位置\n" +
			"  float x = (uFlip > 0.5) ? (uSize.x - 1.0 - q.x) : q.x;\n" +
			"  vec2 uv = uFrame.xy + (vec2(x, q.y) + 0.5) / uTexSize;\n" +
			"  return OW_SAMPLE(uTex, uv);\n" +
			"}\n" +
			"\n" +
			"vec4 textEffect(vec4 texel, vec2 uv, vec2 local) {\n" +
			"  // local 以原帧像素为单位，0..uSize 正好是立绘本身\n" +
			"  vec2 p = floor(local);\n" +
			"  vec4 self = owPixel(p);\n" +
			"\n" +
			"  // 立绘本体不重绘（保持透明），这里只画外围描边\n" +
			"  if (self.a > 0.1) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  // 立绘外围：找离当前像素最近的立绘像素\n" +
			"  float dist = 99.0;\n" +
			"  for (int dy = -2; dy <= 2; dy++) {\n" +
			"    for (int dx = -2; dx <= 2; dx++) {\n" +
			"      vec2 d = vec2(float(dx), float(dy));\n" +
			"      if (owPixel(p + d).a > 0.1) {\n" +
			"        dist = min(dist, length(d));\n" +
			"      }\n" +
			"    }\n" +
			"  }\n" +
			"\n" +
			"  if (dist > 2.0) {\n" +
			"    return vec4(0.0);\n" +
			"  }\n" +
			"\n" +
			"  // 紧贴立绘的一圈实心亮青描边，外侧再带一点很淡的光晕\n" +
			"  float core = 1.0 - smoothstep(1.1, 1.5, dist);\n" +
			"  float glow = 1.0 - smoothstep(1.5, 2.1, dist);\n" +
			"  float pulse = 0.85 + 0.15 * sin(uTime * 4.0);\n" +
			"\n" +
			"  vec3 cyan = vec3(0.18, 0.96, 1.00);\n" +
			"  vec3 light = vec3(0.82, 1.00, 1.00);\n" +
			"  vec3 col = mix(cyan, light, 0.35 * core) * pulse;\n" +
			"\n" +
			"  float alpha = max(core, glow * 0.30);\n" +
			"  alpha *= uMorph * uAlpha;\n" +
			"\n" +
			"  return vec4(col, alpha);\n" +
			"}\n";
}
