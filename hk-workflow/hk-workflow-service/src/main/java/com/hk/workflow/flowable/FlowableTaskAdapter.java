package com.hk.workflow.flowable;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.port.WorkflowTaskPort;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Flowable 任务动作适配器。
 *
 * @author hk
 */
@Component
public class FlowableTaskAdapter implements WorkflowTaskPort {

    private final TaskService taskService;
    private final RuntimeService runtimeService;

    /**
     * 创建任务适配器。
     *
     * @param taskService    Flowable 任务服务
     * @param runtimeService Flowable 运行时服务
     */
    public FlowableTaskAdapter(TaskService taskService, RuntimeService runtimeService) {
        this.taskService = taskService;
        this.runtimeService = runtimeService;
    }

    /** @param taskId 任务标识 @param variables 最小流程变量 */
    @Override
    public void approve(String taskId, Map<String, Object> variables) {
        taskService.complete(taskId, variables == null ? Map.of() : variables);
    }

    /**
     * 使用一次受控活动迁移退回节点，不删除任务或执行数据。
     *
     * @param processInstanceId 流程实例标识
     * @param targetNodeCode    目标节点编码
     */
    @Override
    public void returnTo(String processInstanceId, String targetNodeCode) {
        Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).active().singleResult();
        if (task == null) {
            throw new ServiceException("当前流程没有可退回的活动任务");
        }
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId)
                .moveActivityIdTo(task.getTaskDefinitionKey(), targetNodeCode)
                .changeState();
    }

    /** @param taskId 任务标识 @param targetUserId 目标用户标识 */
    @Override
    public void transfer(String taskId, String targetUserId) {
        taskService.setAssignee(taskId, targetUserId);
    }

    /** @param taskId 任务标识 @param targetUserId 目标用户标识 */
    @Override
    public void delegate(String taskId, String targetUserId) {
        taskService.delegateTask(taskId, targetUserId);
    }

    /** @param taskId 任务标识 @param variables 最小流程变量 */
    @Override
    public void resolveDelegation(String taskId, Map<String, Object> variables) {
        taskService.resolveTask(taskId, variables == null ? Map.of() : variables);
    }
}
