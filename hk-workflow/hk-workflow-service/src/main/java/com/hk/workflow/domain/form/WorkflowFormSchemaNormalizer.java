package com.hk.workflow.domain.form;

import com.hk.workflow.config.WorkflowFormProperties;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.exception.ServiceException;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 工作流表单结构规范化与结构规则校验器。
 *
 * @author hk
 * @date 2026-09-23 16:02:13
 */
final class WorkflowFormSchemaNormalizer {

    private final CommonEnumFactory enumFactory;
    private final WorkflowFormProperties properties;

    /**
     * 创建表单结构规范化器。
     *
     * @param enumFactory 公共枚举工厂
     * @param properties  表单安全策略
     */
    WorkflowFormSchemaNormalizer(CommonEnumFactory enumFactory, WorkflowFormProperties properties) {
        this.enumFactory = enumFactory;
        this.properties = properties;
    }

    /**
     * 校验并规范化表单结构。
     *
     * @param schemaJson 表单结构 JSON
     * @return 规范化后的表单结构 JSON
     */
    String normalize(String schemaJson) {
        JSONObject schema = parseObject(schemaJson, "表单结构");
        JSONArray fields = schema.getJSONArray("fields");
        if (fields == null) {
            throw new ServiceException("表单结构必须包含 fields 数组");
        }
        if (fields.isEmpty() || fields.size() > WorkflowFormMetadata.MAX_FIELD_COUNT) {
            throw new ServiceException("表单字段数量必须在1到" + WorkflowFormMetadata.MAX_FIELD_COUNT + "之间");
        }
        Set<String> keys = new HashSet<>();
        for (int index = 0; index < fields.size(); index++) {
            normalizeField(fields.getJSONObject(index), index, keys);
        }
        JSONArray rules = schema.getJSONArray("rules");
        if (rules == null) {
            rules = new JSONArray();
            schema.put("rules", rules);
        }
        validateRules(rules, keys);
        schema.put("schemaVersion", schema.getString("schemaVersion") == null
                ? "1.0" : schema.getString("schemaVersion").trim());
        return schema.toJSONString();
    }

    /**
     * 规范化单个字段定义。
     *
     * @param field 字段定义
     * @param index 字段序号
     * @param keys  已使用字段编码
     */
    private void normalizeField(JSONObject field, int index, Set<String> keys) {
        if (field == null) {
            throw new ServiceException("第" + (index + 1) + "个字段必须为 JSON 对象");
        }
        String key = requiredText(field, "key", "第" + (index + 1) + "个字段缺少稳定 key");
        if (!WorkflowFormMetadata.FIELD_PATTERN.matcher(key).matches() || !keys.add(key)) {
            throw new ServiceException("表单字段 key 非法或重复: " + key);
        }
        field.put("key", key);
        field.put("label", requiredText(field, "label", "表单字段缺少 label: " + key));
        String dataType = requiredText(field, "dataType", "表单字段缺少 dataType: " + key)
                .toUpperCase(Locale.ROOT);
        if (!WorkflowFormMetadata.DATA_TYPES.contains(dataType)) {
            throw new ServiceException("不支持的表单字段 dataType: " + dataType);
        }
        field.put("dataType", dataType);
        String component = requiredText(field, "component", "表单字段缺少 component: " + key)
                .toLowerCase(Locale.ROOT);
        if (!WorkflowFormMetadata.COMPONENTS.get(dataType).contains(component)) {
            throw new ServiceException(dataType + " 字段不支持组件 " + component + ": " + key);
        }
        field.put("component", component);
        field.put("required", Boolean.TRUE.equals(field.getBoolean("required")));
        field.put("orderNum", field.getInteger("orderNum") == null ? (index + 1) * 10 : field.getInteger("orderNum"));
        normalizeDataSource(field, dataType, key);
        validateFieldProps(field, dataType, key);
    }

