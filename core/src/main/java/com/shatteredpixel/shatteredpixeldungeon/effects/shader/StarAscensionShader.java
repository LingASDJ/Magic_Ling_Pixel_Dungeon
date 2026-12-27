package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 群星契约：被 SpiritBow 击杀时的“灵魂星尘”特效 shader。
 *
 * <ul>
 *   <li>0 = 汇聚/爆发闪光：青白到蓝的柔光，用于敌人被星尘吞没的一瞬；</li>
 *   <li>1 = 星尘粒子：金白星心 + 蓝色光晕，带闪烁。</li>
 * </ul>
 */
public class StarAscensionShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uLife;
	private final Uniform uMode;

	public StarAscensionShader() {
		super();

		uTime = customUniform( "uTime" );
		uLife = customUniform( "uLife" );
		uMode = customUniform( "uMode" );
	}

	public static StarAscensionShader get() {
		return Script.use( StarAscensionShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setLife( float value ) { uLife.value1f( value ); }
	public void setMode( int value ) { uMode.value1f( value ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/star_ascension.glsl";
}
