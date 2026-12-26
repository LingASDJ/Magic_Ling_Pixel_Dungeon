package com.shatteredpixel.shatteredpixeldungeon.services.daily;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.multiplayer.Mp;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.FileUtils;

import java.io.StringWriter;
import java.net.URLEncoder;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class DailyServiceImpl extends DailyService {

    /**
     * Server is fixed, like the multiplayer lobby. HTTPS is required on Android.
     * The daily API is served directly by Node on port 28773 with the official
     * dailymlpd.spldream.com certificate; Apache is not involved. Trust-all is
     * kept for older clients and can be removed after the domain URL has been
     * verified on every platform. Can be overridden for local testing with
     * -Dmlpd.daily=https://127.0.0.1:28773/MLPD/api/v1/daily.
     */
    private static final String DEFAULT_API_BASE = "https://dailymlpd.spldream.com:28773/MLPD/api/v1/daily";
    private static final long CACHE_TTL = 10 * 60 * 1000L;

    private static DailySeedData cachedSeed;
    private static long cachedAt;

    private static String apiBase() {
        try {
            String override = System.getProperty("mlpd.daily");
            if (override != null && !override.trim().isEmpty()) {
                return override.trim();
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_API_BASE;
    }

    private static synchronized DailySeedData cachedResult() {
        if (cachedSeed == null) return null;
        if (System.currentTimeMillis() - cachedAt > CACHE_TTL) return null;
        String today = DailyUtils.todayUtc();
        if (cachedSeed.date != null && !cachedSeed.date.isEmpty() && !cachedSeed.date.equals(today)) {
            return null;
        }
        return cachedSeed;
    }

    private static void setupSSL() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[] {
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() { return null; }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {}
                    }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            Game.reportException(e);
        }
    }

    private void httpGet(String url, Net.HttpResponseListener listener) {
        setupSSL();
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.GET);
        request.setUrl(url);
        request.setHeader("User-Agent", "MLPD-Daily/1.0");
        Gdx.net.sendHttpRequest(request, listener);
    }

    private void httpPost(String url, String jsonBody, Net.HttpResponseListener listener) {
        setupSSL();
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(url);
        request.setHeader("Content-Type", "application/json");
        request.setHeader("User-Agent", "MLPD-Daily/1.0");
        request.setContent(jsonBody);
        Gdx.net.sendHttpRequest(request, listener);
    }

    private static final JsonReader jsonReader = new JsonReader();

    @Override
    public void fetchTodaySeed(DailyResultCallback<DailySeedData> callback) {
        fetchTodaySeed(false, callback);
    }

    @Override
    public void fetchTodaySeed(boolean forceRefresh, DailyResultCallback<DailySeedData> callback) {
        if (!forceRefresh) {
            DailySeedData cached = cachedResult();
            if (cached != null) {
                callback.onSuccess(cached);
                return;
            }
        }

        String url = apiBase() + "/today";
        // 进入每日挑战前带上本机持久 UUID，服务端据此在 /today 阶段拦截封禁玩家。
        // 旧服务端会忽略该参数；旧客户端不带该参数，但 /submit 仍会被拒绝。
        try {
            String playerId = DailyIdentity.getPlayerId();
            if (playerId != null && !playerId.trim().isEmpty()) {
                url += "?playerId=" + URLEncoder.encode(playerId.trim(), "UTF-8");
            }
        } catch (Throwable ignored) {
        }

        httpGet(url, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                try {
                    JsonValue root = jsonReader.parse(httpResponse.getResultAsString());
                    int code = root.getInt("code");
                    if (code != 0) {
                        if (code == 1003) {
                            String reason = "";
                            long expiresAt = 0;
                            boolean permanent = false;
                            JsonValue banData = root.get("data");
                            if (banData != null && !banData.isNull()) {
                                if (banData.has("reason")) {
                                    reason = banData.getString("reason", "").trim();
                                }
                                if (banData.has("expiresAt")) {
                                    expiresAt = banData.getLong("expiresAt", 0);
                                }
                                if (banData.has("permanent")) {
                                    permanent = banData.getBoolean("permanent", false);
                                }
                            }
                            callback.onFailure(DailyUtils.bannedMessage(
                                    reason, expiresAt, permanent));
                        } else {
                            callback.onFailure("服务器错误: " + code);
                        }
                        return;
                    }

                    JsonValue data = root.get("data");
                    DailySeedData result = new DailySeedData();
                    result.date = data.getString("date", DailyUtils.todayUtc());
                    // A1: the server sends the numeric daily seed, which is
                    // intentionally outside the user-enterable code range.
                    if (data.has("seed")) {
                        result.seed = data.getLong("seed");
                    } else if (data.has("code")) {
                        result.seed = DungeonSeed.convertFromCode(data.getString("code"));
                    } else {
                        callback.onFailure("服务器未返回种子");
                        return;
                    }
                    result.difficulty = data.getString("difficulty", "NORMAL");
                    result.challenges = data.getInt("challenges", 0);
                    result.challengeCount = data.getInt("challengeCount", 0);

                    synchronized (DailyServiceImpl.class) {
                        cachedSeed = result;
                        cachedAt = System.currentTimeMillis();
                    }
                    callback.onSuccess(result);
                } catch (Exception e) {
                    callback.onFailure("解析失败: " + e.getMessage());
                }
            }

            @Override public void failed(Throwable t) { callback.onFailure(t == null ? "网络错误" : t.getMessage()); }
            @Override public void cancelled()        { callback.onFailure("已取消"); }
        });
    }

    @Override
    public void submitScore(Bundle bundle, DailyResultCallback<SubmitResultData> callback) {
        if (bundle == null) {
            callback.onFailure("没有可提交的每日成绩");
            return;
        }

        String url = apiBase() + "/submit";

        try {
            String gameData = bundle.toString();

            String playerName = "";
            try {
                playerName = Mp.get().getMyName();
            } catch (Throwable ignored) {
            }
            if (playerName == null) playerName = "";
            playerName = playerName.trim();
            if (playerName.isEmpty()) {
                try {
                    Bundle hero = bundle.getBundle("hero");
                    if (hero != null) playerName = hero.getString("name");
                } catch (Throwable ignored) {
                }
            }
            if (playerName == null || playerName.trim().isEmpty()) {
                playerName = "冒险者";
            }

            String playerId = DailyIdentity.getPlayerId();

            String date = bundle.getString("custom_seed");
            if (date == null || date.isEmpty()) date = DailyConfig.getCurrentDate();
            if (date == null || date.isEmpty()) date = DailyUtils.todayUtc();

            long seed = bundle.getLong("seed");
            int challenges = bundle.getInt("challenges");
            if (challenges == 0) challenges = DailyConfig.getCurrentChallenges();

            String difficulty = DailyConfig.getCurrentDifficulty();
            try {
                String[] conduct = bundle.getStringArray("conduct");
                if (conduct != null) {
                    for (String c : conduct) {
                        if ("NORMAL".equalsIgnoreCase(c) || "HARD".equalsIgnoreCase(c)) {
                            difficulty = c.toUpperCase(Locale.ROOT);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (difficulty == null || difficulty.isEmpty()) difficulty = "NORMAL";

            StringWriter stringWriter = new StringWriter();
            JsonWriter jsonWriter = new JsonWriter(stringWriter);
            jsonWriter.setOutputType(JsonWriter.OutputType.json);
            jsonWriter.object();
            jsonWriter.set("playerId", playerId);
            jsonWriter.set("playerName", playerName);
            jsonWriter.set("date", date);
            jsonWriter.set("seed", Long.toString(seed));
            jsonWriter.set("difficulty", difficulty);
            jsonWriter.set("challenges", challenges);
            // 重玩成绩不再丢弃：服务端会写入单独的重玩榜（每人每天最高分）。
            jsonWriter.set("replay", Dungeon.dailyReplay);
            jsonWriter.set("gameData", gameData);
            jsonWriter.pop();
            jsonWriter.close();

            String jsonBody = stringWriter.toString();

            httpPost(url, jsonBody, new Net.HttpResponseListener() {
                @Override
                public void handleHttpResponse(Net.HttpResponse httpResponse) {
                    try {
                        JsonValue root = jsonReader.parse(httpResponse.getResultAsString());
                        SubmitResultData result = new SubmitResultData();
                        result.code = root.getInt("code");
                        result.message = root.getString("message", "");
                        if (root.has("data") && !root.get("data").isNull()) {
                            JsonValue data = root.get("data");
                            SubmitResultData.Data d = new SubmitResultData.Data();
                            d.rank = data.getInt("rank", 0);
                            d.totalPlayers = data.getInt("totalPlayers", 0);
                            d.reason = data.getString("reason", "");
                            d.expiresAt = data.getLong("expiresAt", 0);
                            d.permanent = data.getBoolean("permanent", false);
                            result.data = d;
                        }
                        if (result.code == 1001) {
                            // Already submitted: the local temp snapshot is no
                            // longer useful.
                            try {
                                FileUtils.overwriteFile(Dungeon.TEMP_FILE, 1);
                            } catch (Throwable ignored) {
                            }
                        }
                        DailyConfig.restore();
                        callback.onSuccess(result);
                    } catch (Exception e) {
                        DailyConfig.restore();
                        callback.onFailure("解析失败: " + e.getMessage());
                    }
                }

                @Override public void failed(Throwable t) {
                    DailyConfig.restore();
                    callback.onFailure(t == null ? "网络错误" : t.getMessage());
                }
                @Override public void cancelled() {
                    DailyConfig.restore();
                    callback.onFailure("已取消");
                }
            });
        } catch (Exception e) {
            DailyConfig.restore();
            callback.onFailure("序列化失败: " + e.getMessage());
        }
    }

    @Override
    public void fetchLeaderboard(String date, DailyResultCallback<LeaderboardData> callback) {
        fetchLeaderboard(date, 1, 20, callback);
    }

    @Override
    public void fetchLeaderboard(String date, int page, int pageSize,
                                 DailyResultCallback<LeaderboardData> callback) {
        fetchLeaderboard(date, page, pageSize, false, callback);
    }

    @Override
    public void fetchLeaderboard(String date, int page, int pageSize, boolean summary,
                                 DailyResultCallback<LeaderboardData> callback) {
        String url = apiBase() + "/leaderboard?date=" + date
                + "&page=" + page + "&pageSize=" + pageSize + summaryParam(summary);
        fetchLeaderboardUrl(url, date, page, pageSize, callback);
    }

    @Override
    public void fetchWeeklyLeaderboard(String weekStart, int page, int pageSize,
                                       DailyResultCallback<LeaderboardData> callback) {
        fetchWeeklyLeaderboard(weekStart, page, pageSize, false, callback);
    }

    @Override
    public void fetchWeeklyLeaderboard(String weekStart, int page, int pageSize, boolean summary,
                                       DailyResultCallback<LeaderboardData> callback) {
        String url = apiBase() + "/weekly?weekStart=" + weekStart
                + "&page=" + page + "&pageSize=" + pageSize + summaryParam(summary);
        fetchLeaderboardUrl(url, weekStart, page, pageSize, callback);
    }

    @Override
    public void fetchReplayLeaderboard(String date, int page, int pageSize,
                                       DailyResultCallback<LeaderboardData> callback) {
        fetchReplayLeaderboard(date, page, pageSize, false, callback);
    }

    @Override
    public void fetchReplayLeaderboard(String date, int page, int pageSize, boolean summary,
                                       DailyResultCallback<LeaderboardData> callback) {
        String url = apiBase() + "/replay?date=" + date
                + "&page=" + page + "&pageSize=" + pageSize + summaryParam(summary);
        fetchLeaderboardUrl(url, date, page, pageSize, callback);
    }

    private static String summaryParam(boolean summary) {
        return summary ? "&summary=1" : "";
    }

    @Override
    public void reportPlayer(String targetPlayerId, int entryId, String source,
                             String date, String reason,
                             DailyResultCallback<SubmitResultData> callback) {
        try {
            JSONObject body = new JSONObject();
            body.put("targetPlayerId", targetPlayerId == null ? "" : targetPlayerId);
            body.put("entryId", entryId);
            body.put("source", source == null ? "daily" : source);
            body.put("date", date == null ? "" : date);
            body.put("reason", reason == null ? "" : reason);
            body.put("reporterId", DailyIdentity.getPlayerId());
            // 桌面开发环境允许举报自己，方便测试举报/审核流程
            body.put("selfReportTest", DeviceCompat.isDesktop_Dev());
            try {
                String name = Mp.get().getMyName();
                if (name != null && !name.trim().isEmpty()) {
                    body.put("reporterName", name.trim());
                }
            } catch (Throwable ignored) {
            }
            postResult(apiBase() + "/report", body, callback);
        } catch (Exception e) {
            callback.onFailure("序列化失败: " + e.getMessage());
        }
    }

    @Override
    public void trackEvents(String playerId, String date, boolean replay, String sessionId,
                            String eventsJson,
                            DailyResultCallback<SubmitResultData> callback) {
        try {
            JSONObject body = new JSONObject();
            body.put("playerId", playerId == null ? "" : playerId);
            body.put("date", date == null ? "" : date);
            body.put("replay", replay);
            body.put("sessionId", sessionId == null ? "" : sessionId);
            body.put("events", new JSONArray(eventsJson == null ? "[]" : eventsJson));
            postResult(apiBase() + "/track", body, callback);
        } catch (Exception e) {
            callback.onFailure("序列化失败: " + e.getMessage());
        }
    }

    /** POST a JSON body and parse the standard {code, message, data} response. */
    private void postResult(String url, JSONObject body,
                            DailyResultCallback<SubmitResultData> callback) {
        httpPost(url, body.toString(), new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                try {
                    JsonValue root = jsonReader.parse(httpResponse.getResultAsString());
                    SubmitResultData result = new SubmitResultData();
                    result.code = root.getInt("code", -1);
                    result.message = root.getString("message", "");
                    if (root.has("data") && !root.get("data").isNull()) {
                        JsonValue data = root.get("data");
                        SubmitResultData.Data d = new SubmitResultData.Data();
                        d.rank = data.getInt("rank", 0);
                        d.totalPlayers = data.getInt("totalPlayers", 0);
                        d.reason = data.getString("reason", "");
                        d.expiresAt = data.getLong("expiresAt", 0);
                        d.permanent = data.getBoolean("permanent", false);
                        result.data = d;
                    }
                    callback.onSuccess(result);
                } catch (Exception e) {
                    callback.onFailure("解析失败: " + e.getMessage());
                }
            }

            @Override public void failed(Throwable t) {
                callback.onFailure(t == null ? "网络错误" : t.getMessage());
            }
            @Override public void cancelled() {
                callback.onFailure("已取消");
            }
        });
    }

    @Override
    public void fetchLeaderboardEntry(int id, boolean replay,
                                      DailyResultCallback<LeaderboardData.Entry> callback) {
        if (id <= 0) {
            callback.onFailure("无效的记录");
            return;
        }
        String url = apiBase() + "/entry?id=" + id
                + "&source=" + (replay ? "replay" : "daily");
        httpGet(url, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                try {
                    JsonValue root = jsonReader.parse(httpResponse.getResultAsString());
                    if (root.getInt("code") != 0) {
                        callback.onFailure(root.getString("message", "服务器错误"));
                        return;
                    }
                    JsonValue data = root.get("data");
                    if (data == null || data.isNull()) {
                        callback.onFailure("记录不存在");
                        return;
                    }
                    callback.onSuccess(parseEntry(data, ""));
                } catch (Exception e) {
                    callback.onFailure("解析失败: " + e.getMessage());
                }
            }

            @Override public void failed(Throwable t) { callback.onFailure(t == null ? "网络错误" : t.getMessage()); }
            @Override public void cancelled()        { callback.onFailure("已取消"); }
        });
    }

    private static LeaderboardData.Entry parseEntry(JsonValue entry, String fallbackDate) {
        LeaderboardData.Entry e = new LeaderboardData.Entry();
        e.id = entry.getInt("id", 0);
        e.rank = entry.getInt("rank", 0);
        e.date = entry.getString("date", fallbackDate);
        e.playerId = entry.getString("playerId", "");
        e.playerName = entry.getString("playerName", "");
        try {
            e.heroClass = HeroClass.valueOf(entry.getString("heroClass", "WARRIOR"));
        } catch (Throwable ignored) {
            e.heroClass = HeroClass.WARRIOR;
        }
        e.heroLevel = entry.getInt("heroLevel", 1);
        e.armorTier = entry.getInt("armorTier", 0);
        e.skin = entry.getInt("skin", 0);
        e.score = entry.getInt("score", 0);
        e.won = entry.getBoolean("won", false);
        e.depth = entry.getInt("depth", 0);
        e.challenges = entry.getInt("challenges", 0);
        e.challengeCount = entry.getInt("challengeCount", 0);
        e.difficulty = entry.getInt("difficulty", 1);
        e.version = entry.getString("version", "");
        e.gameData = entry.getString("gameData", "");
        e.replay = entry.getBoolean("replay",
                entry.getBoolean("dailyReplay", false));
        e.runs = entry.getInt("runs", 0);
        e.gold = entry.getInt("gold", 0);
        e.silver = entry.getInt("silver", 0);
        e.bronze = entry.getInt("bronze", 0);
        return e;
    }

    private void fetchLeaderboardUrl(String url, String fallbackDate, int page, int pageSize,
                                     DailyResultCallback<LeaderboardData> callback) {
        httpGet(url, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                try {
                    JsonValue root = jsonReader.parse(httpResponse.getResultAsString());
                    if (root.getInt("code") != 0) {
                        callback.onFailure("服务器错误: " + root.getInt("code"));
                        return;
                    }
                    JsonValue data = root.get("data");
                    LeaderboardData result = new LeaderboardData();
                    result.code = 0;
                    result.data = new LeaderboardData.Data();
                    LeaderboardData.Data d = result.data;

                    d.date = data.getString("date", fallbackDate);
                    d.weekStart = data.getString("weekStart", "");
                    d.weekEnd = data.getString("weekEnd", "");
                    d.totalPlayers = data.getInt("totalPlayers", 0);
                    d.page = data.getInt("page", page);
                    d.pageSize = data.getInt("pageSize", pageSize);
                    d.myRank = data.getInt("myRank", 0);
                    d.myScore = data.getInt("myScore", 0);

                    d.entries = new ArrayList<>();
                    JsonValue entries = data.get("entries");
                    if (entries != null) {
                        for (JsonValue entry : entries) {
                            d.entries.add(parseEntry(entry, fallbackDate));
                        }
                    }
                    callback.onSuccess(result);
                } catch (Exception e) {
                    callback.onFailure("解析失败: " + e.getMessage());
                }
            }

            @Override public void failed(Throwable t) { callback.onFailure(t == null ? "网络错误" : t.getMessage()); }
            @Override public void cancelled()        { callback.onFailure("已取消"); }
        });
    }
}
