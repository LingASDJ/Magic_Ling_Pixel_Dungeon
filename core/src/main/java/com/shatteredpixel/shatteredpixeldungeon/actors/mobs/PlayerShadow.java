package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.lb.PlayerShadowSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon.Enchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.List;

/**
 * 死亡玩家的暗影（实验性联机复活机制）。
 *
 * <p>参考 {@code BlackSoul}：使用死亡玩家的职业外观、死亡时的武器/护甲/法杖/投掷武器，
 * 主动寻找并攻击其他存活玩家。击杀它即可复活暗影原主；首次被任意玩家用自然视野
 * 看到后，暗影自身行动 50 回合仍未死亡则复活失败。</p>
 *
 * <p>只在联合对抗的权威端（房主或楼层主控）真正行动；其他客户端上它是
 * {@code MOB_STATE} 生成的只读镜像（{@code mpMirror}）。</p>
 */
public class PlayerShadow extends Mob implements Callback {

	/** 首次被看到后允许存活的行动回合数。 */
	public static final int REVIVE_TURNS = 50;

	private static final float TIME_TO_ZAP = 1f;

	/** 原主玩家 id（房主为 0）。 */
	public int ownerPlayerId = -1;
	/** 原主玩家名。 */
	public String ownerName = "";
	/** 死亡时所在层（用于复活/失败掉落）。 */
	public int deathDepth = -1;
	public int deathBranch = -1;
	/** 死亡位置。 */
	public int deathPos = -1;
	/** 死亡玩家职业（决定精灵外观）。 */
	public HeroClass heroClass = HeroClass.WARRIOR;

	/** 死亡玩家的装备快照。可能为 null（空手/无对应装备）。 */
	public MeleeWeapon weapon;
	public Armor armor;
	public Wand wand;
	public MissileWeapon missile;

	/** 是否已经开始 50 回合失败计时。 */
	public boolean timerStarted = false;
	/** 计时开始后暗影自身的行动次数。 */
	public int turnsSeen = 0;

	/** 该暗影的复活结果（成功/失败）是否已经结算，防止重复事件。 */
	public boolean resolved = false;

	/** @return true=本次调用首次结算；false=已经结算过 */
	public boolean markResolved() {
		if (resolved) return false;
		resolved = true;
		return true;
	}

	{
		spriteClass = PlayerShadowSprite.class;
		alignment = Alignment.ENEMY;
		flying = true;
		EXP = 0;
		maxLvl = 0;
		state = HUNTING;
	}

	public PlayerShadow() {
		super();
	}

	@Override
	public CharSprite sprite() {
		// 精灵构造时要用死亡玩家的职业贴图。
		PlayerShadowSprite.forcedHeroClass = heroClass;
		try {
			return super.sprite();
		} finally {
			PlayerShadowSprite.forcedHeroClass = null;
		}
	}

	/** 用死亡玩家的装备快照覆盖构造时的默认值。 */
	public void applySnapshot(MeleeWeapon weapon, Armor armor, Wand wand, MissileWeapon missile) {
		this.weapon = weapon;
		this.armor = armor;
		this.wand = wand;
		this.missile = missile;
		if (armor != null) {
			try {
				defenseSkill = (int) armor.evasionFactor(this, 7 + Dungeon.depth);
			} catch (Throwable ignored) {
			}
		}
	}

	/** 开始 50 回合失败计时（由权威端调用）。 */
	public void startReviveTimer() {
		if (!timerStarted) {
			timerStarted = true;
			turnsSeen = 0;
		}
	}

	@Override
	public String name() {
		String who = ownerName == null ? "" : ownerName.trim();
		return Messages.get(this, "name", who.isEmpty() ? Messages.get(this, "unknown") : who);
	}

	/** 主动寻找最近的存活玩家（不受自身视野限制），没有目标时退回默认索敌。 */
	@Override
	protected Char chooseEnemy() {
		Char best = null;
		float bestDist = Float.MAX_VALUE;
		if (Dungeon.level != null) {
			List<Char> targets = Mp.get().partyTargets();
			for (Char c : targets) {
				if (c == null || c == this || !c.isAlive() || c.invisible > 0) continue;
				if (c.pos < 0 || c.pos >= Dungeon.level.length()) continue;
				float d = Dungeon.level.trueDistance(pos, c.pos);
				if (d < bestDist) {
					bestDist = d;
					best = c;
				}
			}
		}
		if (best != null) {
			if (state == WANDERING || state == SLEEPING || state == PASSIVE) {
				state = HUNTING;
			}
			boolean inFov = fieldOfView != null
					&& best.pos >= 0 && best.pos < fieldOfView.length
					&& fieldOfView[best.pos];
			if (!inFov) {
				target = best.pos;
			}
			return best;
		}
		return super.chooseEnemy();
	}

