package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

/**
 * 普通 Boss 层进入投票浮层（旧流程保留）：与所有投票共用 {@link WndVoteOverlay}。
 */
public class WndCoopBossEntryVote extends WndVoteOverlay {
    public WndCoopBossEntryVote() {
        super(Kind.COOP_BOSS_VOTE);
    }
}
