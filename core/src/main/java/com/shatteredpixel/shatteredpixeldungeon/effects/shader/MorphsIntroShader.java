package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 墨菲斯（墨菲厄斯 / Morpheus · 古堡的东道主 / 梦神）梦魇开场着色器：{@code MorphsIntroFx} 全屏遮罩专用。
 *
 * <p>墨菲斯是古堡真正的东道主、不可名状的外神、执掌梦境的梦神。本场以“噩梦”呈现，
 * 与 BZMDR 的“命运纺轮 + 魂流 + 故障标题 + 落地斩击”区分：黑暗中的群眼、黑雾中升起的哥特古堡与猩红窗眼、
 * 血月蚀空、被梦涡拖入中央的星海，最后画面中央睁开一只巨眼——竖瞳中墨菲斯由虚到实降临。
 * 保留并异化现有星海/弯月/梦泡/星云/梦涡梦境语汇，配色与关卡现有 GalaxyBackGround 保持一致，不替换现有梦境玩法。
 *
 * <p>视觉时间线（{@code uProgress} 0→1，与 {@code MorphsIntroFx} 对齐）：
 * <ul>
 *   <li>0.00~0.08：现实暗下，紫黑梦雾渗入；</li>
 *   <li>0.08~0.30：噩梦成形：古堡尖塔升起、群眼睁开、血月与星海梦涡显现；</li>
 *   <li>0.24~0.42：标题 PNG 由黑雾/余烬凝聚（{@link MorphsTitleShader}），副标题淡入；</li>
 *   <li>0.46~0.62：中央巨眼睁开，竖瞳透出墨菲斯（0.48~0.64 由虚到实）；</li>
 *   <li>0.64~0.89：巨眼闭合、古堡与梦涡沉没，标题燃尽（0.68~0.84）；</li>
 *   <li>0.88~0.995：噩梦褪去，回到现实场景；1.0 结束。</li>
 * </ul>
 *
 * <p>实现约束：与项目其它 {@link ShaderScript} 一致，GLSL 1.20 / GLSL ES 3.00 双端兼容，
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}；{@code local} 为全屏
 * {@code Image} 的本地像素坐标，{@code uSize} 为其像素宽高。
 */
public class MorphsIntroShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;

	public MorphsIntroShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
	}

	public static MorphsIntroShader get() {
		return Script.use( MorphsIntroShader.class );
	}

	/** 持续动画时间（秒）。 */
	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 开场总进度 0~1。 */
	public void setProgress( float value ) {
		uProgress.value1f( value );
	}

	/** 全屏区域的像素宽高（用于归一化 {@code local}）。 */
	public void setSize( float width, float height ) {
		uSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/morphs_intro.glsl";
}
