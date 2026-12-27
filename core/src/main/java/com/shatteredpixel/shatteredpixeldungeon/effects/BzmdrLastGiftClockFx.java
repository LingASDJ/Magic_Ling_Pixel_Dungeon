package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.BzmdrSkillShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;

/**
 * 3.0 临终礼物：铺在整个地图上的半透明时钟。
 * 画在世界空间的地板层（角色/单位之下），颜色与地图背景的暗紫调融合；表盘只有 5 个倒计时点。
 */
public class BzmdrLastGiftClockFx extends Image {

	private float turns = 5f;
	private float time;

	private BzmdrLastGiftClockFx() {
		super( Assets.Interfaces.WHITE_RECT );
		width = Dungeon.level.width() * DungeonTilemap.SIZE;
		height = Dungeon.level.height() * DungeonTilemap.SIZE;
		x = 0f;
		y = 0f;
		updateVertices();
	}

	public static BzmdrLastGiftClockFx play() {
		if (GameScene.scene == null || Dungeon.level == null) return null;
		BzmdrLastGiftClockFx fx = new BzmdrLastGiftClockFx();
		GameScene.effectOnFloor( fx );
		return fx;
	}

	public void setTurns( int turns ) {
		this.turns = Math.max( 0, Math.min( 5, turns ) );
	}

	public void stop() {
		killAndErase();
	}

	@Override
	public void update() {
		super.update();
		time += Math.min( Game.elapsed, 0.1f );
	}

	@Override
	protected NoosaScript script() {
		BzmdrSkillShader shader = BzmdrSkillShader.get();
		shader.resetCamera();
		shader.setMode( BzmdrSkillFx.MODE_LAST_GIFT_CLOCK );
		shader.setTime( time );
		shader.setProgress( 1f );
		shader.setSize( width, height );
		shader.setCell( 1f );
		shader.setParams( turns, 0f, 0f, 0f );
		shader.setAim( 0f );
		shader.setRays( 0f, 0f, 0f, 0f );
		shader.setRayLens( 0f, 0f, 0f, 0f );
		shader.setColors( BzmdrSkillFx.PURPLE, BzmdrSkillFx.PURPLE_LIGHT );
		return shader;
	}
}
