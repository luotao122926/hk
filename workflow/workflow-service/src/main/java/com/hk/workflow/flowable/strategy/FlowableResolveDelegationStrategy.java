package com.hk.workflow.flowable.strategy;

import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.flowable.engine.TaskService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Flowable 委派处理完成策略，将任务交还原办理人。
 *
 * @author hk
 * @date 2026-10-13 15:06:19
 */
@Component
public class FlowableResolveDelegationStrategy implements WorkflowTaskActionStrategy {

    private final TaskService taskService;

    /**
     * 创建任务动作策略。
     *
     * @param taskService Flowable 任务服务
     */
    public FlowableResolveDelegationStrategy(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 声明本策略处理的任务动作。
     *
     * @return 支持的任务动作集合
     */
    @Override
    public Set<WorkflowAction> supportedActions() {
        return Set.of(WorkflowAction.RESOLVE_DELEGATION);
    }

    /**
     * 完成委派处理，不提交额外流程变量。
     *
     * @param command           已校验的任务动作命令
     * @param processInstanceId 申请发布的流程实例标识
     */
    @Override
    public void execute(WorkflowTaskActionCommand command, String processInstanceId) {
        taskService.resolveTask(command.taskId(), Map.of());
    }
}
