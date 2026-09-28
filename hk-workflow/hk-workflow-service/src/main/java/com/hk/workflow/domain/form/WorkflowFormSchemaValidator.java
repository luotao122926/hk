package com.hk.workflow.domain.form;

import com.hk.workflow.config.WorkflowFormProperties;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 版本化业务表单结构、规则和提交数据校验器。
 *
 * @author hk
 * @date 2026-09-21 20:30:00
 */
@Component
public class WorkflowFormSchemaValidator {

    private final CommonEnumFactory enumFactory;
    private final WorkflowFormSchemaNormalizer normalizer;

    /**
     * 创建表单校验器。
     *
     * @param enumFactory 公共枚举工厂
     * @param properties  表单安全策略
     */
    public WorkflowFormSchemaValidator(CommonEnumFactory enumFactory, WorkflowFormProperties properties) {
        this.enumFactory = enumFactory;
        this.normalizer = new WorkflowFormSchemaNormalizer(enumFactory, properties);
    }

    /**
     * 校验表单结构。
     *
     * @param schemaJson 表单结构 JSON
     * @throws ServiceException 表单结构不符合协议时抛出
     */
    public void validateSchema(String schemaJson) {
        normalizeSchema(schemaJson);
    }

    /**
     * 校验并规范化表单结构。
     *
     * @param schemaJson 表单结构 JSON
     * @return 规范化后的表单结构 JSON
     * @throws ServiceException 表单结构不符合协议时抛出
     */
    public String normalizeSchema(String schemaJson) {
        return normalizer.normalize(schemaJson);
    }

    /**
     * 根据冻结结构校验一次提交数据并生成展示快照。
     *
     * @param schemaJson           冻结表单结构
     * @param formData             原始表单数据
     * @param submittedDisplayData 调用方提供的展示值快照
     * @return 经过校验的展示值快照
     * @throws ServiceException 表单数据不符合冻结结构时抛出
     */
    public Map<String, Object> validateData(String schemaJson, Map<String, Object> formData,
                                            Map<String, Object> submittedDisplayData) {
        JSONObject schema = parseObject(normalizeSchema(schemaJson), "表单结构");
        JSONArray fields = schema.getJSONArray("fields");
        Map<String, Object> safeData = formData == null ? Map.of() : formData;
        Map<String, Object> safeDisplayData = submittedDisplayData == null ? Map.of() : submittedDisplayData;
        rejectUnknownRootFields(fields, safeData);
        Map<String, Object> displayData = new LinkedHashMap<>();
        for (int index = 0; index < fields.size(); index++) {
            JSONObject field = fields.getJSONObject(index);
            String key = field.getString("key");
            Object value = readPath(safeData, key);
            if (Boolean.TRUE.equals(field.getBoolean("required")) && isEmpty(value)) {
                throw new ServiceException("表单字段不能为空: " + key);
            }
            if (!isEmpty(value)) {
                validateFieldValue(field, value);
            }
            if (value != null) {
                Object submittedDisplay = readPath(safeDisplayData, key);
                putPath(displayData, key, formatDisplayValue(field, value, submittedDisplay));
            }
        }
        validateDataRules(schema.getJSONArray("rules"), safeData);
        return immutableMap(displayData);
    }

    /**
     * 根据冻结结构校验一次提交数据。
     *
     * @param schemaJson 冻结表单结构
     * @param formData   原始表单数据
     * @return 服务端生成的展示值快照
     * @throws ServiceException 表单数据不符合冻结结构时抛出
     */
    public Map<String, Object> validateData(String schemaJson, Map<String, Object> formData) {
        return validateData(schemaJson, formData, Map.of());
    }

    /**
     * 校验提交数据中的受控规则。
     *
     * @param rules 表单规则
     * @param data  表单数据
     */
    private void validateDataRules(JSONArray rules, Map<String, Object> data) {
        if (rules == null) {
            return;
        }
        for (int index = 0; index < rules.size(); index++) {
            JSONObject rule = rules.getJSONObject(index);
            boolean matched = evaluateCondition(rule.getJSONObject("condition"), data);
            String type = rule.getString("type");
            if ("REQUIRED_WHEN".equals(type) && matched && isEmpty(readPath(data, rule.getString("targetField")))) {
                throw new ServiceException(message(rule, "表单字段不能为空: " + rule.getString("targetField")));
            }
            if ("ASSERT".equals(type) && !matched) {
                throw new ServiceException(message(rule, "表单数据不符合规则: " + rule.getString("code")));
            }
        }
    }

