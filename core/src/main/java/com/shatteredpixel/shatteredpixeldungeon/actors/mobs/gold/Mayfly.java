package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.gold;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Mayfly extends GoldMob {
    {
        spriteClass = MayFlySprite.class;

        HP = HT = 12;
        defenseSkill = 4;

        EXP = 2;
        maxLvl = 8;

        baseSpeed = 0.5f;

        flying = true;

        loot = Generator.Category.SEED;
        lootChance = 0.5f;
    }

    private boolean isAlone = true;

    @Override
    protected boolean act() {
        Buff giantBuff = buff(ChampionEnemy.Giant.class);
        if (giantBuff != null) {
            giantBuff.detach();
        }

        //先行动，再结算治疗。治疗只改数值、放特效，绝不能再触发一次攻击动画或魔法弹，
        //否则会和正在等待的攻击动画产生两个回合结束回调，令 Actor 线程的 current 无法释放。
        boolean isAct = super.act();
        healNearby();
        return isAct;
    }

    /**
     * 蜉蝣的治疗光环。
     * 原来的实现会在 act() 里再次调用 sprite.zap()，那是把"结束回合"的职责重复挂到动画回调上，
     * 一旦回调没有按预期执行就会永久卡住 Actor 线程。这里改为纯数值 + 可选特效。
     */
    private void healNearby() {
        if (isAlone) {
            if (HP < HT) {
                int heal = heal(Random.NormalIntRange(0, 1));
                if (heal > 0) {
                    showHeal(this, heal, 1);
                }
            }
            return;
        }

        if (buff(Corruption.class) != null || buff(ScrollOfSirensSong.Enthralled.class) != null) {
            Char hero = Dungeon.hero;
            if (hero != null && hero.isAlive() && inRangeAndFov(hero.pos)) {
                int heal = hero.heal(HealRoll());
                showHeal(hero, heal, heal);
            }
            return;
        }

        if (state != HUNTING) {
            return;
        }

        //复制一份再遍历：关卡怪物集合是 HashSet，在 Actor 线程里直接遍历时
        //如果渲染线程恰好增删怪物，会抛 ConcurrentModificationException 并直接杀死 Actor 线程。
        for (Mob mob : new ArrayList<>(Dungeon.level.mobs)) {
            if (mob != this && mob.alignment == Alignment.ENEMY && inRangeAndFov(mob.pos)) {
                int heal = mob.heal(HealRoll());
                showHeal(mob, heal, heal);
                break;
            }
        }
    }

    private void showHeal(Char target, int amount, int particles) {
        if (target == null || target.sprite == null || amount <= 0) {
            return;
        }
        Emitter emitter = target.sprite.emitter();
        if (emitter != null) {
            emitter.burst(Speck.factory(Speck.HEALING), Math.max(1, particles));
        }
        target.sprite.showStatus(CharSprite.POSITIVE, "+%dHP", amount);
    }

    @Override
    protected boolean doAttack(Char enemy) {
        if (enemy == null) {
            spend(TICK);
            return true;
        }

        boolean visible = sprite != null
                && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible));

        if (Dungeon.level.adjacent(pos, enemy.pos)) {
            //近战也同步结算。若像原版那样把结束回合交给 sprite.attack 的动画回调，
            //蜉蝣（只有 12 点血）在攻击动画播放期间被击杀时，
            //sprite.die() 会打断攻击动画，onAttackComplete() 永远不会执行，
            //Actor 线程的 current 无法释放，整个游戏卡死。
            if (visible) {
                //只播放攻击动画；MayFlySprite 已接管动画完成事件，不会回头再触发一次攻击结算
                sprite.attack(enemy.pos);
            }
            attack(enemy);
            Invisibility.dispel(this);
            spend(attackDelay());
            return true;
        }

        //远程攻击：动画只负责表现，回合消耗与结算同步完成。
        //原实现用 sprite.zap(pos) 然后 return false 等待 MagicMissile 的动画回调来结束回合，
        //只要回调丢失（sprite 被移除、魔法弹被回收等），Actor 线程就会永久停在 wait()。
        if (visible) {
            sprite.zap(enemy.pos);
        }
        zap();
        return true;
    }

    private void zap() {
        spend(1f);
        Invisibility.dispel(this);
    }

    //保留给旧调用点：这里只推进回合，不再重复结算，避免一次攻击推进两次。
    public void onZapComplete() {
        next();
    }

    public int damageRoll() {
        return Random.NormalIntRange(0, 0);
    }

    public int HealRoll() {
        return Random.NormalIntRange(2, 4);
    }

    @Override
    public int attackSkill(Char target) {
        return 8;
    }

    @Override
    protected boolean getCloser(int target) {
        if (state == HUNTING && enemy != null && Dungeon.level.distance(pos, enemy.pos) <= 2) {
            return enemySeen && getFurther(target);
        } else {
            return super.getCloser(target);
        }
    }

    @Override
    public void aggro(Char ch) {
        if (ch == null
                || fieldOfView == null
                || ch.pos < 0
                || ch.pos >= fieldOfView.length
                || fieldOfView[ch.pos]) {
            super.aggro(ch);
        }
    }

    @Override
    protected boolean canAttack(Char enemy) {
        if (enemy == null) {
            return false;
        }

        isAlone = true;
        for (Mob mob : Dungeon.level.mobs) {
            if (mob != this && inRange(mob.pos)) {
                isAlone = false;
                break;
            }
        }

        Ballistica attack = new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT);
        return !isAlone
                && inRange(enemy.pos)
                && attack.collisionPos == enemy.pos
                && !Dungeon.level.adjacent(pos, enemy.pos);
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(0, 2);
    }

    private boolean inRange(int pos) {
        return pos >= 0
                && pos < Dungeon.level.length()
                && Dungeon.level.distance(this.pos, pos) <= 3;
    }

    private boolean inRangeAndFov(int pos) {
        return fieldOfView != null
                && pos >= 0
                && pos < fieldOfView.length
                && inRange(pos)
                && fieldOfView[pos];
    }
}
