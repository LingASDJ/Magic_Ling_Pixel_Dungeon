package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SheepSprite;

/**
 * 房主端的访客英雄代理（大同步线“怪物同步 + 访客英雄代理”垂直切片）。
 *
 * <p>它不是真正的 {@code Hero}，也不执行任何 AI：只作为房主 Actor 世界里的一个
 * 可被怪物选中的 {@link Char}。位置/血量由访客的 POS / STATS 同步驱动；
 * 受到怪物攻击时把伤害转发给访客，由访客在自己的客户端结算。</p>
 *
 * <p>代理不加入 {@code Dungeon.level.mobs}（避免被保存、被普通 Mob 循环当成怪物），
 * 但仍加入 Actor 的 chars 集合并退出调度，因此：
 * <ul>
 *   <li>怪物可通过 {@link Mob#chooseEnemy()} 的联机钩子把它作为目标；</li>
 *   <li>{@code Actor.findChar()} 能看到它，怪物不会走进访客所在的格子。</li>
 * </ul>
 * 代理没有 sprite（宿主的远端幽灵精灵仍由 {@code Mp.syncPeer} 管理）。</p>
 */
public class GuestHeroProxy extends Mob {

    {
        alignment = Alignment.ALLY;
        state = PASSIVE;
        invisible = 0;
    }

    /** 对应的房主侧访客连接。 */
    public final Mp.Peer peer;

    public GuestHeroProxy(Mp.Peer peer) {
        this.peer = peer;
        // 代理本身不显示（访客的幽灵精灵由 Mp.syncPeer 管理），但需要给
        // 通用 Actor.chars() 逻辑一个非空 sprite，避免缩放/附魔等代码 NPE。
        CharSprite s = null;
        try {
            s = new SheepSprite();
        } catch (Throwable t) {
            Mp.syncWarn("guest proxy sheep sprite failed: %s", t.getMessage());
        }
        if (s == null) {
            try {
                s = new CharSprite();
            } catch (Throwable t) {
                Mp.syncWarn("guest proxy fallback sprite failed: %s", t.getMessage());
            }
        }
        if (s != null) {
            try {
                s.link(this);
                s.visible = false;
                sprite = s;
            } catch (Throwable t) {
                Mp.syncWarn("guest proxy sprite link failed: %s", t.getMessage());
            }
        }
    }

    /** 由 POS / STATS 更新位置与血量。 */
    public void updateFromPeer(int pos, int hp, int ht) {
        this.pos = pos;
        this.HP = hp;
        this.HT = ht;
    }

    @Override
    public CharSprite sprite() {
        // 不按 spriteClass 重新创建；返回构造时建立（且未加入场景）的占位精灵。
        return sprite;
    }

    /** 访客代理不能被交互/交换位置（否则宿主英雄会尝试与其换位）。 */
    @Override
    public boolean canInteract(Char c) {
        return false;
    }

    @Override
    public boolean interact(Char c) {
        return false;
    }

    /** 没有占位精灵时也不能让基类 moveSprite 访问 null。 */
    @Override
    protected boolean moveSprite(int from, int to) {
        if (sprite == null) {
            return true;
        }
        return super.moveSprite(from, to);
    }

    /** 代理位置只由访客 POS 同步；忽略推挤/换位等本地移动，避免访问 sprite。 */
    @Override
    public void move(int step) {
        pos = step;
    }

    @Override
    public void move(int step, boolean travelling) {
        pos = step;
    }

    @Override
    protected boolean act() {
        // 由 Mp 决定：共享回合中执行访客行动/等待；FREE 模式退出调度。
        return Mp.get().onGuestProxyAct(this);
    }

    /** 行动耗时（共享回合）。 */
    public void mpSpend(float time) {
        spendConstant(Math.max(0f, time));
    }

    /** 共享回合中让出当前等待，便于网络线程入队后重新调度。 */
    public void mpWake() {
        next();
    }

    @Override
    public void damage(int dmg, Object src, DamageType type) {
        Mp.get().onGuestProxyDamaged(this, dmg, src, type);
    }

    @Override
    public void die(Object src) {
        Mp.get().onGuestProxyDied(this, src);
    }

    @Override
    public String name() {
        return peer == null ? super.name() : peer.name;
    }

    @Override
    public int defenseSkill(Char enemy) {
        // 由访客 STATS 同步的闪避快照；没收到之前按 0（必定命中）。
        return peer == null ? 0 : peer.defSkill;
    }

    @Override
    public int drRoll() {
        // 由访客 STATS 同步的护甲减伤快照，房主端按此结算怪物伤害。
        return peer == null ? 0 : peer.dr;
    }

    @Override
    public boolean isInvulnerable(Class effect) {
        return false;
    }
}