    /**
     * 计算一个受控条件。
     *
     * @param condition 条件节点
     * @param data      表单数据
     * @return 条件是否成立
     */
    private boolean evaluateCondition(JSONObject condition, Map<String, Object> data) {
        String operator = condition.getString("operator");
        if ("AND".equals(operator) || "OR".equals(operator)) {
            JSONArray children = condition.getJSONArray("conditions");
            boolean result = "AND".equals(operator);
            for (int index = 0; index < children.size(); index++) {
                boolean child = evaluateCondition(children.getJSONObject(index), data);
                result = "AND".equals(operator) ? result && child : result || child;
            }
            return result;
        }
        Object left = readPath(data, condition.getString("field"));
        Object right = condition.getString("compareField") == null
                ? condition.get("value") : readPath(data, condition.getString("compareField"));
        return switch (operator) {
            case "EMPTY" -> isEmpty(left);
            case "NOT_EMPTY" -> !isEmpty(left);
            case "EQ" -> compare(left, right) == 0;
            case "NE" -> compare(left, right) != 0;
            case "GT" -> compare(left, right) > 0;
            case "GTE" -> compare(left, right) >= 0;
            case "LT" -> compare(left, right) < 0;
            case "LTE" -> compare(left, right) <= 0;
            case "IN" -> right instanceof Collection<?> values && contains(values, left);
            case "NOT_IN" -> !(right instanceof Collection<?> values) || !contains(values, left);
            default -> false;
        };
    }

    /**
     * 校验字段提交值类型和固定约束。
     *
     * @param field 字段定义
     * @param value 提交值
     */
    private void validateFieldValue(JSONObject field, Object value) {
        String key = field.getString("key");
        String dataType = field.getString("dataType");
        switch (dataType) {
            case "STRING" -> validateString(field, value, key);
            case "NUMBER" -> validateNumber(field, value, key);
            case "BOOLEAN" -> require(value instanceof Boolean, "布尔字段必须提交 true 或 false: " + key);
            case "DATE" -> validateDate(value, key);
            case "DATETIME" -> validateDateTime(value, key);
            case "DATA_INTERVAL" -> validateInterval(value, key, field.getString("component"));
            case "ENUM" -> validateEnum(field, value, key);
            case "ARRAY" -> validateArraySelection(field, value, key);
            case "API" -> validateApiSelection(field, value, key);
            default -> throw new ServiceException("不支持的表单字段 dataType: " + dataType);
        }
    }

    /**
     * 校验字符串字段。
     *
     * @param field 字段定义
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateString(JSONObject field, Object value, String key) {
        require(value instanceof String, "字符串字段必须提交文本: " + key);
        String text = (String) value;
        JSONObject props = field.getJSONObject("props");
        Integer minLength = props.getInteger("minLength");
        Integer maxLength = props.getInteger("maxLength");
        require(minLength == null || text.length() >= minLength, "字符串字段长度不足: " + key);
        require(maxLength == null || text.length() <= maxLength, "字符串字段长度超限: " + key);
    }

    /**
     * 校验数字字段。
     *
     * @param field 字段定义
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateNumber(JSONObject field, Object value, String key) {
        require(value instanceof Number, "数字字段必须提交 JSON 数字: " + key);
        BigDecimal number = new BigDecimal(value.toString());
        JSONObject props = field.getJSONObject("props");
        BigDecimal min = props.getBigDecimal("min");
        BigDecimal max = props.getBigDecimal("max");
        Integer scale = props.getInteger("scale");
        require(min == null || number.compareTo(min) >= 0, "数字字段小于允许最小值: " + key);
        require(max == null || number.compareTo(max) <= 0, "数字字段大于允许最大值: " + key);
        require(scale == null || Math.max(number.scale(), 0) <= scale, "数字字段小数位超限: " + key);
    }

    /**
     * 校验日期字段。
     *
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateDate(Object value, String key) {
        require(value instanceof String, "日期字段必须提交 ISO 日期文本: " + key);
        try {
            LocalDate.parse((String) value);
        } catch (DateTimeParseException exception) {
            throw new ServiceException("日期字段格式必须为 yyyy-MM-dd: " + key);
        }
    }

    /**
     * 校验日期时间字段。
     *
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateDateTime(Object value, String key) {
        require(value instanceof String, "日期时间字段必须提交 ISO 日期时间文本: " + key);
        try {
            LocalDateTime.parse((String) value);
        } catch (DateTimeParseException first) {
            try {
                OffsetDateTime.parse((String) value);
            } catch (DateTimeParseException second) {
                throw new ServiceException("日期时间字段格式不正确: " + key);
            }
        }
    }

    /**
     * 校验时间区间字段。
     *
     * @param value     提交值
     * @param key       字段编码
     * @param component 字段组件
     */
    private void validateInterval(Object value, String key, String component) {
        require(value instanceof List<?> values && values.size() == 2, "时间区间必须提交两个边界值: " + key);
        List<?> values = (List<?>) value;
        if ("datetime-range".equals(component)) {
            validateDateTime(values.get(0), key);
            validateDateTime(values.get(1), key);
        } else {
            validateDate(values.get(0), key);
            validateDate(values.get(1), key);
        }
    }

