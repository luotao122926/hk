package com.hk.common.core.excel.converter;

/**
 * Excel敏感数据处理规则。
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public enum ExcelSensitiveRule {

    /**
     * 手机号规则，保留前三位和后四位。
     */
    PHONE,

    /**
     * 身份证号规则，保留前四位和后四位。
     */
    ID_CARD,

    /**
     * 密码规则，全部替换为星号。
     */
    PASSWORD,

    /**
     * 邮箱规则，保留首字符和域名。
     */
    EMAIL,

    /**
     * 银行卡规则，保留后四位。
     */
    BANK_CARD
}
