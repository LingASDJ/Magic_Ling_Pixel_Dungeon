package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 永冻的薄冰外壳着色器。
 *
 * <p>画面完全程序化生成，不依赖额外素材：</p>
 * <ul>
 *   <li>六角冰晶外形，轮廓用噪声轻微起伏；</li>
 *   <li>坐标量化到游戏像素，边缘呈像素阶梯，和地牢的像素画风一致；</li>
 *   <li>六条通向顶点的淡棱线、柔和的边缘、斜向高光；</li>
 *   <li>表面有一层细碎的霜花；</li>
 *   <li>整体只是很薄的一层冰，中心几乎透明，被冻住的敌人清晰可见。</li>
 * </ul>
 */
public class FrostShellShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;

	public FrostShellShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
	}

	/** 取得（必要时编译并绑定）冰壳 shader。 */
	public static FrostShellShader get() {
		return Script.use( FrostShellShader.class );
	}

	public void setTime( float time ) {
		uTime.value1f( time );
	}

	/** 冰壳的像素尺寸，用于修正比例并做像素量化。 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/frost_shell.glsl";
}
