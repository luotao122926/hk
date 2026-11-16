package com.hk.common.core.utils.id;

import com.hk.common.core.utils.SpringUtils;

import com.hk.common.core.enums.CodeSegmentRule;
import com.hk.common.core.enums.CodeSeparator;
import com.hk.common.core.enums.CodeSuffixRule;
import com.hk.common.redis.config.RedisConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用本机隔离 Redis 验证真实 Lua、项目 JSON 序列化模板与并发发号。
 * 仅在明确提供测试端口时运行，不连接业务 Redis，也不清空整个数据库。
 *
 * @author hk
 * @date 2026-11-16 15:13:25
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@EnabledIfEnvironmentVariable(named = "HK_TEST_REDIS_PORT", matches = "\\d+")
@Timeout(30)
class CodeGeneratorRedisIntegrationTest {

    /**
     * 固定在北京时间二零二六年十一月四日的测试时钟。
     */
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-03T16:30:00Z"), ZoneOffset.UTC);

    /**
     * 测试独占的 Redis 状态键。
     */
    private static final List<String> KEYS = Arrays.stream(Prefix.values())
            .map(prefix -> "business:code:" + prefix.name()).toList();

    private LettuceConnectionFactory connectionFactory;

    private StringRedisTemplate template;

    private StringRedisTemplate state;

    /**
     * 测试之前的 Spring 工具上下文，结束后原样恢复。
     */
    private Object previousBeanFactory;

    /**
     * 连接显式指定的本机测试 Redis，生成器使用项目原有的 JSON 序列化模板。
     */
    @BeforeAll
    void connect() {
        int port = Integer.parseInt(System.getenv("HK_TEST_REDIS_PORT"));
        connectionFactory = new LettuceConnectionFactory("127.0.0.1", port);
        connectionFactory.afterPropertiesSet();
        template = new RedisConfig().redisTemplate(connectionFactory);
        template.afterPropertiesSet();
        state = new StringRedisTemplate(connectionFactory);
        state.delete(KEYS);
        previousBeanFactory = ReflectionTestUtils.getField(SpringUtils.class, "beanFactory");
        DefaultListableBeanFactory beans = new DefaultListableBeanFactory();
        beans.registerSingleton("redisTemplate", template);
        new SpringUtils().postProcessBeanFactory(beans);
    }

    /**
     * 仅清理当前测试声明的前缀，不删除其他 Redis 数据。
     */
    @AfterEach
    void clearPrefixes() {
        state.delete(KEYS);
    }

    /**
     * 关闭测试连接及客户端线程。
     */
    @AfterAll
    void close() {
        ReflectionTestUtils.setField(SpringUtils.class, "beanFactory", previousBeanFactory);
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }

