package com.hk.common.core.utils;

import org.apache.commons.lang3.time.DateFormatUtils;

import java.lang.management.ManagementFactory;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 日期解析、格式化、时间运算及日历区间工具，默认使用系统时区。
 *
 * @author hk
 * @date 2026-11-17 10:00:00
 */
public class DateUtils {

    /**
     * 禁止实例化工具类。
     */
    private DateUtils() {
    }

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
    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    /**
     * 紧凑日期时间格式。
     */
    public static String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    /**
     * 日期时间格式。
     */
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    /**
     * 支持自动识别的日期格式。
     */
    private static final String[] parsePatterns = {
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

    /**
     * 获取当前日期时间文本。
     *
     * @return yyyy-MM-dd HH:mm:ss 格式文本
     */
    public static String getTime() {
        return dateTimeNow(YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 获取当前紧凑日期时间文本。
     *
     * @return yyyyMMddHHmmss 格式文本
     */
    public static String dateTimeNow() {
        return dateTimeNow(YYYYMMDDHHMMSS);
    }

    /**
     * 按指定格式获取当前日期时间。
     *
     * @param format 日期格式
     * @return 格式化文本
     */
    public static String dateTimeNow(final String format) {
        return parseDateToStr(format, new Date());
    }

    /**
     * 输出指定日期的年月日。
     *
     * @param date 日期
     * @return yyyy-MM-dd 格式文本
     */
    public static String dateTime(final Date date) {
        return parseDateToStr(YYYY_MM_DD, date);
    }

    /**
     * 按指定格式输出日期，每次创建独立格式器以保证线程安全。
     *
     * @param format 日期格式
     * @param date 日期
     * @return 格式化文本
     */
    public static String parseDateToStr(final String format, final Date date) {
        return new SimpleDateFormat(format).format(date);
    }

    /**
     * 严格解析完整日期文本，不接受非法日期或多余尾部内容。
     *
     * @param format 日期格式
     * @param ts 日期文本
     * @return 解析后的日期
     * @throws IllegalArgumentException 日期文本或格式不合法时抛出
     */
    public static Date dateTime(final String format, final String ts) {
        try {
            return parseDate(ts, format);
        } catch (ParseException e) {
            throw new IllegalArgumentException("日期文本与指定格式不匹配：" + format, e);
        }
    }

    /**
     * 按候选格式依次严格解析完整文本，替代原先从第三方父类继承的解析入口。
     *
     * @param value 日期文本
     * @param patterns 候选日期格式
     * @return 第一个匹配格式解析出的日期
     * @throws ParseException 所有候选格式均不匹配时抛出
     * @throws IllegalArgumentException 输入为空或日期格式不合法时抛出
     */
    public static Date parseDate(String value, String... patterns) throws ParseException {
        if (value == null || patterns == null || patterns.length == 0) {
            throw new IllegalArgumentException("日期文本及候选格式不能为空");
        }
        for (String pattern : patterns) {
            if (pattern == null || pattern.isBlank()) {
                throw new IllegalArgumentException("日期格式不能为空");
            }
            SimpleDateFormat formatter = new SimpleDateFormat(pattern);
            formatter.setLenient(false);
            ParsePosition position = new ParsePosition(0);
            Date parsed = formatter.parse(value, position);
            if (parsed != null && position.getIndex() == value.length()) {
                return parsed;
            }
        }
        throw new ParseException("日期文本与所有候选格式均不匹配", 0);
    }

    /**
     * 日期路径 即年/月/日 如2018/08/08
     *
     * @return 当前日期路径
     */
    public static String datePath() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyy/MM/dd");
    }

    /**
     * 日期路径 即年/月/日 如20180808
     *
     * @return 当前紧凑日期文本
     */
    public static String dateTime() {
        Date now = new Date();
        return DateFormatUtils.format(now, "yyyyMMdd");
    }

    /**
     * 按内置格式自动识别日期文本，保留时分秒；无效文本返回空。
     *
     * @param str 日期文本或日期对象，为空时返回空
     * @return 解析后的日期；日期对象返回副本，无效文本返回空
     */
    public static Date parseDate(Object str) {
        if (str == null) {
            return null;
        }
        if (str instanceof Date date) {
            return new Date(date.getTime());
        }
        try {
            return parseDate(str.toString(), parsePatterns);
        } catch (ParseException e) {
            return null;
        }
    }

    /**
     * 获取服务器启动时间
     *
     * @return 服务器启动日期时间
     */
    public static Date getServerStartDate() {
        long time = ManagementFactory.getRuntimeMXBean().getStartTime();
        return new Date(time);
    }

    /**
     * 计算两个时刻相差的完整二十四小时天数，忽略不足一天的部分。
     *
     * @param date1 第一个时刻
     * @param date2 第二个时刻
     * @return 非负的完整天数，不包含起止日期的额外计数
     * @throws ArithmeticException 天数超出整数范围时抛出
     */
    public static int differentDaysByMillisecond(Date date1, Date date2) {
        long days = Duration.between(Instant.ofEpochMilli(date1.getTime()),
                Instant.ofEpochMilli(date2.getTime())).abs().toDays();
        return Math.toIntExact(days);
    }

    /**
     * 计算时间差
     *
     * @param endDate   最后时间
     * @param startTime 开始时间
     * @return 时间差（天/小时/分钟）
     */
    public static String timeDistance(Date endDate, Date startTime) {
        Duration distance = Duration.between(Instant.ofEpochMilli(startTime.getTime()),
                Instant.ofEpochMilli(endDate.getTime()));
        long minutes = distance.abs().toMinutes() * (distance.isNegative() ? -1 : 1);
        long day = minutes / (24 * 60);
        long hour = minutes % (24 * 60) / 60;
        long min = minutes % 60;
        return day + "天" + hour + "小时" + min + "分钟";
    }

    /**
     * 使用系统默认时区将本地日期时间转换为日期对象。
     *
     * @param temporalAccessor 本地日期时间
     * @return 对应时刻的日期对象
     */
    public static Date toDate(LocalDateTime temporalAccessor) {
        ZonedDateTime zdt = temporalAccessor.atZone(ZoneId.systemDefault());
        return Date.from(zdt.toInstant());
    }

    /**
     * 将本地日期转换为系统默认时区中该日最早的有效时刻。
     *
     * @param temporalAccessor 本地日期
     * @return 对应日期对象，兼容夏令时导致的午夜缺失
     */
    public static Date toDate(LocalDate temporalAccessor) {
        return Date.from(temporalAccessor.atStartOfDay(ZoneId.systemDefault()).toInstant());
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
     * 获取闭区间内按日期升序排列的所有日期，包含起止日期。
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 日期列表；起止同日时只有一个元素
     * @throws NullPointerException 任一日期为空时抛出
     * @throws IllegalArgumentException 开始日期晚于结束日期时抛出
     * @throws ArithmeticException 日期数量超过列表容量时抛出
     */
    public static List<LocalDate> getDatesBetween(LocalDate startDate, LocalDate endDate) {
        int count = Math.toIntExact(getDateCountBetween(startDate, endDate));
        List<LocalDate> dates = new ArrayList<>(count);
        for (int offset = 0; offset < count; offset++) {
            dates.add(startDate.plusDays(offset));
        }
        return dates;
    }

    /**
     * 获取日期闭区间内的全部日期，按系统时区忽略输入时分秒并返回每天起始时刻。
     *
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @return 升序日期列表，包含起止两天且不修改输入对象
     * @throws NullPointerException 任一日期为空时抛出
     * @throws IllegalArgumentException 开始日期晚于结束日期时抛出
     * @throws ArithmeticException 日期数量超过列表容量时抛出
     */
    public static List<Date> getDatesBetween(Date startDate, Date endDate) {
        return getDatesBetween(toLocalDate(startDate), toLocalDate(endDate)).stream()
                .map(DateUtils::toDate).toList();
    }

    /**
     * 计算闭区间内的日历日期数量，包含起止日期，不受夏令时影响。
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 日期数量；起止同日时为一
     * @throws NullPointerException 任一日期为空时抛出
     * @throws IllegalArgumentException 开始日期晚于结束日期时抛出
     */
    public static long getDateCountBetween(LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(startDate, "开始日期不能为空");
        Objects.requireNonNull(endDate, "结束日期不能为空");
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("开始日期不能晚于结束日期");
        }
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    /**
     * 按系统时区计算日期闭区间内的日历日期数量，忽略输入时分秒。
     *
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @return 包含起止两天的日期数量
     * @throws NullPointerException 任一日期为空时抛出
     * @throws IllegalArgumentException 开始日期晚于结束日期时抛出
     */
    public static long getDateCountBetween(Date startDate, Date endDate) {
        return getDateCountBetween(toLocalDate(startDate), toLocalDate(endDate));
    }

    /**
     * 获取指定年月的天数，二月按公历闰年规则计算。
     *
     * @param year 公历年份
     * @param month 月份，一至十二
     * @return 当月天数
     * @throws DateTimeException 年份或月份超出日历范围时抛出
     */
    public static int getDaysInMonth(int year, int month) {
        return YearMonth.of(year, month).lengthOfMonth();
    }

    /**
     * 获取指定公历年份的天数。
     *
     * @param year 公历年份
     * @return 平年三百六十五天，闰年三百六十六天
     * @throws DateTimeException 年份超出日历范围时抛出
     */
    public static int getDaysInYear(int year) {
        return Year.of(year).length();
    }

    /**
     * 按系统默认时区提取日历日期，兼容不支持直接转换时刻的数据库日期对象。
     *
     * @param date 日期时间
     * @return 日历日期
     * @throws NullPointerException 日期为空时抛出
     */
    private static LocalDate toLocalDate(Date date) {
        Objects.requireNonNull(date, "日期不能为空");
        return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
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
     * 使用系统默认时区执行时间运算，年月日按日历推进，时分秒按实际经过时长推进。
     *
     * @param date   原日期
     * @param amount 增加数量
     * @param unit   时间单位
     * @return 调整后的日期
     */
    private static Date add(Date date, long amount, ChronoUnit unit) {
        ZonedDateTime dateTime = Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault());
        return Date.from(dateTime.plus(amount, unit).toInstant());
    }
}
