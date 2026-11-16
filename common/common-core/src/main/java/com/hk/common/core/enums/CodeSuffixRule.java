package com.hk.common.core.enums;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * 业务编号尾段规则，统一限定流水号最小位数、重置周期与中间段组合，超出位数后自动扩展。
 *
 * @author hk
 * @date 2026-11-16 15:13:25
 */
public enum CodeSuffixRule {

    /**
     * 每日独立计数，至少四位流水号。
     */
    DAILY_SEQUENCE_4(4),

    /**
     * 每日独立计数，至少六位流水号。
     */
    DAILY_SEQUENCE_6(6),

    /**
     * 每月独立计数，至少六位流水号。
     */
    MONTHLY_SEQUENCE_6(6),

    /**
     * 每月独立计数，至少八位流水号。
     */
    MONTHLY_SEQUENCE_8(8),

    /**
     * 每月独立计数，至少十位流水号。
     */
    MONTHLY_SEQUENCE_10(10),

    /**
     * 不按日期重置，至少十位流水号。
     */
    CONTINUOUS_SEQUENCE_10(10);

    /**
     * 每日流水的日期格式。
     */
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    /**
     * 每月流水的日期格式。
     */
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    /**
     * 流水号最小补零位数，实际序号超出时保留全部数字。
     */
    private final int length;

    /**
     * 创建尾段规则。
     *
     * @param length 流水号最小补零位数
     */
    CodeSuffixRule(int length) {
        this.length = length;
    }

    /**
     * 判断日期或随机中间段能否区分本规则的重置周期。
     * 中间段缺省时仅允许持续流水，避免重置后生成重复编号。
     *
     * @param segmentRule 中间段规则，可为空
     * @return 是否允许组合
     */
    public boolean supports(CodeSegmentRule segmentRule) {
        return switch (this) {
            case DAILY_SEQUENCE_4, DAILY_SEQUENCE_6 -> segmentRule == CodeSegmentRule.DATE_YYYYMMDD;
            case MONTHLY_SEQUENCE_6, MONTHLY_SEQUENCE_8, MONTHLY_SEQUENCE_10 ->
                    segmentRule == CodeSegmentRule.DATE_YYYYMMDD || segmentRule == CodeSegmentRule.DATE_YYYYMM;
            case CONTINUOUS_SEQUENCE_10 -> true;
        };
    }

    /**
     * 根据取号日期确定计数分区，历史分区保留且不设置有效期。
     *
     * @param date 本次取号日期
     * @return Redis 哈希中的计数分区
     */
    public String periodKey(LocalDate date) {
        Objects.requireNonNull(date, "取号日期不能为空");
        return switch (this) {
            case DAILY_SEQUENCE_4, DAILY_SEQUENCE_6 -> "DAY:" + date.format(DAY_FORMAT);
            case MONTHLY_SEQUENCE_6, MONTHLY_SEQUENCE_8, MONTHLY_SEQUENCE_10 -> "MONTH:" + date.format(MONTH_FORMAT);
            case CONTINUOUS_SEQUENCE_10 -> "CONTINUOUS";
        };
    }

    /**
     * 获取 Redis 有符号六十四位整数支持的流水号上限，不受补零位数限制。
     *
     * @return 最大序号
     */
    public long getMaximum() {
        return Long.MAX_VALUE;
    }

    /**
     * 将正序号补零到最小位数，超出最小位数时自动扩展并保留完整序号。
     *
     * @param sequence 已分配的序号
     * @return 补零或自动扩展后的流水号
     */
    public String format(long sequence) {
        if (sequence < 1) {
            throw new IllegalArgumentException("流水号必须为正整数");
        }
        return String.format(Locale.ROOT, "%0" + length + "d", sequence);
    }
}
