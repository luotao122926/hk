package com.hk.common.message.spring.consumer;

import com.hk.common.message.core.persistence.service.IMessageConsumeService;

/**
 * 默认统一消息消费模板实现。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
public class DefaultMessageConsumeTemplate extends AbstractMessageConsumeTemplate {

    /**
     * 创建默认统一消息消费模板。
     *
     * @param consumerRegistry 消息消费者注册中心
     * @param consumeGateway   消息消费状态网关
     */
    public DefaultMessageConsumeTemplate(MessageConsumerRegistry consumerRegistry,
                                         IMessageConsumeService consumeGateway) {
        super(consumerRegistry, consumeGateway);
    }
}



