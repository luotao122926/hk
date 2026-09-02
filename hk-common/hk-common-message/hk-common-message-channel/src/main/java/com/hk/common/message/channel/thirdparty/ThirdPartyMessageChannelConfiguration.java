package com.hk.common.message.channel.thirdparty;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.persistence.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import java.util.List;
import org.springframework.context.annotation.Configuration;

/**
 * 第三方消息通道配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
@EnableConfigurationProperties(ThirdPartyMessageProperties.class)
public class ThirdPartyMessageChannelConfiguration {

    @Bean("thirdPartyMessageChannel")
    @ConditionalOnBean(ThirdPartyMessageClient.class)
    public MessageChannel thirdPartyMessageChannel(List<ThirdPartyMessageClient> clients,
                                                     ObjectProvider<IMessageOutboxService> outbox) {
        return new ThirdPartyMessageChannel(clients, outbox.getIfAvailable());
    }
}
