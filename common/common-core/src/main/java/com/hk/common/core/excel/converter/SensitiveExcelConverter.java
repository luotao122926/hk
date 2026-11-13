package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.enums.ExcelCellType;
import com.hk.common.core.excel.enums.ExcelSensitiveRule;

import com.hk.common.core.excel.annotation.Excel;

import java.lang.reflect.Field;

/**
 * Excel敏感数据转换器。
 *
 * <p>该转换器用于导出时对手机号、身份证号等敏感数据进行脱敏展示。
 * 导入阶段保留原始输入值，避免把导出的脱敏值重新写回数据库。</p>
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class SensitiveExcelConverter implements ExcelConverter {

    /**
     * 导出敏感数据。
     *
     * @param value 字段值
     * @param field Java字段
     * @param excel Excel注解
     * @return 脱敏后的展示值
     */
    @Override
    public Object exportValue(Object value, Field field, Excel excel) {
        if (value == null) {
            return null;
        }
        ExcelSensitiveRule rule = resolveRule(excel);
        return switch (rule) {
            case PHONE -> maskPhone(String.valueOf(value));
            case ID_CARD -> maskIdCard(String.valueOf(value));
            case PASSWORD -> maskPassword(String.valueOf(value));
            case EMAIL -> maskEmail(String.valueOf(value));
            case BANK_CARD -> maskBankCard(String.valueOf(value));
        };
    }

    /**
     * 导入敏感数据。
     *
     * @param value 单元格值
     * @param field Java字段
     * @param excel Excel注解
     * @return 原始输入值
     */
    @Override
    public Object importValue(Object value, Field field, Excel excel) {
        return value;
    }

    /**
     * 获取字符串单元格类型。
     *
     * @return 字符串类型
     */
    @Override
    public ExcelCellType cellType() {
        return ExcelCellType.STRING;
    }

    /**
     * 获取敏感数据规则。
     *
     * @param excel Excel注解
     * @return 敏感数据规则
     */
    private ExcelSensitiveRule resolveRule(Excel excel) {
        if (excel.args().length == 0 || excel.args()[0].isBlank()) {
            throw new IllegalArgumentException("敏感数据转换器未配置处理规则");
        }
        try {
            return ExcelSensitiveRule.valueOf(excel.args()[0].trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("不支持的Excel敏感数据规则: " + excel.args()[0], ex);
        }
    }

    /**
     * 脱敏手机号。
     *
     * @param value 手机号
     * @return 脱敏手机号
     */
    private String maskPhone(String value) {
        int separatorIndex = value.lastIndexOf('-');
        if (separatorIndex > 0 && separatorIndex < value.length() - 1) {
            return value.substring(0, separatorIndex + 1)
                    + maskPhone(value.substring(separatorIndex + 1));
        }
        if (value.length() <= 7) {
            return maskMiddle(value);
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 4);
    }

    /**
     * 脱敏身份证号。
     *
     * @param value 身份证号
     * @return 脱敏身份证号
     */
    private String maskIdCard(String value) {
        if (value.length() <= 8) {
            return maskMiddle(value);
        }
        return value.substring(0, 4) + "**********" + value.substring(value.length() - 4);
    }

    /**
     * 脱敏密码。
     *
     * @param value 密码
     * @return 脱敏密码
     */
    private String maskPassword(String value) {
        return "*".repeat(value.length());
    }

    /**
     * 脱敏邮箱。
     *
     * @param value 邮箱地址
     * @return 脱敏邮箱地址
     */
    private String maskEmail(String value) {
        int atIndex = value.indexOf('@');
        if (atIndex <= 1) {
            return value;
        }
        return value.charAt(0) + "****" + value.substring(atIndex);
    }

    /**
     * 脱敏银行卡号。
     *
     * @param value 银行卡号
     * @return 脱敏银行卡号
     */
    private String maskBankCard(String value) {
        if (value.length() <= 4) {
            return maskMiddle(value);
        }
        return "**** **** **** " + value.substring(value.length() - 4);
    }

    /**
     * 对短文本进行中间脱敏。
     *
     * @param value 原始值
     * @return 脱敏值
     */
    private String maskMiddle(String value) {
        if (value.length() <= 2) {
            return "*".repeat(value.length());
        }
        int keepLength = value.length() / 2;
        return value.substring(0, keepLength) + "*".repeat(value.length() - keepLength);
    }
}
