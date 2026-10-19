package com.hk.workflow.flowable.strategy;

import com.hk.workflow.constant.WorkflowRuntimeConstants;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.domain.enums.WorkflowApprovalDecision;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.flowable.engine.TaskService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Flowable 任务完成策略，通过决策变量区分同意和拒绝结束。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component
public class FlowableCompleteTaskStrategy implements WorkflowTaskActionStrategy {

    private final TaskService taskService;

    /**
     * 创建任务动作策略。
     *
     * @param taskService Flowable 任务服务
     */
    public FlowableCompleteTaskStrategy(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 声明本策略处理的任务动作。
     *
     * @return 支持的任务动作集合
     */
    @Override
    public Set<WorkflowAction> supportedActions() {
        return Set.of(WorkflowAction.APPROVE, WorkflowAction.REJECT_END);
    }

    /**
     * 完成任务并提交最小审批决策变量。
     *
     * @param command           已校验的任务动作命令
     * @param processInstanceId 申请发布的流程实例标识
     */
    @Override
    public void execute(WorkflowTaskActionCommand command, String processInstanceId) {
        String decision = command.action() == WorkflowAction.APPROVE ? WorkflowApprovalDecision.APPROVE.name() : WorkflowApprovalDecision.REJECT.name();
        taskService.complete(command.taskId(), Map.of(WorkflowRuntimeConstants.DECISION, decision));
    }
}
