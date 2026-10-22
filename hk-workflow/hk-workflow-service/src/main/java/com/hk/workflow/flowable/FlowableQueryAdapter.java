package com.hk.workflow.flowable;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Flowable 引擎查询适配器。
 *
 * @author hk
 * @date 2026-10-13 14:10:02
 */
@Component
public class FlowableQueryAdapter {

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
    private static Instant toInstant(Date value) {
        return value == null ? null : value.toInstant();
    }

    /**
     * 查询指定的活动任务。
     *
     * @param taskId 任务标识
     * @return 任务快照
     */
    public WorkflowTaskSnapshot findTask(String taskId) {
        Task task = taskService.createTaskQuery().taskId(taskId).active().singleResult();
        return task == null ? null : new WorkflowTaskSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getAssignee());
    }

    /**
     * 查询流程实例中的全部活动任务。
     *
     * @param processInstanceId 流程实例标识
     * @return 当前活动任务
     */
    public List<WorkflowTaskSnapshot> findTasks(String processInstanceId) {
        return taskService.createTaskQuery().processInstanceId(processInstanceId).active().list().stream().map(task -> new WorkflowTaskSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getAssignee())).toList();
    }

    /**
     * 查询实例实际经过的活动，包含开始、网关、抄送和结束节点。
     *
     * @param processInstanceId 流程实例标识
     * @return 活动经过快照，重复经过和会签实例保留独立记录
     */
    public List<WorkflowActivitySnapshot> findActivityHistory(String processInstanceId) {
        return historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId).list().stream()
                .map(activity -> new WorkflowActivitySnapshot(activity.getActivityId(), activity.getEndTime() != null))
                .toList();
    }

    /**
     * 分页查询当前用户的活动任务。
     *
     * @param userId   用户标识
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 活动任务分页快照
     */
    public WorkflowTaskPage findTodoTasks(String userId, int pageNum, int pageSize) {
        long total = taskService.createTaskQuery().taskCandidateOrAssigned(userId).active().count();
        List<WorkflowTaskListSnapshot> rows = taskService.createTaskQuery().taskCandidateOrAssigned(userId).active().orderByTaskCreateTime().desc().listPage(offset(pageNum, pageSize), pageSize).stream().map(task -> new WorkflowTaskListSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getName(), task.getAssignee(), toInstant(task.getCreateTime()), null)).toList();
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
    public WorkflowTaskPage findDoneTasks(String userId, int pageNum, int pageSize) {
        long total = historyService.createHistoricTaskInstanceQuery().taskInvolvedUser(userId).finished().count();
        List<WorkflowTaskListSnapshot> rows = historyService.createHistoricTaskInstanceQuery().taskInvolvedUser(userId).finished().orderByHistoricTaskInstanceEndTime().desc().listPage(offset(pageNum, pageSize), pageSize).stream().map(task -> new WorkflowTaskListSnapshot(task.getId(), task.getProcessInstanceId(), task.getTaskDefinitionKey(), task.getName(), task.getAssignee(), toInstant(task.getCreateTime()), toInstant(task.getEndTime()))).toList();
        return new WorkflowTaskPage(rows, total);
    }

    /**
     * 判断流程实例是否仍在运行。
     *
     * @param processInstanceId 流程实例标识
     * @return 实例是否仍在运行
     */
    public boolean isProcessRunning(String processInstanceId) {
        return runtimeService.createProcessInstanceQuery().processInstanceId(processInstanceId).count() > 0;
    }

    /**
     * 判断用户是否为任务办理人或候选人。
     *
     * @param taskId 任务标识
     * @param userId 用户标识
     * @return 是否允许办理
     */
    public boolean canComplete(String taskId, String userId) {
        return taskService.createTaskQuery().taskId(taskId).taskCandidateOrAssigned(userId).active().count() > 0;
    }

    /**
     * 工作流任务快照。
     *
     * @param taskId            任务标识
     * @param processInstanceId 流程实例标识
     * @param nodeCode          节点编码
     * @param assignee          当前办理人
     * @author hk
     * @date 2026-10-13 14:10:02
     */
    public record WorkflowTaskSnapshot(String taskId, String processInstanceId, String nodeCode, String assignee) {
    }

    /**
     * 流程节点经过快照。
     *
     * @param nodeCode 节点编码
     * @param finished 该次活动是否已经结束，不等价于审批通过
     * @author hk
     * @date 2026-10-13 18:00:00
     */
    public record WorkflowActivitySnapshot(String nodeCode, boolean finished) {
    }

    /**
     * 工作流任务列表快照。
     *
     * @param taskId            任务标识
     * @param processInstanceId 流程实例标识
     * @param nodeCode          节点编码
     * @param taskName          任务名称
     * @param assignee          办理人标识
     * @param startedAt         开始时间
     * @param completedAt       完成时间
     * @author hk
     * @date 2026-10-13 14:10:02
     */
    public record WorkflowTaskListSnapshot(String taskId, String processInstanceId, String nodeCode,
                                           String taskName, String assignee, Instant startedAt,
                                           Instant completedAt) {
    }

    /**
     * 工作流任务分页快照。
     *
     * @param rows  当前页任务
     * @param total 总记录数
     * @author hk
     * @date 2026-10-13 14:10:02
     */
    public record WorkflowTaskPage(List<WorkflowTaskListSnapshot> rows, long total) {

        /**
         * 发布任务快照列表。
         */
        public WorkflowTaskPage {
            rows = rows == null ? List.of() : List.copyOf(rows);
        }
    }
}
