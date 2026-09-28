package com.hk.workflow.domain.port;

import java.time.Instant;
import java.util.List;

/**
 * Flowable 引擎运行状态查询端口。
 *
 * @author hk
 * @date 2026-09-21 18:48:00
 */
public interface WorkflowEngineQueryPort {

    /**
     * @param taskId 任务标识
     * @return 任务快照
     */
    WorkflowTaskSnapshot findTask(String taskId);

    /**
     * @param processInstanceId 流程实例标识
     * @return 当前活动任务
     */
    List<WorkflowTaskSnapshot> findTasks(String processInstanceId);

    /**
     * 分页查询当前用户的活动任务。
     *
     * @param userId   用户标识
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 活动任务分页快照
     */
    WorkflowTaskPage findTodoTasks(String userId, int pageNum, int pageSize);

    /**
     * 分页查询当前用户的已完成任务。
     *
     * @param userId   用户标识
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 历史任务分页快照
     */
    WorkflowTaskPage findDoneTasks(String userId, int pageNum, int pageSize);

    /**
     * @param processInstanceId 流程实例标识
     * @return 实例是否仍在运行
     */
    boolean isProcessRunning(String processInstanceId);

    /**
     * 判断用户是否为任务办理人或候选人。
     *
     * @param taskId 任务标识
     * @param userId 用户标识
     * @return 是否允许办理
     */
    boolean canComplete(String taskId, String userId);

    /**
     * 工作流任务快照。
     *
     * @param taskId            任务标识
     * @param processInstanceId 流程实例标识
     * @param nodeCode          节点编码
     * @param assignee          当前办理人
     * @author hk
     */
    record WorkflowTaskSnapshot(String taskId, String processInstanceId, String nodeCode, String assignee) {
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
     * @date 2026-09-21 18:48:00
     */
    record WorkflowTaskListSnapshot(String taskId, String processInstanceId, String nodeCode,
                                    String taskName, String assignee, Instant startedAt,
                                    Instant completedAt) {
    }

    /**
     * 工作流任务分页快照。
     *
     * @param rows  当前页任务
     * @param total 总记录数
     * @author hk
     * @date 2026-09-21 18:48:00
     */
    record WorkflowTaskPage(List<WorkflowTaskListSnapshot> rows, long total) {

        /**
         * 冻结任务快照列表。
         */
        public WorkflowTaskPage {
            rows = rows == null ? List.of() : List.copyOf(rows);
        }
    }
}
