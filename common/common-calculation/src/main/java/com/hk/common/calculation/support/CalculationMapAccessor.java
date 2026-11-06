package com.hk.common.calculation.support;

import org.springframework.expression.AccessException;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.PropertyAccessor;
import org.springframework.expression.TypedValue;

import java.util.Map;

/**
 * 计算表达式只读 Map 属性访问器。
 *
 * @author hk
 * @date 2026-08-19 17:30:00
 */
public class CalculationMapAccessor implements PropertyAccessor {

    /**
     * 返回当前访问器支持的目标类型。
     *
     * @return Map 目标类型数组
     */
    @Override
    public Class<?>[] getSpecificTargetClasses() {
        return new Class<?>[]{Map.class};
    }

    /**
     * 判断目标 Map 是否包含指定变量。
     *
     * @param context 表达式计算上下文
     * @param target  目标对象
     * @param name    变量名称
     * @return 包含变量时返回 true
     */
    @Override
    public boolean canRead(EvaluationContext context, Object target, String name) {
        return target instanceof Map<?, ?> map && map.containsKey(name);
    }

    /**
     * 从目标 Map 中读取变量值。
     *
     * @param context 表达式计算上下文
     * @param target  目标对象
     * @param name    变量名称
     * @return 变量包装值
     * @throws AccessException 目标对象不是 Map 时抛出
     */
    @Override
    public TypedValue read(EvaluationContext context, Object target, String name) throws AccessException {
        if (!(target instanceof Map<?, ?> map)) {
            throw new AccessException("计算表达式变量上下文不是 Map 类型");
        }
        return new TypedValue(map.get(name));
    }

    /**
     * 禁止表达式写入输入变量。
     *
     * @param context 表达式计算上下文
     * @param target  目标对象
     * @param name    变量名称
     * @return 固定返回 false
     */
    @Override
    public boolean canWrite(EvaluationContext context, Object target, String name) {
        return false;
    }

    /**
     * 拒绝表达式修改输入变量。
     *
     * @param context  表达式计算上下文
     * @param target   目标对象
     * @param name     变量名称
     * @param newValue 新值
     * @throws AccessException 始终抛出以阻止写入
     */
    @Override
    public void write(EvaluationContext context, Object target, String name, Object newValue)
            throws AccessException {
        throw new AccessException("计算表达式不允许修改输入变量");
    }
}