    /**
     * 规范化字段数据源。
     *
     * @param field    字段定义
     * @param dataType 数据类型
     * @param key      字段编码
     */
    private void normalizeDataSource(JSONObject field, String dataType, String key) {
        if ("ENUM".equals(dataType)) {
            String dataSource = requiredText(field, "dataSource", "ENUM 字段必须配置数据源: " + key);
            if (!enumFactory.getEnumTypes().contains(dataSource)
                    && !properties.getAllowedEnumTypes().contains(dataSource)) {
                throw new ServiceException("枚举数据源不存在: " + dataSource);
            }
            field.put("dataSource", dataSource);
            field.put("dataSourceParams", null);
            return;
        }
        if ("ARRAY".equals(dataType)) {
            field.put("dataSource", normalizeArrayDataSource(field.getString("dataSource"), key));
            field.put("dataSourceParams", null);
            return;
        }
        if ("API".equals(dataType)) {
            String dataSource = requiredText(field, "dataSource", "API 字段必须配置数据源: " + key);
            validateApiPath(dataSource, key);
            field.put("dataSource", dataSource);
            field.put("dataSourceParams", normalizeApiParams(field.get("dataSourceParams"), key));
            return;
        }
        field.put("dataSource", null);
        field.put("dataSourceParams", null);
    }

    /**
     * 校验 API 数据源路径。
     *
     * @param path API 网关相对路径
     * @param key  字段编码
     */
    private void validateApiPath(String path, String key) {
        if (!path.startsWith("/") || path.startsWith("//") || path.contains("://") || path.contains("..")
                || path.contains("\\") || path.contains("?") || path.contains("#")) {
            throw new ServiceException("API 数据源必须是安全的网关相对路径: " + key);
        }
        boolean exact = properties.getAllowedApiPaths().stream().map(String::trim).anyMatch(path::equals);
        boolean prefix = properties.getAllowedApiPrefixes().stream().map(String::trim)
                .filter(value -> value.startsWith("/") && value.endsWith("/"))
                .anyMatch(path::startsWith);
        if (!exact && !prefix) {
            throw new ServiceException("API 数据源路径未加入工作流允许列表: " + path);
        }
    }

    /**
     * 规范化 API 数据源参数。
     *
     * @param source 参数配置
     * @param key    字段编码
     * @return 规范化后的参数数组
     */
    private JSONArray normalizeApiParams(Object source, String key) {
        if (source == null) {
            return new JSONArray();
        }
        JSONArray params;
        try {
            params = source instanceof String text ? JSON.parseArray(text) : JSON.parseArray(JSON.toJSONString(source));
        } catch (RuntimeException exception) {
            throw new ServiceException("API 数据源参数必须为 JSON 数组: " + key);
        }
        if (params.size() > 20) {
            throw new ServiceException("API 数据源参数最多允许配置20项: " + key);
        }
        Set<String> names = new HashSet<>();
        for (int index = 0; index < params.size(); index++) {
            JSONObject param = params.getJSONObject(index);
            if (param == null) {
                throw new ServiceException("API 数据源参数必须为 JSON 对象: " + key);
            }
            for (String field : param.keySet()) {
                if (!WorkflowFormMetadata.PARAM_FIELDS.contains(field)) {
                    throw new ServiceException("API 参数包含未知属性: " + field);
                }
            }
            String name = requiredText(param, "name", "API 参数名称不能为空: " + key);
            if (!WorkflowFormMetadata.FIELD_PATTERN.matcher(name).matches()
                    || WorkflowFormMetadata.RESERVED_PARAM_NAMES.contains(name) || !names.add(name)) {
                throw new ServiceException("API 参数名称非法、重复或为保留参数: " + name);
            }
            String sourceType = requiredText(param, "source", "API 参数来源不能为空: " + key)
                    .toUpperCase(Locale.ROOT);
            if (!WorkflowFormMetadata.PARAM_SOURCES.contains(sourceType)) {
                throw new ServiceException("API 参数来源不受支持: " + sourceType);
            }
            param.put("name", name);
            param.put("source", sourceType);
            param.put("required", Boolean.TRUE.equals(param.getBoolean("required")));
            if ("FIXED".equals(sourceType)) {
                Object value = param.get("value");
                if (value == null || value instanceof JSONObject || value instanceof JSONArray) {
                    throw new ServiceException("固定 API 参数必须配置基础类型值: " + name);
                }
                param.remove("sourceField");
            } else {
                String sourceField = requiredText(param, "sourceField", "API 参数来源字段不能为空: " + name);
                if (!WorkflowFormMetadata.FIELD_PATTERN.matcher(sourceField).matches()) {
                    throw new ServiceException("API 参数来源字段格式不正确: " + sourceField);
                }
                if ("CONTEXT".equals(sourceType) && !WorkflowFormMetadata.CONTEXT_FIELDS.contains(sourceField)) {
                    throw new ServiceException("API 上下文参数仅支持 systemId、menuId、pageId");
                }
                param.put("sourceField", sourceField);
                param.remove("value");
            }
        }
        return params;
    }

