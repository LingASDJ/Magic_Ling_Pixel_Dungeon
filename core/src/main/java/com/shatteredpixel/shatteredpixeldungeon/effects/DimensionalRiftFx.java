package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.shader.DimensionalRiftShader;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.List;

/**
 * 强魔裂空（DimensionalRift）的空间撕裂特效。
 *
 * <p>演出流程：</p>
 * <ol>
 *   <li>起点张开一道空间裂隙，英雄被吸进去（缩小淡出）；</li>
 *   <li>沿瞬移路线依次撕开路径；</li>
 *   <li>英雄从落点裂隙中瞬移出来（放大淡入）；</li>
 *   <li>落点炸开较大的裂隙与紫色冲击环、闪光；</li>
 *   <li>“曲速穿梭”天赋追加青色时间环（层数随天赋点数增加）；</li>
 *   <li>“动力蓄能”天赋追加金色能量脉冲；</li>
 *   <li>“强效穿梭”提升距离的同时让裂隙更大更亮。</li>
 * </ol>
 *
 * <p>镜头完全不干预，沿用游戏原本的自适应跟随。</p>
 */
public class DimensionalRiftFx extends Group {

	private static final int MODE_TEAR = 0;
	private static final int MODE_RING = 1;
	private static final int MODE_TIME = 2;
	private static final int MODE_KINETIC = 3;
	private static final int MODE_FLASH = 4;

	/** 英雄被吸进裂隙的时间 */
	private static final float IN_TIME = 0.14f;
	/** 英雄从落点裂隙出来的时间 */
	private static final float OUT_TIME = 0.18f;
	/** 出现时缩放的起点 */
	private static final float MIN_SCALE = 0.35f;

	/** 被吸入/弹出的英雄精灵 */
	private final CharSprite heroSprite;
	/** 落点格 */
	private final int dest;

	private float age;
	private boolean teleported;
	private boolean restored;

	/**
	 * 播放一次强魔裂空特效，并控制英雄的“进去/出来”动画。
	 *
	 * @param origin     传送起点格
	 * @param dest       传送落点格
	 * @param path       瞬移经过的格子（含起点与落点）
	 * @param swiftPts   “强效穿梭”天赋点数
	 * @param curvedPts  “曲速穿梭”天赋点数
	 * @param kineticPts “动力蓄能”天赋点数
	 * @param heroSprite 英雄精灵，可为 null
	 * @return 是否成功播放（false 时调用方需要自行把精灵放到落点）
	 */
	public static boolean play( int origin, int dest, List<Integer> path,
			int swiftPts, int curvedPts, int kineticPts, CharSprite heroSprite ) {
		if (GameScene.scene == null) return false;

		DimensionalRiftFx fx = new DimensionalRiftFx( origin, dest, path,
				swiftPts, curvedPts, kineticPts, heroSprite );
		//放在迷雾之上，穿墙瞬移时撕裂轨迹不会被未探索区域的黑雾挡住
		GameScene.effectGroupOverFog( fx );
		return true;
	}

	private DimensionalRiftFx( int origin, int dest, List<Integer> path,
			int swiftPts, int curvedPts, int kineticPts, CharSprite heroSprite ) {
		this.heroSprite = heroSprite;
		this.dest = dest;

		PointF oc = DungeonTilemap.tileCenterToWorld( origin );
		PointF dc = DungeonTilemap.tileCenterToWorld( dest );

		//缩放围绕精灵中心进行，这样英雄是原位被吸进去、原位从落点冒出来
		if (heroSprite != null) {
			heroSprite.originToCenter();
		}

		float boost = Math.min( 1f, swiftPts / 4f );

		//起点裂隙
		add( new Rift( MODE_TEAR, 20f + 6f * boost, 34f + 10f * boost,
				oc.x, oc.y, 0f, 0f, 0.55f, 0.3f + Random.Float( 3f ), false ) );

		//路径裂隙：从起点依次延伸到落点
		if (path != null) {
			for (int i = 1; i < path.size(); i++) {
				int cell = path.get( i );
				//落点格已经有更大的裂隙了，这里跳过避免叠在一起
				if (cell == dest) continue;

				PointF c = DungeonTilemap.tileCenterToWorld( cell );
				PointF prev = DungeonTilemap.tileCenterToWorld( path.get( i - 1 ) );

				float ang = PointF.angle( prev, c ) * (180f / (float)Math.PI) + 90f;
				float delay = 0.015f * i;

				add( new Rift( MODE_TEAR, 12f, 22f, c.x, c.y, ang,
						delay, 0.28f, Random.Float( 10f ), false ) );
			}
		}

		//落点裂隙：等英雄进入裂隙后才在落点炸开
		add( new Rift( MODE_TEAR, 24f + 6f * boost, 40f + 10f * boost,
				dc.x, dc.y, 0f, IN_TIME, 0.62f, 5f + Random.Float( 3f ), false ) );

		//落点冲击环与闪光
		add( new Rift( MODE_RING, 42f + 10f * boost, 42f + 10f * boost,
				dc.x, dc.y, 0f, IN_TIME + 0.02f, 0.50f, Random.Float( 6f ), true ) );
		add( new Rift( MODE_FLASH, 32f, 32f,
				dc.x, dc.y, 0f, IN_TIME + 0.02f, 0.26f, Random.Float( 6f ), true ) );

		//曲速穿梭：落地后的时间气泡，层数随天赋点数增加
		if (curvedPts > 0) {
			int layers = 1 + curvedPts;
			for (int i = 0; i < layers; i++) {
				float size = 38f + 12f * i;
				add( new Rift( MODE_TIME, size, size, dc.x, dc.y, 0f,
						IN_TIME + 0.08f + 0.10f * i, 0.60f + 0.10f * i,
						Random.Float( 6f ), true ) );
			}
		}

		//动力蓄能：移动后回复护甲充能的能量脉冲
		if (kineticPts > 0) {
			int layers = 1 + kineticPts / 2;
			for (int i = 0; i < layers; i++) {
				float size = 34f + 10f * i;
				add( new Rift( MODE_KINETIC, size, size, dc.x, dc.y, 0f,
						IN_TIME + 0.10f + 0.12f * i, 0.5f + 0.08f * i,
						Random.Float( 6f ), true ) );
			}
		}
	}

