package com.shatteredpixel.shatteredpixeldungeon.effects.shader;

import com.watabou.glscripts.Script;
import com.watabou.glwrap.Uniform;
import com.watabou.noosa.ShaderScript;

/**
 * BZMDR 古墓大厅背景（{@code environment/custom_tiles/palace_apse_bzmder.png}）常驻动态紫光。
 *
 * <p>紫色/品红区域上的动态：
 * <ul>
 *   <li><b>明暗/色相呼吸</b>：原紫色在“暗紫 ↔ 亮紫红”之间随全局呼吸（约 3s 周期）变化；</li>
 *   <li><b>两套斜向流光带</b>：宽亮带/暗带沿贴图像素坐标扫过（约 2~2.5s 周期）；</li>
 *   <li><b>紫色光晕外溢</b>：采样周围 4 个紫色像素，在紫焰边缘向外叠一圈呼吸式紫色光晕（透明/暗区也可见）。</li>
 *   <li>不含任何白色闪点/闪点效果（按需求移除）。</li>
 * </ul>
 * 只作用于紫色像素及其邻近外溢光晕，灰黑地板保持原样；alpha 原样保留（外溢光晕处额外补 alpha）。
 *
 * <p><b>时间基准</b>：调用方必须传 {@code Game.timeTotal}（游戏内累计秒，从小到大），
 * 不能传 {@code Game.realTime / 1000f}（毫秒时间戳约 1.7e9 秒，乘上频率后远超 float 精度，
 * 会导致 sin 相位错乱、动画看起来卡住/不变化）。
 *
 * <p>由 {@code AbyssBzmdrBossLevel.townBehind / townAbove} 的 {@code Tilemap.script()} 使用，
 * 作为关卡地形常驻（开场/战斗/战后都在）。
 *
 * <p>GLSL 1.20 / Web GLSL 3.00 双端兼容；需要手动采样周围像素，沿用 {@code #if __VERSION__ >= 300} 宏；
 * 只实现 {@code vec4 textEffect(vec4 texel, vec2 uv, vec2 local)}。
 */
public class BzmdrPalaceGlowShader extends ShaderScript {

	private final Uniform uTime;
	private final Uniform uTexSize;

	public BzmdrPalaceGlowShader() {
		super();
		uTime = customUniform( "uTime" );
		uTexSize = customUniform( "uTexSize" );
	}

	public static BzmdrPalaceGlowShader get() {
		return Script.use( BzmdrPalaceGlowShader.class );
	}

	/** 秒；传 {@code Game.timeTotal}（不要传 realTime/1000）。 */
	public void setTime( float value ) {
		uTime.value1f( value );
	}

	/** 背景贴图像素尺寸（palace_apse_bzmder.png = 400 x 464）。 */
	public void setTextureSize( float width, float height ) {
		uTexSize.value2f( width, height );
	}

	@Override
	protected String effectSource() {
		return loadEffect( SHADER_PATH );
	}

	private static final String SHADER_PATH = "shaders/bzmdr_palace_glow.glsl";
}
