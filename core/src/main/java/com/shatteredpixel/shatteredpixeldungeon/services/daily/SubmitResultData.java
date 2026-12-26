package com.shatteredpixel.shatteredpixeldungeon.services.daily;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndLeaderboard;

public class SubmitResultData {
    public int code;
    public String message;
    public Data data;

    public static class Data {
        public int rank;
        public int totalPlayers;
        /** 封禁响应字段：原因、到期时间（毫秒，0 表示永久）与是否永久。 */
        public String reason;
        public long expiresAt;
        public boolean permanent;
    }

    public boolean isSuccess() {
        return code == 0;
    }

    /**
     * 面向玩家的错误文案。封禁响应（1003）按本地时间格式化到期时间；
     * 旧服务端未提供到期时间时回退为仅显示封禁原因。
     */
    public String getDisplayMessage() {
        if (code == 1003 && data != null) {
            return DailyUtils.bannedMessage(data.reason, data.expiresAt, data.permanent);
        }
        if (message != null && !message.trim().isEmpty()) {
            return message;
        }
        return getError();
    }

    public String getError() {
        switch (code) {
            case 1001: return Messages.get(WndLeaderboard.class,"already_played");
            case 1002: return Messages.get(WndLeaderboard.class,"error_seed");
            case 1003: return Messages.get(WndLeaderboard.class,"hack");
            default:   return message != null ? message : Messages.get(WndLeaderboard.class,"unknown");
        }
    }
}