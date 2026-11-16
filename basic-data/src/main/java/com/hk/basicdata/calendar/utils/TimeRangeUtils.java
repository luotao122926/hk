package com.hk.basicdata.calendar.utils;

import com.hk.common.core.exception.ServiceException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 同日时间段工具，统一起止时间校验、合并、排序与时长计算口径。
 *
 * @author hk
 * @date 2026-11-11
 */
public final class TimeRangeUtils {

    /**
     * 严格校验二十四小时制的时分秒，禁止将非法时刻自动纠正。
     */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    /**
     * 禁止实例化工具类。
     */
    private TimeRangeUtils() {
    }

    /**
     * 默认按小时计算同日时间段并集的可用时长。
     *
     * @param timeRanges 英文逗号分隔的 HH:mm:ss-HH:mm:ss 时间段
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
     * @param timeRanges 英文逗号分隔的 HH:mm:ss-HH:mm:ss 时间段
     * @param unit 返回单位，仅支持 HOURS、MINUTES、SECONDS
     * @return 可用时长，四舍五入保留六位小数，空内容为零
     * @throws ServiceException 单位不支持或时间段不合法时抛出
     */
    public static BigDecimal calculateAvailableTime(String timeRanges, ChronoUnit unit) {
        if (unit != ChronoUnit.HOURS && unit != ChronoUnit.MINUTES && unit != ChronoUnit.SECONDS) {
            throw new ServiceException("可用时间单位仅支持小时、分钟、秒");
        }
        String merged = mergeTimeRanges(timeRanges);
        long seconds = 0;
        if (merged != null && !merged.isBlank()) {
            for (String interval : merged.split(",")) {
                String[] endpoints = interval.split("-");
                seconds += LocalTime.parse(endpoints[1]).toSecondOfDay() - LocalTime.parse(endpoints[0]).toSecondOfDay();
            }
        }
        return BigDecimal.valueOf(seconds).divide(BigDecimal.valueOf(unit.getDuration().getSeconds()), 6, RoundingMode.HALF_UP);
    }

    /**
     * 合并同日重叠、包含及首尾相接的时间段，并按开始时间升序返回。
     *
     * @param timeRanges 英文逗号分隔的 HH:mm:ss-HH:mm:ss 时间段
     * @return 合并排序后的文本，空输入保持空语义
     * @throws ServiceException 时间段不合法时抛出
     */
    public static String mergeTimeRanges(String timeRanges) {

        if (timeRanges == null || timeRanges.isBlank()) {
            return timeRanges == null ? null : "";
        }
        List<LocalTime[]> intervals = new ArrayList<>();
        int segmentNumber = 0;
        for (String segment : timeRanges.split(",", -1)) {
            segmentNumber++;
            String[] endpoints = segment.trim().split("-", -1);
            if (endpoints.length != 2) {
                throw new ServiceException("第" + segmentNumber + "个时间段格式须为HH:mm:ss-HH:mm:ss，多段使用英文逗号分隔");
            }
            LocalTime start = parseEndpoint(endpoints[0], "开始时间", segmentNumber);
            LocalTime end = parseEndpoint(endpoints[1], "结束时间", segmentNumber);
            if (!end.isAfter(start)) {
                throw new ServiceException("第" + segmentNumber + "个时间段的结束时间必须晚于开始时间，且不能跨日");
            }
            intervals.add(new LocalTime[]{start, end});
        }
        intervals.sort(Comparator.comparing(interval -> interval[0]));
        List<String> mergedIntervals = new ArrayList<>();
        LocalTime mergedStart = null;
        LocalTime mergedEnd = null;
        for (LocalTime[] interval : intervals) {
            if (mergedStart == null) {
                mergedStart = interval[0];
                mergedEnd = interval[1];
            } else if (!interval[0].isAfter(mergedEnd)) {
                if (interval[1].isAfter(mergedEnd)) {
                    mergedEnd = interval[1];
                }
            } else {
                mergedIntervals.add(mergedStart.format(TIME_FORMAT) + "-" + mergedEnd.format(TIME_FORMAT));
                mergedStart = interval[0];
                mergedEnd = interval[1];
            }
        }
        mergedIntervals.add(mergedStart.format(TIME_FORMAT) + "-" + mergedEnd.format(TIME_FORMAT));
        return String.join(",", mergedIntervals);
    }

    /**
     * 校验并解析单个起止时刻，错误信息定位到原始时间段及对应端点。
     *
     * @param value 原始时刻文本
     * @param endpointName 开始时间或结束时间
     * @param segmentNumber 原始时间段序号，从一开始
     * @return 合法的同日时刻
     * @throws ServiceException 格式不符或时分秒超出范围时抛出
     */
    private static LocalTime parseEndpoint(String value, String endpointName, int segmentNumber) {
        String time = value.trim();
        String message = "第" + segmentNumber + "个时间段的" + endpointName
                + "无效，须为HH:mm:ss格式且在00:00:00至23:59:59之间";
        if (!time.matches("\\d{2}:\\d{2}:\\d{2}")) {
            throw new ServiceException(message);
        }
        try {
            return LocalTime.parse(time, TIME_FORMAT);
        } catch (DateTimeParseException exception) {
            throw new ServiceException(message);
        }
    }
}
