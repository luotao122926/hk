package com.hk.workflow.api;

import com.hk.workflow.api.constant.WorkflowApiPaths;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 工作流服务间统一 HTTP 契约，包含流程提交和业务回调能力。
 *
 * @author hk
 * @date 2026-09-28 09:45:57
 */
public interface WorkflowApi {

    /**
     * 向中心工作流服务提交业务申请。
     *
     * @param request 工作流提交请求
     * @return 提交最终结果
     */
    @PostMapping(WorkflowApiPaths.SUBMIT)
    SubmissionResult submit(@RequestBody WorkflowSubmitRequest request);

    /**
     * 向业务服务投递工作流回调事件。
     *
     * @param event 工作流事件
     * @return 业务回调处理结果
     */
    @PostMapping(WorkflowApiPaths.CALLBACK)
    WorkflowCallbackResult handleCallback(@RequestBody WorkflowEvent event);
}
