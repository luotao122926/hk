package com.hk.message.channel;

import com.hk.message.channel.mail.MailMessageStrategy;
import com.hk.message.channel.mq.MqMessageStrategy;
import com.hk.message.channel.redis.RedisStreamMessageStrategy;
import com.hk.message.channel.sms.SmsMessageStrategy;
import com.hk.message.channel.strategy.MessageClientStrategy;
import com.hk.message.channel.strategy.MessageClientStrategyRegistry;
import com.hk.message.channel.strategy.MessageConcreteSender;
import com.hk.message.channel.strategy.MessageTotalStrategy;
import com.hk.message.channel.strategy.StrategyDispatchMessageChannel;
import com.hk.message.channel.thirdparty.ThirdPartyMessageProperties;
import com.hk.message.channel.thirdparty.ThirdPartyMessageStrategy;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import java.util.List;

/**
 * 消息通道自动配置。
 *
 * @author hk
 * @date 2026-07-24 22:00:00
 */
@AutoConfiguration
@EnableConfigurationProperties(ThirdPartyMessageProperties.class)
@ComponentScan(basePackages = {
        "com.hk.message.channel.mail",
        "com.hk.message.channel.mq",
        "com.hk.message.channel.redis",
        "com.hk.message.channel.sms",
        "com.hk.message.channel.thirdparty"
})
public class MessageChannelAutoConfiguration {

    /**
     * 创建消息通道策略注册器。
     *
     * @param strategies 消息通道策略列表
     * @return 消息通道策略注册器
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageClientStrategyRegistry messageClientStrategyRegistry(List<MessageClientStrategy> strategies) {
        return new MessageClientStrategyRegistry(strategies);
    }

    /**
     * 创建消息总分发策略。
     *
     * @param strategyRegistry 消息通道策略注册器
     * @return 消息总分发策略
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageTotalStrategy messageTotalStrategy(MessageClientStrategyRegistry strategyRegistry) {
        return new MessageTotalStrategy(strategyRegistry);
    }

    /**
     * 创建邮件通道策略。
     *
     * @param senders 具体发送器列表
     * @return 邮件通道策略
     */
    @Bean(name = "mailMessageStrategy")
    @ConditionalOnMissingBean(name = "mailMessageStrategy")
    public MessageClientStrategy mailMessageStrategy(List<MessageConcreteSender> senders) {
        return new MailMessageStrategy(senders);
    }

    /**
     * 创建短信通道策略。
     *
     * @param senders 具体发送器列表
     * @return 短信通道策略
     */
    @Bean(name = "smsMessageStrategy")
    @ConditionalOnMissingBean(name = "smsMessageStrategy")
    public MessageClientStrategy smsMessageStrategy(List<MessageConcreteSender> senders) {
        return new SmsMessageStrategy(senders);
    }

    /**
     * 创建 MQ 通道策略。
     *
     * @param senders 具体发送器列表
     * @return MQ 通道策略
     */
    @Bean(name = "mqMessageStrategy")
    @ConditionalOnMissingBean(name = "mqMessageStrategy")
    public MessageClientStrategy mqMessageStrategy(List<MessageConcreteSender> senders) {
        return new MqMessageStrategy(senders);
    }

    /**
     * 创建 Redis 通道策略。
     *
     * @param senders 具体发送器列表
     * @return Redis 通道策略
     */
    @Bean(name = "redisMessageStrategy")
    @ConditionalOnMissingBean(name = "redisMessageStrategy")
    public MessageClientStrategy redisMessageStrategy(List<MessageConcreteSender> senders) {
        return new RedisStreamMessageStrategy(senders);
    }

    /**
     * 创建第三方外部消息通道策略。
     *
     * @param senders 具体发送器列表
     * @return 第三方外部消息通道策略
     */
    @Bean(name = "thirdPartyMessageStrategy")
    @ConditionalOnMissingBean(name = "thirdPartyMessageStrategy")
    public MessageClientStrategy thirdPartyMessageStrategy(List<MessageConcreteSender> senders) {
        return new ThirdPartyMessageStrategy(senders);
    }

    /**
     * 创建 MQ 通用策略分发通道。
     *
     * @param totalStrategy 消息总分发策略
     * @param outboxGatewayProvider 发件箱回写网关提供器
     * @return MQ 消息通道
     */
    @Bean("mqMessageChannel")
    @ConditionalOnMissingBean(name = "mqMessageChannel")
    public MessageChannel mqMessageChannel(
            MessageTotalStrategy totalStrategy,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return createChannel(MessageChannelType.MQ, totalStrategy, outboxGatewayProvider);
    }

    /**
     * 创建邮件通用策略分发通道。
     *
     * @param totalStrategy 消息总分发策略
     * @param outboxGatewayProvider 发件箱回写网关提供器
     * @return 邮件消息通道
     */
    @Bean("mailMessageChannel")
    @ConditionalOnMissingBean(name = "mailMessageChannel")
    public MessageChannel mailMessageChannel(
            MessageTotalStrategy totalStrategy,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return createChannel(MessageChannelType.MAIL, totalStrategy, outboxGatewayProvider);
    }

    /**
     * 创建短信通用策略分发通道。
     *
     * @param totalStrategy 消息总分发策略
     * @param outboxGatewayProvider 发件箱回写网关提供器
     * @return 短信消息通道
     */
    @Bean("smsMessageChannel")
    @ConditionalOnMissingBean(name = "smsMessageChannel")
    public MessageChannel smsMessageChannel(
            MessageTotalStrategy totalStrategy,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return createChannel(MessageChannelType.SMS, totalStrategy, outboxGatewayProvider);
    }

    /**
     * 创建 Redis 通用策略分发通道。
     *
     * @param totalStrategy 消息总分发策略
     * @param outboxGatewayProvider 发件箱回写网关提供器
     * @return Redis 消息通道
     */
    @Bean("redisMessageChannel")
    @ConditionalOnMissingBean(name = "redisMessageChannel")
    public MessageChannel redisMessageChannel(
            MessageTotalStrategy totalStrategy,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return createChannel(MessageChannelType.REDIS, totalStrategy, outboxGatewayProvider);
    }

    /**
     * 创建第三方外部消息通用策略分发通道。
     *
     * @param totalStrategy 消息总分发策略
     * @param outboxGatewayProvider 发件箱回写网关提供器
     * @return 第三方外部消息通道
     */
    @Bean("thirdPartyMessageChannel")
    @ConditionalOnMissingBean(name = "thirdPartyMessageChannel")
    public MessageChannel thirdPartyMessageChannel(
            MessageTotalStrategy totalStrategy,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return createChannel(MessageChannelType.THIRD_PARTY, totalStrategy, outboxGatewayProvider);
    }

    /**
     * 创建指定类型的策略分发消息通道。
     *
     * @param channelType 消息通道类型
     * @param totalStrategy 消息总分发策略
     * @param outboxGatewayProvider 发件箱回写网关提供器
     * @return 策略分发消息通道
     */
    private MessageChannel createChannel(
            MessageChannelType channelType,
            MessageTotalStrategy totalStrategy,
            ObjectProvider<MessageOutboxGateway> outboxGatewayProvider) {
        return new StrategyDispatchMessageChannel(channelType, totalStrategy, outboxGatewayProvider.getIfAvailable());
    }
}
