package com.hk.common.security.sensitive.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.hk.common.security.sensitive.serializer.SensitiveJsonSerializer;
import com.hk.common.security.sensitive.enums.DesensitizedType;
import tools.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据脱敏注解。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
@JacksonAnnotationsInside
@JsonSerialize(using = SensitiveJsonSerializer.class)
public @interface Sensitive {

    /**
     * 获取字段使用的脱敏类型。
     *
     * @return 脱敏类型
     */
    DesensitizedType desensitizedType();
}
