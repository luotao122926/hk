package com.hk.workflow.client.service;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.api.WorkflowApi;
import com.hk.workflow.client.support.WorkflowContextFactory;
import com.hk.workflow.core.command.WorkflowSubmitCommand;
import com.hk.workflow.core.context.WorkflowValidationContext;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.model.WorkflowValidationError;
import com.hk.workflow.core.model.WorkflowValidationResult;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;

/**
 * 业务对象采集、本地校验和远程提交的统一入口。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public class WorkflowSubmissionClient {

    private final WorkflowContextFactory contextFactory;
    private final WorkflowExtensionRegistry registry;
    private final WorkflowApi workflowApi;

    /**
     * 创建提交客户端。
     *
     * @param contextFactory 数据采集上下文工厂
     * @param registry 业务校验注册中心
     * @param workflowApi 工作流远程接口
     */
    public WorkflowSubmissionClient(WorkflowContextFactory contextFactory,
                                    WorkflowExtensionRegistry registry, WorkflowApi workflowApi) {
        this.contextFactory = contextFactory;
        this.registry = registry;
        this.workflowApi = workflowApi;
    }

    /**
     * 采集并校验业务对象后提交，业务数据的保存由调用方事务负责。
     *
     * @param command 工作流提交命令
     * @return 工作流申请结果
     */
    public SubmissionResult submit(WorkflowSubmitCommand<?> command) {
        WorkflowValidationContext context = contextFactory.create(command);
        for (WorkflowSubmissionValidator validator : registry.submissionValidators(context.businessType())) {
            WorkflowValidationResult result = validator.validate(context);
            if (result == null || !result.valid()) {
                String message = result == null ? "业务工作流校验未返回结果"
                        : String.join("；", result.errors().stream().map(WorkflowValidationError::message).toList());
                throw new ServiceException(message);
            }
        }
        return workflowApi.submit(WorkflowSubmitRequest.from(context));
    }
}
