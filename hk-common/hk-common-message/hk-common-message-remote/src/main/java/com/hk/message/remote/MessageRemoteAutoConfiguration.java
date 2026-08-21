package com.hk.message.remote;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.gateway.MessageConsumeGateway;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.gateway.MessageTemplateGateway;
import com.hk.system.api.RemoteMessageService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 消息远程网关自动配置。
 *
 * @author hk
 * @date 2026-07-24 14:00:00
 */
@AutoConfiguration
public class MessageRemoteAutoConfiguration {
    /**
     * 创建远程模板网关。
     *
     * @param remoteMessageService 消息远程服务
     * @return 模板网关
     */
    @Bean
    @ConditionalOnMissingBean(MessageTemplateGateway.class)
    public MessageTemplateGateway messageTemplateGateway(RemoteMessageService remoteMessageService) {
        return new RemoteMessageTemplateGateway(remoteMessageService);
    }

    /**
     * 创建远程发件箱网关。
     *
     * @param remoteMessageService 消息远程服务
     * @param objectMapper         JSON 序列化器
     * @return 发件箱网关
     */
    @Bean
    @ConditionalOnMissingBean(MessageOutboxGateway.class)
    public MessageOutboxGateway messageOutboxGateway(
            RemoteMessageService remoteMessageService,
            ObjectMapper objectMapper) {
        return new RemoteMessageOutboxGateway(remoteMessageService, objectMapper);
    }

    /**
     * 创建远程消费记录网关。
     *
     * @param remoteMessageService 消息远程服务
     * @return 消费记录网关
     */
    @Bean
    @ConditionalOnMissingBean(MessageConsumeGateway.class)
    public MessageConsumeGateway messageConsumeGateway(RemoteMessageService remoteMessageService) {
        return new RemoteMessageConsumeGateway(remoteMessageService);
    }
}
