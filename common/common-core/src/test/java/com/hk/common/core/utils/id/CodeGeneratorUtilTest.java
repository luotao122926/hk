package com.hk.common.core.utils.id;

import com.hk.common.core.enums.CodeSegmentRule;
import com.hk.common.core.enums.CodeSeparator;
import com.hk.common.core.enums.CodeSuffixRule;
import com.hk.common.core.utils.SpringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 验证编号可选段的参数约束、格式拼接及 Redis 规则参数。
 *
 * @author hk
 * @date 2026-11-16 15:13:25
 */
class CodeGeneratorUtilTest {

    /**
     * 北京时间已进入十一月十六日的固定时钟。
     */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-15T16:30:00Z"), ZoneOffset.UTC);

    /**
     * 模拟 Redis 返回结果并验证发号参数。
     */
    private StringRedisTemplate template;

    /**
     * 隔离测试中的静态模板查找，结束后恢复。
     */
    private MockedStatic<SpringUtils> spring;

    /**
     * 提供独立模板，避免单元测试访问业务 Redis。
     */
    @BeforeEach
    void setUp() {
        template = mock(StringRedisTemplate.class);
        spring = mockStatic(SpringUtils.class);
        spring.when(() -> SpringUtils.getBean(StringRedisTemplate.class)).thenReturn(template);
    }

    /**
     * 释放静态模拟，恢复其他测试的模板查找行为。
     */
    @AfterEach
    void tearDown() {
        spring.close();
    }

    /**
     * 无中间段时输出前缀与持续流水，并将无效分隔符规范化后绑定。
     */
    @Test
    void omitsMiddleSegmentAndItsUnusedSeparator() {
        redisReturns("1");
        assertEquals("SO-0000000001", CodeGeneratorUtil.next(Prefix.SO, CodeSeparator.HYPHEN,
                null, CodeSeparator.DOT, CodeSuffixRule.CONTINUOUS_SEQUENCE_10, CLOCK));
        verifyArguments("NONE:CONTINUOUS_SEQUENCE_10:HYPHEN:NONE", "CONTINUOUS", Long.toString(Long.MAX_VALUE));
    }

    /**
     * 无流水时输出前缀与日期，并向脚本传入空分区以仅绑定格式。
     */
    @Test
    void omitsSequenceAndBindsDateFormatWithoutCounter() {
        redisReturns("0");
        assertEquals("SO_20261116", CodeGeneratorUtil.next(Prefix.SO, CodeSeparator.UNDERSCORE,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.DOT, null, CLOCK));
        verifyArguments("DATE_YYYYMMDD:NONE:UNDERSCORE:NONE", "", "0");
    }

    /**
     * 无流水时支持随机段和无分隔格式。
     */
    @Test
    void supportsRandomSegmentWithoutSequence() {
        redisReturns("0");
        assertTrue(CodeGeneratorUtil.next(Prefix.SO, CodeSegmentRule.RANDOM_ALPHANUMERIC_8, null)
                .matches("SO[A-Z0-9]{8}"));
        verifyArguments("RANDOM_ALPHANUMERIC_8:NONE", "", "0");
    }

    /**
     * 原有三段格式保留规则签名、北京时间与流水位数。
     */
    @Test
    void preservesExistingThreeSegmentFormat() {
        redisReturns("42");
        assertEquals("SO20261116000042", CodeGeneratorUtil.next(Prefix.SO, CodeSeparator.NONE,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.NONE, CodeSuffixRule.DAILY_SEQUENCE_6, CLOCK));
        verifyArguments("DATE_YYYYMMDD:DAILY_SEQUENCE_6", "DAY:20261116", Long.toString(Long.MAX_VALUE));
    }

    /**
     * 必填前缀与后两段至少选择一个的约束在访问 Redis 之前检查。
     */
    @Test
    void rejectsMissingPrefixAndBothMissingSegments() {
        assertThrows(NullPointerException.class, () -> CodeGeneratorUtil.next(null,
                CodeSegmentRule.DATE_YYYYMMDD, null));
        assertThrows(IllegalArgumentException.class, () -> CodeGeneratorUtil.next(Prefix.SO, null, null));
        verifyNoInteractions(template);
    }

    /**
     * 没有日期段时仅支持持续流水，避免周期重置后重复。
     */
    @Test
    void rejectsResettingSequenceWithoutDate() {
        for (CodeSuffixRule suffix : CodeSuffixRule.values()) {
            assertEquals(suffix == CodeSuffixRule.CONTINUOUS_SEQUENCE_10, suffix.supports(null));
            if (suffix != CodeSuffixRule.CONTINUOUS_SEQUENCE_10) {
                assertThrows(IllegalArgumentException.class, () -> CodeGeneratorUtil.next(Prefix.SO, null, suffix));
            }
        }
        verifyNoInteractions(template);
    }

    /**
     * 两段格式继续拒绝规则冲突、损坏状态以及不符合预期的脚本返回值。
     */
    @Test
    void rejectsRedisErrorsForTwoSegmentFormats() {
        for (String result : List.of("-1", "-2", "-3", "1", "invalid")) {
            redisReturns(result);
            assertThrows(IllegalStateException.class, () -> CodeGeneratorUtil.next(Prefix.SO,
                    CodeSegmentRule.DATE_YYYYMMDD, null));
        }
        redisReturns("0");
        assertThrows(IllegalStateException.class, () -> CodeGeneratorUtil.next(Prefix.SO,
                null, CodeSuffixRule.CONTINUOUS_SEQUENCE_10));
    }

    /**
     * 配置脚本的模拟返回值。
     *
     * @param result 脚本返回的原始字符串
     */
    private void redisReturns(String result) {
        doReturn(result).when(template).execute(any(), any(RedisSerializer.class), any(), anyList(), any(), any(), any());
    }

    /**
     * 验证实际发给 Redis 的格式、计数分区与上限。
     *
     * @param rule 格式签名
     * @param period 计数分区，无流水时为空
     * @param maximum 流水号上限，无流水时为零
     */
    private void verifyArguments(String rule, String period, String maximum) {
        verify(template).execute(any(), any(RedisSerializer.class), any(), eq(List.of("business:code:SO")),
                eq(rule), eq(period), eq(maximum));
    }

    /**
     * 单元测试使用的业务前缀。
     *
     * @author hk
     * @date 2026-11-16 15:13:25
     */
    private enum Prefix {

        /**
         * 销售订单测试前缀。
         */
        SO
    }
}
