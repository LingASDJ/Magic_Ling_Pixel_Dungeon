package com.shatteredpixel.shatteredpixeldungeon.services.daily;


public abstract class DailyService {
    public abstract void fetchTodaySeed(DailyResultCallback<DailySeedData> callback);

    /**
     * 进入每日挑战前使用：forceRefresh=true 时跳过本地缓存，先联网让服务端检查封禁。
     * 旧实现可以忽略该参数，保持兼容。
     */
    public void fetchTodaySeed(boolean forceRefresh, DailyResultCallback<DailySeedData> callback) {
        fetchTodaySeed(callback);
    }

    public abstract void submitScore(com.watabou.utils.Bundle bundle, DailyResultCallback<SubmitResultData> callback);

    /**
     * Backwards-compatible overload: first page, 20 entries.
     */
    public void fetchLeaderboard(String date, DailyResultCallback<LeaderboardData> callback) {
        fetchLeaderboard(date, 1, 20, callback);
    }

    public abstract void fetchLeaderboard(String date, int page, int pageSize,
                                          DailyResultCallback<LeaderboardData> callback);

    /**
     * Summary variants omit the full game_data snapshot from list entries.
     * Old servers ignore the extra parameter and keep returning full data.
     */
    public void fetchLeaderboard(String date, int page, int pageSize, boolean summary,
                                 DailyResultCallback<LeaderboardData> callback) {
        fetchLeaderboard(date, page, pageSize, callback);
    }

    /**
     * Weekly board: server-side aggregation of the week containing `weekStart`
     * (Monday..Sunday UTC). Each entry is the player's best run of the week.
     */
    public void fetchWeeklyLeaderboard(String weekStart, DailyResultCallback<LeaderboardData> callback) {
        fetchWeeklyLeaderboard(weekStart, 1, 20, callback);
    }

    public abstract void fetchWeeklyLeaderboard(String weekStart, int page, int pageSize,
                                                DailyResultCallback<LeaderboardData> callback);

    public void fetchWeeklyLeaderboard(String weekStart, int page, int pageSize, boolean summary,
                                       DailyResultCallback<LeaderboardData> callback) {
        fetchWeeklyLeaderboard(weekStart, page, pageSize, callback);
    }

    /** 重玩榜：每名玩家每天只保留最高分的一条重玩记录。 */
    public void fetchReplayLeaderboard(String date, DailyResultCallback<LeaderboardData> callback) {
        fetchReplayLeaderboard(date, 1, 20, callback);
    }

    public abstract void fetchReplayLeaderboard(String date, int page, int pageSize,
                                                DailyResultCallback<LeaderboardData> callback);

    public void fetchReplayLeaderboard(String date, int page, int pageSize, boolean summary,
                                       DailyResultCallback<LeaderboardData> callback) {
        fetchReplayLeaderboard(date, page, pageSize, callback);
    }

    /**
     * Fetches one list entry with its full game_data for the detail window.
     * Servers without /entry fall back to the summary/compact window.
     */
    public void fetchLeaderboardEntry(int id, boolean replay,
                                      DailyResultCallback<LeaderboardData.Entry> callback) {
        callback.onFailure("unsupported");
    }

    /**
     * 举报排行榜上的玩家。reason 由玩家自定义，服务端限制至多 72 字。
     * 旧服务端不支持时走失败回调，不影响正常游戏。
     */
    public void reportPlayer(String targetPlayerId, int entryId, String source,
                             String date, String reason,
                             DailyResultCallback<SubmitResultData> callback) {
        callback.onFailure("unsupported");
    }

    /**
     * 上传每日挑战的实时追踪事件（eventsJson 为事件对象 JSON 数组字符串）。
     * 旧服务端不支持时静默失败即可。
     */
    public void trackEvents(String playerId, String date, boolean replay, String sessionId,
                            String eventsJson,
                            DailyResultCallback<SubmitResultData> callback) {
        callback.onFailure("unsupported");
    }

    public static abstract class DailyResultCallback<T> {
        public abstract void onSuccess(T result);
        public abstract void onFailure(String error);
    }
}
