package com.hk.common.message.channel.mq;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * MQ 消息通道配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
public class MqMessageChannelConfiguration {

    @Bean("mqMessageChannel")
    @ConditionalOnBean(MessageMqClient.class)
    public MessageChannel mqMessageChannel(List<MessageMqClient> clients,
                                           ObjectProvider<IMessageOutboxService> outbox) {
        return new MqMessageChannel(clients, outbox.getIfAvailable());
    }
}
