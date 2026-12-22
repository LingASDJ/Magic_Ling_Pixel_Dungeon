package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 墨菲斯梦魇开场标题 PNG 的“黑雾凝聚 / 墨焰燃尽”着色器（{@code MorphsIntroFx.DreamTitle} 用）。
 *
 * <p>标题像从外神噩梦中浮出的名字，与 BZMDR 的故障斩裂标题刻意区分：本着色器不切片、不斩开：
 * <ul>
 *   <li>凝聚（{@code uReveal} 0→1）：标题由翻涌的黑雾与暗红余烬中凝成，伴随不稳定震颤、猩红/紫黑残影与墨气；</li>
 *   <li>燃尽（{@code uDissolve} 0→1）：梦醒时标题从下向上被墨焰烧蚀，边缘发红金光并散作余烬（不裂成两半），
 *       与巨眼闭合、血月褪去同步。</li>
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
	/** 0~1 显现进度（0=仍是一团黑雾余烬，1=完全凝聚清晰）。 */
	public void setReveal( float value ) { uReveal.value1f( value ); }
	/** 0~1 溶解进度（0=完整，1=完全燃尽成余烬）。 */
	public void setDissolve( float value ) { uDissolve.value1f( value ); }
	/** 整体透明度 0~1。 */
	public void setFade( float value ) { uFade.value1f( value ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/morphs_title.glsl";
}
