package com.hk.common.message.channel.support;

import com.hk.common.core.utils.StringUtils;
import com.hk.common.message.channel.MessageChannelSender;
import com.hk.common.message.core.channel.AbstractMessageSendingChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.model.MessageEnvelope;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 支持多个次级发送实现的一级消息通道模板。
 *
 * @param <S> 当前一级通道允许注册的次级发送器类型
 * @author hk
 * @date 2026-07-29 11:10:00
 */
public abstract class AbstractProviderMessageChannel<S extends MessageChannelSender>
        extends AbstractMessageSendingChannel {

    /**
     * 当前一级消息通道类型。
     */
    private final MessageChannelType channelType;

    /**
     * 按发送类型建立的次级发送器索引。
     */
    private final Map<String, S> senders = new LinkedHashMap<>();

    /**
     * 创建支持多个次级发送实现的一级消息通道。
     *
     * @param channelType   当前一级消息通道类型
     * @param senderList    当前一级通道的次级发送器列表
     * @param outboxGateway 发件箱状态回写网关
     */
    protected AbstractProviderMessageChannel(MessageChannelType channelType,
                                             List<S> senderList,
                                             IMessageOutboxService outboxGateway) {
        super(outboxGateway);
        this.channelType = channelType;
        registerSenders(senderList);
    }

    /**
     * 获取当前一级消息通道类型。
     *
     * @return 一级消息通道类型
     */
    @Override
    public final MessageChannelType getType() {
        return channelType;
    }

    /**
     * 选择次级发送器并执行一次真实发送。
     *
     * @param envelope 消息信封
     */
    @Override
    protected final void sendOnce(MessageEnvelope envelope) {
        S sender = selectSender(envelope.getSendType());
        beforeProviderSend(sender, envelope);
        sender.send(envelope);
    }

    /**
     * 在次级发送器调用前执行当前一级通道的公共处理。
     *
     * @param sender   已选择的次级发送器
     * @param envelope 消息信封
     */
    protected void beforeProviderSend(S sender, MessageEnvelope envelope) {
    }

    /**
     * 注册当前一级通道下的全部次级发送器。
     *
     * @param senderList 次级发送器列表
     */
    private void registerSenders(List<S> senderList) {
        if (senderList == null) {
            return;
        }
        for (S sender : senderList) {
            if (sender == null) {
                continue;
            }
            if (sender.getChannelType() != channelType) {
                throw new IllegalStateException("次级发送器与一级通道类型不匹配: " + sender.getClass().getName());
            }
            if (StringUtils.isBlank(sender.getSendType())) {
                throw new IllegalStateException("次级发送器未声明发送类型: " + sender.getClass().getName());
            }
            String sendType = normalizeSendType(sender.getSendType());
            S previous = senders.putIfAbsent(sendType, sender);
            if (previous != null) {
                throw new IllegalStateException("次级消息发送器重复注册: "
                        + channelType + ":" + sender.getSendType());
            }
        }
    }

    /**
     * 根据消息发送类型选择次级发送器。
     *
     * @param sendType 消息声明的发送类型
     * @return 匹配的次级发送器
     */
    private S selectSender(String sendType) {
        if (senders.isEmpty()) {
            throw new IllegalStateException("消息通道未注册次级发送器: " + channelType);
        }
        if (StringUtils.isBlank(sendType)) {
            if (senders.size() == 1) {
                return senders.values().iterator().next();
            }
            throw new IllegalStateException("消息通道存在多个次级发送器，请指定发送类型: " + channelType);
        }
        S sender = senders.get(normalizeSendType(sendType));
        if (sender == null) {
            throw new IllegalStateException("未找到次级消息发送器: " + channelType + ":" + sendType);
        }
        return sender;
    }

    /**
     * 规范化发送类型编码。
     *
     * @param sendType 原始发送类型编码
     * @return 规范化发送类型编码
     */
    private String normalizeSendType(String sendType) {
        return sendType.trim().toLowerCase(Locale.ROOT);
    }
}



