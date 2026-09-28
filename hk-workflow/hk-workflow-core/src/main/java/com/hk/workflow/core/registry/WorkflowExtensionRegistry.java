package com.hk.workflow.core.registry;

import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.spi.WorkflowCallback;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 构建后不可变的业务工作流扩展注册中心。
 *
 * @author hk
 * @date 2026-09-24 10:39:25
 */
public final class WorkflowExtensionRegistry {

    /**
     * 通用业务类型。
     */
    public static final String COMMON_BUSINESS_TYPE = "*";

    private final Map<String, List<NamedHandler<WorkflowSubmissionValidator>>> submissionValidators;
    private final Map<WorkflowCallbackKey, List<NamedHandler<WorkflowCallback>>> callbacks;

    WorkflowExtensionRegistry(
            Map<String, List<NamedHandler<WorkflowSubmissionValidator>>> submissionValidators,
            Map<WorkflowCallbackKey, List<NamedHandler<WorkflowCallback>>> callbacks) {
        this.submissionValidators = submissionValidators;
        this.callbacks = callbacks;
    }

    /**
     * 查询通用与指定业务的提交校验器。
     *
     * @param businessType 业务类型
     * @return 稳定排序的校验器列表
     */
    public List<WorkflowSubmissionValidator> submissionValidators(String businessType) {
        return merge(submissionValidators, WorkflowExtensionRegistryFactory.normalizeLookupBusinessType(businessType));
    }

    /**
     * 查询通用与指定业务的事件回调。
     *
     * @param businessType 业务类型
     * @param eventType    事件类型
     * @return 稳定排序的回调列表
     */
    public List<WorkflowCallback> callbacks(String businessType, WorkflowEventType eventType) {
        String normalized = WorkflowExtensionRegistryFactory.normalizeLookupBusinessType(businessType);
        List<NamedHandler<WorkflowCallback>> common = callbacks.getOrDefault(
                new WorkflowCallbackKey(COMMON_BUSINESS_TYPE, eventType), List.of());
        List<NamedHandler<WorkflowCallback>> business = callbacks.getOrDefault(
                new WorkflowCallbackKey(normalized, eventType), List.of());
        return mergeNamed(common, business);
    }

    private static <T> List<T> merge(Map<String, List<NamedHandler<T>>> source, String businessType) {
        return mergeNamed(source.getOrDefault(COMMON_BUSINESS_TYPE, List.of()),
                source.getOrDefault(businessType, List.of()));
    }

    private static <T> List<T> mergeNamed(List<NamedHandler<T>> common, List<NamedHandler<T>> business) {
        if (common.isEmpty() && business.isEmpty()) {
            return List.of();
        }
        List<NamedHandler<T>> merged = new ArrayList<>(common.size() + business.size());
        merged.addAll(common);
        merged.addAll(business);
        merged.sort(Comparator.comparingInt((NamedHandler<T> value) -> value.order())
                .thenComparing(NamedHandler::beanName));
        return merged.stream().map(NamedHandler::handler).toList();
    }

    /**
     * 带 Bean 名和顺序的内部注册项。
     *
     * @param beanName Bean 名称
     * @param order    执行顺序
     * @param handler  处理器
     * @param <T>      处理器类型
     * @author hk
     */
    record NamedHandler<T>(String beanName, int order, T handler) {
    }
}
