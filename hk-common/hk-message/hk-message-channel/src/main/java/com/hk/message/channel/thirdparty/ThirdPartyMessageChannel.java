package com.hk.message.channel.thirdparty;

import com.hk.message.channel.support.AbstractProviderMessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;

import java.util.List;

import static com.hk.message.channel.constant.MessageChannelConstants.MIN_SEND_RETRY_COUNT;
import static com.hk.message.channel.constant.MessageChannelConstants.THIRD_PARTY_RETRY_BASE_DELAY_MILLIS;
import static com.hk.message.channel.constant.MessageChannelConstants.THIRD_PARTY_RETRY_MAX_DELAY_MILLIS;

/**
 * 第三方一级消息通道，统一处理重试及机器人、Webhook 等次级客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class ThirdPartyMessageChannel extends AbstractProviderMessageChannel<ThirdPartyMessageClient> {

    /**
     * 创建第三方一级消息通道。
     *
     * @param clients 第三方次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public ThirdPartyMessageChannel(List<ThirdPartyMessageClient> clients,
                                    MessageOutboxGateway outboxGateway) {
        super(MessageChannelType.THIRD_PARTY, clients, outboxGateway);
    }

    /**
     * 计算第三方通道的下一次重试等待时长。
     *
     * @param retryCount 当前重试次数
     * @return 等待毫秒数
     */
    @Override
    protected long nextRetryDelayMillis(int retryCount) {
        return Math.min(THIRD_PARTY_RETRY_MAX_DELAY_MILLIS,
                THIRD_PARTY_RETRY_BASE_DELAY_MILLIS * Math.max(MIN_SEND_RETRY_COUNT, retryCount));
    }
}
