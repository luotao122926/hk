package com.hk.common.message.channel.mail;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 邮件消息通道配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
public class MailMessageChannelConfiguration {
    @Bean("mailMessageChannel")
    @ConditionalOnBean(MailMessageClient.class)
    public MessageChannel mailMessageChannel(List<MailMessageClient> clients,
                                             ObjectProvider<IMessageOutboxService> outbox) {
        return new MailMessageChannel(clients, outbox.getIfAvailable());
    }
}