	@Override
	public void update() {
		super.update();

		age += Game.elapsed;

		if (heroSprite != null) {
			if (!teleported) {
				//被吸进起点的裂隙：缩小并淡出
				float t = Math.min( 1f, age / IN_TIME );
				heroSprite.alpha( 1f - t );
				heroSprite.scale.set( 1f - (1f - MIN_SCALE) * t );

				if (age >= IN_TIME) {
					teleported = true;

					//先以正常尺寸对齐到落点，再缩到 MIN_SCALE 准备弹出
					heroSprite.scale.set( 1f );
					heroSprite.place( dest );
					heroSprite.alpha( 0f );
					heroSprite.scale.set( MIN_SCALE );
				}
			} else if (!restored) {
				//从落点的裂隙里出来：放大并淡入
				float t = Math.min( 1f, (age - IN_TIME) / OUT_TIME );
				heroSprite.alpha( t );
				heroSprite.scale.set( MIN_SCALE + (1f - MIN_SCALE) * t );

				if (t >= 1f) {
					restored = true;
					heroSprite.alpha( 1f );
					heroSprite.scale.set( 1f );
					heroSprite.origin.set( 0f, 0f );
				}
			}
		}

		//所有子特效都结束后整组移除
		if (countLiving() == 0) {
			//动画还没走完就被收尾时，确保英雄恢复正常状态并落在终点
			if (heroSprite != null && !restored) {
				heroSprite.scale.set( 1f );
				heroSprite.place( dest );
				heroSprite.alpha( 1f );
				heroSprite.origin.set( 0f, 0f );
			}
			killAndErase();
		}
	}

	/** 单个空间特效片元：一个 Image + 一个 DimensionalRiftShader 模式 */
	private static class Rift extends Image {

		private final int mode;
		private final float seed;
		private final float delay;
		private final float life;
		private final boolean additive;

		private float age;

		Rift( int mode, float w, float h, float cx, float cy, float angle,
				float delay, float life, float seed, boolean additive ) {
			super( Assets.Interfaces.WHITE_RECT );

			this.mode = mode;
			this.seed = seed;
			this.delay = delay;
			this.life = life;
			this.additive = additive;

			width = w;
			height = h;
			updateVertices();
			originToCenter();

			this.x = cx - w / 2f;
			this.y = cy - h / 2f;
			this.angle = angle;
		}

		@Override
		public void update() {
			super.update();

			age += Game.elapsed;
			if (age >= delay + life) {
				killAndErase();
			}
		}

		@Override
		public void draw() {
			if (age < delay) return;

			if (additive) {
				Blending.setLightMode();
				super.draw();
				Blending.setNormalMode();
			} else {
				super.draw();
			}
		}

		@Override
		protected NoosaScript script() {
			DimensionalRiftShader shader = DimensionalRiftShader.get();
			shader.resetCamera();

			float progress = Math.max( 0f, Math.min( 1f, (age - delay) / life ) );

			shader.setMode( mode );
			shader.setTime( age );
			shader.setLife( 1f - progress );
			shader.setSeed( seed );
			shader.setProgress( progress );
			shader.setSize( width, height );

			return shader;
		}
	}
}
