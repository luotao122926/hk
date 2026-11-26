package com.hk.common.core.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import java.text.ParseException;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证日期解析、闭区间计数、闰年及夏令时边界。
 *
 * @author hk
 * @date 2026-11-17 10:00:00
 */
@ResourceLock("java.util.TimeZone.default")
class DateUtilsTest {

    /**
     * 自动识别必须保留时分秒，严格解析不能接受不存在的日期或尾部内容。
     *
     * @throws ParseException 候选格式解析意外失败时抛出
     */
    @Test
    void parsesFullInputWithoutLenientRollover() throws ParseException {
        Date expected = DateUtils.parseDateTime("2024-02-29 10:20:30");
        assertEquals(expected, DateUtils.parseDate((Object) "2024/02/29 10:20:30"));
        assertEquals(expected, DateUtils.parseDate((Object) "2024.02.29 10:20:30"));
        assertEquals(DateUtils.parseDate("2024-02-29"),
                DateUtils.parseDate("2024/02/29", "yyyy-MM-dd", "yyyy/MM/dd"));
        assertNull(DateUtils.parseDate((Object) "2023-02-29"));
        assertNull(DateUtils.parseDate((Object) "2024-02-29invalid"));
        assertNull(DateUtils.parseDate((Object) null));
        assertNull(DateUtils.parseDate((Object) ""));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.parseDate("2023-02-29"));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.parseDate("2024-02-29 10:20:30"));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.parseDateTime("2024-02-29 24:00:00"));
        assertThrows(ParseException.class, () -> DateUtils.parseDate("invalid", "yyyy-MM-dd"));
        Date copy = DateUtils.parseDate((Object) expected);
        assertEquals(expected, copy);
        assertNotSame(expected, copy);
    }

    /**
     * 日期列表与数量必须跨越闰日和年末，并包含起止两天。
     */
    @Test
    void listsAndCountsInclusiveCalendarDates() {
        LocalDate start = LocalDate.of(2024, 2, 28);
        LocalDate end = LocalDate.of(2024, 3, 1);
        assertEquals(List.of(start, LocalDate.of(2024, 2, 29), end), DateUtils.getDatesBetween(start, end));
        assertEquals(3, DateUtils.getDateCountBetween(start, end));
        assertEquals(List.of(start), DateUtils.getDatesBetween(start, start));
        assertEquals(1, DateUtils.getDateCountBetween(start, start));
        assertEquals(2, DateUtils.getDateCountBetween(LocalDate.of(2026, 12, 31), LocalDate.of(2027, 1, 1)));
        assertEquals(List.of(LocalDate.MAX), DateUtils.getDatesBetween(LocalDate.MAX, LocalDate.MAX));
        assertEquals(366, DateUtils.getDateCountBetween(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)));
    }

    /**
     * 逆序日期和空输入必须明确拒绝，超大区间计数不能依赖构造列表。
     */
    @Test
    void rejectsInvalidRangesAndCountsWithoutAllocatingDates() {
        LocalDate day = LocalDate.of(2026, 11, 17);
        assertThrows(IllegalArgumentException.class, () -> DateUtils.getDatesBetween(day, day.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.getDateCountBetween(day, day.minusDays(1)));
        assertThrows(NullPointerException.class, () -> DateUtils.getDatesBetween((LocalDate) null, day));
        assertThrows(NullPointerException.class, () -> DateUtils.getDateCountBetween(day, null));
        assertTrue(DateUtils.getDateCountBetween(LocalDate.MIN, LocalDate.MAX) > Integer.MAX_VALUE);
        assertThrows(ArithmeticException.class, () -> DateUtils.getDatesBetween(LocalDate.MIN, LocalDate.MAX));
    }

    /**
     * 月天数与年天数必须遵守世纪闰年规则，并拒绝非法月份和年份。
     */
    @Test
    void usesGregorianLeapYearRules() {
        assertEquals(29, DateUtils.getDaysInMonth(2000, 2));
        assertEquals(28, DateUtils.getDaysInMonth(1900, 2));
        assertEquals(31, DateUtils.getDaysInMonth(2026, 1));
        assertEquals(30, DateUtils.getDaysInMonth(2026, 4));
        assertEquals(366, DateUtils.getDaysInYear(2000));
        assertEquals(365, DateUtils.getDaysInYear(1900));
        assertThrows(DateTimeException.class, () -> DateUtils.getDaysInMonth(2026, 0));
        assertThrows(DateTimeException.class, () -> DateUtils.getDaysInMonth(2026, 13));
        assertThrows(DateTimeException.class, () -> DateUtils.getDaysInYear(1_000_000_000));
    }

    /**
     * 日期对象区间忽略时分秒，按本地日历跨越二十三小时的夏令时日期。
     */
    @Test
    void dateOverloadsIgnoreTimeAndPreserveInputsAcrossDst() {
        TimeZone previous = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
            Date start = DateUtils.parseDateTime("2024-03-09 23:59:59");
            Date end = DateUtils.parseDateTime("2024-03-11 00:00:01");
            long startMillis = start.getTime();
            long endMillis = end.getTime();
            List<Date> dates = DateUtils.getDatesBetween(start, end);
            assertEquals(List.of("2024-03-09", "2024-03-10", "2024-03-11"),
                    dates.stream().map(DateUtils::formatDate).toList());
            assertEquals(3, DateUtils.getDateCountBetween(start, end));
            assertTrue(dates.stream().allMatch(d -> DateUtils.format(d, "HH:mm:ss").equals("00:00:00")));
            assertEquals(startMillis, start.getTime());
            assertEquals(endMillis, end.getTime());
            assertEquals(1, DateUtils.getDateCountBetween(DateUtils.parseDateTime("2024-03-09 23:00:00"),
                    DateUtils.parseDateTime("2024-03-09 01:00:00")));
            java.sql.Date sqlDate = new java.sql.Date(startMillis);
            assertEquals(3, DateUtils.getDateCountBetween(sqlDate, end));
        } finally {
            TimeZone.setDefault(previous);
        }
    }

    /**
     * 夏令时回拨期间增加小时按实际时长推进，增加一天仍保留本地钟点。
     */
    @Test
    void addsElapsedHoursAndCalendarDaysAcrossDst() {
        TimeZone previous = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
            Date overlap = Date.from(Instant.parse("2024-11-03T05:30:00Z"));
            assertEquals(Instant.parse("2024-11-03T06:30:00Z"), DateUtils.addHours(overlap, 1).toInstant());
            Date before = DateUtils.parseDateTime("2024-03-09 12:00:00");
            assertEquals("2024-03-10 12:00:00", DateUtils.formatDateTime(DateUtils.addDays(before, 1)));
            assertEquals("2024-03-10 13:00:00", DateUtils.formatDateTime(DateUtils.addHours(before, 24)));
            assertEquals("2025-02-28", DateUtils.formatDate(DateUtils.addYears(DateUtils.parseDate("2024-02-29"), 1)));
            assertEquals("2024-02-29", DateUtils.formatDate(DateUtils.addMonths(DateUtils.parseDate("2024-01-31"), 1)));
            LocalDate midnightGap = LocalDate.of(2018, 11, 4);
            TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
            assertEquals(midnightGap.atStartOfDay(ZoneId.systemDefault()).toInstant(), DateUtils.toDate(midnightGap).toInstant());
        } finally {
            TimeZone.setDefault(previous);
        }
    }

    /**
     * 时刻差计算保留完整二十四小时语义，处理反向输入与毫秒相减可能溢出的区间。
     */
    @Test
    void computesElapsedDifferencesWithoutSubtractingLongTimestamps() {
        Date start = Date.from(Instant.parse("2026-11-17T00:00:00Z"));
        Date end = Date.from(Instant.parse("2026-11-18T02:03:59Z"));
        assertEquals(1, DateUtils.differentDaysByMillisecond(start, end));
        assertEquals(1, DateUtils.differentDaysByMillisecond(end, start));
        assertEquals("1天2小时3分钟", DateUtils.timeDistance(end, start));
        assertEquals("-1天-2小时-3分钟", DateUtils.timeDistance(start, end));
        assertEquals(0, DateUtils.differentDaysByMillisecond(start, new Date(start.getTime() + 1)));
        assertEquals(0, DateUtils.differentDaysByMillisecond(new Date(start.getTime() + 86_399_999), start));
        assertEquals("0天0小时0分钟", DateUtils.timeDistance(start, new Date(start.getTime() + 59_999)));
        assertThrows(ArithmeticException.class,
                () -> DateUtils.differentDaysByMillisecond(new Date(Long.MIN_VALUE), new Date(Long.MAX_VALUE)));
        assertEquals("213503982334天14小时25分钟",
                DateUtils.timeDistance(new Date(Long.MAX_VALUE), new Date(Long.MIN_VALUE)));
    }
}
