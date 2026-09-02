package com.hk.common.message.core.spel;

import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息 SpEL 表达式解析器。
 *
 * @author hk
 * @date 2026-07-24 10:00:00
 */
public class MessageExpressionResolver {
    /**
     * SpEL 解析器。
     */
    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * 表达式缓存。
     */
    private final Map<String, Expression> expressionCache = new ConcurrentHashMap<>();

    /**
     * 解析任意类型的表达式。
     *
     * @param expressionString 表达式内容
     * @param context          执行上下文
     * @return 解析结果
     */
    public Object resolve(String expressionString, EvaluationContext context) {
        Expression expression = expressionCache.computeIfAbsent(
                expressionString,
                parser::parseExpression
        );
        return expression.getValue(context);
    }

    /**
     * 按目标类型解析表达式。
     *
     * @param expressionString 表达式内容
     * @param context          执行上下文
     * @param targetType       目标类型
     * @param <T>              目标类型
     * @return 解析结果
     */
    public <T> T resolve(String expressionString, EvaluationContext context, Class<T> targetType) {
        Expression expression = expressionCache.computeIfAbsent(
                expressionString,
                parser::parseExpression
        );
        return expression.getValue(context, targetType);
    }
}
