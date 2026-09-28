package com.hk.workflow.client.service;

import com.hk.workflow.api.constant.WorkflowApiPaths;
import com.hk.workflow.core.context.WorkflowCallbackContext;
import com.hk.workflow.core.enums.WorkflowCallbackResultType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import com.hk.workflow.core.spi.WorkflowCallback;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 业务服务工作流回调入口，负责接收中心工作流事件并分发本地业务回调。
 *
 * @author hk
 * @date 2026-09-28 09:45:57
 */
@RestController
public class WorkflowIntegrationService {

    private final WorkflowExtensionRegistry registry;

    /**
     * 创建业务服务工作流统一集成服务。
     *
     * @param registry 工作流扩展注册中心
     */
    public WorkflowIntegrationService(WorkflowExtensionRegistry registry) {
        this.registry = registry;
    }

    /**
     * 接收中心工作流服务投递的事件并执行本地注册回调。
     *
     * @param event 工作流事件
     * @return 业务回调处理结果
     */
    @PostMapping(WorkflowApiPaths.CALLBACK)
    public WorkflowCallbackResult handleCallback(@RequestBody WorkflowEvent event) {
        if (event == null || event.eventType() == null || event.businessType() == null) {
            return WorkflowCallbackResult.nonRetryableFailure("工作流事件不完整");
        }
        WorkflowCallbackContext context = new WorkflowCallbackContext(event);
        for (WorkflowCallback callback : registry.callbacks(event.businessType(), event.eventType())) {
            try {
                WorkflowCallbackResult result = callback.handle(context);
                if (result == null) {
                    return WorkflowCallbackResult.retryableFailure("工作流回调未返回结果");
                }
                if (result.type() != WorkflowCallbackResultType.SUCCESS) {
                    return result;
                }
            } catch (RuntimeException exception) {
                return WorkflowCallbackResult.retryableFailure(exception.getMessage());
            }
        }
        return WorkflowCallbackResult.success();
    }
}
