package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.lb;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PlayerShadow;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;

/**
 * 死亡玩家暗影的精灵：沿用 BlackSoul 的 {@link ShadowSprite} 外观（职业精灵 + 变暗），
 * 但职业取自 {@link PlayerShadow#heroClass}，因为房主端/观战端的 {@code hero}
 * 不一定是死亡玩家。
 */
public class PlayerShadowSprite extends MobSprite {

	/** 创建精灵前由 PlayerShadow 暂时写入的职业。 */
	public static HeroClass forcedHeroClass = null;

	public PlayerShadowSprite() {
		super();

		HeroClass cls = forcedHeroClass;
		if (cls == null && hero != null) {
			cls = hero.heroClass;
		}
		if (cls == null) {
			cls = HeroClass.WARRIOR;
		}
		texture(cls.spritesheet());

		TextureFilm film = new TextureFilm(HeroSprite.tiers(),
				RegularLevel.chinaHoliday == RegularLevel.ChinaHoliday.CJ ? 9 : 7, 12, 15);

		idle = new Animation(1, true);
		idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);

		run = new Animation(20, true);
		run.frames(film, 2, 3, 4, 5, 6, 7);

		die = new Animation(20, false);
		die.frames(film, 0);

		attack = new Animation(15, false);
		attack.frames(film, 13, 14, 15, 0);

		zap = attack.clone();
		toss = attack.clone();

		idle();
		resetColor();
	}

	@Override
	public void onComplete(Tweener tweener) {
		super.onComplete(tweener);
	}

	@Override
	public void resetColor() {
		super.resetColor();
		alpha(0.8f);
		brightness(0.7f);
	}

	public void zap(int cell) {
		turnTo(ch.pos, cell);
		play(zap);

		PlayerShadow shadow = (PlayerShadow) ch;
		final Ballistica shot = new Ballistica(ch.pos, cell, shadow.wand.collisionProperties(cell));

		shadow.wand.fx(shot, ch, new Callback() {
			public void call() {
				shadow.onZapComplete();
			}
		});
	}

	public void toss(int cell) {
		turnTo(ch.pos, cell);
		play(toss);

		PlayerShadow shadow = (PlayerShadow) ch;
		((MissileSprite) parent.recycle(MissileSprite.class)).
				reset(ch.pos, cell, shadow.missile, new Callback() {
					public void call() {
						shadow.onTossComplete();
					}
				});
	}

	@Override
	public void onComplete(Animation anim) {
		if (anim == zap || anim == toss) {
			idle();
		}
		super.onComplete(anim);
	}
}
