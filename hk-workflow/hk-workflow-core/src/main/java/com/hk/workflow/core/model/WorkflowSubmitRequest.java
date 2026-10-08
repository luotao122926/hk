package com.hk.workflow.core.model;

import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.context.WorkflowValidationContext;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 发往中心工作流服务的提交请求。
 *
 * @param processVersionId  已发布流程版本标识
 * @param businessId        全局业务标识
 * @param title             申请标题
 * @param formData          表单数据
 * @param displayData       表单展示值快照
 * @param starterSelections 发起人选人结果
 * @param requestId         请求幂等标识
 * @param applicantId       发起人标识
 * @param applicantName     发起人名称
 * @param applicantDeptId   发起人部门标识
 * @param traceId           链路追踪标识
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public record WorkflowSubmitRequest(
        Long processVersionId,
        String businessId,
        String title,
        Map<String, Object> formData,
        Map<String, Object> displayData,
        Map<String, List<String>> starterSelections,
        String requestId,
        String applicantId,
        String applicantName,
        String applicantDeptId,
        String traceId) {

    /**
     * 冻结请求集合。
     */
    public WorkflowSubmitRequest {
        formData = formData == null ? Map.of() : Map.copyOf(formData);
        displayData = displayData == null ? Map.of() : Map.copyOf(displayData);
        starterSelections = copySelections(starterSelections);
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
                context.processVersionId(), context.businessId(), context.title(),
                context.formData(), context.displayData(),
                context.starterSelections(), context.requestId(), operator.userId(), operator.userName(),
                operator.departmentId(), operator.traceId());
    }

    /**
     * 冻结发起人选人结果。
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
}
