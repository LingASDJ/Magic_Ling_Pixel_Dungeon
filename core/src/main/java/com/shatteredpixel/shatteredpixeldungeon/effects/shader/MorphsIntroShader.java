package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 墨菲斯（墨菲厄斯 / Morpheus · 梦神 / 梦境的剧团长）开场特效着色器：{@code MorphsIntroFx} 全屏底幕专用。
 *
 * <p>主题：墨菲斯是游戏中唯一的外神级 Boss，也是希腊神话中的梦神；在本作中祂是古堡剧院的剧团长。
 * 本场以“梦境剧场开幕”呈现，与 BZMDR 的“命运纺轮 + 魂流 + 故障标题 + 落地斩击”刻意区分：
 * 转场使用闭合的紫绒梦幕/台口向两侧拉开（演出开幕）与谢幕合拢；舞台由台口帷幔、追光、脚灯与
 * 星海、弯月、梦泡、星云、双旋臂梦涡构成；梦神通过舞台中央的梦窗/聚光由虚到实浮现，再随谢幕退回现实。
 * 星海/弯月/梦泡/梦涡等梦境元素与关卡现有 GalaxyBackGround 的紫蓝金星空保持一致，不替换现有梦境玩法。
 *
 * <p>视觉时间线（{@code uProgress} 0→1，与 {@code MorphsIntroFx} 对齐）：
 * <ul>
 *   <li>0.00~0.10：现实场景 → 紫色梦雾涌起，闭合的梦幕/台口淡入；</li>
 *   <li>0.10~0.30：梦幕向两侧拉开（演出开幕），星海舞台、弯月、梦泡、星云与梦涡亮起；</li>
 *   <li>0.28~0.48：标题 PNG 由星尘凝聚（{@link MorphsTitleShader}），副标题淡入；</li>
 *   <li>0.46~0.58：舞台中央梦窗/聚光打开，露出墨菲斯并由虚到实显形（0.48~0.62）；</li>
 *   <li>0.64~0.86：梦幕合拢谢幕，梦境淡出；标题散作星尘（0.64~0.80）；</li>
 *   <li>0.86~0.99：梦幕/梦雾淡去，回到现实场景；1.0 结束。</li>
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
