package com.hk.basicdata.calendar.utils;

import com.hk.common.core.exception.ServiceException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 同日时间段工具，统一半开区间的起止校验、合并排序、扣减与时长计算口径。
 * 结束时刻允许使用24:00:00表示当天结束，开始时刻仍须位于00:00:00至23:59:59之间。
 *
 * @author hk
 * @date 2026-11-19 10:00:00
 */
public final class TimeRangeUtils {

    /**
     * 严格校验二十四小时制的时分秒，禁止将非法时刻自动纠正。
     */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    /**
     * 当天结束边界对应的秒数，用于准确表达完整二十四小时。
     */
    private static final int DAY_SECONDS = 24 * 60 * 60;

    /**
     * 禁止实例化工具类。
     */
    private TimeRangeUtils() {
    }

    /**
     * 默认按小时计算同日时间段并集的可用时长。
     *
     * @param timeRanges 英文逗号分隔的HH:mm:ss-HH:mm:ss时间段，结束时刻可为24:00:00
     * @return 可用小时数，四舍五入保留六位小数，空内容为零
     * @throws ServiceException 时间段不合法时抛出
     */
    public static BigDecimal calculateAvailableTime(String timeRanges) {
        return calculateAvailableTime(timeRanges, ChronoUnit.HOURS);
    }

    /**
     * 计算同日时间段并集的可用时长，按指定单位换算。
     * 计算前自动合并，避免原始输入中的重叠区间重复计时。
     *
     * @param timeRanges 英文逗号分隔的HH:mm:ss-HH:mm:ss时间段，结束时刻可为24:00:00
     * @param unit 返回单位，仅支持HOURS、MINUTES、SECONDS
     * @return 可用时长，四舍五入保留六位小数，空内容为零
     * @throws ServiceException 单位不支持或时间段不合法时抛出
     */
    public static BigDecimal calculateAvailableTime(String timeRanges, ChronoUnit unit) {
        if (unit != ChronoUnit.HOURS && unit != ChronoUnit.MINUTES && unit != ChronoUnit.SECONDS) {
            throw new ServiceException("可用时间单位仅支持小时、分钟、秒");
        }
        long seconds = 0;
        for (int[] interval : parseAndMerge(timeRanges)) {
            seconds += interval[1] - interval[0];
        }
        return BigDecimal.valueOf(seconds).divide(BigDecimal.valueOf(unit.getDuration().getSeconds()),
                6, RoundingMode.HALF_UP);
    }

    /**
     * 合并同日重叠、包含及首尾相接的时间段，并按开始时间升序返回。
     *
     * @param timeRanges 英文逗号分隔的HH:mm:ss-HH:mm:ss时间段，结束时刻可为24:00:00
     * @return 合并排序后的文本，空输入保持空语义
     * @throws ServiceException 时间段不合法时抛出
     */
    public static String mergeTimeRanges(String timeRanges) {
        if (timeRanges == null) {
            return null;
        }
        return formatIntervals(parseAndMerge(timeRanges));
    }

    /**
     * 从同日可用时间段并集中扣除异常时间段并集，保留剩余时间段并按时间排序。
     * 两侧均按左闭右开区间计算，相接端点不产生额外扣减；完整一天应传入00:00:00-24:00:00。
     *
     * @param availableRanges 原可用时间段，空内容表示没有可用时间
     * @param exceptionRanges 待扣减的异常时间段，空内容表示不扣减
     * @return 扣减后合并排序的可用时间段，无剩余时间时返回空字符串
     * @throws ServiceException 任一时间段不合法时抛出
     */
    public static String subtractTimeRanges(String availableRanges, String exceptionRanges) {
        List<int[]> available = parseAndMerge(availableRanges);
        List<int[]> exceptions = parseAndMerge(exceptionRanges);
        List<int[]> remaining = new ArrayList<>();
        int exceptionIndex = 0;
        for (int[] interval : available) {
            int cursor = interval[0];
            while (exceptionIndex < exceptions.size() && exceptions.get(exceptionIndex)[1] <= cursor) {
                exceptionIndex++;
            }
            int current = exceptionIndex;
            while (current < exceptions.size() && exceptions.get(current)[0] < interval[1]) {
                int[] exception = exceptions.get(current);
                if (exception[0] > cursor) {
                    remaining.add(new int[]{cursor, exception[0]});
                }
                cursor = Math.max(cursor, exception[1]);
                if (cursor >= interval[1]) {
                    break;
                }
                current++;
            }
            exceptionIndex = current;
            if (cursor < interval[1]) {
                remaining.add(new int[]{cursor, interval[1]});
            }
        }
        return formatIntervals(remaining);
    }

