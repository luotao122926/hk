package com.hk.message.channel.redis;

import com.hk.message.channel.support.AbstractProviderMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;

import java.util.List;

import static com.hk.message.channel.constant.MessageChannelConstants.MIN_SEND_RETRY_COUNT;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_RETRY_BASE_DELAY_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.REDIS_RETRY_MAX_DELAY_MILLIS;

/**
 * Redis 一级消息通道，统一处理重试以及 Pub/Sub 等次级实现选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class RedisMessageChannel extends AbstractProviderMessageChannel<RedisMessageSender> {

    /**
     * 创建 Redis 一级消息通道。
     *
     * @param senders Redis 次级发送器列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public RedisMessageChannel(List<RedisMessageSender> senders,
                               MessageOutboxGateway outboxGateway) {
        super(MessageChannelType.REDIS, senders, outboxGateway);
    }

    /**
     * 计算 Redis 通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(REDIS_RETRY_MAX_DELAY_MILLIS,
                REDIS_RETRY_BASE_DELAY_MILLIS * Math.max(MIN_SEND_RETRY_COUNT, retryCount));
    }
}
