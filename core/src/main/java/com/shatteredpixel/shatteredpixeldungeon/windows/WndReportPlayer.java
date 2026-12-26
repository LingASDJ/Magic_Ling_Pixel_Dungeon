package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyImpl;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyService;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.DailyUtils;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.LeaderboardData;
import com.shatteredpixel.shatteredpixeldungeon.services.daily.SubmitResultData;
import com.watabou.noosa.Game;

/**
 * 排行榜玩家举报窗口：玩家自定义举报理由，最多 72 个字。
 */
public final class WndReportPlayer {

    /** 与服务器校验保持一致：举报理由最多 72 个字符。 */
    public static final int MAX_REASON_LENGTH = 72;

    private WndReportPlayer() {}

    public static void open(final LeaderboardData.Entry entry) {
        if (entry == null || entry.playerId == null || entry.playerId.trim().isEmpty()) {
            showMessage(Messages.get(WndLeaderboardEntry.class, "report_noplayer"));
            return;
        }

        final String targetId = entry.playerId.trim();
        final String source = entry.replay ? "replay" : "daily";
        final String date = (entry.date == null || entry.date.trim().isEmpty())
                ? DailyUtils.todayUtc() : entry.date.trim();

        ShatteredPixelDungeon.scene().addToFront(new WndTextInput(
                Messages.get(WndLeaderboardEntry.class, "report_title"),
                Messages.get(WndLeaderboardEntry.class, "report_body", MAX_REASON_LENGTH),
                "",
                MAX_REASON_LENGTH,
                true,
                Messages.get(WndLeaderboardEntry.class, "report_confirm"),
                Messages.get(WndLeaderboardEntry.class, "report_cancel")) {
            @Override
            public void onSelect(boolean positive, String text) {
                if (!positive) return;
                String reason = text == null ? "" : text.trim();
                if (reason.isEmpty()) {
                    showMessage(Messages.get(WndLeaderboardEntry.class, "report_empty"));
                    return;
                }
                if (reason.codePointCount(0, reason.length()) > MAX_REASON_LENGTH) {
                    int end = reason.offsetByCodePoints(0, MAX_REASON_LENGTH);
                    reason = reason.substring(0, end).trim();
                }

                final String finalReason = reason;
                DailyImpl.getService().reportPlayer(
                        targetId,
                        entry.id,
                        source,
                        date,
                        finalReason,
                        new DailyService.DailyResultCallback<SubmitResultData>() {
                            @Override
                            public void onSuccess(final SubmitResultData result) {
                                Game.runOnRenderThread(() -> {
                                    if (result != null && result.isSuccess()) {
                                        showMessage(Messages.get(WndLeaderboardEntry.class, "report_sent"));
                                    } else {
                                        String error = result == null ? ""
                                                : (result.message == null ? "" : result.message);
                                        showMessage(Messages.get(WndLeaderboardEntry.class,
                                                "report_failed", error));
                                    }
                                });
                            }

                            @Override
                            public void onFailure(final String error) {
                                Game.runOnRenderThread(() -> showMessage(Messages.get(
                                        WndLeaderboardEntry.class, "report_failed",
                                        error == null ? "" : error)));
                            }
                        });
            }
        });
    }

    private static void showMessage(String message) {
        if (ShatteredPixelDungeon.scene() != null) {
            ShatteredPixelDungeon.scene().addToFront(new WndMessage(message));
        }
    }
}