    /**
     * 校验原始时间段，将端点转换为当天秒数后排序并合并重叠及相邻区间。
     *
     * @param timeRanges 原始时间段文本，空内容返回空集合
     * @return 按开始秒数升序排列且互不重叠的半开区间
     * @throws ServiceException 时间段格式或起止顺序不合法时抛出
     */
    private static List<int[]> parseAndMerge(String timeRanges) {
        List<int[]> intervals = new ArrayList<>();
        if (timeRanges == null || timeRanges.isBlank()) {
            return intervals;
        }
        int segmentNumber = 0;
        for (String segment : timeRanges.split(",", -1)) {
            segmentNumber++;
            String[] endpoints = segment.trim().split("-", -1);
            if (endpoints.length != 2) {
                throw new ServiceException("第" + segmentNumber + "个时间段格式须为HH:mm:ss-HH:mm:ss，多段使用英文逗号分隔");
            }
            int start = parseEndpoint(endpoints[0], false, segmentNumber);
            int end = parseEndpoint(endpoints[1], true, segmentNumber);
            if (end <= start) {
                throw new ServiceException("第" + segmentNumber + "个时间段的结束时间必须晚于开始时间，且不能跨日");
            }
            intervals.add(new int[]{start, end});
        }
        intervals.sort(Comparator.comparingInt(interval -> interval[0]));
        List<int[]> merged = new ArrayList<>();
        for (int[] interval : intervals) {
            if (merged.isEmpty() || interval[0] > merged.get(merged.size() - 1)[1]) {
                merged.add(interval);
            } else {
                int[] previous = merged.get(merged.size() - 1);
                previous[1] = Math.max(previous[1], interval[1]);
            }
        }
        return merged;
    }

    /**
     * 将合法的当天秒数区间格式化为统一的时分秒文本。
     *
     * @param intervals 已按时间排序的合法半开区间
     * @return 英文逗号分隔的区间文本，空集合返回空字符串
     */
    private static String formatIntervals(List<int[]> intervals) {
        List<String> formatted = new ArrayList<>(intervals.size());
        for (int[] interval : intervals) {
            String start = LocalTime.ofSecondOfDay(interval[0]).format(TIME_FORMAT);
            String end = interval[1] == DAY_SECONDS ? "24:00:00"
                    : LocalTime.ofSecondOfDay(interval[1]).format(TIME_FORMAT);
            formatted.add(start + "-" + end);
        }
        return String.join(",", formatted);
    }

    /**
     * 校验并解析起止时刻，结束端点额外允许24:00:00，错误信息定位到原始时间段。
     *
     * @param value 原始时刻文本
     * @param endEndpoint 是否为结束端点
     * @param segmentNumber 原始时间段序号，从一开始
     * @return 合法的当天秒数，范围为零至八万六千四百
     * @throws ServiceException 格式不符或时分秒超出范围时抛出
     */
    private static int parseEndpoint(String value, boolean endEndpoint, int segmentNumber) {
        String time = value.trim();
        if (endEndpoint && "24:00:00".equals(time)) {
            return DAY_SECONDS;
        }
        String message = "第" + segmentNumber + "个时间段的" + (endEndpoint ? "结束时间" : "开始时间")
                + "无效，须为HH:mm:ss格式且在00:00:00至23:59:59之间"
                + (endEndpoint ? "，结束时间允许24:00:00" : "");
        if (!time.matches("\\d{2}:\\d{2}:\\d{2}")) {
            throw new ServiceException(message);
        }
        try {
            return LocalTime.parse(time, TIME_FORMAT).toSecondOfDay();
        } catch (DateTimeParseException exception) {
            throw new ServiceException(message);
        }
    }
}
