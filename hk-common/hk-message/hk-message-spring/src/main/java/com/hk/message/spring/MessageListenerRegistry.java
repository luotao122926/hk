package com.hk.message.spring;

import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.gateway.MessageConsumeGateway;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息监听方法注册表和分发器。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class MessageListenerRegistry implements BeanPostProcessor {
    /**
     * 监听处理器索引。
     */
    private final Map<String, Handler> handlers = new ConcurrentHashMap<>();

    /**
     * 消费记录网关。
     */
    private final MessageConsumeGateway consumeGateway;

    /**
     * 创建监听注册表。
     *
     * @param consumeGateway 消费记录网关
     */
    public MessageListenerRegistry(MessageConsumeGateway consumeGateway) {
        this.consumeGateway = consumeGateway;
    }

    /**
     * 扫描 Bean 上的监听方法。
     *
     * @param bean 初始化后的 Bean
     * @param beanName Bean 名称
     * @return 原 Bean
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        Class<?> targetClass = AopUtils.getTargetClass(bean);
        for (Method method : targetClass.getDeclaredMethods()) {
            MessageListener annotation = method.getAnnotation(MessageListener.class);
            if (annotation != null) {
                method.setAccessible(true);
                handlers.put(key(annotation.businessType(), annotation.topic(), annotation.consumerCode()),
                        new Handler(bean, method, annotation));
            }
        }
        return bean;
    }

    /**
     * 分发消息到监听方法。
     *
     * @param envelope 消息信封
     * @param payload 已反序列化的消息内容
     */
    public void dispatch(MessageEnvelope envelope, Object payload) {
        handlers.values().stream()
                .filter(handler -> matches(handler.annotation, envelope))
                .forEach(handler -> invoke(handler, envelope, payload));
    }

    /**
     * 调用一个监听方法。
     *
     * @param handler 监听处理器
     * @param envelope 消息信封
     * @param payload 消息内容
     */
    private void invoke(Handler handler, MessageEnvelope envelope, Object payload) {
        if (handler.annotation.idempotent()
                && consumeGateway != null
                && consumeGateway.consumed(envelope.getMessageId(), handler.annotation.consumerCode())) {
            return;
        }
        try {
            int parameterCount = handler.method.getParameterCount();
            Object[] arguments;
            if (parameterCount == 0) {
                arguments = new Object[0];
            } else if (parameterCount == 1) {
                Class<?> parameterType = handler.method.getParameterTypes()[0];
                arguments = new Object[]{MessageEnvelope.class.isAssignableFrom(parameterType) ? envelope : payload};
            } else if (parameterCount == 2) {
                arguments = new Object[]{envelope, payload};
            } else {
                throw new IllegalStateException("消息监听方法最多支持两个参数");
            }
            handler.method.invoke(handler.bean, arguments);
            if (consumeGateway != null) {
                consumeGateway.record(envelope, handler.annotation.consumerCode(), true, null);
            }
        } catch (IllegalAccessException | InvocationTargetException exception) {
            if (consumeGateway != null) {
                consumeGateway.record(envelope, handler.annotation.consumerCode(), false, exception.getMessage());
            }
            throw new IllegalStateException("消息消费失败", exception);
        }
    }

    /**
     * 判断处理器是否匹配消息。
     *
     * @param annotation 监听注解
     * @param envelope 消息信封
     * @return 是否匹配
     */
    private boolean matches(MessageListener annotation, MessageEnvelope envelope) {
        return annotation.businessType().equals(envelope.getBusinessType())
                && (annotation.topic().isBlank() || annotation.topic().equals(envelope.getTopic()));
    }

    /**
     * 生成处理器索引键。
     *
     * @param businessType 业务类型
     * @param topic 消息主题
     * @param consumerCode 消费者标识
     * @return 索引键
     */
    private String key(String businessType, String topic, String consumerCode) {
        return businessType + "|" + topic + "|" + consumerCode;
    }

    /**
     * 监听方法描述。
     *
     * @param bean 目标 Bean
     * @param method 目标方法
     * @param annotation 监听注解
     */
    private record Handler(Object bean, Method method, MessageListener annotation) {
    }
}
