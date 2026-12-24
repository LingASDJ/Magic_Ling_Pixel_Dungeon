package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 雪夜猎礼 SpiritBow 箭矢的“圣诞彩带”拖尾 shader。
 *
 * <p>画面完全程序化生成，不依赖额外素材，与群星契约的蓝紫星空拖尾刻意区分：</p>
 * <ul>
 *   <li>每枚粒子随机红 / 绿主色，形成红绿交替的彩带感；</li>
 *   <li>红白斜条纹（糖果拐杖）；</li>
 *   <li>金色四角星（铃铛 / 星饰）；</li>
 *   <li>白色六角雪花；</li>
 *   <li>{@code uLife} 控制整枚碎片的明暗，配合精灵自身的淡出实现尾迹消散。</li>
 * </ul>
 */
public class SnowTrailShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSeed;
	private final Uniform uLife;

	public SnowTrailShader() {
		super();

		uTime = customUniform( "uTime" );
		uSeed = customUniform( "uSeed" );
		uLife = customUniform( "uLife" );
	}

	/** 取得（必要时编译并绑定）拖尾 shader。 */
	public static SnowTrailShader get() {
		return Script.use( SnowTrailShader.class );
	}

	public void setTime( float time ) {
		uTime.value1f( time );
	}

	/** 每个碎片一个随机种子，避免所有尾迹完全一致。 */
	public void setSeed( float seed ) {
		uSeed.value1f( seed );
	}

	/** 1 = 刚生成，0 = 完全消散。 */
	public void setLife( float life ) {
		uLife.value1f( life );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/snow_trail.glsl";
}
