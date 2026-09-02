package com.hk.common.message.core.spel;

import com.hk.common.message.core.model.MessageContext;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;

import java.lang.reflect.Method;

import static com.hk.common.message.core.constant.MessageCoreConstants.TRACE_ID;

/**
 * 构建消息 SpEL 执行上下文。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class MessageExpressionContextFactory {
    /**
     * 方法参数名称发现器。
     */
    private final DefaultParameterNameDiscoverer parameterNameDiscoverer =
            new DefaultParameterNameDiscoverer();

    /**
     * 创建消息表达式上下文。
     *
     * @param method         目标方法
     * @param arguments      方法参数
     * @param target         目标对象
     * @param result         方法返回值
     * @param messageContext 消息上下文
     * @return 表达式上下文
     */
    public EvaluationContext create(
            Method method,
            Object[] arguments,
            Object target,
            Object result,
            MessageContext messageContext) {
        MethodBasedEvaluationContext context = new MethodBasedEvaluationContext(
                target,
                method,
                arguments,
                parameterNameDiscoverer
        );
        context.setVariable("result", result);
        context.setVariable("data", result);
        context.setVariable("args", arguments);
        context.setVariable("method", method);
        context.setVariable("target", target);
        context.setVariable("message", messageContext);
        if (messageContext != null) {
            context.setVariable("userId", messageContext.getUserId());
            context.setVariable("tenantId", messageContext.getTenantId());
            context.setVariable(TRACE_ID, messageContext.getTraceId());
        }
        return context;
    }
}
