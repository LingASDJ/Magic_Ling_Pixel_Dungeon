package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 墨菲斯（墨菲厄斯 / Morpheus · 梦神 · 古堡东道主）开场特效着色器：{@code MorphsIntroFx} 全屏底幕专用。
 *
 * <p>主题：<b>宇宙中的剧场开幕式</b>。星海为幕，金紫丝绒帷幕向两侧拉开，顶部金边帷幔与底部脚灯构成舞台台口；
 * 舞台中央睁开的“开场之眼”是一只被优化的宇宙巨眼（巩膜/虹膜/竖瞳、虹膜星屑、角膜高光、眼睑边缘光）。
 * 开幕阶段瞳孔在眼眶内随机乱转（saccade），像在打量剧场；四塔相继登场与墨菲斯现身时，瞳孔放大成圆形舞台窗口，
 * 透出下方的塔/墨菲斯。
 *
 * <p>与 BZMDR 的“命运纺轮 + 魂流 + 故障标题 + 落地斩击”刻意区分：本场是剧场开幕，使用帷幕/帷幔/聚光灯/脚灯/
 * 巨眼与星海舞台，不使用魂流、故障标题或斩击。
 *
 * <p>视觉时间线（{@code uProgress} 0→1，与 {@code MorphsIntroFx} 对齐，总时长 9.6s）：
 * <ul>
 *   <li>0.00~0.08：现实暗下，星海舞台与金紫帷幕渐入；</li>
 *   <li>0.08~0.26：左右帷幕向两侧拉开，露出星海舞台与巨眼；</li>
 *   <li>0.10~0.24：巨眼睁开；0.15~0.415 瞳孔乱转；</li>
 *   <li>0.42~0.86：四塔依次登场（瞳孔成为圆形舞台窗口，交由相机推近每座塔）；</li>
 *   <li>0.86~0.94：梦神墨菲斯在窗口中央登场；</li>
 *   <li>0.94~1.00：巨眼闭合、舞台淡出，回到正式战斗场景。</li>
 * </ul>
 *
 * <p>竖屏适配：眼睛、帷幕、帷幔、脚灯与舞台关系均按横/竖屏分别取值，瞳孔乱转与圆形窗口在两种比例下都保持圆形。
 *
 * <p>实现约束：与项目其它 {@link ShaderScript} 一致，GLSL 1.20 / GLSL ES 双端兼容，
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
