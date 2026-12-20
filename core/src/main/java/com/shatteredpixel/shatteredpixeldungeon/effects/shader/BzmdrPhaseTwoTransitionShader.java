package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 二阶段转换的全屏叠加层着色器（{@code BzmdrPhaseTwoFx} 用，屏幕坐标）。
 *
 * <p>叠加在场景之上，按 uEnergy / uDistort / uShock 三个强度参数绘制：
 * <ul>
 *   <li><b>汇聚死灵能量</b>（uEnergy）：绕屏幕中心的向心魂流、收缩光环、中心魂柱与光核；</li>
 *   <li><b>画面扭曲</b>（uDistort）：覆盖整个屏幕的波浪条纹、涟漪、横向故障切片（紫色/淡紫半透明叠层；
 *       同时 Fx 还会让世界镜头缩放抖动，形成整屏“扭曲”观感）；</li>
 *   <li><b>落地冲击波</b>（uShock 0→1）：从中心向外扩散的紫色冲击环、次级环与局部爆闪（不是全屏白闪）。</li>
 * </ul>
 *
 * <p>颜色使用 Bzmdr 紫色系（base/light/accent），只做紫色主题，不做大面积白色。
 * GLSL 1.20 / Web GLSL 3.00 双端兼容；只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrPhaseTwoTransitionShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSize;
	private final Uniform uEnergy;
	private final Uniform uDistort;
	private final Uniform uShock;
	private final Uniform uColors;
	private final Uniform uColors2;
	private final Uniform uColors3;

	public BzmdrPhaseTwoTransitionShader() {
		super();
		uTime = customUniform( "uTime" );
		uSize = customUniform( "uSize" );
		uEnergy = customUniform( "uEnergy" );
		uDistort = customUniform( "uDistort" );
		uShock = customUniform( "uShock" );
		uColors = customUniform( "uColors" );
		uColors2 = customUniform( "uColors2" );
		uColors3 = customUniform( "uColors3" );
	}

	public static BzmdrPhaseTwoTransitionShader get() {
		return Script.use( BzmdrPhaseTwoTransitionShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	public void setEnergy( float value ) { uEnergy.value1f( value ); }
	public void setDistort( float value ) { uDistort.value1f( value ); }
	public void setShock( float value ) { uShock.value1f( value ); }

	/** 主色（紫）、高光（淡紫）、强调色（紫红）。 */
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

	private static final String SHADER_PATH = "shaders/bzmdr_phase_two_transition.glsl";
}
