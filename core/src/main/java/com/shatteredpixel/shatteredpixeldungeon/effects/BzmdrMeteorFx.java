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
 * 2.3 流星下落特效：屏幕空间，从屏幕左上角斜向飞到目标格（目标格实时跟随镜头）。
 * 底色/高光与 Bzmdr 紫色系一致；落地后的冲击由 {@link BzmdrSkillFx#burstMeteorImpact} 播放。
 */
public class BzmdrMeteorFx extends Image {

	private final int targetCell;
	private final float life;
	private float time;
	private float targetX, targetY;

	private BzmdrMeteorFx( int targetCell, float life ) {
		super( Assets.Interfaces.WHITE_RECT );
		this.targetCell = targetCell;
		this.life = Math.max( 0.3f, life );

		camera = PixelScene.uiCamera;
		width = camera.width;
		height = camera.height;
		x = 0f;
		y = 0f;
		updateVertices();
		updateTarget();
	}

	public static BzmdrMeteorFx play( int targetCell, float life ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null
				|| Dungeon.level == null || targetCell < 0) {
			return null;
		}
		BzmdrMeteorFx fx = new BzmdrMeteorFx( targetCell, life );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
		return fx;
	}

	private void updateTarget() {
		if (Dungeon.level == null || targetCell < 0 || targetCell >= Dungeon.level.length()
				|| Camera.main == null || PixelScene.uiCamera == null) {
			return;
		}
		PointF c = DungeonTilemap.tileCenterToWorld( targetCell );
		Point sp = Camera.main.cameraToScreen( c.x, c.y );
		float uiZoom = Math.max( 0.1f, PixelScene.uiCamera.zoom );
		targetX = (sp.x - PixelScene.uiCamera.x) / uiZoom + PixelScene.uiCamera.scroll.x;
		targetY = (sp.y - PixelScene.uiCamera.y) / uiZoom + PixelScene.uiCamera.scroll.y;
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
		updateTarget();
		if (time >= life) {
			// 落地冲击由流星视觉本体在真正到达目标时触发，保证每颗流星落地都有冲击效果，
			// 不再依赖可能因玩家死亡/延迟动作清理而被跳过的回合回调。
			BzmdrSkillFx.burstMeteorImpact( targetCell, 0.55f );
			killAndErase();
		}
	}

	@Override
	protected NoosaScript script() {
		BzmdrSkillShader shader = BzmdrSkillShader.get();
		shader.resetCamera();

		shader.setMode( BzmdrSkillFx.MODE_METEOR_FALL );
		shader.setTime( time );
		shader.setProgress( Math.min( 1f, time / life ) );
		shader.setSize( width, height );
		shader.setCell( 1f );
		shader.setParams( targetX, targetY, 0f, 0f );
		shader.setAim( 0f );
		shader.setRays( 0f, 0f, 0f, 0f );
		shader.setRayLens( 0f, 0f, 0f, 0f );
		shader.setColors( BzmdrSkillFx.PURPLE, BzmdrSkillFx.PURPLE_LIGHT );
		return shader;
	}
}
