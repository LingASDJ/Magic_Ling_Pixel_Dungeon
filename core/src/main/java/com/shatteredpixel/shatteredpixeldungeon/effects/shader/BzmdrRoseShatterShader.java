package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 玫瑰结界被 BZMDR 直接斩碎的屏幕空间着色器：以英雄为中心展开花瓣碎片与裂纹。
 */
public class BzmdrRoseShatterShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uCenter;
	private final Uniform uTile;

	public BzmdrRoseShatterShader() {
		super();
		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uCenter = customUniform( "uCenter" );
		uTile = customUniform( "uTile" );
	}

	public static BzmdrRoseShatterShader get() {
		return Script.use( BzmdrRoseShatterShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setProgress( float value ) { uProgress.value1f( value ); }
	public void setCenter( float x, float y ) { uCenter.value2f( x, y ); }
	public void setTile( float value ) { uTile.value1f( value ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_rose_shatter.glsl";
}
