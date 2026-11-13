package com.hk.common.message.channel.thirdparty;

import com.hk.common.message.channel.support.AbstractProviderMessageChannel;
import com.hk.common.message.core.enums.MessageChannelType;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;

import java.util.List;

/**
 * 第三方一级消息通道，统一处理单次发送及机器人、Webhook 等次级客户端选择。
 *
 * @author hk
 * @date 2026-07-29 11:15:00
 */
public class ThirdPartyMessageChannel extends AbstractProviderMessageChannel<ThirdPartyMessageClient> {

    /**
     * 创建第三方一级消息通道。
     *
     * @param clients       第三方次级客户端列表
     * @param outboxGateway 发件箱状态回写网关
     */
    public ThirdPartyMessageChannel(List<ThirdPartyMessageClient> clients,
                                    IMessageOutboxService outboxGateway) {
        super(MessageChannelType.THIRD_PARTY, clients, outboxGateway);
    }

}



