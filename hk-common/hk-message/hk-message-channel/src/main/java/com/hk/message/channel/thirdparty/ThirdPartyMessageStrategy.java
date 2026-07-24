package com.hk.message.channel.thirdparty;

import com.hk.message.channel.strategy.AbstractMessageClientStrategy;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.core.enums.MessageChannelType;

import java.util.List;

/**
 * 第三方外部消息通道策略。
 *
 * @author hk
 * @date 2026-07-24 22:30:00
 */
public class ThirdPartyMessageStrategy extends AbstractMessageClientStrategy {
    /**
     * 创建第三方外部消息通道策略。
     *
     * @param senderList 具体发送器列表
     */
    public ThirdPartyMessageStrategy(List<MessageConcreteSender> senderList) {
        super(MessageChannelType.THIRD_PARTY, senderList, 5000L, 30000L);
    }
}
