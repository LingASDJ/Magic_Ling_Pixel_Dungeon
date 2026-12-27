package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrPortalShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;

/**
 * BZMDR 战后的紫色漩涡传送门（持续播放，直到离开该楼层）。
 * 世界坐标特效：固定在 BZMDR 倒下的格子中心。
 */
public class BzmdrPortalFx extends Image {

	private static final float SIZE = 46f;

	private float time;

	private BzmdrPortalFx( int cell ) {
		super( Assets.Interfaces.WHITE_RECT );
		width = height = SIZE;
		updateVertices();
		originToCenter();

		PointF center = DungeonTilemap.tileCenterToWorld( cell );
		x = center.x - SIZE / 2f;
		y = center.y - SIZE / 2f;
	}

	public static BzmdrPortalFx spawn( int cell ) {
		if (GameScene.scene == null || Dungeon.level == null
				|| cell < 0 || cell >= Dungeon.level.length()) {
			return null;
		}
		BzmdrPortalFx fx = new BzmdrPortalFx( cell );
		GameScene.effect( fx );
		return fx;
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
	}

	@Override
	protected NoosaScript script() {
		BzmdrPortalShader shader = BzmdrPortalShader.get();
		shader.resetCamera();
		shader.setTime( time );
		return shader;
	}
}
