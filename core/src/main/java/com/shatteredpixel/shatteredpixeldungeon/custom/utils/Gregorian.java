package com.shatteredpixel.shatteredpixeldungeon.custom.utils;

import static com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.birthday;
import static com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.chinaHoliday;
import static com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.holiday;

import com.nlf.calendar.Lunar;
import com.nlf.calendar.Solar;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * 农历节日工具类，基于6Tail的农历Java库实现
 * 功能：计算中国传统节日，使地牢能够自动根据农历日期调整节日状态
 *
 * 已实现的节日：
 * - 端午节
 * - 中秋节
 * - 春节
 * - 元宵节
 * - 开发者生日
 * - 圣诞节（公历）
 * - 万圣节等
 *
 * 使用前需在core级gradle中导入依赖：
 * implementation 'cn.6tail:lunar:1.7.4'
 *
 * 示例用法：在ShatteredPixelDungeon.create()中调用 Gregorian.refreshIfNeeded();
 * 节日检测完全基于本地时间，不再依赖 NTP 联网校验（联网校验只用于防时间篡改提示）。
 *
 * @see <a href="https://mvnrepository.com/artifact/cn.6tail/lunar">Lunar Maven</a>
 * @see <a href="https://github.com/6tail/lunar-java">Lunar Github</a>
 * @since 2024.1.9 加入NTP验证系统时间
 * @since 2026.12.14 节日检测与NTP解耦，补回公历节日（圣诞），修复硬编码年份与农历小月结束时间
 */
public class Gregorian {

    // 节日元数据：每个节日单独保存枚举与结束时间
    public static class HolidayMeta {
        public RegularLevel.ChinaHoliday china;
        public RegularLevel.WestHoliday west;
        public RegularLevel.DevBirthday dev;
        public long endTime;

        public HolidayMeta(RegularLevel.ChinaHoliday china, long endTime) {
            this.china = china;
            this.west = null;
            this.dev = null;
            this.endTime = endTime;
        }
        public HolidayMeta(RegularLevel.WestHoliday west, long endTime) {
            this.china = null;
            this.west = west;
            this.dev = null;
            this.endTime = endTime;
        }
        public HolidayMeta(RegularLevel.DevBirthday dev, long endTime) {
            this.china = null;
            this.west = null;
            this.dev = dev;
            this.endTime = endTime;
        }
    }

    // 存储全部当前生效节日（支持多节日共存）
    private static final List<HolidayMeta> activeHolidayList = new ArrayList<>();

    // 最近一次计算的日期（yyyyMMdd），用于跨天后自动重算
    private static int lastCheckDayKey = 0;

    private static final int MID_AUTUMN_PRE_DAYS = 10;    // 中秋节前天数
    private static final int MID_AUTUMN_POST_DAYS = 13;   // 中秋节后天数
    private static final int DEV_BIRTHDAY_START = 19;     // 开发者生日开始日
    private static final int DEV_BIRTHDAY_END = 29;       // 开发者生日结束日
    private static final int DRAGON_BOAT_POST_DAYS = 7;    // 端午节后天数
    private static final int SPRING_FESTIVAL_POST_DAYS = 13; // 春节后天数
    private static final int LANTERN_FESTIVAL_POST_DAYS = 7; // 元宵节后天数

    /**
     * 重新计算当前生效的节日。
     * 本方法只读取本地时间，因此离线、飞行模式或 NTP 校验失败时也能正常工作。
     * 任意节日计算异常都不会影响其它节日，也不会中断游戏启动。
     */
    public static synchronized void LunarCheckDate() {
        Calendar calendar = Calendar.getInstance();
        int gregorianYear = calendar.get(Calendar.YEAR);
        int gregorianMonth = calendar.get(Calendar.MONTH) + 1; // 转换为1-12月
        int gregorianDay = calendar.get(Calendar.DAY_OF_MONTH);

        // 清空，重新收集所有活动节日
        activeHolidayList.clear();
        // 重置全局节日枚举为NONE，后面检测到节日再赋值
        chinaHoliday = RegularLevel.ChinaHoliday.NONE;
        holiday = RegularLevel.WestHoliday.NONE;
        birthday = RegularLevel.DevBirthday.NONE;

        try {
            // 公历节日优先计算：不依赖农历库，即使农历解析失败也能生效
            checkWesternHoliday(calendar, gregorianYear, gregorianMonth, gregorianDay);
            checkFukePQJ(gregorianYear, gregorianMonth, gregorianDay);
            checkChinaBirthday(gregorianYear, gregorianMonth, gregorianDay);
            checkMageSkin(gregorianYear, gregorianMonth, gregorianDay);
            checkQingMingFestival(gregorianYear, gregorianMonth, gregorianDay);
            checkMLPDFPBirthday(gregorianYear, gregorianMonth, gregorianDay);

            // 农历节日
            try {
                Solar solarDate = Solar.fromDate(calendar.getTime());
                Lunar lunarDate = solarDate.getLunar();
                checkLanternFestival(lunarDate);
                checkSpringFestival(lunarDate);
                checkFiveFestival(lunarDate);
                checkMidAutumnFestival(lunarDate);
                checkDeveloperBirthday(lunarDate);
                checkDragonBoatFestival(lunarDate);
                checkZYFestival(lunarDate);
                checkChongYang(lunarDate);
            } catch (Throwable t) {
                // 农历库异常时保留已计算的公历节日
            }
        } catch (Throwable t) {
            // 节日系统异常不得影响游戏启动
        } finally {
            lastCheckDayKey = dayKey(calendar);
        }
    }

