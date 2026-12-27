package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 强魔裂空的空间撕裂着色器。
 *
 * <p>全部由程序生成：</p>
 * <ul>
 *   <li>mode 0：空间裂隙——中间深紫黑的空间空洞（带星屑），边缘亮紫白辉光，两侧有被撕开的空间条纹；</li>
 *   <li>mode 1：紫色冲击环，落地时向外扩散（内圈细环 + 外圈柔光）；</li>
 *   <li>mode 2：青色时间环，对应“曲速穿梭”落地后的时间气泡；</li>
 *   <li>mode 3：金色能量环，对应“动力蓄能”回复的护甲充能；</li>
 *   <li>mode 4：白紫中心闪光。</li>
 * </ul>
 */
public class DimensionalRiftShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uLife;
	private final Uniform uMode;
	private final Uniform uSeed;
	private final Uniform uProgress;
	private final Uniform uSize;

	public DimensionalRiftShader() {
		super();

		uTime = customUniform( "uTime" );
		uLife = customUniform( "uLife" );
		uMode = customUniform( "uMode" );
		uSeed = customUniform( "uSeed" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
	}

	public static DimensionalRiftShader get() {
		return Script.use( DimensionalRiftShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	public void setLife( float value ) {
		uLife.value1f( value );
	}

	public void setMode( int value ) {
		uMode.value1f( value );
	}

	public void setSeed( float value ) {
		uSeed.value1f( value );
	}

	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/dimensional_rift.glsl";
}
