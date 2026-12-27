package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 开场标题 PNG 的“赛博故障”着色器（{@code BzmdrIntroFx.GlitchTitle} 用）。
 *
 * <p>针对标题图片做：
 * <ul>
 *   <li>RGB 通道错位（红/蓝分离，故障色边）；</li>
 *   <li>水平切片错位（按贴图行随机整行抖动，时间驱动，突发性“赛博故障”）；</li>
 *   <li>扫描线 + 2px 颗粒；</li>
 *   <li>被 Bzmdr 斩开：沿一条斜线出现紫白刀光，标题被分成两半向两侧分离并淡出（{@code uCut} 0→1）。</li>
 * </ul>
 * 文字本身不再由 {@code RenderedTextBlock} 渲染（{@code intro_title} 文本已移除），
 * 副标题仍由原纯文本渲染（不经过本 shader）。
 *
 * <p>需要手动多次采样纹理，沿用项目 {@code #if __VERSION__ >= 300} 的 texture/texture2D 宏；
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrGlitchShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uGlitch;
	private final Uniform uCut;
	private final Uniform uFade;

	public BzmdrGlitchShader() {
		super();

		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uGlitch = customUniform( "uGlitch" );
		uCut = customUniform( "uCut" );
		uFade = customUniform( "uFade" );
	}

	public static BzmdrGlitchShader get() {
		return Script.use( BzmdrGlitchShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	/** 0~1 故障强度（越大切片错位/RGB 分离越强）。 */
	public void setGlitch( float value ) { uGlitch.value1f( value ); }
	/** 0~1 被斩开进度（0=完整；0→0.15 出现刀光；0.15→0.7 两半分离；0.62→1 淡出）。 */
	public void setCut( float value ) { uCut.value1f( value ); }
	/** 整体透明度 0~1。 */
	public void setFade( float value ) { uFade.value1f( value ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_glitch.glsl";
}
