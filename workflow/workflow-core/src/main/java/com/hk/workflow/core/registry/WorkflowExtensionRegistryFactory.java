package com.hk.workflow.core.registry;

import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.spi.WorkflowCallback;
import com.hk.workflow.core.spi.WorkflowExtensionHandler;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;

import java.util.*;

/**
 * 业务工作流扩展注册中心工厂。
 *
 * @author hk
 * @date 2026-09-24 10:39:25
 */
public final class WorkflowExtensionRegistryFactory {

    private static final String BUSINESS_TYPE_PATTERN = "[A-Z][A-Z0-9_]{0,63}";

    private WorkflowExtensionRegistryFactory() {
    }

    /**
     * 根据 Bean 名与处理器构建不可变注册中心。
     *
     * @param submissionBeans 提交校验器 Bean
     * @param callbackBeans   事件回调 Bean
     * @return 不可变注册中心
     */
    public static WorkflowExtensionRegistry create(
            Map<String, WorkflowSubmissionValidator> submissionBeans,
            Map<String, WorkflowCallback> callbackBeans) {
        Map<String, List<WorkflowExtensionRegistry.NamedHandler<WorkflowSubmissionValidator>>> submissions =
                registerByBusinessType(safeMap(submissionBeans));
        Map<WorkflowCallbackKey, List<WorkflowExtensionRegistry.NamedHandler<WorkflowCallback>>> callbacks =
                registerCallbacks(safeMap(callbackBeans));
        return new WorkflowExtensionRegistry(submissions, callbacks);
    }

    static String normalizeLookupBusinessType(String businessType) {
        if (businessType == null || businessType.isBlank()) {
            throw new IllegalArgumentException("businessType 不能为空");
        }
        String normalized = businessType.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches(BUSINESS_TYPE_PATTERN)) {
            throw new IllegalArgumentException("businessType 必须是大写稳定编码: " + businessType);
        }
        return normalized;
    }

    private static <T extends WorkflowExtensionHandler>
    Map<String, List<WorkflowExtensionRegistry.NamedHandler<T>>> registerByBusinessType(Map<String, T> beans) {
        Map<String, List<WorkflowExtensionRegistry.NamedHandler<T>>> result = new LinkedHashMap<>();
        beans.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            T handler = requireHandler(entry.getKey(), entry.getValue());
            validateOrder(entry.getKey(), handler.order());
            for (String businessType : normalizeBusinessTypes(entry.getKey(), handler.businessTypes())) {
                result.computeIfAbsent(businessType, ignored -> new ArrayList<>())
                        .add(new WorkflowExtensionRegistry.NamedHandler<>(entry.getKey(), handler.order(), handler));
            }
        });
        return immutableMapOfLists(result);
    }

    private static Map<WorkflowCallbackKey, List<WorkflowExtensionRegistry.NamedHandler<WorkflowCallback>>>
    registerCallbacks(Map<String, WorkflowCallback> beans) {
        Map<WorkflowCallbackKey, List<WorkflowExtensionRegistry.NamedHandler<WorkflowCallback>>> result =
                new LinkedHashMap<>();
        beans.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
            WorkflowCallback callback = requireHandler(entry.getKey(), entry.getValue());
            validateOrder(entry.getKey(), callback.order());
            Set<String> businessTypes = normalizeBusinessTypes(entry.getKey(), callback.businessTypes());
            Set<WorkflowEventType> eventTypes = callback.eventTypes();
            if (eventTypes == null || eventTypes.isEmpty() || eventTypes.stream().anyMatch(Objects::isNull)) {
                throw new IllegalArgumentException("回调 eventTypes 不能为空且不能包含空值: " + entry.getKey());
            }
            for (String businessType : businessTypes) {
                for (WorkflowEventType eventType : new LinkedHashSet<>(eventTypes)) {
                    WorkflowCallbackKey key = new WorkflowCallbackKey(businessType, eventType);
                    result.computeIfAbsent(key, ignored -> new ArrayList<>())
                            .add(new WorkflowExtensionRegistry.NamedHandler<>(entry.getKey(), callback.order(), callback));
                }
            }
        });
        return immutableMapOfLists(result);
    }

    private static Set<String> normalizeBusinessTypes(String beanName, Set<String> businessTypes) {
        if (businessTypes == null || businessTypes.isEmpty()) {
            throw new IllegalArgumentException("businessTypes 不能为空: " + beanName);
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String businessType : businessTypes) {
            if (businessType == null || businessType.isBlank()) {
                throw new IllegalArgumentException("businessTypes 不能包含空值: " + beanName);
            }
            String value = businessType.trim().toUpperCase(Locale.ROOT);
            if (!WorkflowExtensionRegistry.COMMON_BUSINESS_TYPE.equals(value)
                    && !value.matches(BUSINESS_TYPE_PATTERN)) {
                throw new IllegalArgumentException("businessType 不是稳定编码: " + value);
            }
            normalized.add(value);
        }
        if (normalized.contains(WorkflowExtensionRegistry.COMMON_BUSINESS_TYPE) && normalized.size() > 1) {
            throw new IllegalArgumentException("通用业务类型 * 不能与具体业务类型混用: " + beanName);
        }
        return Set.copyOf(normalized);
    }

    private static void validateOrder(String beanName, int order) {
        if (order < 0 || order > 999) {
            throw new IllegalArgumentException("处理器 order 必须处于 0-999: " + beanName);
        }
    }

    private static <T> T requireHandler(String beanName, T handler) {
        if (beanName == null || beanName.isBlank() || handler == null) {
            throw new IllegalArgumentException("Bean 名和处理器均不能为空");
        }
        return handler;
    }

    private static <K, T> Map<K, List<T>> immutableMapOfLists(Map<K, List<T>> source) {
        Map<K, List<T>> result = new LinkedHashMap<>();
        source.forEach((key, values) -> result.put(key, List.copyOf(values)));
        return Collections.unmodifiableMap(result);
    }

    private static <K, V> Map<K, V> safeMap(Map<K, V> source) {
        return source == null ? Map.of() : source;
    }
}
