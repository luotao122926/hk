package com.hk.common.sensitive.config;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.sensitive.annotation.Sensitive;
import com.hk.common.sensitive.enums.DesensitizedType;

import java.io.IOException;
import java.util.Objects;

/**
 * 数据脱敏 JSON 序列化器。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
public class SensitiveJsonSerializer extends StdSerializer<String> implements ContextualSerializer {

    /**
     * 当前字段使用的脱敏类型。
     */
    private final DesensitizedType desensitizedType;

    /**
     * 创建未指定脱敏类型的序列化器。
     */
    public SensitiveJsonSerializer() {
        super(String.class);
        this.desensitizedType = null;
    }

    /**
     * 创建指定脱敏类型的序列化器。
     *
     * @param desensitizedType 脱敏类型
     */
    public SensitiveJsonSerializer(DesensitizedType desensitizedType) {
        super(String.class);
        this.desensitizedType = desensitizedType;
    }

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException, JacksonException {
        if (desensitizedType != null && desensitization()) {
            gen.writeString(desensitizedType.desensitizer().apply(value));
        } else {
            gen.writeString(value);
        }
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider serializers, BeanProperty property) throws JsonMappingException {
        if (property == null) {
            return this;
        }
        Sensitive annotation = property.getAnnotation(Sensitive.class);
        if (Objects.nonNull(annotation) && Objects.equals(String.class, property.getType().getRawClass())) {
            return new SensitiveJsonSerializer(annotation.desensitizedType());
        }
        return serializers.findValueSerializer(property.getType(), property);
    }

    /**
     * 判断当前用户是否需要脱敏处理。
     *
     * @return 需要脱敏时返回 true
     */
    private boolean desensitization() {
        try {
            Long userId = SecurityContextHolder.getUserId();
            return !UserConstants.isAdmin(userId);
        } catch (Exception e) {
            return true;
        }
    }
}
