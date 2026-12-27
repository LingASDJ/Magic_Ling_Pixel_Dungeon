package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrRoseShatterShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;

/**
 * 玫瑰结界（玫瑰秘卷）被 BZMDR 斩碎时的着色器特效。
 */
public class BzmdrRoseShatterFx extends Image {

	private static final float LIFE = 0.80f;

	private final int targetCell;
	private float time;
	private float centerX, centerY;
	private float tilePx = 16f;

	private BzmdrRoseShatterFx( int targetCell ) {
		super( Assets.Interfaces.WHITE_RECT );
		this.targetCell = targetCell;
		camera = PixelScene.uiCamera;
		width = camera.width;
		height = camera.height;
		x = 0f;
		y = 0f;
		updateVertices();
		updateCenter();
	}

	public static void play( int targetCell ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null || Dungeon.level == null) return;
		BzmdrRoseShatterFx fx = new BzmdrRoseShatterFx( targetCell );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
	}

	private void updateCenter() {
		if (Dungeon.level == null || targetCell < 0 || targetCell >= Dungeon.level.length()
				|| Camera.main == null || PixelScene.uiCamera == null) {
			return;
		}
		PointF c = DungeonTilemap.tileCenterToWorld( targetCell );
		Point sp = Camera.main.cameraToScreen( c.x, c.y );
		float uiZoom = Math.max( 0.1f, PixelScene.uiCamera.zoom );
		centerX = (sp.x - PixelScene.uiCamera.x) / uiZoom + PixelScene.uiCamera.scroll.x;
		centerY = (sp.y - PixelScene.uiCamera.y) / uiZoom + PixelScene.uiCamera.scroll.y;
		tilePx = DungeonTilemap.SIZE * (Camera.main.zoom / uiZoom);
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
		updateCenter();
		if (time >= LIFE) {
			killAndErase();
		}
	}

	@Override
	protected NoosaScript script() {
		BzmdrRoseShatterShader shader = BzmdrRoseShatterShader.get();
		shader.resetCamera();
		shader.setTime( time );
		shader.setProgress( Math.min( 1f, time / LIFE ) );
		shader.setCenter( centerX, centerY );
		shader.setTile( tilePx );
		return shader;
	}
}
