package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrSkillShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;

/** 3.0 临终礼物结算：屏幕空间全屏紫色终结冲击 + 安全点绿色屏障（无白屏/闪屏）。 */
public class BzmdrLastGiftBlastFx extends Image {

	private final int centerCell;
	private final int safeCell;
	private final float life;
	private float time;
	private float centerX, centerY, safeX, safeY, safeR = 16f;

	private BzmdrLastGiftBlastFx( int centerCell, int safeCell, float life ) {
		super( Assets.Interfaces.WHITE_RECT );
		this.centerCell = centerCell;
		this.safeCell = safeCell;
		this.life = Math.max( 0.3f, life );
		camera = PixelScene.uiCamera;
		width = camera.width;
		height = camera.height;
		x = 0f;
		y = 0f;
		updateVertices();
		updateTargets();
	}

	public static void play( int centerCell, int safeCell, float life ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null
				|| Dungeon.level == null || centerCell < 0) {
			return;
		}
		BzmdrLastGiftBlastFx fx = new BzmdrLastGiftBlastFx( centerCell, safeCell, life );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
	}

	private void updateTargets() {
		if (Dungeon.level == null || Camera.main == null || PixelScene.uiCamera == null) return;
		float uiZoom = Math.max( 0.1f, PixelScene.uiCamera.zoom );
		float cellPx = DungeonTilemap.SIZE * (Camera.main.zoom / uiZoom);
		PointF cc = DungeonTilemap.tileCenterToWorld( centerCell );
		Point cp = Camera.main.cameraToScreen( cc.x, cc.y );
		centerX = (cp.x - PixelScene.uiCamera.x) / uiZoom + PixelScene.uiCamera.scroll.x;
		centerY = (cp.y - PixelScene.uiCamera.y) / uiZoom + PixelScene.uiCamera.scroll.y;
		if (safeCell >= 0 && safeCell < Dungeon.level.length()) {
			PointF sc = DungeonTilemap.tileCenterToWorld( safeCell );
			Point sp = Camera.main.cameraToScreen( sc.x, sc.y );
			safeX = (sp.x - PixelScene.uiCamera.x) / uiZoom + PixelScene.uiCamera.scroll.x;
			safeY = (sp.y - PixelScene.uiCamera.y) / uiZoom + PixelScene.uiCamera.scroll.y;
		} else {
			safeX = centerX;
			safeY = centerY;
		}
		safeR = cellPx * 1.25f;
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
		updateTargets();
		if (time >= life) {
			killAndErase();
		}
	}

	@Override
	protected NoosaScript script() {
		BzmdrSkillShader shader = BzmdrSkillShader.get();
		shader.resetCamera();
		shader.setMode( BzmdrSkillFx.MODE_LAST_GIFT_BLAST_SCREEN );
		shader.setTime( time );
		shader.setProgress( Math.min( 1f, time / life ) );
		shader.setSize( width, height );
		shader.setCell( 1f );
		shader.setParams( centerX, centerY, safeX, safeY );
		shader.setAim( safeR );
		shader.setRays( 0f, 0f, 0f, 0f );
		shader.setRayLens( 0f, 0f, 0f, 0f );
		shader.setColors( BzmdrSkillFx.PURPLE, BzmdrSkillFx.PURPLE_LIGHT );
		return shader;
	}
}