    /**
     * 规范化静态选项数据源。
     *
     * @param source 静态选项 JSON
     * @param key    字段编码
     * @return 规范化后的静态选项 JSON
     */
    private String normalizeArrayDataSource(String source, String key) {
        if (source == null || source.isBlank()) {
            throw new ServiceException("ARRAY 字段必须配置数据源: " + key);
        }
        JSONArray options;
        try {
            options = JSON.parseArray(source);
        } catch (RuntimeException exception) {
            throw new ServiceException("ARRAY 数据源不是有效 JSON: " + key);
        }
        if (options.isEmpty() || options.size() > 100) {
            throw new ServiceException("ARRAY 数据源必须包含1到100个选项: " + key);
        }
        Set<String> values = new HashSet<>();
        for (int index = 0; index < options.size(); index++) {
            JSONObject option = options.getJSONObject(index);
            if (option == null) {
                throw new ServiceException("ARRAY 选项必须为 JSON 对象: " + key);
            }
            String label = requiredText(option, "label", "ARRAY 选项显示文本不能为空: " + key);
            Object value = option.get("value");
            if (!(value instanceof String) && !(value instanceof Number)) {
                throw new ServiceException("ARRAY 选项值仅支持字符串或数字: " + key);
            }
            if (value instanceof String text && text.isBlank()) {
                throw new ServiceException("ARRAY 选项值不能为空: " + key);
            }
            String valueKey = value.getClass().getSimpleName() + ":" + value;
            if (!values.add(valueKey)) {
                throw new ServiceException("ARRAY 选项值不能重复: " + value);
            }
            option.clear();
            option.put("label", label);
            option.put("value", value instanceof String text ? text.trim() : value);
        }
        return options.toJSONString();
    }

    /**
     * 校验字段属性配置。
     *
     * @param field    字段定义
     * @param dataType 数据类型
     * @param key      字段编码
     */
    private void validateFieldProps(JSONObject field, String dataType, String key) {
        JSONObject props = field.getJSONObject("props");
        if (props == null) {
            field.put("props", new JSONObject());
            return;
        }
        if ("STRING".equals(dataType)) {
            Integer minLength = props.getInteger("minLength");
            Integer maxLength = props.getInteger("maxLength");
            if (minLength != null && minLength < 0 || maxLength != null && maxLength < 1
                    || minLength != null && maxLength != null && minLength > maxLength) {
                throw new ServiceException("字符串长度配置不合法: " + key);
            }
        }
        if ("NUMBER".equals(dataType)) {
            Integer scale = props.getInteger("scale");
            if (scale != null && (scale < 0 || scale > 10)) {
                throw new ServiceException("数字小数位必须在0到10之间: " + key);
            }
        }
    }

