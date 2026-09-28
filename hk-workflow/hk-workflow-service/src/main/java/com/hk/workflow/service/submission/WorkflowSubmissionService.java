package com.hk.workflow.service.submission;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
import com.hk.workflow.domain.exception.DuplicateSubmissionRoundException;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.service.IWorkflowApplicationService;
import org.springframework.stereotype.Service;

/**
 * 工作流提交编排服务。
 *
 * @author hk
 * @date 2026-09-22 14:45:00
 */
@Service
public class WorkflowSubmissionService {

    /**
     * 申请轮次并发分配最大尝试次数。
     */
    private static final int MAX_ROUND_ALLOCATION_ATTEMPTS = 3;

    private final WorkflowSubmissionTransaction transaction;
    private final IWorkflowApplicationService applicationService;

    /**
     * 创建工作流提交服务。
     *
     * @param transaction             提交事务服务
     * @param applicationService 申请持久化服务
     */
    public WorkflowSubmissionService(WorkflowSubmissionTransaction transaction,
                                     IWorkflowApplicationService applicationService) {
        this.transaction = transaction;
        this.applicationService = applicationService;
    }

    /**
     * 提交申请；幂等冲突在事务代理外回读最终结果。
     *
     * @param request 提交请求
     * @return 提交最终结果
     */
    public SubmissionResult submit(WorkflowSubmitRequest request) {
        for (int attempt = 1; attempt <= MAX_ROUND_ALLOCATION_ATTEMPTS; attempt++) {
            try {
                return transaction.execute(request);
            } catch (DuplicateRequestIdException exception) {
                return requireCommittedResult(request.requestId());
            } catch (DuplicateSubmissionRoundException exception) {
                if (attempt == MAX_ROUND_ALLOCATION_ATTEMPTS) {
                    throw new ServiceException("工作流申请轮次分配冲突，请重新提交");
                }
            }
        }
        throw new IllegalStateException("工作流申请轮次分配状态异常");
    }

    /**
     * 回读已经提交的幂等申请结果。
     *
     * @param requestId 请求幂等标识
     * @return 提交最终结果
     */
    private SubmissionResult requireCommittedResult(String requestId) {
        WorkflowApplication application = applicationService.getByRequestId(requestId);
        if (application == null || application.getProcessInstanceId() == null) {
            throw new ServiceException("重复请求对应的工作流结果不存在");
        }
        return new SubmissionResult(String.valueOf(application.getId()), application.getProcessInstanceId(),
                WorkflowApplicationStatus.valueOf(application.getStatus()), true);
    }
}