	@Override
	protected boolean act() {
		boolean result = super.act();
		if (isAlive() && timerStarted && !mpMirror && !mpFrozen && !mpBattlePaused
				&& Mp.get().isLocalShadowAuthority(this)) {
			turnsSeen++;
			if (turnsSeen >= REVIVE_TURNS) {
				Mp.get().onPlayerShadowTimedOut(this);
			}
		}
		updateRevealVisibility();
		return result;
	}

	@Override
	public void move(int step) {
		super.move(step);
		updateRevealVisibility();
	}

	@Override
	public void move(int step, boolean travelling) {
		super.move(step, travelling);
		updateRevealVisibility();
	}

	/**
	 * 暗影灵视期间强制显示精灵。
	 *
	 * <p>只把暗影周围 3x3 写入 {@code level.visited}（让迷雾层变暗但不遮住精灵），
	 * **不写 heroFOV**；共享回合判定用的是 {@code computeNaturalFov} 重新算的视线，
	 * 因此不会被这里的灵视污染。</p>
	 */
	public void updateRevealVisibility() {
		if (!Mp.get().isPlayerShadowRevealedToLocalHero()) return;
		if (sprite != null) {
			sprite.visible = true;
		}
		if (Dungeon.level == null || pos < 0 || pos >= Dungeon.level.length()) return;
		boolean[] visited = Dungeon.level.visited;
		if (visited == null || visited.length != Dungeon.level.length()) return;
		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		int cx = pos % w;
		int cy = pos / w;
		boolean changed = false;
		for (int y = Math.max(0, cy - 1); y <= Math.min(h - 1, cy + 1); y++) {
			for (int x = Math.max(0, cx - 1); x <= Math.min(w - 1, cx + 1); x++) {
				int c = x + y * w;
				if (c >= 0 && c < visited.length && !visited[c]) {
					visited[c] = true;
					changed = true;
				}
			}
		}
		if (changed) {
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog(pos, 2);
		}
	}

	@Override
	public int damageRoll() {
		if (weapon == null) return super.damageRoll();
		int dmg = weapon.damageRoll(this);
		return Math.max(0, dmg);
	}

	@Override
	public int drRoll() {
		if (armor == null) return super.drRoll();
		int dr = 0;
		dr += Random.NormalIntRange(armor.DRMin(), armor.DRMax());
		if (weapon != null) dr += weapon.defenseRoll(this);
		return Math.max(0, dr);
	}

	@Override
	public int attackSkill(Char target) {
		if (weapon == null) return super.attackSkill(target);
		return (int) ((12 + Dungeon.depth) * weapon.accuracyFactor(this, target));
	}

	@Override
	public float attackDelay() {
		if (weapon == null) return super.attackDelay();
		return super.attackDelay() * weapon.speedFactor(this);
	}

	@Override
	public float speed() {
		if (armor == null) return super.speed();
		return armor.speedFactor(this, super.speed());
	}

	@Override
	protected boolean canAttack(Char enemy) {
		if (super.canAttack(enemy)) return true;
		if (weapon != null && weapon.canReach(this, enemy.pos)) return true;
		return wand != null
				&& new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
	}

