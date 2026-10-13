package com.hk.workflow.core.model;

import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.context.WorkflowValidationContext;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;

/**
 * 发往中心工作流服务的提交请求。
 *
 * @param businessType      工作流业务类型
 * @param businessId        全局业务标识
 * @param title             申请标题
 * @param dataJson          业务对象序列化数据
 * @param displayData       下拉字段展示值快照
 * @param starterSelections 发起人选人结果
 * @param requestId         请求幂等标识
 * @param applicantId       发起人标识
 * @param applicantName     发起人名称
 * @param applicantDeptId   发起人部门标识
 * @param traceId           链路追踪标识
 * @param fields            SDK 根据对象注解生成的字段契约
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public record WorkflowSubmitRequest(
        String businessType,
        String businessId,
        String title,
        String dataJson,
        Map<String, Object> displayData,
        Map<String, List<String>> starterSelections,
        String requestId,
        String applicantId,
        String applicantName,
        String applicantDeptId,
        String traceId,
        List<WorkflowFieldDefinition> fields) {

    /**
     * 发布请求集合。
     */
    public WorkflowSubmitRequest {
        displayData = immutableMap(displayData);
        starterSelections = copySelections(starterSelections);
        fields = fields == null ? List.of() : List.copyOf(fields);
    }

    /**
     * 从已校验上下文构造远程请求。
     *
     * @param context 校验上下文
     * @return 远程提交请求
     */
    public static WorkflowSubmitRequest from(WorkflowValidationContext context) {
        WorkflowOperator operator = context.operator();
        return new WorkflowSubmitRequest(
                context.businessType(), context.businessId(), context.title(),
                context.dataJson(), context.displayData(),
                context.starterSelections(), context.requestId(), operator.userId(), operator.userName(),
                operator.departmentId(), operator.traceId(), context.fields());
    }

    /**
     * 发布发起人选人结果。
     *
     * @param source 原始选人结果
     * @return 不可变选人结果
     */
    private static Map<String, List<String>> copySelections(Map<String, List<String>> source) {
        if (CollectionUtils.isEmpty(source)) {
            return Map.of();
        }
        LinkedHashMap<String, List<String>> result = new LinkedHashMap<>();
        source.forEach((key, value) -> result.put(key, value == null ? List.of() : List.copyOf(value)));
        return Map.copyOf(result);
    }

    /**
     * 发布表单数据，同时保留用于清空字段的 null 值。
     *
     * @param source 原始表单数据
     * @return 不可变表单数据
     */
    private static Map<String, Object> immutableMap(Map<String, Object> source) {
        return source == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(source));
    }
}
