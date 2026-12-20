package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 2.5 碧落黄泉：内圈/外圈双层方形警告环，屏幕空间叠加，不随玩家失明而消失。
 */
public class BzmdrHuangquanShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uCenter;
	private final Uniform uTile;

	public BzmdrHuangquanShader() {
		super();
		uTime = customUniform( "uTime" );
		uCenter = customUniform( "uCenter" );
		uTile = customUniform( "uTile" );
	}

	public static BzmdrHuangquanShader get() {
		return Script.use( BzmdrHuangquanShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setCenter( float x, float y ) { uCenter.value2f( x, y ); }
	public void setTile( float value ) { uTile.value1f( value ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_huangquan.glsl";
}
