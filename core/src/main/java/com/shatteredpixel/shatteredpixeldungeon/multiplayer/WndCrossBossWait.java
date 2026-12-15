package com.shatteredpixel.shatteredpixeldungeon.multiplayer;

/**
 * Boss 楼梯等待浮层（联合对抗 / 异界同战共用）：与所有投票共用
 * {@link WndVoteOverlay}（顶部小窗、非阻塞、显示给所有人、关闭最小化、
 * 仅发起者（第一个点击楼梯的人）可取消、30 秒倒计时超时取消）。
 */
public class WndCrossBossWait extends WndVoteOverlay {
    public WndCrossBossWait() {
        super(Kind.BOSS_WAIT);
    }
}