    /**
     * 多个调用方并发使用静态工具取号无重复，后续调用从已分配序号继续。
     *
     * @throws Exception 并发查询或等待失败时抛出
     */
    @Test
    void allocatesAtomicallyAcrossConcurrentInstancesAndRecreation() throws Exception {
        List<CodeCaller> generators = List.of(
                new CodeCaller(CLOCK), new CodeCaller(CLOCK));
        ThreadPoolExecutor executor = new ThreadPoolExecutor(8, 8, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(256), new ThreadPoolExecutor.AbortPolicy());
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int index = 0; index < 200; index++) {
                CodeCaller generator = generators.get(index % generators.size());
                futures.add(executor.submit(() -> generator.next(Prefix.TST_BC_DAILY,
                        CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6)));
            }
            Set<String> codes = new HashSet<>();
            for (Future<String> future : futures) {
                assertTrue(codes.add(future.get(15, TimeUnit.SECONDS)));
            }
            assertEquals(200, codes.size());
            assertTrue(codes.contains("TST_BC_DAILY20261104000001"));
            assertTrue(codes.contains("TST_BC_DAILY20261104000200"));
            assertEquals("TST_BC_DAILY20261104000201", new CodeCaller(CLOCK)
                    .next(Prefix.TST_BC_DAILY, CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
            assertEquals(-1L, state.getExpire("business:code:TST_BC_DAILY"));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * 每日计数进入新日期从一开始，回到历史日期不会丢失原计数。
     */
    @Test
    void preservesHistoricalDailyCountersAcrossDateBoundaries() {
        CodeCaller today = new CodeCaller(CLOCK);
        CodeCaller tomorrow = new CodeCaller(Clock.offset(CLOCK, Duration.ofDays(1)));
        assertEquals("TST_BC_DAILY20261104000001", today.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertEquals("TST_BC_DAILY20261105000001", tomorrow.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertEquals("TST_BC_DAILY20261104000002", today.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
    }

    /**
     * 四位日流水超过初始位数继续递增，次日建立新分区并恢复最小补零位数。
     */
    @Test
    void expandsDailySequenceWidthAndResetsOnNewDate() {
        CodeCaller today = new CodeCaller(CLOCK);
        String key = "business:code:TST_BC_DAILY4";
        assertEquals("TST_BC_DAILY4202611040001", today.next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4));
        state.opsForHash().put(key, "DAY:20261104", "9998");
        assertEquals("TST_BC_DAILY4202611049999", today.next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4));
        assertEquals("TST_BC_DAILY42026110410000", today.next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4));
        assertEquals("TST_BC_DAILY42026110410001", today.next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4));
        state.opsForHash().put(key, "DAY:20261104", "99999");
        assertEquals("TST_BC_DAILY420261104100000", today.next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4));
        assertEquals("100000", state.opsForHash().get(key, "DAY:20261104"));
        assertEquals("TST_BC_DAILY4202611050001", new CodeCaller(
                Clock.offset(CLOCK, Duration.ofDays(1))).next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4));
        assertThrows(IllegalStateException.class, () -> today.next(Prefix.TST_BC_DAILY4,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
    }

    /**
     * 月度计数跨日不断号、跨月从一开始，不同前缀互不影响。
     */
    @Test
    void partitionsMonthlyCountersAndSeparatesPrefixes() {
        CodeCaller generator = new CodeCaller(CLOCK);
        assertEquals("TST_BC_MONTH202611000001", generator.next(Prefix.TST_BC_MONTH,
                CodeSegmentRule.DATE_YYYYMM, CodeSuffixRule.MONTHLY_SEQUENCE_6));
        assertEquals("TST_BC_MONTH202611000002", new CodeCaller(
                Clock.offset(CLOCK, Duration.ofDays(1))).next(Prefix.TST_BC_MONTH,
                CodeSegmentRule.DATE_YYYYMM, CodeSuffixRule.MONTHLY_SEQUENCE_6));
        assertEquals("TST_BC_MONTH202612000001", new CodeCaller(
                Clock.offset(CLOCK, Duration.ofDays(30))).next(Prefix.TST_BC_MONTH,
                CodeSegmentRule.DATE_YYYYMM, CodeSuffixRule.MONTHLY_SEQUENCE_6));
        assertEquals("TST_BC_DAILY20261104000001", generator.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
    }

    /**
     * 随机中间段不创建独立计数，十位流水跨日期继续递增。
     */
    @Test
    void keepsRandomCodesOnOneContinuousCounter() {
        String first = new CodeCaller(CLOCK).next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.RANDOM_ALPHANUMERIC_8, CodeSuffixRule.CONTINUOUS_SEQUENCE_10);
        String second = new CodeCaller(Clock.offset(CLOCK, Duration.ofDays(1)))
                .next(Prefix.TST_BC_RANDOM, CodeSegmentRule.RANDOM_ALPHANUMERIC_8,
                        CodeSuffixRule.CONTINUOUS_SEQUENCE_10);
        assertTrue(first.matches("TST_BC_RANDOM[A-Z0-9]{8}0000000001"));
        assertTrue(second.matches("TST_BC_RANDOM[A-Z0-9]{8}0000000002"));
        assertEquals(2L, state.opsForHash().size("business:code:TST_BC_RANDOM"));
    }

    /**
     * 不同业务枚举中的同名前缀共享计数，切换规则不会创建另一组可重复编号。
     */
    @Test
    void bindsRulesAcrossPeriodsAndPrefixEnumTypes() {
        CodeCaller generator = new CodeCaller(CLOCK);
        generator.next(Prefix.TST_BC_DAILY, CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6);
        assertEquals("TST_BC_DAILY20261104000002", generator.next(OtherPrefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertThrows(IllegalStateException.class, () -> generator.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMM, CodeSuffixRule.MONTHLY_SEQUENCE_6));
        assertThrows(IllegalStateException.class, () -> new CodeCaller(
                Clock.offset(CLOCK, Duration.ofDays(1))).next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.MONTHLY_SEQUENCE_6));
        assertEquals("2", state.opsForHash().get("business:code:TST_BC_DAILY", "DAY:20261104"));
    }

    /**
     * 六位流水自动扩位，已分配的计数不会回绕。
     */
    @Test
    void expandsSixDigitSequenceWithoutWrapping() {
        CodeCaller generator = new CodeCaller(CLOCK);
        generator.next(Prefix.TST_BC_DAILY, CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6);
        state.opsForHash().put("business:code:TST_BC_DAILY", "DAY:20261104", "999998");
        assertEquals("TST_BC_DAILY20261104999999", generator.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertEquals("TST_BC_DAILY202611041000000", generator.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertEquals("1000000", state.opsForHash().get("business:code:TST_BC_DAILY", "DAY:20261104"));
    }

    /**
     * 损坏计数、规则缺失或设置有效期时拒绝发号，避免静默重置序号。
     */
    @Test
    void rejectsCorruptedOrExpiringState() {
        CodeCaller generator = new CodeCaller(CLOCK);
        String key = "business:code:TST_BC_DAILY";
        generator.next(Prefix.TST_BC_DAILY, CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6);
        for (String invalid : List.of("-1", "1.5", "01", "broken", "9223372036854775808")) {
            state.opsForHash().put(key, "DAY:20261104", invalid);
            assertThrows(IllegalStateException.class, () -> generator.next(Prefix.TST_BC_DAILY,
                    CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        }
        state.opsForHash().put(key, "DAY:20261104", "1");
        state.opsForHash().delete(key, "rule");
        assertThrows(IllegalStateException.class, () -> generator.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        state.opsForHash().put(key, "rule", "DATE_YYYYMMDD:DAILY_SEQUENCE_6");
        state.expire(key, Duration.ofMinutes(1));
        assertThrows(IllegalStateException.class, () -> generator.next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertEquals("1", state.opsForHash().get(key, "DAY:20261104"));
    }

    /**
     * 两处分隔符进入格式绑定，修改任一位置都不能静默切换编号格式。
     */
    @Test
    void separatesSegmentsAndBindsCompleteFormat() {
        String code = CodeGeneratorUtil.next(Prefix.TST_BC_SEPARATED, CodeSeparator.HYPHEN,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.UNDERSCORE, CodeSuffixRule.DAILY_SEQUENCE_4, CLOCK);
        assertEquals("TST_BC_SEPARATED-20261104_0001", code);
        String key = "business:code:TST_BC_SEPARATED";
        assertEquals("DATE_YYYYMMDD:DAILY_SEQUENCE_4:HYPHEN:UNDERSCORE", state.opsForHash().get(key, "rule"));
        assertThrows(IllegalStateException.class, () -> CodeGeneratorUtil.next(Prefix.TST_BC_SEPARATED,
                CodeSeparator.NONE, CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.UNDERSCORE,
                CodeSuffixRule.DAILY_SEQUENCE_4, CLOCK));
        assertThrows(IllegalStateException.class, () -> CodeGeneratorUtil.next(Prefix.TST_BC_SEPARATED,
                CodeSeparator.HYPHEN, CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.DOT,
                CodeSuffixRule.DAILY_SEQUENCE_4, CLOCK));
        assertEquals("1", state.opsForHash().get(key, "DAY:20261104"));
    }

    /**
     * 缺省中间段使用持续流水，跨日期继续递增并忽略无效的尾段分隔符。
     */
    @Test
    void generatesPrefixAndContinuousSequenceWithoutMiddleSegment() {
        assertEquals("TST_BC_SEPARATED-0000000001", CodeGeneratorUtil.next(Prefix.TST_BC_SEPARATED,
                CodeSeparator.HYPHEN, null, CodeSeparator.DOT, CodeSuffixRule.CONTINUOUS_SEQUENCE_10, CLOCK));
        assertEquals("TST_BC_SEPARATED-0000000002", CodeGeneratorUtil.next(Prefix.TST_BC_SEPARATED,
                CodeSeparator.HYPHEN, null, CodeSeparator.UNDERSCORE, CodeSuffixRule.CONTINUOUS_SEQUENCE_10,
                Clock.offset(CLOCK, Duration.ofDays(31))));
        String key = "business:code:TST_BC_SEPARATED";
        assertEquals("NONE:CONTINUOUS_SEQUENCE_10:HYPHEN:NONE", state.opsForHash().get(key, "rule"));
        assertEquals("2", state.opsForHash().get(key, "CONTINUOUS"));
        assertThrows(IllegalStateException.class, () -> CodeGeneratorUtil.next(Prefix.TST_BC_SEPARATED,
                CodeSeparator.HYPHEN, CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.NONE,
                CodeSuffixRule.CONTINUOUS_SEQUENCE_10, CLOCK));
    }

    /**
     * 缺省流水尾段只绑定日期格式，不创建计数且不输出多余分隔符。
     */
    @Test
    void generatesPrefixAndDateWithoutCounter() {
        assertEquals("TST_BC_DAILY-20261104", CodeGeneratorUtil.next(Prefix.TST_BC_DAILY,
                CodeSeparator.HYPHEN, CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.DOT, null, CLOCK));
        assertEquals("TST_BC_DAILY-20261105", CodeGeneratorUtil.next(Prefix.TST_BC_DAILY,
                CodeSeparator.HYPHEN, CodeSegmentRule.DATE_YYYYMMDD, CodeSeparator.UNDERSCORE, null,
                Clock.offset(CLOCK, Duration.ofDays(1))));
        String key = "business:code:TST_BC_DAILY";
        assertEquals("DATE_YYYYMMDD:NONE:HYPHEN:NONE", state.opsForHash().get(key, "rule"));
        assertEquals(1L, state.opsForHash().size(key));
        assertEquals(-1L, state.getExpire(key));
        assertThrows(IllegalStateException.class, () -> new CodeCaller(CLOCK).next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
    }

    /**
     * 随机中间段也可以单独搭配前缀，规则仍由 Redis 绑定。
     */
    @Test
    void generatesPrefixAndRandomSegmentWithoutCounter() {
        String code = new CodeCaller(CLOCK).next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.RANDOM_ALPHANUMERIC_8, null);
        assertTrue(code.matches("TST_BC_RANDOM[A-Z0-9]{8}"));
        String key = "business:code:TST_BC_RANDOM";
        assertEquals("RANDOM_ALPHANUMERIC_8:NONE", state.opsForHash().get(key, "rule"));
        assertEquals(1L, state.opsForHash().size(key));
        assertThrows(IllegalStateException.class, () -> new CodeCaller(CLOCK).next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.DATE_YYYYMM, null));
    }

    /**
     * 前缀必填，后两段不可同时缺省，无日期时拒绝会重置的流水规则且不写入状态。
     */
    @Test
    void rejectsMissingSegmentsAndResettingSequenceWithoutDate() {
        CodeCaller generator = new CodeCaller(CLOCK);
        assertThrows(NullPointerException.class, () -> generator.next(null,
                CodeSegmentRule.DATE_YYYYMMDD, null));
        assertThrows(IllegalArgumentException.class, () -> generator.next(Prefix.TST_BC_DAILY, null, null));
        for (CodeSuffixRule suffix : CodeSuffixRule.values()) {
            if (suffix != CodeSuffixRule.CONTINUOUS_SEQUENCE_10) {
                assertThrows(IllegalArgumentException.class, () -> generator.next(Prefix.TST_BC_DAILY, null, suffix));
            }
        }
        assertFalse(state.hasKey("business:code:TST_BC_DAILY"));
    }

    /**
     * 无分隔格式迁移到核心工具后沿用原始规则签名和历史序号。
     */
    @Test
    void continuesExistingCounterAfterMigration() {
        String key = "business:code:TST_BC_DAILY";
        state.opsForHash().put(key, "rule", "DATE_YYYYMMDD:DAILY_SEQUENCE_6");
        state.opsForHash().put(key, "DAY:20261104", "41");
        assertEquals("TST_BC_DAILY20261104000042", new CodeCaller(CLOCK).next(Prefix.TST_BC_DAILY,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_6));
        assertEquals("DATE_YYYYMMDD:DAILY_SEQUENCE_6", state.opsForHash().get(key, "rule"));
    }

    /**
     * 大于 Lua 精确整数范围后仍逐个递增，达到 Redis 整数上限时拒绝并保留计数。
     */
    @Test
    void preservesLargeIntegerPrecisionAndStopsAtRedisLimit() {
        CodeCaller generator = new CodeCaller(CLOCK);
        String key = "business:code:TST_BC_RANDOM";
        generator.next(Prefix.TST_BC_RANDOM, CodeSegmentRule.DATE_YYYYMMDD,
                CodeSuffixRule.CONTINUOUS_SEQUENCE_10);
        state.opsForHash().put(key, "CONTINUOUS", "9007199254740991");
        assertEquals("TST_BC_RANDOM202611049007199254740992", generator.next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.CONTINUOUS_SEQUENCE_10));
        assertEquals("TST_BC_RANDOM202611049007199254740993", generator.next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.CONTINUOUS_SEQUENCE_10));
        state.opsForHash().put(key, "CONTINUOUS", Long.toString(Long.MAX_VALUE - 1));
        assertEquals("TST_BC_RANDOM20261104" + Long.MAX_VALUE, generator.next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.CONTINUOUS_SEQUENCE_10));
        assertThrows(IllegalStateException.class, () -> generator.next(Prefix.TST_BC_RANDOM,
                CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.CONTINUOUS_SEQUENCE_10));
        assertEquals(Long.toString(Long.MAX_VALUE), state.opsForHash().get(key, "CONTINUOUS"));
    }

    /**
     * 多个调用方并发跨越位数边界仍生成连续且不重复的序号。
     *
     * @throws Exception 并发取号或等待结果失败时抛出
     */
    @Test
    void expandsWidthAtomicallyAcrossConcurrentCalls() throws Exception {
        CodeCaller generator = new CodeCaller(CLOCK);
        generator.next(Prefix.TST_BC_DAILY4, CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4);
        String key = "business:code:TST_BC_DAILY4";
        state.opsForHash().put(key, "DAY:20261104", "9950");
        ThreadPoolExecutor executor = new ThreadPoolExecutor(8, 8, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(256), new ThreadPoolExecutor.AbortPolicy());
        try {
            List<Future<String>> futures = new ArrayList<>();
            for (int index = 0; index < 100; index++) {
                futures.add(executor.submit(() -> generator.next(Prefix.TST_BC_DAILY4,
                        CodeSegmentRule.DATE_YYYYMMDD, CodeSuffixRule.DAILY_SEQUENCE_4)));
            }
            Set<String> codes = new HashSet<>();
            for (Future<String> future : futures) {
                assertTrue(codes.add(future.get(15, TimeUnit.SECONDS)));
            }
            for (int sequence = 9951; sequence <= 10050; sequence++) {
                assertTrue(codes.contains("TST_BC_DAILY420261104" + sequence));
            }
            assertEquals("10050", state.opsForHash().get(key, "DAY:20261104"));
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * 集成测试专用前缀，不与业务前缀共享状态。
     *
     * @author hk
     * @date 2026-11-04 09:43:54
     */
    private enum Prefix {

        /**
         * 两处分隔字符与格式绑定测试。
         */
        TST_BC_SEPARATED,

        /**
         * 四位日流水测试。
         */
        TST_BC_DAILY4,

        /**
         * 日流水测试。
         */
        TST_BC_DAILY,

        /**
         * 月流水测试。
         */
        TST_BC_MONTH,

        /**
         * 随机中间段测试。
         */
        TST_BC_RANDOM
    }

    /**
     * 验证前缀命名空间不受业务枚举类型影响。
     *
     * @author hk
     * @date 2026-11-04 09:43:54
     */
    private enum OtherPrefix {

        /**
         * 与另一枚举同名的测试前缀。
         */
        TST_BC_DAILY
    }

    /**
     * 为静态工具提供固定日期的测试调用方，不保存任何本地计数状态。
     *
     * @param clock 当前调用方的固定时钟
     * @author hk
     * @date 2026-11-04 10:15:00
     */
    private record CodeCaller(Clock clock) {

        /**
         * 以固定日期调用无分隔符的静态编号入口。
         *
         * @param prefix 测试前缀
         * @param segment 中间段规则
         * @param suffix 尾段规则
         * @param <P> 前缀枚举类型
         * @return 生成的编号
         */
        private <P extends Enum<P>> String next(P prefix, CodeSegmentRule segment, CodeSuffixRule suffix) {
            return CodeGeneratorUtil.next(prefix, CodeSeparator.NONE, segment, CodeSeparator.NONE, suffix, clock);
        }
    }
}
