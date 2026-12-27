package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * 群星契约“星空塔罗牌翻面变身”特效 shader。
 *
 * <p>牌面参考极简塔罗牌：圆角粗边框、左上/右下两个圆点、中央圆环，
 * 圆内按形态绘制六角星 / 弯月；线条用冷蓝与淡金的星空质感，
 * 不使用任何美术素材，也不含任何文字。</p>
 *
 * <p>只用一个 program，通过 {@code uMode} 分支绘制两种东西：</p>
 * <ul>
 *   <li>0 = 塔罗牌：翻面时切换正反牌面，并对牌面内容加正弦扭曲；</li>
 *   <li>1 = 空间扭曲光场：同心旋转的扭曲带 + 角向星尘 + 色散，加色混合。</li>
 * </ul>
 */
public class TarotTransformShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uFlip;
	private final Uniform uLife;
	private final Uniform uFormA;
	private final Uniform uFormB;
	private final Uniform uMode;
	private final Uniform uSize;

	public TarotTransformShader() {
		super();

		uTime = customUniform( "uTime" );
		uFlip = customUniform( "uFlip" );
		uLife = customUniform( "uLife" );
		uFormA = customUniform( "uFormA" );
		uFormB = customUniform( "uFormB" );
		uMode = customUniform( "uMode" );
		uSize = customUniform( "uSize" );
	}

	public static TarotTransformShader get() {
		return Script.use( TarotTransformShader.class );
	}

	public void setTime( float value ) { uTime.value1f( value ); }
	/** 0 = 正面（当前形态），0.5 = 翻到侧面，1 = 背面（目标形态）。 */
	public void setFlip( float value ) { uFlip.value1f( value ); }
	public void setLife( float value ) { uLife.value1f( value ); }
	public void setFormA( float value ) { uFormA.value1f( value ); }
	public void setFormB( float value ) { uFormB.value1f( value ); }
	public void setMode( int value ) { uMode.value1f( value ); }
	public void setSize( float width, float height ) { uSize.value2f( width, height ); }

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/tarot_transform.glsl";
}
