package com.hk.common.message.channel;

import com.hk.common.message.channel.local.LocalMessageChannel;
import com.hk.common.message.channel.local.LocalMessageProperties;
import com.hk.common.message.channel.local.LocalMessageSender;
import com.hk.common.message.channel.local.SpringEventLocalMessageSender;
import com.hk.common.message.channel.mail.MailMessageChannel;
import com.hk.common.message.channel.mail.MailMessageClient;
import com.hk.common.message.channel.mq.KafkaMessageProperties;
import com.hk.common.message.channel.mq.MessageMqClient;
import com.hk.common.message.channel.mq.MqMessageChannel;
import com.hk.common.message.channel.mq.RocketMqMessageProperties;
import com.hk.common.message.channel.redis.RedisMessageChannel;
import com.hk.common.message.channel.redis.RedisMessageSender;
import com.hk.common.message.channel.redis.RedisPubSubMessageProperties;
import com.hk.common.message.channel.sms.MessageSmsClient;
import com.hk.common.message.channel.sms.SmsMessageChannel;
import com.hk.common.message.channel.thirdparty.ThirdPartyMessageChannel;
import com.hk.common.message.channel.thirdparty.ThirdPartyMessageClient;
import com.hk.common.message.channel.thirdparty.ThirdPartyMessageProperties;
import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.persistence.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;

import static com.hk.common.message.channel.constant.MessageChannelConstants.LOCAL_EXECUTOR_THREAD_NAME_PREFIX;

/**
 * 消息一级通道与次级发送器自动配置。
 *
 * @author hk
 * @date 2026-07-29 11:20:00
 */
@Configuration
@EnableConfigurationProperties({
        LocalMessageProperties.class,
        ThirdPartyMessageProperties.class,
        RocketMqMessageProperties.class,
        KafkaMessageProperties.class,
        RedisPubSubMessageProperties.class
})
@ComponentScan(basePackages = {
        "com.hk.common.message.channel.local",
        "com.hk.common.message.channel.mail",
        "com.hk.common.message.channel.mq",
        "com.hk.common.message.channel.redis",
        "com.hk.common.message.channel.sms",
        "com.hk.common.message.channel.thirdparty"
})
public class MessageChannelAutoConfiguration {

    /**
     * 创建本地消息有界执行器。
     *
     * @param properties 本地消息通道配置
     * @return 本地消息执行器
     */
    @Bean("localMessageExecutor")
    @ConditionalOnMissingBean(name = "localMessageExecutor")
    public ThreadPoolTaskExecutor localMessageExecutor(LocalMessageProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        int corePoolSize = Math.max(1, properties.getCorePoolSize());
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(Math.max(corePoolSize, properties.getMaxPoolSize()));
        executor.setQueueCapacity(Math.max(1, properties.getQueueCapacity()));
        executor.setThreadNamePrefix(LOCAL_EXECUTOR_THREAD_NAME_PREFIX);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 创建 Spring Event 本地消息次级发送器。
     *
     * @param inboundDispatcherProvider 消息入站分发器提供器
     * @param taskExecutor              本地消息执行器
     * @return Spring Event 本地消息次级发送器
     */
    @Bean("springEventLocalMessageSender")
    @ConditionalOnMissingBean(name = "springEventLocalMessageSender")
    public LocalMessageSender springEventLocalMessageSender(
            ObjectProvider<MessageInboundDispatcher> inboundDispatcherProvider,
            @Qualifier("localMessageExecutor") ThreadPoolTaskExecutor taskExecutor) {
        return new SpringEventLocalMessageSender(inboundDispatcherProvider, taskExecutor);
    }

    /**
     * 创建本地消息一级通道。
     *
     * @param senders               本地消息次级发送器列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 本地消息一级通道
     */
    @Bean("localMessageChannel")
    @ConditionalOnMissingBean(name = "localMessageChannel")
    public MessageChannel localMessageChannel(
            List<LocalMessageSender> senders,
            ObjectProvider<IMessageOutboxService> outboxGatewayProvider) {
        return new LocalMessageChannel(senders, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建 MQ 一级消息通道。
     *
     * @param clients               MQ 次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return MQ 一级消息通道
     */
    @Bean("mqMessageChannel")
    @ConditionalOnBean(MessageMqClient.class)
    @ConditionalOnMissingBean(name = "mqMessageChannel")
    public MessageChannel mqMessageChannel(
            List<MessageMqClient> clients,
            ObjectProvider<IMessageOutboxService> outboxGatewayProvider) {
        return new MqMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建 Redis 一级消息通道。
     *
     * @param senders               Redis 次级发送器列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return Redis 一级消息通道
     */
    @Bean("redisMessageChannel")
    @ConditionalOnBean(RedisMessageSender.class)
    @ConditionalOnMissingBean(name = "redisMessageChannel")
    public MessageChannel redisMessageChannel(
            List<RedisMessageSender> senders,
            ObjectProvider<IMessageOutboxService> outboxGatewayProvider) {
        return new RedisMessageChannel(senders, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建邮件一级消息通道。
     *
     * @param clients               邮件次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 邮件一级消息通道
     */
    @Bean("mailMessageChannel")
    @ConditionalOnBean(MailMessageClient.class)
    @ConditionalOnMissingBean(name = "mailMessageChannel")
    public MessageChannel mailMessageChannel(
            List<MailMessageClient> clients,
            ObjectProvider<IMessageOutboxService> outboxGatewayProvider) {
        return new MailMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建短信一级消息通道。
     *
     * @param clients               短信次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 短信一级消息通道
     */
    @Bean("smsMessageChannel")
    @ConditionalOnBean(MessageSmsClient.class)
    @ConditionalOnMissingBean(name = "smsMessageChannel")
    public MessageChannel smsMessageChannel(
            List<MessageSmsClient> clients,
            ObjectProvider<IMessageOutboxService> outboxGatewayProvider) {
        return new SmsMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }

    /**
     * 创建第三方一级消息通道。
     *
     * @param clients               第三方次级客户端列表
     * @param outboxGatewayProvider 发件箱状态回写网关提供器
     * @return 第三方一级消息通道
     */
    @Bean("thirdPartyMessageChannel")
    @ConditionalOnBean(ThirdPartyMessageClient.class)
    @ConditionalOnMissingBean(name = "thirdPartyMessageChannel")
    public MessageChannel thirdPartyMessageChannel(
            List<ThirdPartyMessageClient> clients,
            ObjectProvider<IMessageOutboxService> outboxGatewayProvider) {
        return new ThirdPartyMessageChannel(clients, outboxGatewayProvider.getIfAvailable());
    }
}



