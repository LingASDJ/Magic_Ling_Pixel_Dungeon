package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spellsoword.MagicPower;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BladeTrailParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.Game;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.HashSet;

/**
 * 魔法飞刃的升级形态之二：自动飞刃。
 * 使用高精尖魔工学改造，拥有在一定范围内自主杀敌的能力。
 * 攻击命中时会弹射至目标附近 7*7 范围内的新目标身上，最多弹射4次，每次弹射 -20% 伤害。
 */
public class AutoFlyBlade extends MagicFlyBlade {

    {
        tier = 3;
        image = ItemSpriteSheet.MAGIC_FLY_BLADE2;
        unique = true;
        hitSound = Assets.Sounds.HIT_SLASH;
        hitSoundPitch = 1.3f;
    }

    /** 弹射飞行的速度倍率：比普通投掷慢一点，方便看清每一段弹射 */
    private static final float BOUNCE_SPEED = 0.55f;

    // 本次投掷已经弹射的次数
    private int bounces = 0;
    // 本次投掷已经命中过的单位，避免来回弹
    private final HashSet<Integer> hitIds = new HashSet<>();
    // 本次投掷最后命中的目标：回收动画从这里开始，没骨倒钩也结算在它身上
    private int lastHitPos = -1;
    private int lastHitId = -1;
    // 本次投掷的回收 buff：弹射动画全部结束后由它负责飞回
    private MagicPowerReBack returnBuff;
    // 投掷落点与所在层，用于兜底
    private int entryCell;
    private int entryDepth;
    private int entryBranch;
    // 这次投掷的回合要等弹射动画全部播完再结束
    private Hero pendingSpendUser;
    private float pendingSpendDelay;

    @Override
    public int STRReq(int lvl) {
        return 13;
    }

    @Override
    public int min(int lvl) {
        return 4 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 15 + 4 * lvl;
    }

    /** 飞行拖尾：青色魔工光芒 */
    @Override
    public Emitter emitter() {
        Emitter e = new Emitter();
        e.pos(5.5f, 5.5f);
        e.fillTarget = false;
        e.pour(AUTO_TRAIL, 0.02f);
        return e;
    }

    private static final Emitter.Factory AUTO_TRAIL = new Emitter.Factory() {
        @Override
        public void emit(Emitter emitter, int index, float x, float y) {
            BladeTrailParticle p = (BladeTrailParticle) emitter.recycle(BladeTrailParticle.class);
            int r = Random.Int(6);
            int color;
            if (r == 0) {
                color = 0xEAFFFC;      // 高光白
            } else if (r <= 2) {
                color = 0x5FFFE0;      // 亮青
            } else {
                color = 0x1FA6A0;      // 暗青
            }
            p.reset(x, y, color, Random.Float(1.5f, 2.8f));
        }

        @Override
        public boolean lightMode() {
            return true;
        }
    };

    @Override
    protected int bladeFxColor() {
        return 0x66FFE0;
    }

