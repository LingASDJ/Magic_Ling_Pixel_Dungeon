package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.SwordFxShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;

/**
 * 霜烬：以施放者为中心的红色冲击波。
 *
 * <p>由 {@link SwordFxShader} 的红色冲击波模式程序化绘制，取代原先带冰蓝配色的
 * 恶魔冲击波，让霜烬整体呈现红色。</p>
 */
public class RedBurstFx extends Image {

	private static final float LIFE = 0.55f;

	private float age;

	public static void play( int cell, float size ) {
		play( DungeonTilemap.tileCenterToWorld( cell ), size );
	}

	public static void play( PointF center, float size ) {
		if (GameScene.scene == null || center == null) return;
		GameScene.effect( new RedBurstFx( center, size ) );
	}

	private RedBurstFx( PointF center, float size ) {
		super( Assets.Interfaces.WHITE_RECT );

		width = size;
		height = size;
		updateVertices();
		originToCenter();

		x = center.x - size / 2f;
		y = center.y - size / 2f;
	}

	@Override
	public void update() {
		super.update();

		age += Game.elapsed;
		if (age >= LIFE) {
			killAndErase();
			return;
		}

		// 末尾淡出，和冲击波一起消散
		float p = age / LIFE;
		if (p > 0.7f) {
			alpha( 1f - (p - 0.7f) / 0.3f );
		}
	}

	@Override
	protected NoosaScript script() {
		SwordFxShader shader = SwordFxShader.get();
		shader.resetCamera();

		shader.setMode( 2 );
		shader.setTime( age );
		shader.setProgress( Math.min( 1f, age / LIFE ) );
		shader.setSize( width, height );

		return shader;
	}
}
