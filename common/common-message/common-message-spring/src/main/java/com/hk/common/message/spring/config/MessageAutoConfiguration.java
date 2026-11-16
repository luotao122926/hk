package com.hk.common.message.spring.config;

import com.hk.common.message.spring.aspect.MessageSendAspect;
import com.hk.common.message.spring.consumer.DefaultMessageConsumeTemplate;
import com.hk.common.message.spring.consumer.MessageConsumerRegistry;
import com.hk.common.message.spring.publisher.DefaultMessagePublisher;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.persistence.service.IMessageConsumeService;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import com.hk.common.message.core.persistence.service.IMessageTemplateService;
import com.hk.common.message.core.spel.MessageExpressionContextFactory;
import com.hk.common.message.core.spel.MessageExpressionResolver;
import com.hk.common.message.core.template.MessageTemplateRenderer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

/**
 * 消息平台 Spring 自动配置。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Configuration
@ConditionalOnClass(MessageSendAspect.class)
public class MessageAutoConfiguration {
    /**
     * 创建表达式上下文工厂。
     *
     * @return 上下文工厂
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageExpressionContextFactory messageExpressionContextFactory() {
        return new MessageExpressionContextFactory();
    }

    /**
     * 创建表达式解析器。
     *
     * @return 表达式解析器
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageExpressionResolver messageExpressionResolver() {
        return new MessageExpressionResolver();
    }

    /**
     * 创建模板渲染器。
     *
     * @return 模板渲染器
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageTemplateRenderer messageTemplateRenderer() {
        return new MessageTemplateRenderer();
    }

    /**
     * 创建默认消息发布器。
     *
     * @param objectMapper    JSON 序列化器
     * @param channels        消息通道提供器
     * @param templateGateway 模板访问网关提供器
     * @param outboxGateway   发件箱访问网关提供器
     * @param renderer        模板渲染器
     * @return 默认消息发布器
     */
    @Bean
    @ConditionalOnMissingBean(MessagePublisher.class)
    public DefaultMessagePublisher messagePublisher(
            ObjectMapper objectMapper,
            ObjectProvider<MessageChannel> channels,
            ObjectProvider<IMessageTemplateService> templateGateway,
            ObjectProvider<IMessageOutboxService> outboxGateway,
            MessageTemplateRenderer renderer) {
        return new DefaultMessagePublisher(objectMapper, channels, templateGateway, outboxGateway, renderer);
    }

    /**
     * 创建消息发送切面。
     *
     * @param factory   上下文工厂
     * @param resolver  表达式解析器
     * @param publisher 消息发布器
     * @return 消息发送切面
     */
    @Bean
    public MessageSendAspect messageSendAspect(
            MessageExpressionContextFactory factory,
            MessageExpressionResolver resolver,
            MessagePublisher publisher) {
        return new MessageSendAspect(factory, resolver, publisher);
    }

    /**
     * 创建统一消息消费者注册中心。
     *
     * @return 消息消费者注册中心
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageConsumerRegistry messageConsumerRegistry() {
        return new MessageConsumerRegistry();
    }

    /**
     * 创建统一消息消费模板和入站分发入口。
     *
     * @param consumerRegistry 消息消费者注册中心
     * @param consumeGateway   消费状态网关提供器
     * @return 消息入站统一分发器
     */
    @Bean
    @ConditionalOnMissingBean(MessageInboundDispatcher.class)
    public MessageInboundDispatcher messageInboundDispatcher(
            MessageConsumerRegistry consumerRegistry,
            ObjectProvider<IMessageConsumeService> consumeGateway) {
        return new DefaultMessageConsumeTemplate(consumerRegistry, consumeGateway.getIfAvailable());
    }
}



