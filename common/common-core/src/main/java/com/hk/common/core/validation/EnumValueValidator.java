package com.hk.common.core.validation;

import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.BaseCodeEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ValidationException;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 枚举名称或基础枚举业务编码校验器，不重复维护字符串白名单。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
public class EnumValueValidator implements ConstraintValidator<EnumValue, String> {

    /**
     * 当前约束允许使用的稳定编码。
     */
    private Set<String> codes;

    /**
     * 从约束指定的枚举中加载有效编码。
     *
     * @param annotation 枚举约束
     */
    @Override
    public void initialize(EnumValue annotation) {
        if (annotation.useCode() && annotation.useValue()) {
            throw new ValidationException("枚举编码与展示值校验不能同时启用");
        }
        if ((annotation.useCode() || annotation.useValue()) && !BaseCodeEnum.class.isAssignableFrom(annotation.value())) {
            throw new ValidationException("业务编码校验要求枚举实现 BaseCodeEnum");
        }
        codes = Arrays.stream(annotation.value().getEnumConstants())
                .map(value -> annotation.useValue() ? ((BaseCodeEnum) value).getValue()
                        : annotation.useCode() ? ((BaseCodeEnum) value).getCode() : value.name())
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * 判断输入是否为允许的枚举名称或业务编码，空值交由必填约束处理。
     *
     * @param value   输入编码
     * @param context 校验上下文
     * @return 编码为空或符合枚举定义时返回真
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || codes.contains(value);
    }
}
