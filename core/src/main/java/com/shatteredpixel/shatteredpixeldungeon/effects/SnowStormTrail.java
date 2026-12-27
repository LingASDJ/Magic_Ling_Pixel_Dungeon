package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SnowStormShader;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;

/**
 * 雪夜猎礼浮空时脚下的暴风雪拖尾：程序化雪雾 + 流动风雪条纹 + 亮雪点，
 * 短寿命内淡出，连续生成形成拖尾。
 */
public class SnowStormTrail extends Image {

	private final float life;
	private float age = 0f;

	public SnowStormTrail( float cx, float cy, float w, float h, float life ) {
		super( Assets.Interfaces.WHITE_RECT );
		// 保持整图 UV（shader 按 uv 0..1 绘制），只改顶点尺寸
		width = w;
		height = h;
		updateVertices();
		originToCenter();

		this.life = life;
		x = cx - w / 2f;
		y = cy - h / 2f;
		alpha( 1f );
	}

	@Override
	protected NoosaScript script() {
		SnowStormShader shader = SnowStormShader.get();
		shader.resetCamera();
		shader.setTime( age );
		shader.setLife( Math.max( 0f, 1f - age / life ) );
		return shader;
	}

	@Override
	public void update() {
		super.update();
		age += Game.elapsed;
		if (age >= life) {
			killAndErase();
		}
	}
}
