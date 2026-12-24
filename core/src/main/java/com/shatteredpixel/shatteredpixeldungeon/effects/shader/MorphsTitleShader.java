package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 墨菲斯宇宙剧场开场标题 PNG 的“星辉凝聚 / 散作星尘”着色器（{@code MorphsIntroFx.DreamTitle} 用）。
 *
 * <p>标题作为剧场门楣上的星辉铭牌，与 BZMDR 的故障斩裂标题刻意区分：不切片、不斩开。
 * <ul>
 *   <li>凝聚（{@code uReveal} 0→1）：标题由星海中的细碎星辉与金紫柔光凝聚成清晰文字；</li>
 *   <li>消散（{@code uDissolve} 0→1）：谢幕时标题自下而上化作金色/月白星尘飘散。</li>
 * </ul>
 *
 * <p>需要手动多次采样纹理，沿用项目 {@code #if __VERSION__ >= 300} 的 texture/texture2D 宏；
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class MorphsTitleShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uReveal;
	private final Uniform uDissolve;
	private final Uniform uFade;

	public MorphsTitleShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uReveal = customUniform( "uReveal" );
		uDissolve = customUniform( "uDissolve" );
		uFade = customUniform( "uFade" );
	}

	public static MorphsTitleShader get() {
		return Script.use( MorphsTitleShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	/** 0~1 显现进度（0=仍是一团星辉，1=完全凝聚清晰）。 */
	public void setReveal( float value ) { uReveal.value1f( value ); }
	/** 0~1 溶解进度（0=完整，1=完全散作星尘）。 */
	public void setDissolve( float value ) { uDissolve.value1f( value ); }
	/** 整体透明度 0~1。 */
	public void setFade( float value ) { uFade.value1f( value ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/morphs_title.glsl";
}
