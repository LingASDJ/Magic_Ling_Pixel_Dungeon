package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrSkillShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;

/**
 * 3.0 临终礼物：整场一个巨大的危险预警区域，自动排除安全点所在的那一格。
 *
 * <p>不再使用全屏着色器/9x9 小格/安全点高亮/文本提示框：
 * 以世界空间地图大小的覆盖层给整张地图铺上紫红警告色，
 * 仅安全点那一格保持透明（正常地面），因此场上只有安全点没有预警。</p>
 */
public class BzmdrLastGiftFx extends Image {

	private int safeCell = -1;
	private float turns = 5f;
	private float time;
	private float safeX, safeY;
	private float safeHalf = DungeonTilemap.SIZE * 0.5f + 0.75f;

	private BzmdrLastGiftFx() {
		super( Assets.Interfaces.WHITE_RECT );
		width = Dungeon.level.width() * DungeonTilemap.SIZE;
		height = Dungeon.level.height() * DungeonTilemap.SIZE;
		x = 0f;
		y = 0f;
		updateVertices();
	}

	public static BzmdrLastGiftFx play() {
		if (GameScene.scene == null || Dungeon.level == null) return null;
		BzmdrLastGiftFx fx = new BzmdrLastGiftFx();
		GameScene.effectOnFloor( fx );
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
		if (safeCell < 0 || Dungeon.level == null || safeCell >= Dungeon.level.length()) {
			return;
		}
		PointF c = DungeonTilemap.tileCenterToWorld( safeCell );
		safeX = c.x;
		safeY = c.y;
		safeHalf = DungeonTilemap.SIZE * 0.5f + 0.75f;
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
		shader.setParams( safeX, safeY, safeHalf, turns );
		shader.setAim( 0f );
		shader.setRays( 0f, 0f, 0f, 0f );
		shader.setRayLens( 0f, 0f, 0f, 0f );
		shader.setColors( BzmdrSkillFx.PURPLE, BzmdrSkillFx.PURPLE_LIGHT );
		return shader;
	}
}
