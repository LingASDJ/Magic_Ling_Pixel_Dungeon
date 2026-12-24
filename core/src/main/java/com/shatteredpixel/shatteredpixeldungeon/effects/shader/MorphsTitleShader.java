package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 墨菲斯梦境剧场开场标题 PNG 的“梦境凝聚 / 谢幕散场”着色器（{@code MorphsIntroFx.DreamTitle} 用）。
 *
 * <p>标题如同梦境剧场的剧目名，与 BZMDR 的故障斩裂标题刻意区分：本着色器不切片、不斩开：
 * <ul>
 *   <li>凝聚（{@code uReveal} 0→1）：标题由模糊的星尘雾团逐渐凝聚成清晰文字，
 *       伴随缓慢水波与月白/淡紫梦光；</li>
 *   <li>散场（{@code uDissolve} 0→1）：谢幕时标题从左下向右上不规则地散作星尘，
 *       溶解边缘发亮并迸出星屑（不裂成两半），与梦幕合拢、星海褪去同步。</li>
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
	/** 0~1 显现进度（0=仍是一团星尘，1=完全凝聚清晰）。 */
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
