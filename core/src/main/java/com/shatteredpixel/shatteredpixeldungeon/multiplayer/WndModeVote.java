package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

/**
 * 模式投票浮层：与所有投票共用 {@link WndVoteOverlay}
 * （顶部小窗、非阻塞、关闭最小化、仅发起者可取消、30 秒倒计时超时取消）。
 */
public class WndModeVote extends WndVoteOverlay {
    public WndModeVote() {
        super(Kind.MODE_VOTE);
    }
}
