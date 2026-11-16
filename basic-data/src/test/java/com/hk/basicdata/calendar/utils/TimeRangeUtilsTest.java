package com.hk.basicdata.calendar.utils;

import com.hk.common.core.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证合并与按时分秒计算的独立工具契约。
 *
 * @author hk
 * @date 2026-11-11
 */
class TimeRangeUtilsTest {
    /**
     * 乱序交叉区间按并集合并，各单位使用同一秒数换算且不提前舍入。
     */
    @Test
    void mergesAndConvertsUnits() {
        String ranges = "11:00:00-13:00:00,10:00:00-12:00:00,10:00:00-12:00:00";
        assertEquals("10:00:00-13:00:00", TimeRangeUtils.mergeTimeRanges(ranges));
        assertEquals(new BigDecimal("3.000000"), TimeRangeUtils.calculateAvailableTime(ranges, ChronoUnit.HOURS));
        assertEquals(TimeRangeUtils.calculateAvailableTime(ranges, ChronoUnit.HOURS),
                TimeRangeUtils.calculateAvailableTime(ranges));
        assertEquals(new BigDecimal("180.000000"), TimeRangeUtils.calculateAvailableTime(ranges, ChronoUnit.MINUTES));
        assertEquals(new BigDecimal("10800.000000"), TimeRangeUtils.calculateAvailableTime(ranges, ChronoUnit.SECONDS));
        assertEquals(new BigDecimal("0.016667"), TimeRangeUtils.calculateAvailableTime("10:00:00-10:00:01", ChronoUnit.MINUTES));
        assertEquals(new BigDecimal("0.000278"), TimeRangeUtils.calculateAvailableTime("10:00:00-10:00:01", ChronoUnit.HOURS));
    }

    /**
     * 空输入按零计算，未支持单位及非法时间段明确拒绝。
     */
    @Test
    void handlesEmptyAndInvalidInputs() {
        assertNull(TimeRangeUtils.mergeTimeRanges(null));
        assertEquals("", TimeRangeUtils.mergeTimeRanges(" "));
        assertEquals(new BigDecimal("0.000000"), TimeRangeUtils.calculateAvailableTime(null, ChronoUnit.SECONDS));
        assertThrows(ServiceException.class, () -> TimeRangeUtils.calculateAvailableTime("", ChronoUnit.DAYS));
        assertThrows(ServiceException.class, () -> TimeRangeUtils.calculateAvailableTime("", null));
        assertThrows(ServiceException.class, () -> TimeRangeUtils.calculateAvailableTime("23:00:00-01:00:00", ChronoUnit.HOURS));
    }

    /**
     * 逐段校验起止时刻，拒绝缺失、越界、零时长、倒序及跨日，并定位错误端点。
     *
     * @param ranges 待校验的时间段
     * @param expectedMessage 应包含的错误位置或原因
     */
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "24:00:00-23:59:59|第1个时间段的开始时间无效",
            "10:60:00-12:00:00|第1个时间段的开始时间无效",
            "10:00:60-12:00:00|第1个时间段的开始时间无效",
            "9:00:00-12:00:00|第1个时间段的开始时间无效",
            "-12:00:00|第1个时间段的开始时间无效",
            "10:00:00-24:00:00|第1个时间段的结束时间无效",
            "10:00:00-12:60:00|第1个时间段的结束时间无效",
            "10:00:00-12:00:60|第1个时间段的结束时间无效",
            "10:00:00-12:00|第1个时间段的结束时间无效",
            "10:00:00-|第1个时间段的结束时间无效",
            "10:00:00-10:00:00|结束时间必须晚于开始时间",
            "12:00:00-10:00:00|结束时间必须晚于开始时间",
            "23:00:00-01:00:00|不能跨日",
            "10:00:00~12:00:00|第1个时间段格式",
            "10:00:00-12:00:00,|第2个时间段格式",
            "10:00:00-12:00:00,11:00:00-24:00:00|第2个时间段的结束时间无效"
    })
    void rejectsInvalidEndpoints(String ranges, String expectedMessage) {
        var exception = assertThrows(ServiceException.class, () -> TimeRangeUtils.mergeTimeRanges(ranges));
        assertTrue(exception.getMessage().contains(expectedMessage), exception.getMessage());
    }

    /**
     * 合法边界、首尾空格、包含及相邻区间保留统一的排序合并语义。
     */
    @Test
    void normalizesValidBoundariesAndAdjacentRanges() {
        assertEquals("00:00:00-23:59:59", TimeRangeUtils.mergeTimeRanges("00:00:00-23:59:59"));
        assertEquals("08:00:00-11:00:00,13:00:00-14:00:00", TimeRangeUtils.mergeTimeRanges(
                " 13:00:00 - 14:00:00 ,09:00:00-10:00:00,08:00:00-09:00:00,09:30:00-11:00:00"));
    }
}
