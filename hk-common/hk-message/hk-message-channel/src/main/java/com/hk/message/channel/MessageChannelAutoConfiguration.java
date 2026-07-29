package com.hk.message.channel;

import com.hk.message.channel.mail.MailMessageChannel;
import com.hk.message.channel.mail.MailMessageClient;
import com.hk.message.channel.mq.MessageMqClient;
import com.hk.message.channel.mq.MqMessageChannel;
import com.hk.message.channel.redis.RedisMessageChannel;
import com.hk.message.channel.redis.RedisMessageSender;
import com.hk.message.channel.redis.RedisPubSubMessageProperties;
import com.hk.message.channel.sms.MessageSmsClient;
import com.hk.message.channel.sms.SmsMessageChannel;
import com.hk.message.channel.thirdparty.ThirdPartyMessageChannel;
import com.hk.message.channel.thirdparty.ThirdPartyMessageClient;
import com.hk.message.channel.thirdparty.ThirdPartyMessageProperties;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.gateway.MessageOutboxGateway;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.List;

/**
 * 消息一级通道与次级发送器自动配置。
 *
 * @author hk
 * @date 2026-07-29 11:20:00
 */
@AutoConfiguration
@EnableConfigurationProperties({
        ThirdPartyMessageProperties.class,
        RedisPubSubMessageProperties.class
})
@ComponentScan(basePackages = {
        "com.hk.message.channel.mail",
        "com.hk.message.channel.mq",
        "com.hk.message.channel.redis",
        "com.hk.message.channel.sms",
        "com.hk.message.channel.thirdparty"
})
public class MessageChannelAutoConfiguration {

    /**
     * 创建 MQ 一级消息通道。
     *
     * @param clients MQ 次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return MQ 一级消息通道
     */
    @Bean("mqMessageChannel")
    @ConditionalOnBean(MessageMqClient.class)
    @ConditionalOnMissingBean(name = "mqMessageChannel")
    public MessageChannel mqMessageChannel(
            List<MessageMqClient> clients,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return new MqMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建 Redis 一级消息通道。
     *
     * @param senders Redis 次级发送器列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return Redis 一级消息通道
     */
    @Bean("redisMessageChannel")
    @ConditionalOnBean(RedisMessageSender.class)
    @ConditionalOnMissingBean(name = "redisMessageChannel")
    public MessageChannel redisMessageChannel(
            List<RedisMessageSender> senders,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return new RedisMessageChannel(senders, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建邮件一级消息通道。
     *
     * @param clients 邮件次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 邮件一级消息通道
     */
    @Bean("mailMessageChannel")
    @ConditionalOnBean(MailMessageClient.class)
    @ConditionalOnMissingBean(name = "mailMessageChannel")
    public MessageChannel mailMessageChannel(
            List<MailMessageClient> clients,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return new MailMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建短信一级消息通道。
     *
     * @param clients 短信次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 短信一级消息通道
     */
    @Bean("smsMessageChannel")
    @ConditionalOnBean(MessageSmsClient.class)
    @ConditionalOnMissingBean(name = "smsMessageChannel")
    public MessageChannel smsMessageChannel(
            List<MessageSmsClient> clients,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return new SmsMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建第三方一级消息通道。
     *
     * @param clients 第三方次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 第三方一级消息通道
     */
    @Bean("thirdPartyMessageChannel")
    @ConditionalOnBean(ThirdPartyMessageClient.class)
    @ConditionalOnMissingBean(name = "thirdPartyMessageChannel")
    public MessageChannel thirdPartyMessageChannel(
            List<ThirdPartyMessageClient> clients,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return new ThirdPartyMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }
}
