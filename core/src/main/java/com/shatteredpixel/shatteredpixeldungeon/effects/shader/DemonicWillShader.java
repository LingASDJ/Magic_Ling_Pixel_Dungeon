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
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/demonic_will.glsl";
}
