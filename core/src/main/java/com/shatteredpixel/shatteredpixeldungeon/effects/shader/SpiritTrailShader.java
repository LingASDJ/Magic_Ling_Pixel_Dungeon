package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 群星契约 SpiritBow 箭矢的“幻蓝星空”拖尾 shader。
 *
 * <p>画面完全程序化生成，不依赖额外素材：</p>
 * <ul>
 *   <li>中心到边缘的幻蓝渐变（白蓝高光 → 天蓝 → 深蓝），并按椭圆分布压出彗尾形状；</li>
 *   <li>两层缓慢流动的星云噪声；</li>
 *   <li>两组带抖动与闪烁的星点，随 {@code uTime} 变化；</li>
 *   <li>{@code uLife} 控制整枚碎片的明暗，配合精灵自身的淡出实现尾迹消散。</li>
 * </ul>
 */
public class SpiritTrailShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uSeed;
	private final Uniform uLife;

	public SpiritTrailShader() {
		super();

		uTime = customUniform( "uTime" );
		uSeed = customUniform( "uSeed" );
		uLife = customUniform( "uLife" );
	}

	/** 取得（必要时编译并绑定）拖尾 shader。 */
	public static SpiritTrailShader get() {
		return Script.use( SpiritTrailShader.class );
	}

	public void setTime( float time ) {
		uTime.value1f( time );
	}

	/** 每个碎片一个随机种子，避免所有星图完全一致。 */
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

	private static final String SHADER_PATH = "shaders/spirit_trail.glsl";
}
