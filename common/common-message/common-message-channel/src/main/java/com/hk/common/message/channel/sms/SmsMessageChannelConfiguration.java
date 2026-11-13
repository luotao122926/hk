package com.hk.common.message.channel.sms;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 短信消息通道配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
public class SmsMessageChannelConfiguration {
    @Bean("smsMessageChannel")
    @ConditionalOnBean(MessageSmsClient.class)
    public MessageChannel smsMessageChannel(List<MessageSmsClient> clients,
                                            ObjectProvider<IMessageOutboxService> outbox) {
        return new SmsMessageChannel(clients, outbox.getIfAvailable());
    }
}
