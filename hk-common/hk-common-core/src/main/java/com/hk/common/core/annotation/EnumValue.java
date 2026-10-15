package com.hk.common.core.annotation;

import com.hk.common.core.validator.EnumValueValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 根据枚举名称校验字符串属性，空值由必填注解独立控制。
 *
 * @author hk
 * @date 2026-10-15 16:00:00
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Constraint(validatedBy = EnumValueValidator.class)
public @interface EnumValue {

    /**
     * 获取允许的枚举类型，使用枚举名称作为合法编码。
     *
     * @return 枚举类型
     */
    Class<? extends Enum<?>> value();

    /**
     * 获取校验失败提示。
     *
     * @return 错误提示
     */
    String message() default "枚举编码不受支持";

    /**
     * 获取校验分组。
     *
     * @return 校验分组
     */
    Class<?>[] groups() default {};

    /**
     * 获取约束附加信息。
     *
     * @return 约束附加信息类型
     */
    Class<? extends Payload>[] payload() default {};
}
