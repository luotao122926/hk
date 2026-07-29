package com.hk.message.core.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static com.hk.message.core.constant.MessageCoreConstants.DEFAULT_IDEMPOTENT;
import static com.hk.message.core.constant.MessageCoreConstants.EMPTY;

/**
 * 声明消息消费处理方法。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MessageListener {
    /**
     * 业务消息类型。
     */
    String businessType();

    /**
     * 消息主题。
     */
    String topic() default EMPTY;

    /**
     * 消费者标识。
     */
    String consumerCode();

    /**
     * 是否启用幂等控制。
     */
    boolean idempotent() default DEFAULT_IDEMPOTENT;
}
