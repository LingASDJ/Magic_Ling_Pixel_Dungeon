package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlizzardSnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSkins;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

/**
 * 雪夜猎礼的转场特效（模式 1 弓检测使用）。
 *
 * <p>形态切换（有弓 ↔ 无弓）：飞起 / 降落 + 暴风雪 + 闪白换装。</p>
 *
 * <p>切换皮肤（WndSelectSkin）：英雄像流星一样从天而降，携带暴风雪；
 * 落地后按当前无弓/有弓闪白（变白但不是完全白）。</p>
 */
public class XmasTransform extends Group {

	private static final float DURATION = 0.8f;
	private static final float SKIN_DURATION = 4.0f;
	private static final float RISE = 24f;
	/** 切换皮肤时流星从天而降的高度 */
	private static final float METEOR_DROP = 56f;
	/** 流星曲线：水平偏移与弧线高度 */
	private static final float METEOR_DX = 70f;
	private static final float METEOR_ARC = 18f;

	private final Hero hero;
	private final HeroSprite sprite;
	private final boolean enter;
	private final boolean fromSky;
	private final Runnable onLand;
	private final Group origParent;
	private final Group topParent;
	private final Runnable onSwap;
	private final Runnable onFinish;
	private boolean finished;
	private boolean swapped;
	private boolean flying;
	private boolean fell;
	private boolean landed;

	private float time;
	private final float baseX;
	private final float baseY;
	/** 从屏幕顶部开始下落 */
	private final float startY;
	private float emitTimer;
	private float fewTimer;
	private float tailTimer;
	private float crystalTimer;

	public static boolean play( Group parent, Hero hero, boolean enter, boolean fromSky,
	                            Runnable onLand, Runnable onSwap, Runnable onFinish ) {
		if (parent == null || hero == null || hero.sprite == null) return false;
		// 整个转场（英雄 + 拖尾/流星）放到场景最高层，避免被 HUD/特效遮住
		Group top = parent.parent != null ? parent.parent : parent;
		top.add( new XmasTransform( hero, parent, top, enter, fromSky, onLand, onSwap, onFinish ) );
		return true;
	}

	/** 切换皮肤：英雄像流星一样从天而降。 */
	public static boolean playSkinSwitch( Hero hero ) {
		if (hero == null || hero.sprite == null || hero.sprite.parent == null) return false;
		if (GameScene.scene == null) return false;

		final boolean enter = !HeroSkins.quickslotContains( SpiritBow.class );
		hero.transforming = true;
		hero.busy();

		Runnable restore = () -> {
			if (hero.transforming) {
				hero.transforming = false;
				hero.next();
			}
		};
		boolean started = play( hero.sprite.parent, hero, enter, true, restore, null, restore );
		if (!started) {
			hero.transforming = false;
			hero.next();
		}
		return started;
	}

	private XmasTransform( Hero hero, Group parent, Group top, boolean enter, boolean fromSky,
	                       Runnable onLand, Runnable onSwap, Runnable onFinish ) {
		this.hero = hero;
		this.sprite = (HeroSprite)hero.sprite;
		this.enter = enter;
		this.fromSky = fromSky;
		this.onLand = onLand;
		this.onSwap = onSwap;
		this.onFinish = onFinish;
		this.origParent = parent;
		this.topParent = top;
		this.baseX = sprite.x;
		this.baseY = sprite.y;
		Camera cam = sprite.camera();
		this.startY = cam != null ? cam.scroll.y : baseY - 200f;
		if (top != null && top != parent && sprite.parent == parent) {
			parent.remove( sprite );
			top.add( sprite );
		}
	}

	@Override
	public void update() {
		super.update();

		time += Game.elapsed;
		float dur = fromSky ? SKIN_DURATION : DURATION;
		float t = Math.min( 1f, time / dur );

		float rise = 0f;
		float flash = 0f;
		boolean storm = false;

		if (fromSky) {
			// 切换皮肤：像流星一样从天而降，携带暴风雪；落地后闪白
			float peak = enter ? 0.65f : 0.55f; // 无弓 / 有弓
			if (t < 0.55f) {
				// 从天而降：从屏幕顶部沿流星弧线滑落到原位，全程可见
				float p = ease( t / 0.55f );
				rise = (baseY - startY) * (1f - p) + METEOR_ARC * (float)Math.sin( Math.PI * p );
				sprite.x = baseX - METEOR_DX * (1f - p);
				storm = true;
				spawnMeteorTail();
			} else if (t < 0.85f) {
				if (!landed) sprite.x = baseX;
				// 落地闪白（无弓/有弓按 enter 选用峰值）
				flash = (float)Math.sin( (t - 0.55f) / 0.30f * Math.PI ) * peak;
				storm = true;
				if (!swapped && t >= 0.60f) {
					swapped = true;
					if (onSwap != null) onSwap.run();
				}
			} else {
				storm = t < 0.93f;
			}
		} else {
			// 切换弓：不再升天/降落，保留暴风雪 + 闪白变身，总时长 800ms
			if (t < 0.85f) storm = true;
			flash = (float)Math.sin( t * Math.PI ) * 0.65f;
			if (!swapped && t >= 0.45f) {
				swapped = true;
				if (onSwap != null) onSwap.run();
			}
		}

		if (!landed) {
			sprite.y = baseY - rise;

			// 飞起/降落期间换成浮空帧；落地后立刻切回待机帧
			boolean rising = rise > 0.01f;
			if (rising != flying) {
				flying = rising;
				if (flying) {
					if (sprite.fly != null) {
						sprite.play( sprite.fly );
					}
				} else {
					sprite.idle();
				}
			}

			// 到达地面：立刻停止 busy，让英雄恢复行动；暴风雪等效果继续播放
			if (rise > 0.01f) {
				fell = true;
			} else if (fell) {
				landed = true;
				if (onLand != null) onLand.run();
			}
		}

		if (!landed) {
			sprite.y = baseY - rise;

			// 飞起/降落期间换成浮空帧；落地后立刻切回待机帧
			boolean rising = rise > 0.01f;
			if (rising != flying) {
				flying = rising;
				if (flying) {
					if (sprite.fly != null) {
						sprite.play( sprite.fly );
					}
				} else {
					sprite.idle();
				}
			}

			// 到达地面：立刻停止 busy，让英雄恢复行动；暴风雪等效果继续播放
			if (rise > 0.01f) {
				fell = true;
			} else if (fell) {
				landed = true;
				if (onLand != null) onLand.run();
			}
		}

		// 魔法少女变身那种变白：让精灵本身向白色混合，而不是盖一块白方块。
		if (flash > 0f) {
			sprite.tint( 1f, 1f, 1f, flash );
		} else if (wasFlashing) {
			sprite.resetColor();
		}
		wasFlashing = flash > 0f;

		if (storm) {
			emitTimer += Game.elapsed;
			while (emitTimer >= 0.15f) {
				emitTimer -= 0.15f;
				spawnStorm();
			}
		}

		if (t >= 1f) {
			finish();
			killAndErase();
		}
	}