    /**
     * 和 {@code Item.cast} 基本一致，但把「结束回合」推迟到弹射链全部结束。
     * 这样飞刃的每一段弹射都发生在同一个投掷动作里：命中当帧才结算，
     * 期间英雄保持忙碌、世界也不会先走别的回合。
     */
    @Override
    public void cast(final Hero user, final int dst) {
        final int cell = throwPos(user, dst);
        user.sprite.zap(cell);
        user.busy();
        throwSound();

        Char enemy = Actor.findChar(cell);
        QuickSlotButton.target(enemy);

        final float delay = castDelay(user, dst);
        Callback arrive = new Callback() {
            @Override
            public void call() {
                curUser = user;
                pendingSpendUser = user;
                pendingSpendDelay = delay;
                if (detach(user.belongings.backpack) != null) {
                    onThrow(cell);
                }
                // 没有弹射（或弹射已经同步结束）时在这里结束回合，
                // 否则等 finishChain() 结束时再结束
                trySpendPendingTurn();
            }
        };

        if (enemy != null) {
            ((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
                    reset(user.sprite, enemy.sprite, this, arrive);
        } else {
            ((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
                    reset(user.sprite, cell, this, arrive);
        }
    }

    // 弹射链结束后才真正结束这次投掷的回合
    private void trySpendPendingTurn() {
        if (pendingSpendUser != null && returnBuff == null) {
            Hero user = pendingSpendUser;
            float delay = pendingSpendDelay;
            pendingSpendUser = null;
            user.spendAndNext(delay);
        }
    }

    @Override
    protected void onThrow(int cell) {
        bounces = 0;
        hitIds.clear();
        lastHitPos = -1;
        lastHitId = -1;
        returnBuff = null;

        // 用实际投掷者，而不是 Dungeon.hero：联机共享回合里投掷可能以
        // 访客代理/远端身份结算，用房主英雄会让飞刃飞回房主身上。
        Hero hero = curUser instanceof Hero ? (Hero) curUser : null;
        MagicPower magicPower = hero == null ? null : hero.buff(MagicPower.class);
        if (magicPower == null || magicPower.getMagic() < 1) {
            super.onThrow(cell);
            return;
        }

        entryCell = cell;
        entryDepth = Dungeon.depth;
        entryBranch = Dungeon.branch;

        int hitTargetId = -1;
        Char enemy = Actor.findChar(cell);
        if (enemy == null || enemy == curUser) {
            parent = null;
            Splash.at(cell, bladeFxColor(), 1);
        } else if (curUser.shoot(enemy, this)) {
            hitTargetId = enemy.id();
        } else {
            Splash.at(cell, bladeFxColor(), 1);
        }

        // 回收 buff 先挂上（这样即使中途场景切换也不会把飞刃弄丢），
        // 但会等弹射动画全部结束再开始飞回
        MagicPowerReBack reBack = Buff.affect(hero, MagicPowerReBack.class);
        reBack.setup(this, cell, hero.pos, entryDepth, entryBranch, hitTargetId);
        reBack.waitForBounce();
        returnBuff = reBack;
        magicPower.usedMagic(1, false);

        if (hitTargetId >= 0 && enemy != null) {
            // 初始命中后开始弹射：每一段都等飞刃飞到才结算伤害
            chainBounce(enemy);
        } else {
            finishChain();
        }
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        damage = super.proc(attacker, defender, damage);

        // 每次弹射衰减 20%
        if (bounces > 0) {
            damage = Math.round(damage * (float) Math.pow(0.8f, bounces));
        }

        if (defender != null) {
            hitIds.add(defender.id());
            lastHitPos = defender.pos;
            lastHitId = defender.id();

            // 命中火花；弹射命中时再补一层白色高光
            Splash.at(defender.pos, 0x66FFE0, Random.Int(2, 4));
            if (bounces > 0) {
                Splash.at(defender.pos, 0xEAFFFC, Random.Int(2, 4));
            }
        }

        return damage;
    }

    /**
     * 依次弹射：从当前目标飞向附近的下一个目标，
     * 等飞刃真正飞到（MissileSprite 的到达回调）时才结算这一段伤害，
     * 命中后再继续下一段；没有目标/没命中/到上限就结束并开始回收。
     */
    private void chainBounce(final Char from) {
        MagicPowerReBack buff = returnBuff;
        // 回收/弹射归属实际投掷者（联机下可能是访客代理）
        Hero hero = pendingSpendUser != null ? pendingSpendUser
                : (curUser instanceof Hero ? (Hero) curUser : null);
        if (buff == null || from == null || hero == null || !hero.isAlive()
                || bounces >= 4
                || Game.switchingScene()
                || entryDepth != Dungeon.depth || entryBranch != Dungeon.branch) {
            finishChain();
            return;
        }
        Char next = findNextTarget(from);
        if (next == null) {
            finishChain();
            return;
        }
        bounces++;

        final Char target = next;
        final AutoFlyBlade self = this;
        if (from.sprite != null && from.sprite.parent != null && next.sprite != null) {
            MissileSprite visual = (MissileSprite) from.sprite.parent.recycle(MissileSprite.class);
            visual.reset(from.sprite.center(), next.sprite.center(), this, new Callback() {
                @Override
                public void call() {
                    // 飞刃飞到了才结算这一段弹射
                    if (returnBuff == null || !hero.isAlive() || Game.switchingScene()
                            || entryDepth != Dungeon.depth || entryBranch != Dungeon.branch) {
                        finishChain();
                        return;
                    }
                    boolean hit = hero.shoot(target, self);
                    if (hit) {
                        chainBounce(target);
                    } else {
                        finishChain();
                    }
                }
            }, BOUNCE_SPEED);
            // 弹射的飞刃稍微亮一点，更好辨认
            visual.hardlight(0.55f, 1f, 1f);
        } else {
            // 没有可用精灵时退化为立即结算
            boolean hit = hero.shoot(target, this);
            if (hit) {
                chainBounce(target);
            } else {
                finishChain();
            }
        }
    }

    /** 弹射链结束：更新回收起点/没骨倒钩目标，并让飞刃开始飞回 */
    private void finishChain() {
        MagicPowerReBack buff = returnBuff;
        returnBuff = null;
        if (buff == null) return;
        buff.updateReturnInfo(lastHitPos >= 0 ? lastHitPos : entryCell,
                lastHitId >= 0 ? lastHitId : -1);
        buff.returnNow();
        // 弹射链走完了才结束这次投掷的回合
        trySpendPendingTurn();
    }

    // 目标附近 7*7 范围内最近的、还没被本次投掷命中过的敌人
    private Char findNextTarget(Char from) {
        Char best = null;
        int bestDist = Integer.MAX_VALUE;
        Hero hero = pendingSpendUser != null ? pendingSpendUser
                : (curUser instanceof Hero ? (Hero) curUser : null);
        boolean passWalls = canPassWalls(hero);
        for (Char ch : Actor.chars()) {
            if (ch == from || !ch.isAlive()) continue;
            if (ch.alignment != Char.Alignment.ENEMY) continue;
            if (hitIds.contains(ch.id())) continue;
            if (Dungeon.level.distance(from.pos, ch.pos) > 3) continue;
            if (!passWalls && new Ballistica(from.pos, ch.pos, Ballistica.PROJECTILE).collisionPos != ch.pos) {
                continue;
            }
            int d = Dungeon.level.distance(from.pos, ch.pos);
            if (d < bestDist) {
                bestDist = d;
                best = ch;
            }
        }
        return best;
    }

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

        {
            inputs = new Class[]{MagicFlyBlade.class, HeavyBoomerang.class};
            inQuantity = new int[]{1, 1};

            cost = 6;

            output = AutoFlyBlade.class;
            outQuantity = 1;
        }
    }
}