	@Override
	protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos)
				|| (weapon != null && weapon.canReach(this, enemy.pos))) {
			return super.doAttack(enemy);
		}
		boolean visible = fieldOfView[pos] || fieldOfView[enemy.pos];
		boolean acted = false;
		if (wand != null && wand.curCharges > 0) {
			if (visible) {
				sprite.zap(enemy.pos);
			} else {
				zap();
			}
			wand.curCharges--;
			acted = true;
		} else if (missile != null && missile.quantity() > 0) {
			if (visible) {
				sprite.toss(enemy.pos);
			} else {
				toss();
			}
			acted = true;
		}
		if (!acted) {
			spend(TICK);
			return true;
		}
		return !visible;
	}

	private void zap() {
		spend(TIME_TO_ZAP);
		final Ballistica shot = new Ballistica(pos, enemy.pos, wand.collisionProperties(enemy.pos));
		wand.rivalOnZap(shot, this);
	}

	private void toss() {
		spend(TIME_TO_ZAP);
		if (hit(this, enemy, true)) {
			enemy.damage(missile.damageRoll(this), missile.getClass());
		} else if (enemy.sprite != null) {
			enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
		}
		// 暗影的投掷物也会用完，避免无限远程。
		missile.quantity(Math.max(0, missile.quantity() - 1));
	}

	public void onTossComplete() {
		toss();
		next();
	}

	public void onZapComplete() {
		zap();
		next();
	}

	@Override
	public void call() {
		next();
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		if (weapon != null) damage = weapon.proc(this, enemy, damage);
		return damage;
	}

	@Override
	public int defenseProc(Char enemy, int damage) {
		damage = super.defenseProc(enemy, damage);
		if (armor != null) damage = armor.proc(enemy, this, damage);
		return damage;
	}

	@Override
	public void die(Object cause) {
		if (markResolved()) {
			Mp.get().onPlayerShadowDefeated(this);
		}
		super.die(cause);
	}

	@Override
	public void notice() {
		// 暗影不是 Boss：不占用 Boss 血条。
	}

	@Override
	public String info() {
		String desc = super.info();
		if (weapon != null) desc += Messages.get(this, "weapon", weapon.toString());
		if (armor != null) desc += Messages.get(this, "armor", armor.toString());
		if (wand != null) desc += Messages.get(this, "wand", wand.toString());
		if (missile != null) desc += Messages.get(this, "missile", missile.toString());
		return desc;
	}

	private static final String OWNER_ID = "owner_player_id";
	private static final String OWNER_NAME = "owner_name";
	private static final String DEATH_DEPTH = "death_depth";
	private static final String DEATH_BRANCH = "death_branch";
	private static final String DEATH_POS = "death_pos";
	private static final String HERO_CLASS = "hero_class";
	private static final String WEAPON = "weapon";
	private static final String ARMOR = "armor";
	private static final String WAND = "wand";
	private static final String MISSILE = "missile";
	private static final String TIMER_STARTED = "timer_started";
	private static final String TURNS_SEEN = "turns_seen";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(OWNER_ID, ownerPlayerId);
		bundle.put(OWNER_NAME, ownerName);
		bundle.put(DEATH_DEPTH, deathDepth);
		bundle.put(DEATH_BRANCH, deathBranch);
		bundle.put(DEATH_POS, deathPos);
		bundle.put(HERO_CLASS, heroClass.name());
		if (weapon != null) bundle.put(WEAPON, weapon);
		if (armor != null) bundle.put(ARMOR, armor);
		if (wand != null) bundle.put(WAND, wand);
		if (missile != null) bundle.put(MISSILE, missile);
		bundle.put(TIMER_STARTED, timerStarted);
		bundle.put(TURNS_SEEN, turnsSeen);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ownerPlayerId = bundle.getInt(OWNER_ID);
		ownerName = bundle.getString(OWNER_NAME);
		deathDepth = bundle.getInt(DEATH_DEPTH);
		deathBranch = bundle.getInt(DEATH_BRANCH);
		deathPos = bundle.getInt(DEATH_POS);
		try {
			heroClass = HeroClass.valueOf(bundle.getString(HERO_CLASS));
		} catch (Throwable ignored) {
			heroClass = HeroClass.WARRIOR;
		}
		if (bundle.contains(WEAPON)) weapon = (MeleeWeapon) bundle.get(WEAPON);
		if (bundle.contains(ARMOR)) armor = (Armor) bundle.get(ARMOR);
		if (bundle.contains(WAND)) wand = (Wand) bundle.get(WAND);
		if (bundle.contains(MISSILE)) missile = (MissileWeapon) bundle.get(MISSILE);
		timerStarted = bundle.getBoolean(TIMER_STARTED);
		turnsSeen = bundle.getInt(TURNS_SEEN);
	}

	{
		resistances.add(Grim.class);
		resistances.add(GrimTrap.class);
		resistances.add(ScrollOfRetribution.class);
		resistances.add(ScrollOfPsionicBlast.class);
		immunities.add(Amok.class);
		immunities.add(Corruption.class);
		immunities.add(Terror.class);
	}
}
