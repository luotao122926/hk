package com.hk.message.core.annotation;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.enums.MessageSendMode;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 声明业务方法成功后发送消息。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MessageSend {
    /**
     * 业务消息类型。
     */
    String businessType();

    /**
     * 消息主题。
     */
    String topic() default "";

    /**
     * 消息模板编码。
     */
    String templateCode() default "";

    /**
     * 消息内容 SpEL 表达式。
     */
    String payload() default "#result";

    /**
     * 接收人 SpEL 表达式。
     */
    String receivers() default "";

    /**
     * 方法执行前条件 SpEL 表达式。
     */
    String condition() default "true";

    /**
     * 方法成功返回后的条件 SpEL 表达式。
     */
    String resultCondition() default "true";

    /**
     * 发送通道。
     */
    MessageChannelType[] channels() default {MessageChannelType.MQ};

    /**
     * 具体消息发送类型。
     */
    String sendType() default "";

    /**
     * 多通道发送模式。
     */
    MessageSendMode mode() default MessageSendMode.FALLBACK;

    /**
     * 是否等待事务提交成功后发送。
     */
    boolean afterCommit() default true;

    /**
     * 最大重试次数。
     */
    int maxRetries() default 3;
}
