package com.hk.workflow.flowable.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.enums.WorkflowAction;
import com.hk.workflow.service.approval.strategy.WorkflowTaskActionStrategy;
import org.flowable.engine.TaskService;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Flowable 任务转办策略，将办理人变更为指定用户。
 *
 * @author hk
 * @date 2026-10-13 15:06:19
 */
@Component
public class FlowableTransferTaskStrategy implements WorkflowTaskActionStrategy {

    private final TaskService taskService;

    /**
     * 创建任务动作策略。
     *
     * @param taskService Flowable 任务服务
     */
    public FlowableTransferTaskStrategy(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 声明本策略处理的任务动作。
     *
     * @return 支持的任务动作集合
     */
    @Override
    public Set<WorkflowAction> supportedActions() {
        return Set.of(WorkflowAction.TRANSFER);
    }

    /**
     * 校验转办或委派目标用户数量。
     *
     * @param command 任务动作命令
     * @throws ServiceException 未指定唯一目标用户时抛出
     */
    @Override
    public void validate(WorkflowTaskActionCommand command) {
        if (command.targetUserIds().size() != 1) {
            throw new ServiceException("转办或委派必须且只能指定一个目标用户");
        }
    }

    /**
     * 将任务转交给指定用户。
     *
     * @param command           已校验的任务动作命令
     * @param processInstanceId 申请发布的流程实例标识
     */
    @Override
    public void execute(WorkflowTaskActionCommand command, String processInstanceId) {
        taskService.setAssignee(command.taskId(), command.targetUserIds().get(0));
    }
}
