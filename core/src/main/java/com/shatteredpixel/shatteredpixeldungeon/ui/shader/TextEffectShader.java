package com.shatteredpixel.shatteredpixeldungeon.ui.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 文本艺术字 shader。
 *
 * 一个 program 内通过 uEffect 分支支持三种效果，避免频繁切换 program：
 * 0 = NORMAL（原样输出，一般不会走到这里，NORMAL 直接使用默认管线）
 * 1 = GALAXY（星空：星云渐变 + 多层视差星点 + 缓慢流动）
 * 2 = FIRE（火焰：向上翻滚的噪声火焰 + 火星）
 *
 * 所有效果都只改写字形像素的 rgb，alpha 保留字形的 alpha，
 * 因此不会改变文字本身的排版、大小与命中区域。
 */
public class TextEffectShader extends ShaderScript {

	private final Uniform uEffect;
	private final Uniform uTime;
	private final Uniform uSeed;
	private final Uniform uLocalSize;
	private final Uniform uScale;
	private final Uniform uOffset;

	public TextEffectShader() {
		super();

		uEffect = customUniform( "uEffect" );
		uTime = customUniform( "uTime" );
		uSeed = customUniform( "uSeed" );
		uLocalSize = customUniform( "uLocalSize" );
		uScale = customUniform( "uScale" );
		uOffset = customUniform( "uOffset" );
	}

	public static TextEffectShader get() {
		return Script.use( TextEffectShader.class );
	}

	public void setEffect( int effect ) {
		uEffect.value1f( effect );
	}

	public void setTime( float time ) {
		uTime.value1f( time );
	}

	public void setSeed( float seed ) {
		uSeed.value1f( seed );
	}

	public void setLocalSize( float width, float height ) {
		uLocalSize.value2f( width, height );
	}

	public void setScale( float scale ) {
		uScale.value1f( scale );
	}

	/** 当前单词在整段文字中的本地坐标偏移，让整段文字共享同一片星空 */
	public void setOffset( float x, float y ) {
		uOffset.value2f( x, y );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/text_effect.glsl";
}
