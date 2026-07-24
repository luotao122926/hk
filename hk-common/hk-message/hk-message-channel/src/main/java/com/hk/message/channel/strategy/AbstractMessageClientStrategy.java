package com.hk.message.channel.strategy;

import com.hk.common.core.utils.StringUtils;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.model.MessageEnvelope;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 通道消息策略抽象基类。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
public abstract class AbstractMessageClientStrategy implements MessageClientStrategy {
    /**
     * 当前通道类型。
     */
    private final MessageChannelType channelType;

    /**
     * 默认重试等待基数。
     */
    private final long retryBaseMillis;

    /**
     * 最大重试等待时间。
     */
    private final long maxRetryDelayMillis;

    /**
     * 按具体发送类型索引的发送器。
     */
    private final Map<String, MessageConcreteSender> senders = new LinkedHashMap<>();

    /**
     * 创建通道消息策略。
     *
     * @param channelType 通道类型
     * @param senderList 具体发送器列表
     * @param retryBaseMillis 默认重试等待基数
     * @param maxRetryDelayMillis 最大重试等待时间
     */
    protected AbstractMessageClientStrategy(
            MessageChannelType channelType,
            List<MessageConcreteSender> senderList,
            long retryBaseMillis,
            long maxRetryDelayMillis) {
        this.channelType = channelType;
        this.retryBaseMillis = retryBaseMillis;
        this.maxRetryDelayMillis = maxRetryDelayMillis;
        registerSenders(senderList);
    }

    /**
     * 获取策略支持的消息通道类型。
     *
     * @return 消息通道类型
     */
    @Override
    public MessageChannelType getChannelType() {
        return channelType;
    }

    /**
     * 按具体发送类型分发消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        selectSender(envelope).send(envelope);
    }

    /**
     * 计算下一次重试等待时间。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    public long nextRetryDelayMillis(int retryCount) {
        return Math.min(maxRetryDelayMillis, retryBaseMillis * Math.max(1, retryCount));
    }

    /**
     * 注册当前通道下的具体发送器。
     *
     * @param senderList 具体发送器列表
     */
    private void registerSenders(List<MessageConcreteSender> senderList) {
        if (senderList == null) {
            return;
        }
        for (MessageConcreteSender sender : senderList) {
            if (sender == null || sender.getChannelType() != channelType || StringUtils.isBlank(sender.getSendType())) {
                continue;
            }
            String key = normalizeSendType(sender.getSendType());
            MessageConcreteSender oldSender = senders.putIfAbsent(key, sender);
            if (oldSender != null) {
                throw new IllegalStateException("消息发送类型存在重复发送器：" + channelType + ":" + sender.getSendType());
            }
        }
    }

    /**
     * 选择具体发送器。
     *
     * @param envelope 消息信封
     * @return 具体发送器
     */
    private MessageConcreteSender selectSender(MessageEnvelope envelope) {
        if (senders.isEmpty()) {
            throw new IllegalStateException("消息通道未注册具体发送器：" + channelType);
        }
        String sendType = envelope == null ? null : envelope.getSendType();
        if (StringUtils.isBlank(sendType)) {
            if (senders.size() == 1) {
                return senders.values().iterator().next();
            }
            throw new IllegalStateException("消息通道存在多个具体发送器，请指定发送类型：" + channelType);
        }
        MessageConcreteSender sender = senders.get(normalizeSendType(sendType));
        if (sender == null) {
            throw new IllegalStateException("未找到具体消息发送器：" + channelType + ":" + sendType);
        }
        return sender;
    }

    /**
     * 规范化具体发送类型。
     *
     * @param sendType 具体发送类型
     * @return 规范化后的具体发送类型
     */
    private String normalizeSendType(String sendType) {
        return sendType.trim().toLowerCase(Locale.ROOT);
    }
}
