package com.hk.common.core.validator;

import com.hk.common.core.annotation.EnumValue;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 枚举名称约束校验器，不重复维护字符串白名单。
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
        codes = Arrays.stream(annotation.value().getEnumConstants())
                .map(Enum::name).collect(Collectors.toUnmodifiableSet());
    }

    /**
     * 判断输入是否为枚举名称，空值交由必填约束处理。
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