    /**
     * 跨天后自动重新计算节日，供界面打开前调用。
     *
     * @return 是否执行了重新计算
     */
    public static synchronized boolean refreshIfNeeded() {
        if (lastCheckDayKey == dayKey(Calendar.getInstance())) {
            return false;
        }
        LunarCheckDate();
        return true;
    }

    private static int dayKey(Calendar calendar) {
        return calendar.get(Calendar.YEAR) * 10000
                + (calendar.get(Calendar.MONTH) + 1) * 100
                + calendar.get(Calendar.DAY_OF_MONTH);
    }

    /**
     * 公历节日检测（圣诞、万圣节等），与 RegularLevel 静态初始化块中的规则保持一致。
     * 该规则原来只写在 RegularLevel 的 static 块里，而 LunarCheckDate 会把 holiday 重置为 NONE，
     * 导致圣诞等公历节日被清空、活动板显示“无活动”。
     */
    private static void checkWesternHoliday(Calendar calendar, int year, int month, int day) {
        if (month == 12 && calendar.get(Calendar.WEEK_OF_MONTH) >= 3) {
            holiday = RegularLevel.WestHoliday.XMAS;
            activeHolidayList.add(new HolidayMeta(
                    RegularLevel.WestHoliday.XMAS,
                    calculateSolarEventEndTime(year + 1, 1, 7)));
        } else if (month == 1 && calendar.get(Calendar.WEEK_OF_MONTH) == 1) {
            holiday = RegularLevel.WestHoliday.XMAS;
            activeHolidayList.add(new HolidayMeta(
                    RegularLevel.WestHoliday.XMAS,
                    calculateSolarEventEndTime(year, 1, 7)));
        }
        // 万圣节活动尚未启用，启用时在这里放开：
        // if (month == 10 && day >= 24 && day <= 31) {
        //     holiday = RegularLevel.WestHoliday.HWEEN;
        //     activeHolidayList.add(new HolidayMeta(RegularLevel.WestHoliday.HWEEN,
        //             calculateSolarEventEndTime(year, 11, 1)));
        // }
    }

