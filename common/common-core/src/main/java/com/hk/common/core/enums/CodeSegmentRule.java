package com.hk.common.core.enums;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * 业务编号中间段规则，日期格式与随机字符长度只能通过枚举选择。
 *
 * @author hk
 * @date 2026-11-04 09:43:54
 */
public enum CodeSegmentRule {

    /**
     * 八位年月日。
     */
    DATE_YYYYMMDD("yyyyMMdd", 8),

    /**
     * 六位年月。
     */
    DATE_YYYYMM("yyyyMM", 6),

    /**
     * 八位随机大写字母和数字。
     */
    RANDOM_ALPHANUMERIC_8(null, 8);

    /**
     * 随机编码使用的字符集。
     */
    private static final String RANDOM_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * 线程安全的随机编码生成器。
     */
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 日期格式器，随机编码规则不使用。
     */
    private final DateTimeFormatter formatter;

    /**
     * 中间段长度。
     */
    private final int length;

    /**
     * 创建固定的中间段规则。
     *
     * @param datePattern 日期格式，随机规则为空
     * @param length 中间段长度
     */
    CodeSegmentRule(String datePattern, int length) {
        this.formatter = datePattern == null ? null : DateTimeFormatter.ofPattern(datePattern);
        this.length = length;
    }

    /**
     * 使用本次取号统一确定的日期生成中间段。
     *
     * @param date 取号日期
     * @return 日期文本或随机编码
     */
    public String generate(LocalDate date) {
        Objects.requireNonNull(date, "取号日期不能为空");
        if (formatter != null) {
            return date.format(formatter);
        }
        StringBuilder value = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            value.append(RANDOM_CHARACTERS.charAt(RANDOM.nextInt(RANDOM_CHARACTERS.length())));
        }
        return value.toString();
    }
}