    /**
     * 校验枚举字段。
     *
     * @param field 字段定义
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateEnum(JSONObject field, Object value, String key) {
        require(isScalar(value), "枚举字段必须提交单个字符串或数字: " + key);
        boolean matched = enumFactory.getByName(field.getString("dataSource")).stream()
                .anyMatch(item -> Objects.equals(item.getCode(), String.valueOf(value)));
        require(matched, "枚举字段提交了未知选项: " + key);
    }

    /**
     * 校验静态选项字段。
     *
     * @param field 字段定义
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateArraySelection(JSONObject field, Object value, String key) {
        List<Object> values = selectionValues(value, "checkbox".equals(field.getString("component")), key);
        JSONArray options = JSON.parseArray(field.getString("dataSource"));
        for (Object selected : values) {
            boolean matched = options.stream().map(item -> ((JSONObject) item).get("value"))
                    .anyMatch(option -> sameScalar(option, selected));
            require(matched, "静态选项字段提交了未知选项: " + key);
        }
    }

    /**
     * 校验 API 选项字段。
     *
     * @param field 字段定义
     * @param value 提交值
     * @param key   字段编码
     */
    private void validateApiSelection(JSONObject field, Object value, String key) {
        boolean multiple = Set.of("users", "departments").contains(field.getString("component"));
        selectionValues(value, multiple, key);
    }

    /**
     * 生成字段展示值。
     *
     * @param field            字段定义
     * @param value            原始值
     * @param submittedDisplay 调用方提供的展示值
     * @return 展示值
     */
    private Object formatDisplayValue(JSONObject field, Object value, Object submittedDisplay) {
        if (value == null) {
            return null;
        }
        String dataType = field.getString("dataType");
        if ("ENUM".equals(dataType)) {
            return enumFactory.getByName(field.getString("dataSource")).stream()
                    .filter(item -> Objects.equals(item.getCode(), String.valueOf(value)))
                    .findFirst().map(BaseCodeEnum::getValue).orElse(String.valueOf(value));
        }
        if ("ARRAY".equals(dataType)) {
            JSONArray options = JSON.parseArray(field.getString("dataSource"));
            List<Object> selected = value instanceof Collection<?> collection
                    ? new ArrayList<>(collection) : List.of(value);
            List<String> labels = selected.stream().map(item -> options.stream()
                            .map(option -> (JSONObject) option)
                            .filter(option -> sameScalar(option.get("value"), item)).findFirst()
                            .map(option -> option.getString("label")).orElse(String.valueOf(item)))
                    .toList();
            return value instanceof Collection<?> ? labels : labels.get(0);
        }
        if ("API".equals(dataType) && !isEmpty(submittedDisplay)) {
            return submittedDisplay;
        }
        if ("BOOLEAN".equals(dataType)) {
            return Boolean.TRUE.equals(value) ? "是" : "否";
        }
        if ("NUMBER".equals(dataType)) {
            JSONObject display = field.getJSONObject("display");
            String formatter = display == null ? null : display.getString("formatter");
            if ("currency".equals(formatter) || "currency".equals(field.getString("component"))) {
                return "￥" + new DecimalFormat("#,##0.00").format(new BigDecimal(value.toString()));
            }
        }
        return value;
    }

    /**
     * 拒绝提交 Schema 之外的根属性。
     *
     * @param fields 表单字段
     * @param data   表单数据
     */
    private void rejectUnknownRootFields(JSONArray fields, Map<String, Object> data) {
        Set<String> roots = new HashSet<>();
        for (int index = 0; index < fields.size(); index++) {
            roots.add(fields.getJSONObject(index).getString("key").split("\\.")[0]);
        }
        for (String key : data.keySet()) {
            if (!roots.contains(key)) {
                throw new ServiceException("提交数据包含未定义字段: " + key);
            }
        }
    }

