package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 开场特效着色器：{@code BzmdrIntroFx} 全屏底幕专用。
 *
 * <p>主题：Bzmdr 是“维系者”，掌管死亡；玩家死亡后的重生由他维系。
 * 视觉时间线（{@code uProgress} 0→1）：
 * <ul>
 *   <li>0.00~0.14：暗紫黑幕渐入，紫黑色魂流从四周向中心汇聚；</li>
 *   <li>0.06~0.56：死亡之环（命运纺轮）向中心收缩，内环刻度反向旋转（死亡降临）；</li>
 *   <li>0.56~0.70：环收至最小，中心化为深渊/瞳孔（死亡）；</li>
 *   <li>0.26~0.34：暗幕变薄（0.90→0.28），露出场景与现身的 Bzmdr；环/魂流/魂柱等紫色特效继续保留；</li>
 *   <li>0.34~0.474：标题被斩开/仅标题消失（由 BzmdrIntroFx 处理），本底幕的紫环、魂流、中心魂柱
 *       （死亡维系者：向上升腾的亡魂流）继续显示；</li>
 *   <li>0.474~0.825：Bzmdr 落地、血条显示、落地拔刀（2.0s）；底幕的死亡之环与魂柱/魂流继续环绕 Boss，
 *       不再于拔刀时触发脉冲/闪白，保证拔刀动画清晰可见；</li>
 *   <li>0.78~0.98：拔刀完成后（0.825 起）重生脉冲自中心炸开，环向外扩张，紫黑转血红再转苍白，射线与魂尘迸发；</li>
 *   <li>0.90~1.00：Boss 拔刀完成后停留约 1s，底幕（含环/魂流/脉冲）整体淡出，交回场景正式开战。</li>
 * </ul>
 * 颜色与一阶段（紫黑）/二阶段（红黑）Boss 配色保持一致。
 *
 * <p>实现约束：与项目其它 {@link ShaderScript} 一致，GLSL 1.20 / GLSL ES 3.00 双端兼容，
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}；{@code local} 为全屏
 * {@code Image} 的本地像素坐标，{@code uSize} 为其像素宽高。
 */
public class BzmdrIntroShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;

	public BzmdrIntroShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
	}

	public static BzmdrIntroShader get() {
		return Script.use( BzmdrIntroShader.class );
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

	private static final String SHADER_PATH = "shaders/bzmdr_intro.glsl";
}
