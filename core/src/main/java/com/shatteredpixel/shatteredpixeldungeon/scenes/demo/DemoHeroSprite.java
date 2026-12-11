package com.shatteredpixel.shatteredpixeldungeon.scenes.demo;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.TextureFilm;

/**
 * 演示用的英雄精灵。
 *
 * <p>不伪造 {@code Hero} 对象，只复用职业贴图与帧序列；按楼层深度选择护甲等级
 * （tier），让角色在不同区域穿不同等级的装备外观。</p>
 */
public class DemoHeroSprite extends CharSprite {

	/** 英雄贴图每行 21 帧（256 / 12）。 */
	private static final int FRAMES_PER_ROW = 21;

	public DemoHeroSprite(HeroClass heroClass, int tier) {
		super();

		texture(heroClass.spritesheet());

		TextureFilm film = new TextureFilm(texture, 12, 15);

		int o = Math.max(0, tier) * FRAMES_PER_ROW;

		idle = new Animation(1, true);
		idle.frames(film, o, o, o, o + 1, o, o, o + 1, o + 1);

		run = new Animation(20, true);
		run.frames(film, o + 2, o + 3, o + 4, o + 5, o + 6, o + 7);

		die = new Animation(8, false);
		die.frames(film, o + 8, o + 9, o + 10, o + 11, o + 12, o + 12);

		attack = new Animation(15, false);
		attack.frames(film, o + 13, o + 14, o + 15, o);

		play(idle);
		renderShadow = true;
	}

	/** 按区域深度给出护甲等级：小镇/下水道/监狱/洞穴/城市/大厅。 */
	public static int tierForDepth(int depth) {
		if (depth <= 0) return 0;
		if (depth <= 5) return 1;
		if (depth <= 10) return 2;
		if (depth <= 15) return 3;
		if (depth <= 20) return 4;
		return 5;
	}

	/**
	 * 演示精灵没有关联真实的 {@code Char}，攻击动画播完直接回到 idle，
	 * 不走 {@code ch.onAttackComplete()}。
	 */
	@Override
	public void onComplete(Animation anim) {
		if (anim == attack) {
			idle();
			return;
		}
		super.onComplete(anim);
	}
}
