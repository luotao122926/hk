package com.hk.workflow.remote;

import com.hk.workflow.constant.WorkflowRuntimeConstants;

import com.hk.workflow.api.WorkflowApi;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.domain.port.WorkflowCallbackInvoker;
import org.springframework.cloud.openfeign.FeignClientBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 基于动态 Feign 客户端的业务工作流回调调用器。
 *
 * @author hk
 * @date 2026-10-13 15:18:19
 */
@Component
public class FeignWorkflowCallbackInvoker implements WorkflowCallbackInvoker {

    private final ApplicationContext applicationContext;
    private final ConcurrentMap<String, WorkflowApi> clients = new ConcurrentHashMap<>();

    /**
     * 创建业务工作流回调调用器。
     *
     * @param applicationContext Spring 应用上下文
     */
    public FeignWorkflowCallbackInvoker(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 向指定业务服务投递工作流回调事件。
     *
     * @param targetService 目标服务
     * @param event         工作流事件
     * @return 业务回调处理结果
     */
    @Override
    public WorkflowCallbackResult handleCallback(String targetService, WorkflowEvent event) {
        if (targetService == null || !targetService.matches(WorkflowRuntimeConstants.SERVICE_NAME_PATTERN)) {
            throw new IllegalArgumentException("回调服务名不是稳定编码");
        }
        return clients.computeIfAbsent(targetService, this::createClient).handleCallback(event);
    }

    /**
     * 创建指定业务服务的工作流回调客户端。
     *
     * @param serviceName 稳定服务名
     * @return 工作流回调客户端
     */
    private WorkflowApi createClient(String serviceName) {
        return new FeignClientBuilder(applicationContext)
                .forType(WorkflowApi.class, serviceName)
                .contextId(WorkflowRuntimeConstants.CALLBACK_CONTEXT_ID_PREFIX + serviceName)
                .build();
    }
}
