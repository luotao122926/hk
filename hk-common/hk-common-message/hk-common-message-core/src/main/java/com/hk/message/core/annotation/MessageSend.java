package com.hk.message.core.annotation;

import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.enums.MessageConsumeMode;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static com.hk.message.core.constant.MessageCoreConstants.DEFAULT_AFTER_COMMIT;
import static com.hk.message.core.constant.MessageCoreConstants.DEFAULT_CONDITION_EXPRESSION;
import static com.hk.message.core.constant.MessageCoreConstants.DEFAULT_PAYLOAD_EXPRESSION;
import static com.hk.message.core.constant.MessageCoreConstants.EMPTY;

/**
 * 声明业务方法成功后发送消息。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MessageSend {

    /**
     * 消息消费模式。
     */
    MessageConsumeMode consumeMode() default MessageConsumeMode.NORMAL;

    /**
     * 业务消息类型。
     */
    String businessType();

    /**
     * 消息主题。
     */
    String topic() default EMPTY;

    /**
     * MQ 消息分组标识。
     */
    String group() default EMPTY;

    /**
     * 消息模板编码。
     */
    String templateCode() default EMPTY;

    /**
     * 消息内容 SpEL 表达式。
     */
    String payload() default DEFAULT_PAYLOAD_EXPRESSION;

    /**
     * 接收人 SpEL 表达式。
     */
    String receivers() default EMPTY;

    /**
     * 方法执行前条件 SpEL 表达式。
     */
    String condition() default DEFAULT_CONDITION_EXPRESSION;

    /**
     * 方法成功返回后的条件 SpEL 表达式。
     */
    String resultCondition() default DEFAULT_CONDITION_EXPRESSION;

    /**
     * 消息发送使用的唯一一级通道。
     */
    MessageChannelType channel() default MessageChannelType.MQ;

    /**
     * 具体消息发送类型。
     */
    String sendType() default EMPTY;

    /**
     * 当前投递是否需要业务消费。
     */
    boolean consumeRequired() default false;

    /**
     * 是否等待事务提交成功后发送。
     */
    boolean afterCommit() default DEFAULT_AFTER_COMMIT;

}
