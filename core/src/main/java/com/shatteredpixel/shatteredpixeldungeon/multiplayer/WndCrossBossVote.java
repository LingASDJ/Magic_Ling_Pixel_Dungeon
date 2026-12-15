package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

/**
 * 副本 Boss 进入投票浮层：与所有投票共用 {@link WndVoteOverlay}。
 * 玩家不再点「同意/拒绝」，而是到达通往该 Boss 层的楼梯并点击即视为已准备。
 */
public class WndCrossBossVote extends WndVoteOverlay {
    public WndCrossBossVote() {
        super(Kind.SPECIAL_BOSS_VOTE);
    }
}
