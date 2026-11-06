package com.hk.common.message.spring;

import com.hk.common.message.core.annotation.MessageSend;
import com.hk.common.message.core.gateway.MessagePublisher;
import com.hk.common.message.core.model.MessageCommand;
import com.hk.common.message.core.model.MessageContext;
import com.hk.common.message.core.model.MessageTarget;
import com.hk.common.message.core.spel.MessageExpressionContextFactory;
import com.hk.common.message.core.spel.MessageExpressionResolver;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static com.hk.common.message.core.constant.MessageCoreConstants.TRACE_ID;

/**
 * 消息发送注解切面。
 *
 * @author hk
 * @date 2026-07-29 16:20:00
 */
@Aspect
public class MessageSendAspect {
    /**
     * 表达式上下文工厂。
     */
    private final MessageExpressionContextFactory contextFactory;

    /**
     * 表达式解析器。
     */
    private final MessageExpressionResolver expressionResolver;

    /**
     * 消息发布器。
     */
    private final MessagePublisher publisher;

    /**
     * 创建消息切面。
     *
     * @param contextFactory     上下文工厂
     * @param expressionResolver 表达式解析器
     * @param publisher          消息发布器
     */
    public MessageSendAspect(
            MessageExpressionContextFactory contextFactory,
            MessageExpressionResolver expressionResolver,
            MessagePublisher publisher) {
        this.contextFactory = contextFactory;
        this.expressionResolver = expressionResolver;
        this.publisher = publisher;
    }

    /**
     * 拦截消息发送注解方法。
     *
     * @param joinPoint  方法切点
     * @param annotation 消息注解
     * @return 原方法返回值
     * @throws Throwable 原方法异常
     */
    @Around("@annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, MessageSend annotation) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        MessageContext beforeContext = createContext();
        Boolean condition = expressionResolver.resolve(
                annotation.condition(),
                contextFactory.create(method, joinPoint.getArgs(), joinPoint.getTarget(), null, beforeContext),
                Boolean.class
        );
        Object result = joinPoint.proceed();
        if (!Boolean.TRUE.equals(condition)) {
            return result;
        }
        MessageContext afterContext = createContext();
        var evaluationContext = contextFactory.create(
                method,
                joinPoint.getArgs(),
                joinPoint.getTarget(),
                result,
                afterContext
        );
        Boolean resultCondition = expressionResolver.resolve(
                annotation.resultCondition(),
                evaluationContext,
                Boolean.class
        );
        if (!Boolean.TRUE.equals(resultCondition)) {
            return result;
        }
        Object payload = expressionResolver.resolve(annotation.payload(), evaluationContext);
        Object receivers = annotation.receivers().isBlank()
                ? null
                : expressionResolver.resolve(annotation.receivers(), evaluationContext);
        MessageCommand command = MessageCommand.builder()
                .messageId(java.util.UUID.randomUUID().toString())
                .consumeMode(annotation.consumeMode())
                .businessType(annotation.businessType())
                .topic(annotation.topic())
                .group(annotation.group())
                .templateCode(annotation.templateCode())
                .payload(payload)
                .receivers(normalizeReceivers(receivers))
                .targets(List.of(new MessageTarget(
                        annotation.channel(), annotation.sendType(), annotation.consumeRequired())))
                .build();
        publish(command, annotation.afterCommit());
        return result;
    }

    /**
     * 发布消息或注册事务提交回调。
     *
     * @param command     消息命令
     * @param afterCommit 是否等待事务提交
     */
    private void publish(MessageCommand command, boolean afterCommit) {
        if (!afterCommit || !TransactionSynchronizationManager.isSynchronizationActive()) {
            publisher.publish(command);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publisher.publish(command);
            }
        });
    }

    /**
     * 构建当前线程的消息上下文。
     *
     * @return 消息上下文
     */
    private MessageContext createContext() {
        return MessageContext.builder()
                .traceId(org.slf4j.MDC.get(TRACE_ID))
                .build();
    }

    /**
     * 将 SpEL 返回的接收人对象标准化为字符串列表。
     *
     * @param receivers 原始接收人对象
     * @return 接收人列表
     */
    private List<String> normalizeReceivers(Object receivers) {
        if (receivers == null) {
            return List.of();
        }
        if (receivers instanceof Collection<?> collection) {
            return collection.stream().map(String::valueOf).toList();
        }
        if (receivers.getClass().isArray()) {
            return Arrays.stream((Object[]) receivers).map(String::valueOf).toList();
        }
        return List.of(String.valueOf(receivers));
    }
}
