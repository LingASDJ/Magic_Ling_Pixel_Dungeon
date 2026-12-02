package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SpiritTrailShader;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.Random;

/**
 * 群星契约 SpiritBow 箭矢的“幻蓝星空”拖尾碎片。
 *
 * <p>由 {@link SpiritTrailEmitter} 按固定间隔生成，碎片本身只是一张白图，
 * 颜色、星云与闪烁星点全部由 {@link SpiritTrailShader} 程序化生成，
 * 再由发射器的加色混合叠成彗尾；碎片会随时间缩小、上飘并淡出。</p>
 */
public class SpiritArrowTrail extends Image {

	/** 单枚碎片的存活时间 */
	private static final float LIFE = 0.34f;
	/** 碎片尺寸：沿飞行方向拉长，形成条状拖尾 */
	private static final float WIDTH = 22f;
	private static final float HEIGHT = 9f;

	private float age;
	private float time;
	private final float seed = Random.Float( 100f );

	/**
	 * @param spawnX 发射器给出的锚点 X（箭矢精灵左上角 + 5，与森之祝福叶粒子同一坐标来源）
	 * @param spawnY 发射器给出的锚点 Y
	 * @param angle  飞行方向角度（度）
	 */
	public SpiritArrowTrail( float spawnX, float spawnY, float angle ) {
		super( Assets.Interfaces.WHITE_RECT );

		// 素材只提供一张白图，实际画面完全由 shader 生成
		width = WIDTH;
		height = HEIGHT;
		updateVertices();
		originToCenter();

		// 锚点即箭矢中心附近，粒子以它为中心摆放
		x = spawnX - width / 2f;
		y = spawnY - height / 2f;
		this.angle = angle + Random.Float( -5f, 5f );

		// 每枚碎片的星点相位错开，叠在一起时不会同步闪烁
		time = Random.Float( 0f, 10f );

		alpha( 0.55f );
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;
		age += Game.elapsed;

		if (age >= LIFE) {
			killAndErase();
			return;
		}

		float t = age / LIFE;

		// 淡出 + 轻微上飘 + 收缩，像星尘慢慢散开
		alpha( 0.55f * (1f - t) );
		y -= Game.elapsed * 2.5f;
		scale.set( 1f - 0.35f * t );
	}

	@Override
	protected NoosaScript script() {
		SpiritTrailShader shader = SpiritTrailShader.get();

		// 关键：Game 每帧只会重置标准脚本（NoosaScript / NoosaScriptNoLighting）
		// 的相机缓存，ShaderScript 子类不在其中。若不手动重置，镜头滚动/缩放后
		// uCamera 仍是旧矩阵，拖尾会停在旧位置、与箭矢完全脱离。
		shader.resetCamera();

		shader.setTime( time );
		shader.setSeed( seed );
		shader.setLife( 1f - Math.min( 1f, age / LIFE ) );
		return shader;
	}
}
