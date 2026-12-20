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
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/overlimit_awaken.glsl";
}
