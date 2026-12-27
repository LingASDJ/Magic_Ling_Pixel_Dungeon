package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * “空间斩”出场特效：全屏多道冷白/紫色斜向斩击，随后沿斩击线撕开紫黑色空间裂隙。
 * 只作用于全屏覆盖层，不改变场景其他绘制。
 */
public class BzmdrSpaceSlashShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;

	public BzmdrSpaceSlashShader() {
		super();
		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
	}

	public static BzmdrSpaceSlashShader get() {
		return Script.use( BzmdrSpaceSlashShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setProgress( float value ) { uProgress.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_space_slash.glsl";
}