	private boolean wasFlashing;

	private static float ease( float x ) {
		x = Math.max( 0f, Math.min( 1f, x ) );
		return x * x * (3f - 2f * x);
	}

	/** 流星拖尾：金/橙/白色的小光点。 */
	private void spawnMeteorTail() {
		tailTimer += Game.elapsed;
		while (tailTimer >= 0.015f) {
			tailTimer -= 0.015f;
			for (int i = 0; i < 2; i++) {
				float x = sprite.x + (float)(Math.random() * sprite.width);
				float y = sprite.y + (float)(Math.random() * sprite.height + 2.0);
				int kind = (int)(Math.random() * 3.0);
				// 流星尾：白 / 淡金 / 淡蓝的细微星光，而不是火球
				float r = kind == 0 ? 1f : (kind == 1 ? 1f : 0.75f);
				float g = kind == 0 ? 0.95f : (kind == 1 ? 0.86f : 0.90f);
				float b = kind == 0 ? 0.92f : (kind == 1 ? 0.42f : 1f);
				add( new MeteorTail( x, y, r, g, b,
						0.35f + (float)Math.random() * 0.35f,
						0.45f + (float)Math.random() * 0.55f ) );
			}
		}
	}

	/** 形态切换时的少量雪花：使用十里霜华的暴风雪粒子。 */
	private void spawnFew() {
		fewTimer += Game.elapsed;
		while (fewTimer >= 0.12f) {
			fewTimer -= 0.12f;
			if (Dungeon.level == null) return;
			int w = Dungeon.level.width();
			int cx = hero.pos % w;
			int cy = hero.pos / w;
			for (int dy = -1; dy <= 1; dy++) {
				for (int dx = -1; dx <= 1; dx++) {
					int x = cx + dx;
					int y = cy + dy;
					if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
					CellEmitter.get( x + y * w ).burst( BlizzardSnowParticle.FACTORY, 1 );
				}
			}
		}
	}

	/**
	 * 暴风雪：直接使用魔剑士“十里霜华”的 BlizzardSnowParticle 粒子，
	 * 在英雄周围 3x3 格持续喷发。
	 */
	private void spawnStorm() {
		if (Dungeon.level == null) return;
		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		int cx = hero.pos % w;
		int cy = hero.pos / w;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dx = -1; dx <= 1; dx++) {
				int x = cx + dx;
				int y = cy + dy;
				if (x < 0 || y < 0 || x >= w || y >= h) continue;
				CellEmitter.get( x + y * w ).burst( BlizzardSnowParticle.FACTORY, 2 );
			}
		}
	}

	private void finish() {
		if (finished) return;
		finished = true;
		if (sprite != null) {
			if (!landed) {
				sprite.x = baseX;
				sprite.y = baseY;
			}
			if (wasFlashing) {
				sprite.resetColor();
				wasFlashing = false;
			}
			if (origParent != null && topParent != null && topParent != origParent
					&& sprite.parent == topParent) {
				topParent.remove( sprite );
				origParent.add( sprite );
			}
			if (flying) {
				flying = false;
				sprite.idle();
			}
		}
		if (!landed) {
			landed = true;
			if (onLand != null) onLand.run();
		}
		if (!swapped) {
			swapped = true;
			if (onSwap != null) onSwap.run();
		}
		if (onFinish != null) onFinish.run();
	}

	@Override
	public void kill() {
		finish();
		super.kill();
	}

	@Override
	public void destroy() {
		finish();
		super.destroy();
	}

	/** 流星拖尾光点。 */
	private class MeteorTail extends Image {
		private final float maxLife;
		private float age = 0f;

		MeteorTail( float x, float y, float r, float g, float b, float life, float scale ) {
			super( Assets.Interfaces.WHITE_RECT );
			frame( 0, 0, 2, 2 );
			this.x = x;
			this.y = y;
			this.maxLife = life;
			this.scale.set( scale, scale );
			hardlight( r, g, b );
			alpha( 0f );
		}

		@Override
		public void update() {
			super.update();
			age += Game.elapsed;
			float remaining = maxLife - age;
			if (remaining <= 0f) {
				killAndErase();
				return;
			}
			alpha( Math.min( 1f, age / 0.04f ) * Math.min( 1f, remaining / 0.12f ) );
		}
	}
}
