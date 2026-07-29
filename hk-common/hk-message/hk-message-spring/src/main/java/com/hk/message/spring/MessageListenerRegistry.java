package com.hk.message.spring;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.gateway.MessageConsumeGateway;
import com.hk.message.core.gateway.MessageInboundDispatcher;
import com.hk.message.core.model.MessageEnvelope;
import org.jspecify.annotations.NonNull;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanPostProcessor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.hk.message.spring.constant.MessageSpringConstants.LISTENER_KEY_SEPARATOR;

/**
 * 消息监听方法注册表和分发器。
 *
 * @author hk
 * @date 2026-07-28 17:14:50
 */
public class MessageListenerRegistry implements BeanPostProcessor, MessageInboundDispatcher {
    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;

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
     * @param objectMapper JSON 反序列化器
     * @param consumeGateway 消费记录网关
     */
    public MessageListenerRegistry(ObjectMapper objectMapper, MessageConsumeGateway consumeGateway) {
        this.objectMapper = objectMapper;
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
    public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) {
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
     * 根据每个监听方法声明的参数类型反序列化并分发消息。
     *
     * @param envelope 消息信封
     */
    @Override
    public void dispatch(MessageEnvelope envelope) {
        handlers.values().stream()
                .filter(handler -> matches(handler.annotation, envelope))
                .forEach(handler -> invoke(handler, envelope, readPayload(handler, envelope)));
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
     * 根据监听方法的业务载荷参数类型读取消息内容。
     *
     * @param handler 消息监听处理器
     * @param envelope 消息信封
     * @return 反序列化后的业务载荷，不需要载荷参数时返回空
     */
    private Object readPayload(Handler handler, MessageEnvelope envelope) {
        Type payloadType = resolvePayloadType(handler.method);
        if (payloadType == null) {
            return null;
        }
        try {
            JavaType javaType = objectMapper.getTypeFactory().constructType(payloadType);
            return objectMapper.readValue(envelope.getPayloadJson(), javaType);
        } catch (Exception exception) {
            throw new IllegalStateException("消息内容反序列化失败", exception);
        }
    }

    /**
     * 解析监听方法声明的业务载荷参数类型。
     *
     * @param method 消息监听方法
     * @return 业务载荷参数类型，不需要业务载荷时返回空
     */
    private Type resolvePayloadType(Method method) {
        int parameterCount = method.getParameterCount();
        if (parameterCount == 0) {
            return null;
        }
        Class<?>[] parameterTypes = method.getParameterTypes();
        Type[] genericParameterTypes = method.getGenericParameterTypes();
        if (parameterCount == 1) {
            return MessageEnvelope.class.isAssignableFrom(parameterTypes[0])
                    ? null : genericParameterTypes[0];
        }
        if (parameterCount == 2 && MessageEnvelope.class.isAssignableFrom(parameterTypes[0])) {
            return genericParameterTypes[1];
        }
        throw new IllegalStateException("消息监听方法参数必须为业务载荷或消息信封加业务载荷");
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
        return businessType + LISTENER_KEY_SEPARATOR + topic + LISTENER_KEY_SEPARATOR + consumerCode;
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
