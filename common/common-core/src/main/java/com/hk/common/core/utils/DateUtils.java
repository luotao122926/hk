package com.hk.common.core.utils;

import org.apache.commons.lang3.time.DateFormatUtils;

import java.lang.management.ManagementFactory;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;

/**
 * 时间工具类
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@SuppressWarnings("deprecation")
public class DateUtils extends org.apache.commons.lang3.time.DateUtils {

    /**
     * 每天的毫秒数。
     */
    public static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;
    /**
     * 年格式。
     */
    public static String YYYY = "yyyy";
    /**
     * 年月格式。
     */
    public static String YYYY_MM = "yyyy-MM";
    /**
     * 日期格式。
     */
    public static String YYYY_MM_DD = "yyyy-MM-dd";
    /**
     * 紧凑日期时间格式。
     */
    public static String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    /**
     * 日期时间格式。
     */
    public static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    /**
     * 支持自动识别的日期格式。
     */
    private static String[] parsePatterns = {
            "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM",
            "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM",
            "yyyy.MM.dd", "yyyy.MM.dd HH:mm:ss", "yyyy.MM.dd HH:mm", "yyyy.MM"};

    /**
     * 获取当前Date型日期
     *
     * @return Date() 当前日期
     */
    public static Date getNowDate() {
        return new Date();
    }

    /**
     * 获取当前日期, 默认格式为yyyy-MM-dd
     *
     * @return 当前日期字符串
     */
    public static String getDate() {
        return dateTimeNow(YYYY_MM_DD);
    }

    public static final String getTime() {
        return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
    }

    public static final String dateTimeNow() {
        return dateTimeNow(YYYYMMDDHHMMSS);
    }

    public static final String dateTimeNow(final String format) {
        return parseDateToStr(format, new Date());
    }

    public static final String dateTime(final Date date) {
        return parseDateToStr(YYYY_MM_DD, date);
    }

    public static final String parseDateToStr(final String format, final Date date) {
        return new SimpleDateFormat(format).format(date);
    }

    public static final Date dateTime(final String format, final String ts) {
        try {
            return new SimpleDateFormat(format).parse(ts);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 日期路径 即年/月/日 如2018/08/08
     */
    public static final String datePath() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyy/MM/dd");
    }

    /**
     * 日期路径 即年/月/日 如20180808
     */
    public static final String dateTime() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyyMMdd");
    }

    /**
     * 日期型字符串转化为日期 格式
     */
    public static Date parseDate(Object str) {
        if (str == null) {
            return null;
        }
        try {
            return parseDate(str.toString(), parsePatterns);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取服务器启动时间
     */
    public static Date getServerStartDate() {
        long time = ManagementFactory.getRuntimeMXBean().getStartTime();
        return new Date(time);
    }

    /**
     * 计算相差天数
     */
    public static int differentDaysByMillisecond(Date date1, Date date2) {
        return Math.abs((int) ((date2.getTime() - date1.getTime()) / (1000 * 3600 * 24)));
    }

    /**
     * 计算时间差
     *
     * @param endDate   最后时间
     * @param startTime 开始时间
     * @return 时间差（天/小时/分钟）
     */
    public static String timeDistance(Date endDate, Date startTime) {
        long nd = 1000 * 24 * 60 * 60;
        long nh = 1000 * 60 * 60;
        long nm = 1000 * 60;
        // long ns = 1000;
        // 获得两个时间的毫秒时间差异
        long diff = endDate.getTime() - startTime.getTime();
        // 计算差多少天
        long day = diff / nd;
        // 计算差多少小时
        long hour = diff % nd / nh;
        // 计算差多少分钟
        long min = diff % nd % nh / nm;
        // 计算差多少秒//输出结果
        // long sec = diff % nd % nh % nm / ns;
        return day + "天" + hour + "小时" + min + "分钟";
    }

    /**
     * 增加 LocalDateTime ==> Date
     */
    public static Date toDate(LocalDateTime temporalAccessor) {
        ZonedDateTime zdt = temporalAccessor.atZone(ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    /**
     * 增加 LocalDate ==> Date
     */
    public static Date toDate(LocalDate temporalAccessor) {
        LocalDateTime localDateTime = LocalDateTime.of(temporalAccessor, LocalTime.of(0, 0, 0));
        ZonedDateTime zdt = localDateTime.atZone(ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    /**
     * 按指定格式解析日期，解析失败时抛出运行时异常。
     *
     * @param value   日期文本
     * @param pattern 日期格式
     * @return 解析后的日期
     */
    public static Date parse(String value, String pattern) {
        return dateTime(pattern, value);
    }

    /**
     * 解析日期文本。
     *
     * @param value 日期文本
     * @return 解析后的日期
     */
    public static Date parseDate(String value) {
        return parse(value, YYYY_MM_DD);
    }

    /**
     * 解析日期时间文本。
     *
     * @param value 日期时间文本
     * @return 解析后的日期时间
     */
    public static Date parseDateTime(String value) {
        return parse(value, YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 按指定格式输出日期。
     *
     * @param date    日期
     * @param pattern 日期格式
     * @return 格式化文本
     */
    public static String format(Date date, String pattern) {
        return parseDateToStr(pattern, date);
    }

    /**
     * 输出日期文本。
     *
     * @param date 日期
     * @return yyyy-MM-dd 格式文本
     */
    public static String formatDate(Date date) {
        return format(date, YYYY_MM_DD);
    }

    /**
     * 输出日期时间文本。
     *
     * @param date 日期时间
     * @return yyyy-MM-dd HH:mm:ss 格式文本
     */
    public static String formatDateTime(Date date) {
        return format(date, YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 按日历年增加日期。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @return 调整后的日期
     */
    public static Date addYears(Date date, long amount) {
        return add(date, amount, ChronoUnit.YEARS);
    }

    /**
     * 按日历月增加日期。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @return 调整后的日期
     */
    public static Date addMonths(Date date, long amount) {
        return add(date, amount, ChronoUnit.MONTHS);
    }

    /**
     * 按日历日增加日期。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @return 调整后的日期
     */
    public static Date addDays(Date date, long amount) {
        return add(date, amount, ChronoUnit.DAYS);
    }

    /**
     * 按小时增加日期。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @return 调整后的日期
     */
    public static Date addHours(Date date, long amount) {
        return add(date, amount, ChronoUnit.HOURS);
    }

    /**
     * 按分钟增加日期。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @return 调整后的日期
     */
    public static Date addMinutes(Date date, long amount) {
        return add(date, amount, ChronoUnit.MINUTES);
    }

    /**
     * 按秒增加日期。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @return 调整后的日期
     */
    public static Date addSeconds(Date date, long amount) {
        return add(date, amount, ChronoUnit.SECONDS);
    }

    /**
     * 设置日期的毫秒字段。
     *
     * @param date   原日期
     * @param amount 毫秒字段值
     * @return 调整后的日期
     */
    public static Date setMilliseconds(Date date, int amount) {
        Calendar calendar = Calendar.getInstance();
        calendar.setLenient(false);
        calendar.setTime(date);
        calendar.set(Calendar.MILLISECOND, amount);
        return calendar.getTime();
    }

    /**
     * 使用系统默认时区执行日历时间运算。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @param unit   时间单位
     * @return 调整后的日期
     */
    private static Date add(Date date, long amount, ChronoUnit unit) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return Date.from(dateTime.plus(amount, unit).atZone(ZoneId.systemDefault()).toInstant());
    }
}
