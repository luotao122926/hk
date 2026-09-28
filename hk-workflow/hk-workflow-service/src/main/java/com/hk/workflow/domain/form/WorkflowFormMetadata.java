package com.hk.workflow.domain.form;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * 工作流表单协议的稳定元数据。
 *
 * @author hk
 * @date 2026-09-23 16:02:13
 */
public final class WorkflowFormMetadata {

    /**
     * 表单支持的数据类型。
     */
    static final Set<String> DATA_TYPES = Set.of(
            "STRING", "NUMBER", "ENUM", "ARRAY", "API", "BOOLEAN", "DATE", "DATA_INTERVAL", "DATETIME");

    /**
     * 不同数据类型允许使用的组件。
     */
    static final Map<String, Set<String>> COMPONENTS = Map.of(
            "STRING", Set.of("input", "text", "textarea", "description"),
            "NUMBER", Set.of("number", "currency"),
            "ENUM", Set.of("radio", "select"),
            "ARRAY", Set.of("radio", "checkbox", "select"),
            "API", Set.of("select", "user", "users", "department", "departments"),
            "BOOLEAN", Set.of("switch", "radio", "select"),
            "DATE", Set.of("date"),
            "DATA_INTERVAL", Set.of("date-range", "datetime-range"),
            "DATETIME", Set.of("datetime"));

    /**
     * 前端表单设计器使用的稳定字段能力清单。
     */
    private static final Map<String, List<String>> FIELD_CAPABILITIES = createFieldCapabilities();

    /**
     * API 参数支持的取值来源。
     */
    static final Set<String> PARAM_SOURCES = Set.of(
            "FIXED", "QUERY_FIELD", "FORM_FIELD", "CONTEXT", "ROUTE");

    /**
     * API 参数禁止覆盖的公共分页参数。
     */
    static final Set<String> RESERVED_PARAM_NAMES = Set.of("pageNum", "pageSize");

    /**
     * API 参数对象允许出现的属性。
     */
    static final Set<String> PARAM_FIELDS = Set.of("name", "source", "sourceField", "value", "required");

    /**
     * 页面上下文允许读取的字段。
     */
    static final Set<String> CONTEXT_FIELDS = Set.of("systemId", "menuId", "pageId");

    /**
     * 表单规则支持的类型。
     */
    static final Set<String> RULE_TYPES = Set.of("REQUIRED_WHEN", "VISIBLE_WHEN", "ASSERT");

    /**
     * 表单规则支持的比较操作符。
     */
    static final Set<String> CONDITION_OPERATORS = Set.of(
            "EQ", "NE", "GT", "GTE", "LT", "LTE", "IN", "NOT_IN", "EMPTY", "NOT_EMPTY", "AND", "OR");

    /**
     * 字段或参数编码格式。
     */
    static final Pattern FIELD_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z0-9_.]{0,127}$");

    /**
     * 最多允许配置的字段数量。
     */
    static final int MAX_FIELD_COUNT = 200;

    /**
     * 最多允许配置的规则数量。
     */
    static final int MAX_RULE_COUNT = 100;

    /**
     * 获取数据类型与可用组件的稳定映射。
     *
     * @return 按数据类型和组件编码排序的不可变能力映射
     */
    public static Map<String, List<String>> fieldCapabilities() {
        return FIELD_CAPABILITIES;
    }

    /**
     * 从后端协议约束生成前端字段能力清单。
     *
     * @return 不可变字段能力映射
     */
    private static Map<String, List<String>> createFieldCapabilities() {
        Map<String, List<String>> capabilities = new LinkedHashMap<>();
        new TreeSet<>(COMPONENTS.keySet()).forEach(dataType -> capabilities.put(
                dataType, List.copyOf(new TreeSet<>(COMPONENTS.get(dataType)))));
        return Collections.unmodifiableMap(capabilities);
    }

    /**
     * 禁止创建表单元数据实例。
     */
    private WorkflowFormMetadata() {
    }
}
