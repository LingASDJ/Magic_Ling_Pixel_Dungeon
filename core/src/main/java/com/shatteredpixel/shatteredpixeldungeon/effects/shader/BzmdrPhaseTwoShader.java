package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 二阶段转换·场景内特效着色器（{@code BzmdrPhaseTwoFx} 用；世界坐标，非全屏）。
 *
 * <p>Boss 闪现到 212 后，以它为中心展开一圈紫色/紫红色“死亡之环”与向上升腾的魂流/光柱，
 * 不做全屏暗幕或全屏闪：只覆盖 Boss 周围约 11×11 格，转场结束即淡出，场景其余部分保持可见。
 * 颜色从紫色（与开场同色系）在转场后段过渡到紫红/洋红，呼应 Boss 二阶段红黑外观。
 *
 * <p>元素保持简洁：向外扩散的细环、中心光柱、向上升腾的魂流、地面柔环、中心爆闪；
 * 无大面积填充、无刻线/眼/裂纹等杂纹；带轻微 2px 颗粒感。
 *
 * <p>GLSL 1.20 / Web GLSL 3.00 双端兼容，只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrPhaseTwoShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;
	private final Uniform uCell;
	private final Uniform uColors;
	private final Uniform uColors2;
	private final Uniform uColors3;

	public BzmdrPhaseTwoShader() {
		super();

		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
		uCell = customUniform( "uCell" );
		uColors = customUniform( "uColors" );
		uColors2 = customUniform( "uColors2" );
		uColors3 = customUniform( "uColors3" );
	}

	public static BzmdrPhaseTwoShader get() {
		return Script.use( BzmdrPhaseTwoShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setProgress( float value ) { uProgress.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	public void setCell( float value ) { uCell.value1f( value ); }

	/** 主色（紫）、高光（淡紫）、二阶段强调色（紫红/洋红），均为 0xRRGGBB。 */
	public void setColors( int base, int light, int accent ) {
		uColors.value4f(
				((base >> 16) & 0xFF) / 255f,
				((base >> 8) & 0xFF) / 255f,
				(base & 0xFF) / 255f,
				1f );
		uColors2.value4f(
				((light >> 16) & 0xFF) / 255f,
				((light >> 8) & 0xFF) / 255f,
				(light & 0xFF) / 255f,
				1f );
		uColors3.value4f(
				((accent >> 16) & 0xFF) / 255f,
				((accent >> 8) & 0xFF) / 255f,
				(accent & 0xFF) / 255f,
				1f );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_phase_two.glsl";
}
