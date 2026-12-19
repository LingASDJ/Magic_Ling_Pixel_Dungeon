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

/**
 * 3.0 临终礼物屏幕空间预警：全屏危险暗紫/紫红暗角 + 安全点绿色光印 + 底部 5 回合倒计时点。
 * 预警持续整个临终礼物阶段，由 BZMDR 设置/更新安全点并 stop()。
 */
public class BzmdrLastGiftFx extends Image {

	private int safeCell = -1;
	private float turns = 5f;
	private float time;
	private float safeX, safeY, safeR = 16f;

	private BzmdrLastGiftFx() {
		super( Assets.Interfaces.WHITE_RECT );
		camera = PixelScene.uiCamera;
		width = camera.width;
		height = camera.height;
		x = 0f;
		y = 0f;
		updateVertices();
	}

	public static BzmdrLastGiftFx play() {
		if (GameScene.scene == null || PixelScene.uiCamera == null) return null;
		BzmdrLastGiftFx fx = new BzmdrLastGiftFx();
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	public void setSafeCell( int safeCell ) {
		this.safeCell = safeCell;
		updateSafe();
	}

	public void setTurns( int turns ) {
		this.turns = Math.max( 0, Math.min( 5, turns ) );
	}

	public void stop() {
		killAndErase();
	}

	private void updateSafe() {
		if (safeCell < 0 || Dungeon.level == null || safeCell >= Dungeon.level.length()
				|| Camera.main == null || PixelScene.uiCamera == null) {
			return;
		}
		PointF c = DungeonTilemap.tileCenterToWorld( safeCell );
		Point sp = Camera.main.cameraToScreen( c.x, c.y );
		float uiZoom = Math.max( 0.1f, PixelScene.uiCamera.zoom );
		safeX = (sp.x - PixelScene.uiCamera.x) / uiZoom + PixelScene.uiCamera.scroll.x;
		safeY = (sp.y - PixelScene.uiCamera.y) / uiZoom + PixelScene.uiCamera.scroll.y;
		safeR = DungeonTilemap.SIZE * (Camera.main.zoom / uiZoom) * 1.25f;
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
		updateSafe();
	}

	@Override
	protected NoosaScript script() {
		BzmdrSkillShader shader = BzmdrSkillShader.get();
		shader.resetCamera();

		shader.setMode( BzmdrSkillFx.MODE_LAST_GIFT_WARN );
		shader.setTime( time );
		shader.setProgress( 1f );
		shader.setSize( width, height );
		shader.setCell( 1f );
		shader.setParams( safeX, safeY, safeR, turns );
		shader.setAim( 0f );
		shader.setRays( 0f, 0f, 0f, 0f );
		shader.setRayLens( 0f, 0f, 0f, 0f );
		shader.setColors( BzmdrSkillFx.PURPLE, BzmdrSkillFx.PURPLE_LIGHT );
		return shader;
	}
}
