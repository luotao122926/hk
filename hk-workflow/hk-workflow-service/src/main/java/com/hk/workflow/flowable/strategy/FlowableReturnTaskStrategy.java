package com.hk.workflow.flowable.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Flowable 任务退回策略，使用受控活动迁移进入目标节点。
 *
 * @author hk
 * @date 2026-10-13 15:06:19
 */
@Component
public class FlowableReturnTaskStrategy implements WorkflowTaskActionStrategy {

    private final TaskService taskService;
    private final RuntimeService runtimeService;

    /**
     * 创建任务退回策略。
     *
     * @param taskService    Flowable 任务服务
     * @param runtimeService Flowable 运行时服务
     */
    public FlowableReturnTaskStrategy(TaskService taskService, RuntimeService runtimeService) {
        this.taskService = taskService;
        this.runtimeService = runtimeService;
    }

    /**
     * 声明共享活动迁移操作的退回动作。
     *
     * @return 退回动作集合
     */
    @Override
    public Set<WorkflowAction> supportedActions() {
        return Set.of(WorkflowAction.RETURN_TO_STARTER, WorkflowAction.RETURN_TO_NODE, WorkflowAction.REJECT_RETURN);
    }

    /**
     * 校验退回目标节点。
     *
     * @param command 任务动作命令
     * @throws ServiceException 未指定退回目标节点时抛出
     */
    @Override
    public void validate(WorkflowTaskActionCommand command) {
        if (command.targetNodeCode() == null || command.targetNodeCode().isBlank()) {
            throw new ServiceException("退回动作必须指定目标节点");
        }
    }

    /**
     * 使用一次活动迁移退回节点，不删除任务或执行数据。
     *
     * @param command           已校验的任务动作命令
     * @param processInstanceId 申请发布的流程实例标识
     * @throws ServiceException 当前流程没有活动任务时抛出
     */
    @Override
    public void execute(WorkflowTaskActionCommand command, String processInstanceId) {
        Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).active().singleResult();
        if (task == null) {
            throw new ServiceException("当前流程没有可退回的活动任务");
        }
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId)
                .moveActivityIdTo(task.getTaskDefinitionKey(), command.targetNodeCode())
                .changeState();
    }
}