    /**
     * 将值转换为单选或多选集合并校验基础类型。
     *
     * @param value    提交值
     * @param multiple 是否多选
     * @param key      字段编码
     * @return 选择值集合
     */
    private List<Object> selectionValues(Object value, boolean multiple, String key) {
        if (multiple) {
            require(value instanceof Collection<?>, "多选字段必须提交 JSON 数组: " + key);
            List<Object> values = new ArrayList<>((Collection<?>) value);
            require(values.stream().allMatch(WorkflowFormSchemaValidator::isScalar),
                    "多选字段只能包含字符串或数字: " + key);
            return values;
        }
        require(isScalar(value), "单选字段必须提交字符串或数字: " + key);
        return List.of(value);
    }

    /**
     * 比较两个规则操作数。
     *
     * @param left  左操作数
     * @param right 右操作数
     * @return 比较结果
     */
    private int compare(Object left, Object right) {
        if (left == null || right == null) {
            return Objects.equals(left, right) ? 0 : left == null ? -1 : 1;
        }
        if (left instanceof Number && right instanceof Number) {
            return new BigDecimal(left.toString()).compareTo(new BigDecimal(right.toString()));
        }
        return String.valueOf(left).compareTo(String.valueOf(right));
    }

    /**
     * 判断集合是否包含等价基础值。
     *
     * @param values 集合值
     * @param value  待匹配值
     * @return 是否包含
     */
    private boolean contains(Collection<?> values, Object value) {
        return values.stream().anyMatch(item -> sameScalar(item, value));
    }

    /**
     * 判断两个基础值是否同类型且同值。
     *
     * @param left  左值
     * @param right 右值
     * @return 是否相同
     */
    private static boolean sameScalar(Object left, Object right) {
        if (left instanceof Number && right instanceof Number) {
            return new BigDecimal(left.toString()).compareTo(new BigDecimal(right.toString())) == 0;
        }
        return left != null && right != null && left.getClass().equals(right.getClass()) && left.equals(right);
    }

    /**
     * 读取规则自定义消息。
     *
     * @param rule     规则定义
     * @param fallback 默认消息
     * @return 最终消息
     */
    private static String message(JSONObject rule, String fallback) {
        String message = rule.getString("message");
        return message == null || message.isBlank() ? fallback : message.trim();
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
     * 按点分路径读取嵌套值。
     *
     * @param source 根数据
     * @param path   字段路径
     * @return 路径对应值
     */
    private static Object readPath(Map<String, Object> source, String path) {
        Object current = source;
        for (String segment : path.split("\\.")) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(segment);
        }
        return current;
    }

    /**
     * 按点分路径写入嵌套值。
     *
     * @param target 根数据
     * @param path   字段路径
     * @param value  字段值
     */
    @SuppressWarnings("unchecked")
    private static void putPath(Map<String, Object> target, String path, Object value) {
        String[] segments = path.split("\\.");
        Map<String, Object> current = target;
        for (int index = 0; index < segments.length - 1; index++) {
            Object child = current.computeIfAbsent(segments[index], ignored -> new LinkedHashMap<String, Object>());
            if (!(child instanceof Map<?, ?>)) {
                throw new ServiceException("展示快照字段路径冲突: " + path);
            }
            current = (Map<String, Object>) child;
        }
        current.put(segments[segments.length - 1], value);
    }

    /**
     * 冻结嵌套展示快照。
     *
     * @param source 展示快照
     * @return 不可变快照
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> immutableMap(Map<String, Object> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        source.forEach((key, value) -> result.put(key, value instanceof Map<?, ?> map
                ? immutableMap((Map<String, Object>) map) : value));
        return Map.copyOf(result);
    }

    /**
     * 判断值是否为空。
     *
     * @param value 待判断值
     * @return 是否为空
     */
    private static boolean isEmpty(Object value) {
        return value == null || value instanceof String text && text.isBlank()
                || value instanceof Collection<?> collection && collection.isEmpty();
    }

    /**
     * 判断值是否为可提交的基础选项值。
     *
     * @param value 待判断值
     * @return 是否为字符串或数字
     */
    private static boolean isScalar(Object value) {
        return value instanceof String || value instanceof Number;
    }

    /**
     * 按条件抛出业务异常。
     *
     * @param condition 是否满足要求
     * @param message   异常消息
     */
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new ServiceException(message);
        }
    }
}
