package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 奥法剑圣剑招的程序化特效 shader，按 uMode 切换：
 * <ul>
 *   <li>mode 0：月牙形剑气弹体（青白发光月牙，开口朝后）；</li>
 *   <li>mode 1：蓝紫色斜向斩击（两端收尖的弧形光刃，uProgress 控制从左到右的挥砍揭示）；</li>
 *   <li>mode 2：红色冲击波（霜烬，uProgress 控制扩散半径）。</li>
 * </ul>
 * 全部用 uv 程序化生成，不依赖额外贴图。
 */
public class SwordFxShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uMode;
	private final Uniform uSize;

	public SwordFxShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uMode = customUniform( "uMode" );
		uSize = customUniform( "uSize" );
	}

	public static SwordFxShader get() {
		return Script.use( SwordFxShader.class );
	}

	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 0..1，斩击挥砍进度 / 冲击波扩散进度 */
	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	/** 0 月牙，1 斩击，2 红色冲击波 */
	public void setMode( int value ) {
		uMode.value1f( value );
	}

	/** 画布的像素宽高，用于把月牙/斩击吸附到游戏像素上 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/sword_fx.glsl";
}
