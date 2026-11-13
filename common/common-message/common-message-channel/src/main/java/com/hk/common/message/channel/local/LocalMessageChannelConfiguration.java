package com.hk.common.message.channel.local;

import com.hk.common.core.trace.TraceContext;

import com.hk.common.message.core.channel.MessageChannel;
import com.hk.common.message.core.gateway.MessageInboundDispatcher;
import com.hk.common.message.core.persistence.service.IMessageOutboxService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;

import static com.hk.common.message.channel.constant.MessageChannelConstants.LOCAL_EXECUTOR_THREAD_NAME_PREFIX;

/**
 * 本地消息通道配置。
 *
 * @author hk
 * @date 2026-09-02
 */
@Configuration
@EnableConfigurationProperties(LocalMessageProperties.class)
public class LocalMessageChannelConfiguration {

    @Bean("localMessageExecutor")
    public ThreadPoolTaskExecutor localMessageExecutor(LocalMessageProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(TraceContext::wrap);
        int corePoolSize = Math.max(1, properties.getCorePoolSize());
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(Math.max(corePoolSize, properties.getMaxPoolSize()));
        executor.setQueueCapacity(Math.max(1, properties.getQueueCapacity()));
        executor.setThreadNamePrefix(LOCAL_EXECUTOR_THREAD_NAME_PREFIX);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean("springEventLocalMessageSender")
    public LocalMessageSender springEventLocalMessageSender(ObjectProvider<MessageInboundDispatcher> dispatcher,
                                                            @Qualifier("localMessageExecutor") ThreadPoolTaskExecutor executor) {
        return new SpringEventLocalMessageSender(dispatcher, executor);
    }

    @Bean("localMessageChannel")
    public MessageChannel localMessageChannel(List<LocalMessageSender> senders,
                                              ObjectProvider<IMessageOutboxService> outbox) {
        return new LocalMessageChannel(senders, outbox.getIfAvailable());
    }
}
