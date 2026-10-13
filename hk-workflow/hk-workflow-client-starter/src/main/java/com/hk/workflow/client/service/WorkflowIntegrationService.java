package com.hk.workflow.client.service;

import com.hk.workflow.api.constant.WorkflowApiPaths;
import com.hk.workflow.client.support.WorkflowDataCollector;
import com.hk.workflow.client.support.WorkflowDataDefinition;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.context.WorkflowCallbackContext;
import com.hk.workflow.core.enums.WorkflowCallbackResultType;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import com.hk.workflow.core.spi.WorkflowCallback;
import com.hk.common.core.exception.ServiceException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    private final WorkflowDataCollector collector;
    private final Map<String, Class<?>> dataTypes = new LinkedHashMap<>();

    /**
     * 创建业务服务工作流统一集成服务。
     *
     * @param registry 工作流扩展注册中心
     */
    public WorkflowIntegrationService(WorkflowExtensionRegistry registry, WorkflowDataCollector collector,
                                      List<WorkflowDataDefinition> definitions) {
        this.registry = registry;
        this.collector = collector;
        for (WorkflowDataDefinition definition : definitions) {
            String code = definition.businessType().toUpperCase(Locale.ROOT);
            if (dataTypes.putIfAbsent(code, definition.dataClass()) != null) {
                throw new IllegalArgumentException("工作流数据对象业务类型重复：" + code);
            }
        }
    }

    /**
     * 查询 SDK 注册对象的字段声明，供流程画布发布字段契约。
     *
     * @param businessType 业务类型
     * @return 字段定义
     */
    @GetMapping("/workflow/fields/{businessType}")
    public List<WorkflowFieldDefinition> fields(@PathVariable String businessType) {
        Class<?> type = dataTypes.get(businessType.toUpperCase(Locale.ROOT));
        if (type == null) {
            throw new ServiceException("该业务类型未注册工作流数据对象");
        }
        return collector.describe(type);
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
