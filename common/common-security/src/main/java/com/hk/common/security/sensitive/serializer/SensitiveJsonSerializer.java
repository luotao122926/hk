package com.hk.common.security.sensitive.serializer;

import com.hk.common.core.constant.UserConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.security.sensitive.annotation.Sensitive;
import com.hk.common.security.sensitive.enums.DesensitizedType;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

/**
 * 数据脱敏 JSON 序列化器。
 *
 * @author hk
 * @date 2026-07-30 15:15:00
 */
public class SensitiveJsonSerializer extends StdSerializer<String> {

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
    public void serialize(String value, JsonGenerator gen, SerializationContext context) throws JacksonException {
        if (desensitizedType != null && desensitization()) {
            gen.writeString(desensitizedType.desensitizer().apply(value));
        } else {
            gen.writeString(value);
        }
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext context, BeanProperty property) {
        if (property == null) {
            return this;
        }
        Sensitive annotation = property.getAnnotation(Sensitive.class);
        if (Objects.nonNull(annotation) && Objects.equals(String.class, property.getType().getRawClass())) {
            return new SensitiveJsonSerializer(annotation.desensitizedType());
        }
        return context.findValueSerializer(property.getType());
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
