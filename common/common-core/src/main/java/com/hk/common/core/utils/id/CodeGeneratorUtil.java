package com.hk.common.core.utils.id;

import com.hk.common.core.utils.SpringUtils;

import com.hk.common.core.enums.CodeSegmentRule;
import com.hk.common.core.enums.CodeSeparator;
import com.hk.common.core.enums.CodeSuffixRule;
import org.springframework.beans.BeansException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 根据枚举生成两段或三段业务编号，通过 Redis 原子绑定规则并按需分配流水号。
 * 前缀必填，中间段与尾段至少选择一个，缺省段使用空值表示。
 * 不生成数据库主键，不回收流水号，也不在 Redis 故障时降级发号。
 *
 * @author hk
 * @date 2026-11-16 15:13:25
 */
public final class CodeGeneratorUtil {

    /**
     * 业务编号统一使用北京时间划分日期周期。
     */
    private static final ZoneId CODE_ZONE = ZoneId.of("Asia/Shanghai");

    /**
     * 编号状态使用独立命名空间，与普通缓存清理隔离。
     */
    private static final String KEY_PREFIX = "business:code:";

    /**
     * 前缀限定为大写字母开头的枚举名称，最多三十二个字符。
     */
    private static final Pattern PREFIX_PATTERN = Pattern.compile("[A-Z][A-Z0-9_]{0,31}");

    /**
     * 流水号达到 Redis 有符号六十四位整数上限时的脚本返回值。
     */
    private static final long SEQUENCE_EXHAUSTED = -1L;

    /**
     * 同一前缀已经绑定其他规则时的脚本返回值。
     */
    private static final long RULE_CONFLICT = -2L;

    /**
     * 计数状态被破坏或存在有效期时的脚本返回值。
     */
    private static final long INVALID_STATE = -3L;

    /**
     * Lua 参数必须按原始字符串序列化，避免项目 JSON 模板对参数增加引号。
     */
    private static final RedisSerializer<String> ARGUMENT_SERIALIZER = RedisSerializer.string();

    /**
     * 流水号脚本返回值序列化器。
     */
    private static final RedisSerializer<String> RESULT_SERIALIZER = RedisSerializer.string();

    /**
     * 在代码中拼接原子发号脚本，校验绑定规则、计数状态及整数上限后精确递增。
     */
    private static final DefaultRedisScript<String> NEXT_SCRIPT = new DefaultRedisScript<>(String.join("\n",
            "-- 同一前缀的完整格式规则与所有日期计数保存在一个哈希中，兼容 Redis Cluster。",
            "local key = KEYS[1]",
            "local rule = ARGV[1]",
            "local period = ARGV[2]",
            "local maximum = ARGV[3]",
            "",
            "-- 发号状态不能按普通缓存过期，避免过期后在同一周期重新发号。",
            "if redis.call('TTL', key) >= 0 then",
            "    return '-3'",
            "end",
            "",
            "local boundRule = redis.call('HGET', key, 'rule')",
            "if boundRule and boundRule ~= rule then",
            "    return '-2'",
            "end",
            "",
            "local stored = redis.call('HGET', key, period)",
            "if not boundRule and redis.call('EXISTS', key) == 1 then",
            "    return '-3'",
            "end",
            "",
            "if stored then",
            "    if stored ~= '0' and not string.match(stored, '^[1-9]%d*$') then",
            "        return '-3'",
            "    end",
            "    -- 按十进制字符串比较，避免大于二的五十三次方后丢失整数精度。",
            "    if #stored > #maximum or (#stored == #maximum and stored > maximum) then",
            "        return '-3'",
            "    end",
            "    if stored == maximum then",
            "        return '-1'",
            "    end",
            "end",
            "",
            "if not boundRule then",
            "    redis.call('HSET', key, 'rule', rule)",
            "end",
            "-- 未选择流水尾段时仅绑定格式，不创建计数分区。",
            "if period == '' then",
            "    return '0'",
            "end",
            "-- Redis 在整数域中精确递增，再读取原始字符串，避免 Lua 数值返回时发生舍入。",
            "redis.call('HINCRBY', key, period, 1)",
            "return redis.call('HGET', key, period)",
            ""), String.class);

    /**
     * 工具类禁止实例化。
     */
    private CodeGeneratorUtil() {
    }

    /**
     * 根据枚举生成必填前缀及可选的中间段、流水尾段，后两段至少选择一个。
     * 同名前缀共用计数空间，业务规则首次使用后不可通过本方法修改。
     *
     * @param prefix 业务前缀枚举，使用枚举名称作为实际前缀
     * @param segmentRule 中间段规则，可为空
     * @param suffixRule 尾段规则，可为空；中间段为空时仅支持持续流水
     * @param <P> 业务前缀枚举类型
     * @return 完整业务编号
     * @throws IllegalArgumentException 枚举组合或前缀不合法时抛出
     * @throws IllegalStateException 规则冲突、状态损坏或序号耗尽时抛出
     */
    public static <P extends Enum<P>> String next(P prefix, CodeSegmentRule segmentRule, CodeSuffixRule suffixRule) {
        return next(prefix, CodeSeparator.NONE, segmentRule, CodeSeparator.NONE, suffixRule);
    }

