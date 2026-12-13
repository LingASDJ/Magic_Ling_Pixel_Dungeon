package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

/**
 * 十地霜华的暴风雪雪花。
 *
 * 运动方式参考风雪交加（{@code WorstBlizzardFx} 使用的 {@link SnowParticle}）：
 * 从目标格上方斜向下落。区别是粒子更大一些、受横向风影响，
 * 并且颜色是比普通雪花更深的蓝，让暴风雪在地牢里更显眼。
 */
public class BlizzardSnowParticle extends PixelParticle {

	/** 比普通雪花（纯白）更深一点的蓝，格式为 0xRRGGBB */
	public static final int COLOR = 0x86B4E2;

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			if (!visibleAt( x, y )) {
				return;
			}
			((BlizzardSnowParticle)emitter.recycle( BlizzardSnowParticle.class )).reset( x, y );
		}
		@Override
		public boolean lightMode() {
			return true;
		}
	};


	/** 该世界坐标是否值得生成雪花：在视野内、且不是墙体 */
	private static boolean visibleAt( float x, float y ) {
		if (Dungeon.level == null) {
			return false;
		}
		int w = Dungeon.level.width();
		int cx = (int)Math.floor( x / DungeonTilemap.SIZE );
		int cy = (int)Math.floor( y / DungeonTilemap.SIZE );
		if (cx < 0 || cy < 0 || cx >= w || cy >= Dungeon.level.height()) {
			return false;
		}
		int cell = cx + cy * w;
		return cell < Dungeon.level.heroFOV.length
				&& Dungeon.level.heroFOV[cell]
				&& !Dungeon.level.solid[cell];
	}

	public BlizzardSnowParticle() {
		super();

		//寿命比普通雪花略短一点，减少移动端同屏粒子数
		lifespan = Random.Float( 0.7f, 1.2f );
		origin.set( 0.5f );
	}

	public void reset( float x, float y ) {
		revive();

		left = lifespan;

		//暴风雪是斜着吹的：横向有风，纵向落得比普通雪花更快
		speed.set( Random.Float( -24f, -10f ), Random.Float( 34f, 56f ) );

		this.x = x - speed.x * lifespan;
		this.y = y - speed.y * lifespan;

		//比普通雪花（1 像素）稍大一点，粒子变少后仍然看得清
		scale.set( Random.Float( 1.5f, 2.6f ) );

		color( COLOR );
		am = 0;
	}


	@Override
	public void update() {
		super.update();

		float p = left / lifespan;

		//快速淡入，慢慢淡出
		float fadeIn = Math.min( 1f, (1f - p) * 6f );
		float fadeOut = Math.min( 1f, p / 0.35f );
		am = fadeIn * fadeOut;
	}
}
