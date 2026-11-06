package com.hk.common.message.core.annotation;

import java.lang.annotation.*;

import static com.hk.common.message.core.constant.MessageCoreConstants.DEFAULT_IDEMPOTENT;
import static com.hk.common.message.core.constant.MessageCoreConstants.EMPTY;

/**
 * 声明标准消息消费者的匹配元数据。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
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
