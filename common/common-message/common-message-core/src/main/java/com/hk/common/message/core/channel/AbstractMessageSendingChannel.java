package com.hk.common.message.core.channel;

import com.hk.common.core.utils.StringUtils;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.hk.common.message.core.constant.MessageCoreConstants.ERROR_MESSAGE_MAX_LENGTH;

/**
 * 提供发件箱状态管理、单次发送和失败传播能力的消息通道基类。
 *
 * @author hk
 * @date 2026-07-29 15:30:00
 */
public abstract class AbstractMessageSendingChannel extends AbstractMessageChannel {

    /**
     * 日志对象。
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 发件箱状态回写网关。
     */
    private final IMessageOutboxService outboxGateway;

    /**
     * 创建只执行一次发送的消息通道。
     *
     * @param outboxGateway 发件箱状态回写网关
     */
    protected AbstractMessageSendingChannel(IMessageOutboxService outboxGateway) {
        this.outboxGateway = outboxGateway;
    }

    /**
     * 更新发送中状态并执行一次真实发送，失败后记录状态并向调用方抛出异常。
     *
     * @param envelope 消息信封
     */
    @Override
    protected final void doSend(MessageEnvelope envelope) {
        try {
            if (outboxGateway != null) {
                outboxGateway.markSending(envelope.getDeliveryId());
            }
            sendOnce(envelope);
            if (outboxGateway != null) {
                outboxGateway.markSuccess(envelope.getDeliveryId());
            }
        } catch (Exception exception) {
            logger.error("消息发送失败，deliveryId={}", envelope.getDeliveryId(), exception);
            if (outboxGateway != null) {
                try {
                    outboxGateway.markFailure(
                            envelope.getDeliveryId(),
                            trimErrorMessage(exception.getMessage())
                    );
                } catch (RuntimeException statusException) {
                    exception.addSuppressed(statusException);
                    logger.error("消息失败状态回写异常，deliveryId={}", envelope.getDeliveryId(), statusException);
                }
            }
            if (exception instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("消息发送失败", exception);
        }
    }

    /**
     * 执行当前通道的一次真实发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    protected abstract void sendOnce(MessageEnvelope envelope) throws Exception;

    /**
     * 截断超过发件箱字段长度的错误信息。
     *
     * @param errorMessage 原始错误信息
     * @return 可保存的错误信息
     */
    private String trimErrorMessage(String errorMessage) {
        if (StringUtils.isBlank(errorMessage)) {
            return "";
        }
        return errorMessage.length() > ERROR_MESSAGE_MAX_LENGTH
                ? errorMessage.substring(0, ERROR_MESSAGE_MAX_LENGTH)
                : errorMessage;
    }
}