    /**
     * 使用枚举指定前缀之后及中间段与尾段之间的分隔字符。
     * 省略中间段时使用前缀分隔符连接尾段；任一可选段缺省时忽略尾段分隔符。
     *
     * @param prefix 业务前缀枚举
     * @param prefixSeparator 前缀与后续非空段之间的分隔字符
     * @param segmentRule 中间段规则，可为空
     * @param suffixSeparator 中间段与尾段均存在时使用的分隔字符
     * @param suffixRule 尾段规则，可为空；中间段为空时仅支持持续流水
     * @param <P> 业务前缀枚举类型
     * @return 完整业务编号
     * @throws IllegalArgumentException 前缀或规则组合不合法时抛出
     * @throws IllegalStateException Redis 模板未就绪、规则冲突或序号状态异常时抛出
     */
    public static <P extends Enum<P>> String next(P prefix, CodeSeparator prefixSeparator,
                                                CodeSegmentRule segmentRule, CodeSeparator suffixSeparator,
                                                CodeSuffixRule suffixRule) {
        return next(prefix, prefixSeparator, segmentRule, suffixSeparator, suffixRule, Clock.system(CODE_ZONE));
    }

    /**
     * 使用指定时钟验证日期边界，生产入口统一使用北京时间。
     *
     * @param prefix 业务前缀枚举
     * @param prefixSeparator 前缀与后续非空段的分隔字符
     * @param segmentRule 中间段规则，可为空
     * @param suffixSeparator 中间段与尾段均存在时使用的分隔字符
     * @param suffixRule 尾段规则，可为空；中间段为空时仅支持持续流水
     * @param clock 本次取号时钟
     * @param <P> 业务前缀枚举类型
     * @return 完整业务编号
     */
    static <P extends Enum<P>> String next(P prefix, CodeSeparator prefixSeparator, CodeSegmentRule segmentRule,
                                         CodeSeparator suffixSeparator, CodeSuffixRule suffixRule, Clock clock) {
        Objects.requireNonNull(prefix, "编号前缀不能为空");
        Objects.requireNonNull(prefixSeparator, "前缀分隔符不能为空，请使用 NONE 表示不分隔");
        Objects.requireNonNull(suffixSeparator, "尾段分隔符不能为空，请使用 NONE 表示不分隔");
        if (segmentRule == null && suffixRule == null) {
            throw new IllegalArgumentException("编号中间段与尾段至少选择一个");
        }
        String prefixCode = prefix.name();
        if (!PREFIX_PATTERN.matcher(prefixCode).matches()) {
            throw new IllegalArgumentException("编号前缀必须为大写字母开头且不超过32个字符的枚举名称");
        }
        if (suffixRule != null && !suffixRule.supports(segmentRule)) {
            throw new IllegalArgumentException("编号中间段与流水重置周期不兼容");
        }
        LocalDate date = LocalDate.now(Objects.requireNonNull(clock, "编号时钟不能为空").withZone(CODE_ZONE));
        String segment = segmentRule == null ? "" : segmentRule.generate(date);
        if (segmentRule == null || suffixRule == null) {
            suffixSeparator = CodeSeparator.NONE;
        }
        String rule = (segmentRule == null ? "NONE" : segmentRule.name()) + ":"
                + (suffixRule == null ? "NONE" : suffixRule.name());
        if (prefixSeparator != CodeSeparator.NONE || suffixSeparator != CodeSeparator.NONE) {
            rule += ":" + prefixSeparator.name() + ":" + suffixSeparator.name();
        }
        long maximum = suffixRule == null ? 0L : suffixRule.getMaximum();
        String result = redisTemplate().execute(NEXT_SCRIPT, ARGUMENT_SERIALIZER, RESULT_SERIALIZER,
                List.of(KEY_PREFIX + prefixCode), rule, suffixRule == null ? "" : suffixRule.periodKey(date),
                Long.toString(maximum));
        if (result == null) {
            throw new IllegalStateException("Redis 未返回业务编号序号");
        }
        long sequence;
        try {
            sequence = Long.parseLong(result);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("业务编号计数状态异常，请核查 Redis 数据：" + prefixCode, exception);
        }
        if (sequence == SEQUENCE_EXHAUSTED) {
            throw new IllegalStateException("业务编号序号已达到 Redis 整数上限：" + prefixCode);
        }
        if (sequence == RULE_CONFLICT) {
            throw new IllegalStateException("业务编号前缀已经绑定其他生成规则：" + prefixCode);
        }
        if (sequence == INVALID_STATE || sequence < (suffixRule == null ? 0 : 1) || sequence > maximum) {
            throw new IllegalStateException("业务编号计数状态异常，请核查 Redis 数据：" + prefixCode);
        }
        return prefixCode + prefixSeparator.getValue() + segment + suffixSeparator.getValue()
                + (suffixRule == null ? "" : suffixRule.format(sequence));
    }

    /**
     * 获取公共 Redis 组件已有模板，未引入或未初始化时明确拒绝发号。
     *
     * @return 项目 Redis 模板
     * @throws IllegalStateException Redis 模板未就绪时抛出
     */
    private static StringRedisTemplate redisTemplate() {
        try {
            return SpringUtils.getBean(StringRedisTemplate.class);
        } catch (BeansException | NullPointerException exception) {
            throw new IllegalStateException("编号生成需要启用 common-redis 并初始化 Redis 模板", exception);
        }
    }
}
