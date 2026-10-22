package com.hk.workflow.service.submission;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.domain.WorkflowApplication;
import com.hk.workflow.domain.exception.DuplicateRequestIdException;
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

    private final WorkflowSubmissionTransaction transaction;
    private final IWorkflowApplicationService applicationService;

    /**
     * 创建工作流提交服务。
     *
     * @param transaction        提交事务服务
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
        return submit(request, true);
    }

    /**
     * 提交工作流申请，并按发起来源决定是否投递业务服务回调。
     *
     * @param request                   提交请求
     * @param callbackToBusinessService 是否回调业务服务
     * @return 提交最终结果
     */
    public SubmissionResult submit(WorkflowSubmitRequest request, boolean callbackToBusinessService) {
        try {
            return transaction.execute(request, callbackToBusinessService);
        } catch (DuplicateRequestIdException exception) {
            WorkflowApplication application = applicationService.getByRequestId(request.requestId());
            if (application == null || application.getProcessInstanceId() == null) {
                throw new ServiceException("重复请求对应的工作流结果不存在");
            }
            return new SubmissionResult(String.valueOf(application.getId()), application.getProcessInstanceId(),
                    WorkflowApplicationStatus.valueOf(application.getStatus()), true);
        }
    }

}
