package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlizzardSnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

/**
 * 十地霜华的持续暴风雪特效。
 *
 * 参考风雪交加（{@code WorstBlizzardFx} + {@link BlobEmitter}）的飘雪方式：
 * 每隔一小段时间就给范围内的可见格子补一片雪花，这样即使目标站着不动，
 * 暴风雪也一直在下。
 *
 * 不过每次补粒子都有总量上限（见 {@link #MAX_PARTICLES}），范围越大、
 * 单个格子被选中的概率越低。这样 7x7 的大范围也不会让安卓端同屏粒子数失控。
 *
 * 与 blob 不同的是，暴风雪的范围是 {@link Blizzard} buff 上记录的矩形，
 * 因此这里直接按矩形范围发射。buff 消失后停止补充雪花，
 * 让已经飘着的雪花自然落完再从特效层移除。
 */
public class BlizzardEmitter extends Emitter {

	/** 补粒子的间隔，比风雪交加稍长以减轻移动端压力 */
	private static final float INTERVAL = 0.07f;

	/** 每次补粒子最多生成的数量，范围再大也不会更密 */
	private static final int MAX_PARTICLES = 22;

	private final Blizzard blizzard;

	public BlizzardEmitter( Blizzard blizzard ) {
		super();

		this.blizzard = blizzard;
		pour( BlizzardSnowParticle.FACTORY, INTERVAL );
	}

	@Override
	public void update() {
		//buff 被移除（持续时间结束、换层、读档等）时不再补充新雪花
		if (on && !buffActive()) {
			on = false;
		}

		super.update();

		//最后一个雪花落完，把发射器自己也从特效层移除
		if (!on && countLiving() == 0) {
			killAndErase();
		}
	}

	private boolean buffActive() {
		return blizzard != null
				&& blizzard.target != null
				&& blizzard.target.buff( Blizzard.class ) == blizzard;
	}

	@Override
	protected void emit( int index ) {
		if (blizzard == null || Dungeon.level == null) {
			return;
		}

		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		int cx = blizzard.center % w;
		int cy = blizzard.center / w;
		int halfW = blizzard.rectW / 2;
		int halfH = blizzard.rectH / 2;

		int left = Math.max( 0, cx - halfW );
		int right = Math.min( w - 1, cx + halfW );
		int top = Math.max( 0, cy - halfH );
		int bottom = Math.min( h - 1, cy + halfH );

		int cells = Math.max( 0, right - left + 1 ) * Math.max( 0, bottom - top + 1 );
		if (cells <= 0) {
			return;
		}

		//范围越大，单个格子被选中的概率越低，保证每次补粒子的总量不超过上限
		float chance = Math.min( 1f, MAX_PARTICLES / (float)cells );

		for (int y = top; y <= bottom; y++) {
			for (int x = left; x <= right; x++) {
				if (chance < 1f && Random.Float() >= chance) {
					continue;
				}
				float px = (x + Random.Float( 0.1f, 0.9f )) * DungeonTilemap.SIZE;
				float py = (y + Random.Float( 0.1f, 0.9f )) * DungeonTilemap.SIZE;
				//FACTORY 内部会过滤掉视野外和墙体的格子
				BlizzardSnowParticle.FACTORY.emit( this, index, px, py );
			}
		}
	}
}
