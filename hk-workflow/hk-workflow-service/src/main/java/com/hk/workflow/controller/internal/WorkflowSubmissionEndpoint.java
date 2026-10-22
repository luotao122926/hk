package com.hk.workflow.controller.internal;

import com.hk.workflow.api.constant.WorkflowApiPaths;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.service.submission.WorkflowSubmissionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 中心工作流提交内部端点。
 *
 * @author hk
 * @date 2026-09-24 17:30:17
 */
@RestController
public class WorkflowSubmissionEndpoint {

    private final WorkflowSubmissionService submissionService;

    /**
     * 创建中心工作流提交内部端点。
     *
     * @param submissionService 工作流提交服务
     */
    public WorkflowSubmissionEndpoint(WorkflowSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    /**
     * 接收业务服务通过 Feign 发起的工作流提交。
     *
     * @param request 工作流提交请求
     * @return 提交最终结果
     */
    @PostMapping(WorkflowApiPaths.SUBMIT)
    public SubmissionResult submit(@RequestBody WorkflowSubmitRequest request) {
        return submissionService.submit(request);
    }
}
