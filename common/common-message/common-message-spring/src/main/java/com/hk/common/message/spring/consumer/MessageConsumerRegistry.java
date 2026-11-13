package com.hk.common.message.spring.consumer;

import com.hk.common.message.core.annotation.MessageListener;
import com.hk.common.message.core.consumer.MessageConsumer;
import com.hk.common.message.core.model.MessageEnvelope;
import org.jspecify.annotations.NonNull;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.annotation.AnnotatedElementUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 按类级监听声明注册标准消息消费者的注册中心。
 *
 * @author hk
 * @date 2026-07-29 16:03:31
 */
public class MessageConsumerRegistry implements BeanPostProcessor {

    /**
     * 按消费者编码建立的注册定义索引。
     */
    private final Map<String, MessageConsumerRegistration> registrations = new ConcurrentHashMap<>();

    /**
     * 校验类级监听声明和消费者接口，并注册标准消费者。
     *
     * @param bean     初始化后的 Bean
     * @param beanName Bean 名称
     * @return 原 Bean
     */
    @Override
    public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) {
        Class<?> targetClass = AopUtils.getTargetClass(bean);
        MessageListener listener = AnnotatedElementUtils.findMergedAnnotation(targetClass, MessageListener.class);
        boolean consumerBean = bean instanceof MessageConsumer;
        if (listener == null && !consumerBean) {
            return bean;
        }
        if (listener == null) {
            throw new IllegalStateException("消息消费者缺少类级 @MessageListener: " + targetClass.getName());
        }
        if (!consumerBean) {
            throw new IllegalStateException("@MessageListener 标注的类必须实现 MessageConsumer: " + targetClass.getName());
        }
        register(new MessageConsumerRegistration((MessageConsumer) bean, listener));
        return bean;
    }

    /**
     * 获取支持指定消息的全部消费者注册定义。
     *
     * @param envelope 消息信封
     * @return 匹配的消费者注册定义列表
     */
    public List<MessageConsumerRegistration> getMatched(MessageEnvelope envelope) {
        return registrations.values().stream()
                .filter(registration -> registration.supports(envelope))
                .toList();
    }

    /**
     * 获取已注册消费者声明的全部主题。
     *
     * @return 去重后的逻辑主题集合
     */
    public java.util.Set<String> getTopics() {
        return registrations.values().stream()
                .map(MessageConsumerRegistration::topic)
                .filter(topic -> topic != null && !topic.isBlank())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    /**
     * 注册消费者并拒绝空编码或重复编码。
     *
     * @param registration 待注册的消费者定义
     */
    private void register(MessageConsumerRegistration registration) {
        String consumerCode = registration.consumerCode();
        if (consumerCode == null || consumerCode.isBlank()) {
            throw new IllegalStateException("消息消费者编码不能为空: "
                    + registration.consumer().getClass().getName());
        }
        MessageConsumerRegistration previous = registrations.putIfAbsent(consumerCode, registration);
        if (previous != null && previous.consumer() != registration.consumer()) {
            throw new IllegalStateException("消息消费者编码重复注册: " + consumerCode);
        }
    }
}
