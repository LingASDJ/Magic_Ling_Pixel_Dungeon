package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.DemonicWillShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;

/**
 * 恶魔旨意：施放或侵蚀扩散时的一次性暗红冲击波。
 */
public class DemonicBurstFx extends Image {

	private static final float LIFE = 0.55f;

	private float age;

	/** 在某格中心播放一次冲击波，size 为冲击波的像素直径 */
	public static void play( int cell, float size ) {
		play( DungeonTilemap.tileCenterToWorld( cell ), size );
	}

	public static void play( PointF center, float size ) {
		if (GameScene.scene == null) return;

		DemonicBurstFx fx = new DemonicBurstFx( center, size );
		GameScene.effect( fx );
	}

	private DemonicBurstFx( PointF center, float size ) {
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
		}
	}

	@Override
	public void draw() {
		Blending.setLightMode();
		super.draw();
		Blending.setNormalMode();
	}

	@Override
	protected NoosaScript script() {
		DemonicWillShader shader = DemonicWillShader.get();
		shader.resetCamera();

		float progress = Math.max( 0f, Math.min( 1f, age / LIFE ) );

		shader.setMode( 2 );
		shader.setTime( age );
		shader.setSize( width, height );
		shader.setProgress( progress );
		shader.setAlpha( 1f - progress );

		return shader;
	}
}
