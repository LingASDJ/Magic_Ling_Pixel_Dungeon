package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 技能结算光效着色器：{@code BzmdrSkillFx} 专用（世界坐标，覆盖技能范围）。
 *
 * <p>风格与开场 {@link BzmdrIntroShader} 一致：紫色为主、细光痕 + 柔光晕 + 中心爆 + 扩散光环，
 * 不再画“半透明范围填充 + 亮边框”的贴纸式色块（那种多边形框不符合游戏像素/光效观感）。
 * 范围预警仍全部由游戏原始 {@code ColorTargetedCell} 色块负责，本 shader 只负责结算瞬间的紫光：
 * <ul>
 *   <li>十字：横竖两条细紫光 + 中心爆（十方斩/锁定十字）；</li>
 *   <li>X：两条对角细紫光 + 中心爆（锁定 X）；</li>
 *   <li>矩形：改为以区域中心为圆心的紫色爆裂 + 扩散细环（不画矩形框；气爆斩/5×5 审判等）；</li>
 *   <li>环/大阵：细紫光环 + 内环 + 向外扩散细环 + 中心爆（黄泉/开场杀/末日/临终）；</li>
 *   <li>射线：细紫射线（剑气/妖星）。</li>
 * </ul>
 * 只使用细线/高斯光晕/中心爆/扩散环，无大面积填充；带轻微 2px 颗粒感（灰阶抖动）贴近像素游戏。
 *
 * <p>GLSL 1.20 / Web GLSL 3.00 双端兼容，只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrSkillShader extends ShaderScript {

	private final Uniform uMode;
	private final Uniform uTime;
	private final Uniform uProgress;
	private final Uniform uSize;
	private final Uniform uCell;
	private final Uniform uParams;
	private final Uniform uAim;
	private final Uniform uColors;
	private final Uniform uColors2;
	private final Uniform uRays;
	private final Uniform uRayLens;

	public BzmdrSkillShader() {
		super();

		uMode = customUniform( "uMode" );
		uTime = customUniform( "uTime" );
		uProgress = customUniform( "uProgress" );
		uSize = customUniform( "uSize" );
		uCell = customUniform( "uCell" );
		uParams = customUniform( "uParams" );
		uAim = customUniform( "uAim" );
		uColors = customUniform( "uColors" );
		uColors2 = customUniform( "uColors2" );
		uRays = customUniform( "uRays" );
		uRayLens = customUniform( "uRayLens" );
	}

	public static BzmdrSkillShader get() {
		return Script.use( BzmdrSkillShader.class );
	}

	public void setMode( int value ) { uMode.value1f( value ); }
	public void setTime( float value ) { uTime.value1f( value ); }
	public void setProgress( float value ) { uProgress.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }
	public void setCell( float value ) { uCell.value1f( value ); }
	public void setParams( float x, float y, float z, float w ) { uParams.value4f( x, y, z, w ); }
	public void setAim( float value ) { uAim.value1f( value ); }
	/** 剑气/射线实际角度（弧度，最多 4 道）。 */
	public void setRays( float a0, float a1, float a2, float a3 ) { uRays.value4f( a0, a1, a2, a3 ); }
	/** 剑气实际长度（格，最多 4 道）。 */
	public void setRayLens( float l0, float l1, float l2, float l3 ) { uRayLens.value4f( l0, l1, l2, l3 ); }

	/** 主色与高光色（0xRRGGBB；目前统一为紫色/淡紫）。 */
	public void setColors( int color, int accent ) {
		uColors.value4f(
				((color >> 16) & 0xFF) / 255f,
				((color >> 8) & 0xFF) / 255f,
				(color & 0xFF) / 255f,
				1f );
		uColors2.value4f(
				((accent >> 16) & 0xFF) / 255f,
				((accent >> 8) & 0xFF) / 255f,
				(accent & 0xFF) / 255f,
				1f );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_skill.glsl";
}
