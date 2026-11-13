package com.hk.common.core.excel.converter;

import com.hk.common.core.excel.enums.ExcelCellType;
import com.hk.common.core.excel.enums.ExcelEnumValue;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.exception.ServiceException;

import java.lang.reflect.Field;
import java.util.Locale;

/**
 * Excel基础枚举转换器。
 *
 * <p>枚举类型通过 Excel 注解的 enumClass 指定，导出显示枚举值，
 * 导入支持编码、值名称和枚举常量名。</p>
 *
 * @author hk
 * @date 2026-09-10 00:00:00
 */
public class EnumExcelConverter implements ExcelConverter {

    /**
     * 导出枚举展示值。
     *
     * @param value 字段值
     * @param field Java字段
     * @param excel Excel注解
     * @return 枚举展示值
     */
    @Override
    public Object exportValue(Object value, Field field, Excel excel) {
        if (value == null) {
            return null;
        }
        BaseCodeEnum enumValue = value instanceof BaseCodeEnum codeEnum
                ? codeEnum : findEnum(resolveEnumType(field, excel), String.valueOf(value));
        return enumValue == null ? value : enumValue.getValue();
    }

    /**
     * 导入枚举值。
     *
     * @param value 单元格值
     * @param field Java字段
     * @param excel Excel注解
     * @return 目标字段值
     */
    @Override
    public Object importValue(Object value, Field field, Excel excel) {
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return null;
        }
        BaseCodeEnum enumValue = findEnum(resolveEnumType(field, excel), String.valueOf(value).trim());
        if (enumValue == null) {
            throw new ServiceException("Excel枚举值无效: " + field.getName() + "=" + value);
        }
        if (BaseCodeEnum.class.isAssignableFrom(field.getType())) {
            return enumValue;
        }
        if (Integer.class == field.getType() || Integer.TYPE == field.getType()) {
            return Integer.valueOf(enumValue.getCode());
        }
        if (Long.class == field.getType() || Long.TYPE == field.getType()) {
            return Long.valueOf(enumValue.getCode());
        }
        if (Boolean.class == field.getType() || Boolean.TYPE == field.getType()) {
            return Boolean.valueOf(enumValue.getCode());
        }
        return excel.enumValue() == ExcelEnumValue.VALUE
                ? enumValue.getValue() : enumValue.getCode();
    }

    /**
     * 获取枚举类型。
     *
     * @param field Java字段
     * @param excel Excel注解
     * @return 枚举类型
     */
    private Class<? extends BaseCodeEnum> resolveEnumType(Field field, Excel excel) {
        if (excel.enumClass() != BaseCodeEnum.class) {
            if (!excel.enumClass().isEnum()) {
                throw new ServiceException("Excel映射类型必须为枚举: " + excel.enumClass().getName());
            }
            return excel.enumClass();
        }
        if (field.getType().isEnum() && BaseCodeEnum.class.isAssignableFrom(field.getType())) {
            return field.getType().asSubclass(BaseCodeEnum.class);
        }
        throw new ServiceException("Excel枚举字段未配置枚举类: " + field.getName());
    }

    /**
     * 查找枚举实例。
     *
     * @param enumType 枚举类型
     * @param source   匹配值
     * @return 枚举实例
     */
    private BaseCodeEnum findEnum(Class<? extends BaseCodeEnum> enumType, String source) {
        String normalized = source.replaceFirst("\\.0+$", "");
        for (BaseCodeEnum value : enumType.getEnumConstants()) {
            if (normalized.equals(value.getCode())
                    || normalized.equals(value.getValue())
                    || value instanceof Enum<?> enumValue
                    && enumValue.name().equalsIgnoreCase(normalized)
                    || value.getCode().toLowerCase(Locale.ROOT)
                    .equals(normalized.toLowerCase(Locale.ROOT))) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取枚举单元格类型。
     *
     * @return 字符串类型
     */
    @Override
    public ExcelCellType cellType() {
        return ExcelCellType.STRING;
    }

    /**
     * 标识枚举导入值已完成类型转换。
     *
     * @return 始终返回true
     */
    @Override
    public boolean isFinalImportValue() {
        return true;
    }
}
