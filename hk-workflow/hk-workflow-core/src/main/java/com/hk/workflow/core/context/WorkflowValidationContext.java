package com.hk.workflow.core.context;

import org.springframework.util.CollectionUtils;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import java.util.Collections;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;

/**
 * 工作流提交校验上下文。
 *
 * @param businessType      业务类型
 * @param businessId        全局业务标识
 * @param title             申请标题
 * @param dataJson          业务对象序列化数据
 * @param displayData       业务侧预解析的展示值快照
 * @param starterSelections 发起人选人结果
 * @param requestId         请求幂等标识
 * @param operator          操作人
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public record WorkflowValidationContext(
        String businessType,
        String businessId,
        String title,
        String dataJson,
        Map<String, Object> formData,
        Map<String, Object> displayData,
        Map<String, List<String>> starterSelections,
        String requestId,
        WorkflowOperator operator,
        List<WorkflowFieldDefinition> fields) {

    /**
     * 冻结上下文中的集合数据。
     */
    public WorkflowValidationContext {
        formData = dataJson == null ? Map.of() : JSON.parseObject(dataJson, new TypeReference<>() {});
        displayData = displayData == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(displayData));
        starterSelections = copySelections(starterSelections);
        fields = fields == null ? List.of() : List.copyOf(fields);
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
