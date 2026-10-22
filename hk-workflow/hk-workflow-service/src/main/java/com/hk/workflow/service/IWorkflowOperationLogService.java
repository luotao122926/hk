package com.hk.workflow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.WorkflowOperationLog;
import com.hk.workflow.domain.exception.DuplicateActionIdException;
import com.hk.workflow.domain.vo.WorkflowOperationLogVO;

import java.util.List;

/**
 * 工作流不可变操作日志持久化服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
public interface IWorkflowOperationLogService extends IService<WorkflowOperationLog> {

    /**
     * 查询并恢复已经提交的审批动作结果。
     *
     * @param command 审批动作命令
     * @return 已提交结果，不存在时返回空
     * @throws ServiceException 幂等标识被其他动作占用或结果尚未完成时抛出
     */
    WorkflowTaskResult findCommittedResult(WorkflowTaskActionCommand command);

    /**
     * 插入审批动作幂等屏障。
     *
     * @param application 工作流申请
     * @param command     审批动作命令
     * @param operator    当前操作人
     * @param nodeCode    当前节点编码
     * @return 待补充结果的操作日志
     * @throws DuplicateActionIdException 幂等标识重复时抛出
     */
    WorkflowOperationLog insertActionBarrier(WorkflowApplication application,
                                             WorkflowTaskActionCommand command,
                                             WorkflowOperator operator,
                                             String nodeCode);

    /**
     * 写入审批动作最终结果。
     *
     * @param operationLog 操作日志
     * @param result       动作结果
     * @throws ServiceException 写入失败时抛出
     */
    void updateActionResult(WorkflowOperationLog operationLog, WorkflowTaskResult result);

    /**
     * 记录流程提交操作。
     *
     * @param application 工作流申请
     * @param request     提交请求
     */
    void appendSubmissionLog(WorkflowApplication application, WorkflowSubmitRequest request);

    /**
     * 按申请标识查询操作时间线。
     *
     * @param applicationId 申请标识
     * @return 按发生时间升序排列的操作日志
     */
    List<WorkflowOperationLogVO> selectTimeline(Long applicationId);
}
