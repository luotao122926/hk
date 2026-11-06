package com.hk.workflow.service.approval;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.command.WorkflowTaskActionCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.model.WorkflowTaskResult;
import com.hk.workflow.domain.exception.DuplicateActionIdException;
import com.hk.workflow.service.IWorkflowOperationLogService;
import org.springframework.stereotype.Service;


/**
 * 工作流审批动作事务外编排服务。
 *
 * @author hk
 * @date 2026-09-28 12:08:12
 */
@Service
public class WorkflowApprovalService {

    private final WorkflowActionExecutor actionExecutor;
    private final IWorkflowOperationLogService operationLogService;

    /**
     * 创建审批服务。
     *
     * @param actionExecutor      动作执行器
     * @param operationLogService 操作日志持久化服务
     */
    public WorkflowApprovalService(WorkflowActionExecutor actionExecutor,
                                   IWorkflowOperationLogService operationLogService) {
        this.actionExecutor = actionExecutor;
        this.operationLogService = operationLogService;
    }

    /**
     * 执行中心通用校验和审批动作，不调用业务服务进行同步校验。
     *
     * @param command  统一任务动作命令
     * @param operator 当前操作人
     * @return 动作最终结果
     */
    public WorkflowTaskResult execute(WorkflowTaskActionCommand command, WorkflowOperator operator) {
        WorkflowTaskResult committed = operationLogService.findCommittedResult(command);
        if (committed != null) {
            return committed;
        }
        try {
            return actionExecutor.execute(command, operator);
        } catch (DuplicateActionIdException exception) {
            WorkflowTaskResult result = operationLogService.findCommittedResult(command);
            if (result == null) {
                throw new ServiceException("审批动作幂等结果读取失败");
            }
            return result;
        }
    }

}
