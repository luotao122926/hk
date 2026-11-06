package com.hk.workflow.service.approval.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowAction;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工作流任务动作工厂，自动收集策略 Bean 并阻止重复动作注册。
 *
 * @author hk
 * @date 2026-10-13 15:03:52
 */
@Component
public class WorkflowTaskActionFactory {

    /**
     * 启动时构建的不可变动作策略映射。
     */
    private final Map<WorkflowAction, WorkflowTaskActionStrategy> strategies;

    /**
     * 注册 Spring 注入的全部任务策略。
     *
     * @param actionStrategies 通过组件注册的任务动作策略
     * @throws IllegalStateException 策略未声明动作或动作重复注册时抛出
     */
    public WorkflowTaskActionFactory(List<WorkflowTaskActionStrategy> actionStrategies) {
        EnumMap<WorkflowAction, WorkflowTaskActionStrategy> registered = new EnumMap<>(WorkflowAction.class);
        for (WorkflowTaskActionStrategy strategy : actionStrategies) {
            Set<WorkflowAction> actions = strategy.supportedActions();
            if (actions == null || actions.isEmpty()) {
                throw new IllegalStateException("任务动作策略未声明支持的动作: " + strategy.getClass().getSimpleName());
            }
            for (WorkflowAction action : actions) {
                if (action == null) {
                    throw new IllegalStateException("任务动作策略不能注册空动作");
                }
                if (registered.putIfAbsent(action, strategy) != null) {
                    throw new IllegalStateException("任务动作策略重复注册: " + action);
                }
            }
        }
        this.strategies = Map.copyOf(registered);
    }

    /**
     * 按动作获取对应策略，缺少策略时禁止执行。
     *
     * @param action 任务动作
     * @return 已注册的任务动作策略
     * @throws ServiceException 动作未注册时抛出
     */
    public WorkflowTaskActionStrategy require(WorkflowAction action) {
        WorkflowTaskActionStrategy strategy = action == null ? null : strategies.get(action);
        if (strategy == null) {
            throw new ServiceException("该动作不属于任务审批入口: " + action);
        }
        return strategy;
    }
}
