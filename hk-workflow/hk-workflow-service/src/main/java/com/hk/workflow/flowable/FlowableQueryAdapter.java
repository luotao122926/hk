package com.hk.workflow.flowable;

import com.hk.workflow.domain.port.WorkflowEngineQueryPort;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Component;

/**
 * Flowable 引擎查询适配器。
 *
 * @author hk
 * @date 2026-09-21 18:48:00
 */
@Component
public class FlowableQueryAdapter implements WorkflowEngineQueryPort {

    private final TaskService taskService;
    private final RuntimeService runtimeService;
    private final HistoryService historyService;

    /**
     * 创建 Flowable 引擎查询适配器。
     *
     * @param taskService    任务服务
     * @param runtimeService 运行时服务
     * @param historyService 历史服务
     */
    public FlowableQueryAdapter(TaskService taskService, RuntimeService runtimeService, HistoryService historyService) {
        this.taskService = taskService;
        this.runtimeService = runtimeService;
        this.historyService = historyService;
    }

    /**
     * @param taskId 任务标识
     * @return 任务快照
     */
    @Override
    public WorkflowTaskSnapshot findTask(String taskId) {
        Task task = taskService.createTaskQuery().taskId(taskId).active().singleResult();
        return task == null ? null : new WorkflowTaskSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getAssignee());
    }

    /**
     * @param processInstanceId 流程实例标识
     * @return 当前活动任务
     */
    @Override
    public java.util.List<WorkflowTaskSnapshot> findTasks(String processInstanceId) {
        return taskService.createTaskQuery().processInstanceId(processInstanceId).active().list().stream().map(task -> new WorkflowTaskSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getAssignee())).toList();
    }

    /**
     * 分页查询当前用户的活动任务。
     *
     * @param userId   用户标识
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 活动任务分页快照
     */
    @Override
    public WorkflowTaskPage findTodoTasks(String userId, int pageNum, int pageSize) {
        long total = taskService.createTaskQuery().taskCandidateOrAssigned(userId).active().count();
        java.util.List<WorkflowTaskListSnapshot> rows = taskService.createTaskQuery().taskCandidateOrAssigned(userId).active().orderByTaskCreateTime().desc().listPage(offset(pageNum, pageSize), pageSize).stream().map(task -> new WorkflowTaskListSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getName(), task.getAssignee(), toInstant(task.getCreateTime()), null)).toList();
        return new WorkflowTaskPage(rows, total);
    }

    /**
     * 分页查询当前用户的已完成任务。
     *
     * @param userId   用户标识
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 历史任务分页快照
     */
    @Override
    public WorkflowTaskPage findDoneTasks(String userId, int pageNum, int pageSize) {
        long total = historyService.createHistoricTaskInstanceQuery().taskInvolvedUser(userId).finished().count();
        java.util.List<WorkflowTaskListSnapshot> rows = historyService.createHistoricTaskInstanceQuery().taskInvolvedUser(userId).finished().orderByHistoricTaskInstanceEndTime().desc().listPage(offset(pageNum, pageSize), pageSize).stream().map(task -> new WorkflowTaskListSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getName(), task.getAssignee(), toInstant(task.getCreateTime()), toInstant(task.getEndTime()))).toList();
        return new WorkflowTaskPage(rows, total);
    }

    /**
     * @param processInstanceId 流程实例标识
     * @return 实例是否仍在运行
     */
    @Override
    public boolean isProcessRunning(String processInstanceId) {
        return runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).count() > 0;
    }

    /**
     * @param taskId 任务标识
     * @param userId 用户标识
     * @return 是否允许办理
     */
    @Override
    public boolean canComplete(String taskId, String userId) {
        return taskService.createTaskQuery().taskId(taskId).taskCandidateOrAssigned(userId).active().count() > 0;
    }

    /**
     * 计算 Flowable 分页偏移量。
     *
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 起始偏移量
     */
    private static int offset(int pageNum, int pageSize) {
        return (Math.max(pageNum, 1) - 1) * Math.max(pageSize, 1);
    }

    /**
     * 将日期转换为不可变时间点。
     *
     * @param value 日期
     * @return 时间点，原值为空时返回空
     */
    private static java.time.Instant toInstant(java.util.Date value) {
        return value == null ? null : value.toInstant();
    }
}
