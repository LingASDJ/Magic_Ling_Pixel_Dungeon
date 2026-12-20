package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 战后的紫色漩涡传送门着色器（世界坐标特效）。
 */
public class BzmdrPortalShader extends ShaderScript {

	private final Uniform uTime;

	public BzmdrPortalShader() {
		super();
		uTime = customUniform( "uTime" );
	}

	public static BzmdrPortalShader get() {
		return Script.use( BzmdrPortalShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_portal.glsl";
}
