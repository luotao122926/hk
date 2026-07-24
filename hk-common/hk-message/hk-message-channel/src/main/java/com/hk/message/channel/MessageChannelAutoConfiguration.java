package com.hk.message.channel;

import com.hk.message.channel.mail.MailMessageChannel;
import com.hk.message.channel.mq.MessageMqClient;
import com.hk.message.channel.mq.MqMessageChannel;
import com.hk.message.channel.mq.RocketMqMessageClient;
import com.hk.message.channel.redis.RedisStreamMessageChannel;
import com.hk.message.channel.sms.MessageSmsClient;
import com.hk.message.channel.sms.SmsMessageChannel;
import com.hk.message.channel.thirdparty.FeishuWebhookMessageClient;
import com.hk.message.channel.thirdparty.ThirdPartyMessageChannel;
import com.hk.message.channel.thirdparty.ThirdPartyMessageProperties;
import com.hk.message.channel.thirdparty.WechatWorkWebhookMessageClient;
import com.hk.message.channel.thirdparty.DingTalkWebhookMessageClient;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.gateway.MessageOutboxGateway;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 消息通道自动配置。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@AutoConfiguration
@EnableConfigurationProperties(ThirdPartyMessageProperties.class)
public class MessageChannelAutoConfiguration {
    /**
     * 创建 MQ 消息通道。
     *
     * @param client MQ 客户端
     * @return MQ 消息通道
     */
    @Bean
    @ConditionalOnBean(MessageMqClient.class)
    @ConditionalOnMissingBean(MqMessageChannel.class)
    public MqMessageChannel mqMessageChannel(MessageMqClient client, MessageOutboxGateway outboxGateway) {
        return new MqMessageChannel(client, outboxGateway);
    }

    /**
     * 创建短信消息通道。
     *
     * @param client 短信客户端
     * @return 短信消息通道
     */
    @Bean
    @ConditionalOnBean(MessageSmsClient.class)
    @ConditionalOnMissingBean(SmsMessageChannel.class)
    public SmsMessageChannel smsMessageChannel(MessageSmsClient client, MessageOutboxGateway outboxGateway) {
        return new SmsMessageChannel(client, outboxGateway);
    }

    /**
     * 创建邮件消息通道。
     *
     * @param mailSender 邮件发送器
     * @return 邮件消息通道
     */
    @Bean
    @ConditionalOnBean(JavaMailSender.class)
    @ConditionalOnMissingBean(MailMessageChannel.class)
    public MailMessageChannel mailMessageChannel(JavaMailSender mailSender, MessageOutboxGateway outboxGateway) {
        return new MailMessageChannel(mailSender, outboxGateway);
    }

    /**
     * 创建 Redis Streams 消息通道。
     *
     * @param redisTemplate Redis 模板
     * @return Redis Streams 消息通道
     */
    @Bean
    @ConditionalOnBean(StringRedisTemplate.class)
    @ConditionalOnMissingBean(RedisStreamMessageChannel.class)
    public RedisStreamMessageChannel redisStreamMessageChannel(
            StringRedisTemplate redisTemplate,
            MessageOutboxGateway outboxGateway) {
        return new RedisStreamMessageChannel(redisTemplate, outboxGateway);
    }

    /**
     * 创建 RocketMQ 客户端。
     *
     * @param properties 第三方通道配置
     * @param objectMapper JSON 序列化器
     * @return RocketMQ 客户端
     */
    @Bean
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.rocket-mq",
            name = "enabled",
            havingValue = "true"
    )
    public RocketMqMessageClient rocketMqMessageClient(
            ThirdPartyMessageProperties properties,
            ObjectMapper objectMapper) throws Exception {
        return new RocketMqMessageClient(properties.getRocketMq(), objectMapper);
    }

    /**
     * 创建 RocketMQ 通道。
     *
     * @param client RocketMQ 客户端
     * @return RocketMQ 消息通道
     */
    @Bean("rocketMqMessageChannel")
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.rocket-mq",
            name = "enabled",
            havingValue = "true"
    )
    public MqMessageChannel rocketMqMessageChannel(
            RocketMqMessageClient client,
            MessageOutboxGateway outboxGateway) {
        return new MqMessageChannel(client, outboxGateway);
    }

    /**
     * 创建飞书机器人客户端。
     *
     * @param properties 第三方通道配置
     * @return 飞书机器人客户端
     */
    @Bean
    @ConditionalOnClass(RestClient.class)
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.feishu",
            name = "enabled",
            havingValue = "true"
    )
    public FeishuWebhookMessageClient feishuWebhookMessageClient(ThirdPartyMessageProperties properties) {
        return new FeishuWebhookMessageClient(RestClient.create(), properties.getFeishu());
    }

    /**
     * 创建飞书消息通道。
     *
     * @param client 飞书机器人客户端
     * @return 飞书消息通道
     */
    @Bean("feishuMessageChannel")
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.feishu",
            name = "enabled",
            havingValue = "true"
    )
    public MessageChannel feishuMessageChannel(
            FeishuWebhookMessageClient client,
            MessageOutboxGateway outboxGateway) {
        return new ThirdPartyMessageChannel(client, outboxGateway);
    }

    /**
     * 创建企业微信机器人客户端。
     *
     * @param properties 第三方通道配置
     * @return 企业微信机器人客户端
     */
    @Bean
    @ConditionalOnClass(RestClient.class)
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.wechat-work",
            name = "enabled",
            havingValue = "true"
    )
    public WechatWorkWebhookMessageClient wechatWorkWebhookMessageClient(
            ThirdPartyMessageProperties properties) {
        return new WechatWorkWebhookMessageClient(RestClient.create(), properties.getWechatWork());
    }

    /**
     * 创建企业微信消息通道。
     *
     * @param client 企业微信机器人客户端
     * @return 企业微信消息通道
     */
    @Bean("wechatWorkMessageChannel")
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.wechat-work",
            name = "enabled",
            havingValue = "true"
    )
    public MessageChannel wechatWorkMessageChannel(
            WechatWorkWebhookMessageClient client,
            MessageOutboxGateway outboxGateway) {
        return new ThirdPartyMessageChannel(client, outboxGateway);
    }

    /**
     * 创建钉钉机器人客户端。
     *
     * @param properties 第三方通道配置
     * @return 钉钉机器人客户端
     */
    @Bean
    @ConditionalOnClass(RestClient.class)
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.ding-talk",
            name = "enabled",
            havingValue = "true"
    )
    public DingTalkWebhookMessageClient dingTalkWebhookMessageClient(
            ThirdPartyMessageProperties properties) {
        return new DingTalkWebhookMessageClient(RestClient.create(), properties.getDingTalk());
    }

    /**
     * 创建钉钉消息通道。
     *
     * @param client 钉钉机器人客户端
     * @return 钉钉消息通道
     */
    @Bean("dingTalkMessageChannel")
    @ConditionalOnProperty(
            prefix = "hk.message.third-party.ding-talk",
            name = "enabled",
            havingValue = "true"
    )
    public MessageChannel dingTalkMessageChannel(
            DingTalkWebhookMessageClient client,
            MessageOutboxGateway outboxGateway) {
        return new ThirdPartyMessageChannel(client, outboxGateway);
    }
}
