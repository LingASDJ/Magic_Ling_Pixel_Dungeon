package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrSpaceSlashShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;

/**
 * 空间斩出场全屏特效。
 * 多道冷白/紫色斩击依次掠过屏幕，随后展开紫黑色空间裂隙。
 */
public class BzmdrSpaceSlashFx extends Image {

	private final float life;
	private float time;

	private BzmdrSpaceSlashFx( float life ) {
		super( Assets.Interfaces.WHITE_RECT );
		camera = PixelScene.uiCamera;
		width = camera.width;
		height = camera.height;
		x = 0f;
		y = 0f;
		updateVertices();
		this.life = Math.max( 0.2f, life );
	}

	public static void play( float life ) {
		if (GameScene.scene == null || PixelScene.uiCamera == null) return;
		BzmdrSpaceSlashFx fx = new BzmdrSpaceSlashFx( life );
		GameScene scene = GameScene.scene;
		scene.add( fx );
		scene.bringToFront( fx );
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
		if (time >= life) {
			killAndErase();
		}
	}

	@Override
	protected NoosaScript script() {
		BzmdrSpaceSlashShader shader = BzmdrSpaceSlashShader.get();
		shader.resetCamera();
		shader.setTime( time );
		shader.setProgress( Math.min( 1f, time / life ) );
		shader.setSize( width, height );
		return shader;
	}
}
