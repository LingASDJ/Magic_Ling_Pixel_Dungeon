package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrHuangquanShader;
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
 * 2.5 碧落黄泉的内/外圈警告效果。
 *
 * <p>使用屏幕空间叠加层绘制两圈方形警告环，围绕 Boss 所在格；
 * 即使玩家被 AbsoluteBlindness 致盲、地图视野全黑，警告环仍然可见。
 * 内圈为淡紫白“碧落”，外圈为血红紫“黄泉”。</p>
 */
public class BzmdrHuangquanFx extends Image {

	private final int bossCell;
	private float time;
	private float centerX, centerY;
	private float tilePx = 16f;

	private BzmdrHuangquanFx( int bossCell ) {
		super( Assets.Interfaces.WHITE_RECT );
		this.bossCell = bossCell;
		camera = PixelScene.uiCamera;
		width = camera.width;
		height = camera.height;
		x = 0f;
		y = 0f;
		updateVertices();
		updateCenter();
	}

	public static BzmdrHuangquanFx play( int bossCell ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null || Dungeon.level == null) return null;
		BzmdrHuangquanFx fx = new BzmdrHuangquanFx( bossCell );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	public void stop() {
		killAndErase();
	}

	private void updateCenter() {
		if (Dungeon.level == null || bossCell < 0 || bossCell >= Dungeon.level.length()
				|| Camera.main == null || PixelScene.uiCamera == null) {
			return;
		}
		PointF c = DungeonTilemap.tileCenterToWorld( bossCell );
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
	}

	@Override
	protected NoosaScript script() {
		BzmdrHuangquanShader shader = BzmdrHuangquanShader.get();
		shader.resetCamera();
		shader.setTime( time );
		shader.setCenter( centerX, centerY );
		shader.setTile( tilePx );
		return shader;
	}
}
