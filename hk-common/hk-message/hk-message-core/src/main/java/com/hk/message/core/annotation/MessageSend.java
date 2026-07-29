package com.hk.message.core.annotation;

import com.hk.message.core.enums.MessageChannelType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 声明业务方法成功后发送消息。
 *
 * @author hk
 * @date 2026-07-28 13:09:32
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
     * 需要逐一发送的通道。
     */
    MessageChannelType[] channels() default {MessageChannelType.MQ};

    /**
     * 具体消息发送类型。
     */
    String sendType() default "";

    /**
     * 是否等待事务提交成功后发送。
     */
    boolean afterCommit() default true;

    /**
     * 最大重试次数。
     */
    int maxRetries() default 3;

    /**
     * 是否允许发送失败后自动重试。
     */
    boolean allowRetry() default false;
}