    /**
     * 检查是否为元宵节期间（农历1月15日至15+7天）
     */
    private static void checkLanternFestival(Lunar lunar) {
        if (lunar.getMonth() == 1 &&
                lunar.getDay() >= 15 &&
                lunar.getDay() <= 15 + LANTERN_FESTIVAL_POST_DAYS) {
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.YX;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar,1,15 + LANTERN_FESTIVAL_POST_DAYS);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    /**
     * 检查是否为春节期间（农历1月1日至1+13天）
     */
    private static void checkSpringFestival(Lunar lunar) {
        if (lunar.getMonth() == 1 &&
                lunar.getDay() >= 1 &&
                lunar.getDay() <= 1 + SPRING_FESTIVAL_POST_DAYS) {
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.CJ;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar, 1, 1 + SPRING_FESTIVAL_POST_DAYS);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    /**
     * 检查是否为腊月春节预热期间（农历12月整月）
     */
    private static void checkFiveFestival(Lunar lunar) {
        if (lunar.getMonth() == 12 &&
                lunar.getDay() >= 1 &&
                lunar.getDay() <= 1 + 30) {
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.CJ;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar, 12, 30); // 小月自动回退到29日
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    /**
     * 检查是否为中秋节期间
     */
    private static void checkMidAutumnFestival(Lunar lunar) {
        boolean isRegularMidAutumn = lunar.getMonth() == 8 &&
                (lunar.getDay() >= 8 &&
                        lunar.getDay() < 8 + MID_AUTUMN_POST_DAYS);

        if (isRegularMidAutumn) {
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.ZQJ;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar, 8, 8 + MID_AUTUMN_POST_DAYS - 1);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    /**
     * 检查是否为开发者生日期间（农历8月19日至29日）
     */
    private static void checkDeveloperBirthday(Lunar lunar) {
        if (lunar.getMonth() == 8 &&
                lunar.getDay() >= DEV_BIRTHDAY_START &&
                lunar.getDay() <= DEV_BIRTHDAY_END) {
            RegularLevel.DevBirthday h = RegularLevel.DevBirthday.DEV_BIRTHDAY;
            birthday = h;
            long endTs = calculateLunarEventEndTime(lunar, 8, DEV_BIRTHDAY_END);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    /**
     * 检查是否为国庆节期间（阳历10月1日至10.10）
     */
    private static void checkChinaBirthday(int year, int month, int day) {
        if (month == 10) {
            if(day >= 1 &&  day < 10){
                RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.GQJ;
                chinaHoliday = h;
                long endTs = calculateSolarEventEndTime(year, 10, 10);
                activeHolidayList.add(new HolidayMeta(h, endTs));
            }
        }
    }

    private static void checkMLPDFPBirthday(int year, int month, int day) {
        if (month == 8) {
            if(day >= 14 &&  day <=30){
                RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.MSJ;
                chinaHoliday = h;
                long endTs = calculateSolarEventEndTime(year, 8, 31);
                activeHolidayList.add(new HolidayMeta(h, endTs));
            }
        }
    }

    private static void checkMageSkin(int year, int month, int day) {
        if (month == 12) {
            if(day >= 24 &&  day <=31){
                RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.MEJ;
                chinaHoliday = h;
                long endTs = calculateSolarEventEndTime(year, 12, 31);
                activeHolidayList.add(new HolidayMeta(h, endTs));
            }
        }
    }

    private static void checkQingMingFestival(int year, int month, int day) {
        if (month == 4) {
            if(day >= 8 &&  day <=27){
                RegularLevel.ChinaHoliday cH = RegularLevel.ChinaHoliday.QMJ;
                RegularLevel.WestHoliday wH = RegularLevel.WestHoliday.EASTER;
                chinaHoliday = cH;
                holiday = wH;
                long endTs = calculateSolarEventEndTime(year, 4, 28);
                activeHolidayList.add(new HolidayMeta(cH, endTs));
                activeHolidayList.add(new HolidayMeta(wH, endTs));
            }
        }
    }

    private static void checkFukePQJ(int year, int month, int day) {
        if (month == 11) {
            if(day >= 1 &&  day <=30){
                RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.PQJ;
                chinaHoliday = h;
                long endTs = calculateSolarEventEndTime(year, 12, 1);
                activeHolidayList.add(new HolidayMeta(h, endTs));
            }
        }
    }

    /**
     * 检查是否为端午节期间（农历5月1日至5+7天）
     */
    private static void checkDragonBoatFestival(Lunar lunar) {
        if (lunar.getMonth() == 5 &&
                (lunar.getDay() >= 1 &&
                        lunar.getDay() <= 5 + DRAGON_BOAT_POST_DAYS)) {
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.DWJ;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar, 5, 5 + DRAGON_BOAT_POST_DAYS);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    private static void checkZYFestival(Lunar lunar) {
        if (lunar.getMonth() == 7 &&
                (lunar.getDay() >= 7 &&
                        lunar.getDay() <= 15)) {
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.ZYJ;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar, 7, 15);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    private static void checkChongYang(Lunar lunar) {
        if (lunar.getMonth() == 9 &&
                (lunar.getDay() >= 9 &&
                        lunar.getDay() <= 20)){
            RegularLevel.ChinaHoliday h = RegularLevel.ChinaHoliday.CYJ;
            chinaHoliday = h;
            long endTs = calculateLunarEventEndTime(lunar, 9, 20);
            activeHolidayList.add(new HolidayMeta(h, endTs));
        }
    }

    /**
     * 获取当前全部激活节日列表，供HolidayWindows读取。
     * 返回副本，避免调用方遍历时被其它线程的重算打断。
     */
    public static synchronized List<HolidayMeta> getActiveHolidayList(){
        return new ArrayList<>(activeHolidayList);
    }

    // ============ 三个重载getRemainingTime，给窗口调用 ============
    public static synchronized String getRemainingTime(RegularLevel.ChinaHoliday targetHoliday){
        for(HolidayMeta meta : activeHolidayList){
            if(meta.china != null && meta.china == targetHoliday){
                return getTimeString(meta.endTime);
            }
        }
        return Messages.get(Gregorian.class, "no_activity");
    }
    public static synchronized String getRemainingTime(RegularLevel.WestHoliday targetHoliday){
        for(HolidayMeta meta : activeHolidayList){
            if(meta.west != null && meta.west == targetHoliday){
                return getTimeString(meta.endTime);
            }
        }
        return Messages.get(Gregorian.class, "no_activity");
    }
    public static synchronized String getRemainingTime(RegularLevel.DevBirthday targetHoliday){
        for(HolidayMeta meta : activeHolidayList){
            if(meta.dev != null && meta.dev == targetHoliday){
                return getTimeString(meta.endTime);
            }
        }
        return Messages.get(Gregorian.class, "no_activity");
    }

    // 旧无参方法，兼容老代码（返回第一个节日倒计时）
    public static synchronized String getRemainingTime() {
        if(activeHolidayList.isEmpty()){
            return Messages.get(Gregorian.class, "no_activity");
        }
        return getTimeString(activeHolidayList.get(0).endTime);
    }

    private static String getTimeString(long eventEndTime) {
        if (eventEndTime == 0) {
            return Messages.get(Gregorian.class, "no_activity");
        }
        long currentTime = System.currentTimeMillis();
        if (currentTime >= eventEndTime) {
            return Messages.get(Gregorian.class, "end_activity");
        }
        long timeDiff = eventEndTime - currentTime;
        return formatTimeDiff(timeDiff);
    }

    /**
     * 计算农历事件结束时间戳。
     * 农历月有大小月之分（29/30天），传入的日期在该年该月不存在时自动向前回退，
     * 避免出现 endTime=0 导致活动板显示“无活动”。
     *
     * @param currentLunar 当前农历日期
     * @param endMonth 结束月份（农历）
     * @param endDay 结束日期（农历）
     * @return 结束时间戳（毫秒），失败返回0
     */
    private static long calculateLunarEventEndTime(Lunar currentLunar, int endMonth, int endDay) {
        int lunarYear = currentLunar.getYear();
        for (int day = endDay; day >= 1; day--) {
            try {
                // 构造结束当天的农历对象（23:59:59）
                Lunar endLunar = new Lunar(lunarYear, endMonth, day, 23, 59, 59);
                // 转换为公历并生成时间戳
                Solar endSolar = endLunar.getSolar();
                return getCalendarTimeInMillis(
                        endSolar.getYear(),
                        endSolar.getMonth() - 1, // 转换为Calendar的0-11月
                        endSolar.getDay()
                );
            } catch (RuntimeException ignored) {
                // 该农历月没有这一天（小月），继续回退
            }
        }
        return 0;
    }

    /**
     * 计算公历事件结束时间戳
     * @param year 年份
     * @param month 月份（1-12）
     * @param day 日期
     * @return 结束时间戳（毫秒）
     */
    public static long calculateSolarEventEndTime(int year, int month, int day) {
        return getCalendarTimeInMillis(year, month - 1, day);
    }

    /**
     * 生成指定日期时间的时间戳
     * 该方法用于创建一个指定年月日的时间戳，并将时间设置为当天的最后一刻（23:59:59）
     *
     * @param year  年份
     * @param month 月份（0-11），0代表一月，11代表十二月
     * @param day   日期，例如：1-31之间（根据月份不同会有差异）
     * @return 时间戳（毫秒）
     */
    private static long getCalendarTimeInMillis(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, day, 23, 59, 59);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    /**
     * 格式化时间差为易读的字符串
     * @param timeDiff 时间差（毫秒）
     * @return 格式化后的时间字符串
     */
    private static String formatTimeDiff(long timeDiff) {
        long totalSeconds = timeDiff / 1000;
        long days = totalSeconds / 86400;
        long remainingSeconds = totalSeconds % 86400;

        long hours = remainingSeconds / 3600;
        remainingSeconds %= 3600;

        long minutes = remainingSeconds / 60;
        long seconds = remainingSeconds % 60;

        if (days > 1) {
            return String.format(
                    Messages.get(Gregorian.class, "remaining_days"),
                    days
            );
        } else {
            return String.format(
                    Messages.get(Gregorian.class, "remaining_full"),
                    hours, minutes, seconds
            );
        }
    }
}