    /**
     * 校验受控规则集合。
     *
     * @param rules 表单规则
     * @param keys  表单字段编码
     */
    private void validateRules(JSONArray rules, Set<String> keys) {
        if (rules.size() > WorkflowFormMetadata.MAX_RULE_COUNT) {
            throw new ServiceException("表单规则最多允许配置" + WorkflowFormMetadata.MAX_RULE_COUNT + "项");
        }
        Set<String> codes = new HashSet<>();
        for (int index = 0; index < rules.size(); index++) {
            JSONObject rule = rules.getJSONObject(index);
            if (rule == null) {
                throw new ServiceException("表单规则必须为 JSON 对象");
            }
            String code = requiredText(rule, "code", "表单规则缺少稳定 code");
            if (!WorkflowFormMetadata.FIELD_PATTERN.matcher(code).matches() || !codes.add(code)) {
                throw new ServiceException("表单规则 code 非法或重复: " + code);
            }
            String type = requiredText(rule, "type", "表单规则缺少 type: " + code).toUpperCase(Locale.ROOT);
            if (!WorkflowFormMetadata.RULE_TYPES.contains(type)) {
                throw new ServiceException("表单规则类型不受支持: " + type);
            }
            rule.put("code", code);
            rule.put("type", type);
            if (!"ASSERT".equals(type)) {
                String targetField = requiredText(rule, "targetField", "表单规则缺少目标字段: " + code);
                requireKnownField(targetField, keys, "表单规则引用未知目标字段: ");
                rule.put("targetField", targetField);
            }
            validateCondition(rule.getJSONObject("condition"), keys, 1, code);
        }
    }

    /**
     * 递归校验受控条件节点。
     *
     * @param condition 条件节点
     * @param keys      表单字段编码
     * @param depth     当前深度
     * @param ruleCode  规则编码
     */
    private void validateCondition(JSONObject condition, Set<String> keys, int depth, String ruleCode) {
        if (condition == null || depth > 5) {
            throw new ServiceException("表单规则条件缺失或嵌套超过5层: " + ruleCode);
        }
        String operator = requiredText(condition, "operator", "表单规则条件缺少 operator: " + ruleCode)
                .toUpperCase(Locale.ROOT);
        if (!WorkflowFormMetadata.CONDITION_OPERATORS.contains(operator)) {
            throw new ServiceException("表单规则条件操作符不受支持: " + operator);
        }
        condition.put("operator", operator);
        if (Set.of("AND", "OR").contains(operator)) {
            JSONArray children = condition.getJSONArray("conditions");
            if (children == null || children.isEmpty() || children.size() > 10) {
                throw new ServiceException(operator + " 条件必须包含1到10个子条件: " + ruleCode);
            }
            for (int index = 0; index < children.size(); index++) {
                validateCondition(children.getJSONObject(index), keys, depth + 1, ruleCode);
            }
            return;
        }
        String field = requiredText(condition, "field", "表单规则条件缺少字段: " + ruleCode);
        requireKnownField(field, keys, "表单规则引用未知字段: ");
        condition.put("field", field);
        String compareField = condition.getString("compareField");
        if (compareField != null && !compareField.isBlank()) {
            requireKnownField(compareField.trim(), keys, "表单规则引用未知比较字段: ");
            condition.put("compareField", compareField.trim());
        } else if (!Set.of("EMPTY", "NOT_EMPTY").contains(operator) && !condition.containsKey("value")) {
            throw new ServiceException("表单规则比较条件缺少 value 或 compareField: " + ruleCode);
        }
    }

    /**
     * 解析 JSON 对象。
     *
     * @param json  JSON 文本
     * @param label 数据名称
     * @return JSON 对象
     */
    private static JSONObject parseObject(String json, String label) {
        if (json == null || json.isBlank()) {
            throw new ServiceException(label + "不能为空");
        }
        try {
            JSONObject object = JSON.parseObject(json);
            if (object == null) {
                throw new ServiceException(label + "不是有效 JSON 对象");
            }
            return object;
        } catch (RuntimeException exception) {
            throw new ServiceException(label + "不是有效 JSON 对象");
        }
    }

    /**
     * 读取必填文本。
     *
     * @param source  JSON 对象
     * @param key     属性名
     * @param message 异常消息
     * @return 去除首尾空白的文本
     */
    private static String requiredText(JSONObject source, String key, String message) {
        String value = source == null ? null : source.getString(key);
        if (value == null || value.isBlank()) {
            throw new ServiceException(message);
        }
        return value.trim();
    }

    /**
     * 校验字段编码已存在。
     *
     * @param field   字段编码
     * @param keys    全部字段编码
     * @param message 异常消息前缀
     */
    private static void requireKnownField(String field, Set<String> keys, String message) {
        if (!keys.contains(field)) {
            throw new ServiceException(message + field);
        }
    }
}
