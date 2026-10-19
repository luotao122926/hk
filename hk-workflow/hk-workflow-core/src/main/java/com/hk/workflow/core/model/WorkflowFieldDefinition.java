package com.hk.workflow.core.model;

import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowDisplayType;
import com.hk.workflow.core.enums.WorkflowSourceType;

import java.util.List;

/**
 * 可跨服务传递的字段定义，不携带业务 Java 类。
 *
 * @param key              稳定字段编码
 * @param label            字段名称
 * @param dataType         基础数据类型
 * @param displayType      展示方式
 * @param sourceType       下拉来源
 * @param sourceKey        来源编码
 * @param multiple         是否多选
 * @param required         是否必填
 * @param conditionEnabled 是否允许条件引用
 * @param format           展示格式
 * @param orderNum         展示顺序
 * @param options          固定或枚举选项快照
 * @param children         子对象或子数据集的字段定义
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public record WorkflowFieldDefinition(String key, String label, WorkflowDataType dataType,
                                      WorkflowDisplayType displayType, WorkflowSourceType sourceType, String sourceKey,
                                      boolean multiple, boolean required, boolean conditionEnabled, String format,
                                      int orderNum,
                                      List<WorkflowFieldOption> options, List<WorkflowFieldDefinition> children) {

    /**
     * 补全集合和展示属性的默认值。
     */
    public WorkflowFieldDefinition {
        dataType = dataType == null ? WorkflowDataType.STRING : dataType;
        displayType = displayType == null ? WorkflowDisplayType.TEXT : displayType;
        sourceType = sourceType == null ? WorkflowSourceType.NONE : sourceType;
        format = format == null ? "" : format;
        sourceKey = sourceKey == null ? "" : sourceKey;
        options = options == null ? List.of() : List.copyOf(options);
        children = children == null ? List.of() : List.copyOf(children);
    }
}
