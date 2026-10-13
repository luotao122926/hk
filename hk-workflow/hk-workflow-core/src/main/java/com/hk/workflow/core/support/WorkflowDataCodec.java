package com.hk.workflow.core.support;

import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowDisplayType;
import com.hk.workflow.core.enums.WorkflowSourceType;
import com.hk.workflow.core.model.WorkflowDataNode;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.model.WorkflowFieldOption;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工作流对象数据的受控转换、递归校验及树形快照构造。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public final class WorkflowDataCodec {

    /**
     * 日期时间标准格式。
     */
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 禁止实例化公共转换工具。
     */
    private WorkflowDataCodec() { }

    /**
     * 按发布字段契约校验业务数据并构造快照。
     *
     * @param fields 冻结字段定义
     * @param data 实际值
     * @param display 显示值
     * @return 树形字段数据
     * @throws IllegalArgumentException 字段或值不符合契约时抛出
     */
    public static List<WorkflowDataNode> encode(List<WorkflowFieldDefinition> fields,
            Map<String, Object> data, Map<String, Object> display) {
        validateDefinitions(fields);
        return encode(fields, data == null ? Map.of() : data, display == null ? Map.of() : display, 0);
    }

    /**
     * 校验字段契约，发布与提交共享同一组配置约束。
     *
     * @param fields 字段定义
     */
    public static void validateDefinitions(List<WorkflowFieldDefinition> fields) {
        validateDefinitions(fields, 0);
    }

    /**
     * 递归检查字段类型、来源、日期格式及子数据结构。
     *
     * @param fields 当前层字段
     * @param depth 当前深度
     */
    private static void validateDefinitions(List<WorkflowFieldDefinition> fields, int depth) {
        if (fields == null || depth > 8 || fields.size() > 200) {
            throw new IllegalArgumentException("工作流字段层级或数量超限");
        }
        Set<String> keys = new HashSet<>();
        for (WorkflowFieldDefinition field : fields) {
            if (field == null || field.key() == null || !field.key().matches("[A-Za-z][A-Za-z0-9_]{0,63}")
                    || field.label() == null || field.label().isBlank() || field.label().length() > 100
                    || !keys.add(field.key()) || field.dataType() == WorkflowDataType.AUTO) {
                throw new IllegalArgumentException("字段编码、名称或数据类型非法、重复");
            }
            boolean structured = Set.of(WorkflowDataType.OBJECT, WorkflowDataType.DATASET).contains(field.dataType());
            if (structured && (field.multiple() || field.sourceType() != WorkflowSourceType.NONE)
                    || !structured && !field.children().isEmpty()
                    || field.displayType() == WorkflowDisplayType.MONEY && field.dataType() != WorkflowDataType.NUMBER) {
                throw new IllegalArgumentException("字段结构或展示类型不匹配：" + field.label());
            }
            if (!field.format().isBlank()) {
                Set<String> formats = field.dataType() == WorkflowDataType.DATE
                        ? Set.of("yyyy-MM-dd", "yyyy-MM") : Set.of("yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd", "yyyy-MM", "HH:mm", "yyyy-MM-dd HH:mm");
                if (!Set.of(WorkflowDataType.DATE, WorkflowDataType.DATETIME).contains(field.dataType())
                        || !formats.contains(field.format())) {
                    throw new IllegalArgumentException("日期展示格式不受支持：" + field.label());
                }
            }
            if (field.sourceType() != WorkflowSourceType.NONE && field.sourceKey().isBlank()
                    || field.sourceType() == WorkflowSourceType.ENUM && field.options().isEmpty()) {
                throw new IllegalArgumentException("下拉来源配置不完整：" + field.label());
            }
            Set<String> options = new HashSet<>();
            for (WorkflowFieldOption option : field.options()) {
                if (option.value() == null || option.label() == null || option.label().isBlank() || !options.add(option.value())) {
                    throw new IllegalArgumentException("下拉选项配置非法：" + field.label());
                }
            }
            if (structured) {
                validateDefinitions(field.children(), depth + 1);
            }
        }
    }

    /**
     * 递归校验字段并保留空字段、空明细结构。
     *
     * @param fields 字段定义
     * @param data 实际值
     * @param display 显示值
     * @param depth 当前深度
     * @return 当前层字段数据
     */
    private static List<WorkflowDataNode> encode(List<WorkflowFieldDefinition> fields,
            Map<String, Object> data, Map<String, Object> display, int depth) {
        if (depth > 8 || fields.size() > 200) {
            throw new IllegalArgumentException("工作流字段层级或数量超限");
        }
        Set<String> keys = new HashSet<>();
        for (WorkflowFieldDefinition field : fields) {
            if (field.key() == null || !field.key().matches("[A-Za-z][A-Za-z0-9_]{0,63}")
                    || field.label() == null || field.label().isBlank() || field.label().length() > 100
                    || !keys.add(field.key())) {
                throw new IllegalArgumentException("字段编码或名称非法、重复");
            }
            if (field.dataType() == WorkflowDataType.AUTO) {
                throw new IllegalArgumentException("提交字段必须具有明确的数据类型");
            }
        }
        if (!keys.containsAll(data.keySet())) {
            throw new IllegalArgumentException("提交数据包含未声明的字段");
        }
        List<WorkflowDataNode> result = new ArrayList<>();
        for (WorkflowFieldDefinition field : fields.stream().sorted(Comparator.comparingInt(WorkflowFieldDefinition::orderNum)).toList()) {
            Object value = data.get(field.key());
            Object label = display.get(field.key());
            if (field.required() && (value == null || "".equals(value)
                    || value instanceof Collection<?> values && values.isEmpty())) {
                throw new IllegalArgumentException("字段不能为空：" + field.label());
            }
            WorkflowDataType type = field.dataType();
            if (type == WorkflowDataType.OBJECT) {
                Map<String, Object> object = object(value, field.label());
                result.add(new WorkflowDataNode(field, "OBJECT", value == null ? null : Boolean.TRUE, null,
                        encode(field.children(), object, object(label, field.label()), depth + 1)));
            } else if (type == WorkflowDataType.DATASET) {
                if (value != null && !(value instanceof List<?>)) {
                    throw new IllegalArgumentException("子数据集必须是数组：" + field.label());
                }
                List<?> rows = value == null ? List.of() : (List<?>) value;
                if (rows.size() > 1000) {
                    throw new IllegalArgumentException("子数据集最多1000行");
                }
                List<?> labels = label instanceof List<?> values ? values : List.of();
                List<WorkflowDataNode> children = new ArrayList<>();
                for (int i = 0; i < rows.size(); i++) {
                    children.add(new WorkflowDataNode(field, "ROW", null, null,
                            encode(field.children(), object(rows.get(i), field.label()),
                                    object(i < labels.size() ? labels.get(i) : null, field.label()), depth + 1)));
                }
                result.add(new WorkflowDataNode(field, "DATASET", null, null, children));
            } else {
                Object stored;
                Object shown;
                if (field.multiple()) {
                    if (value != null && !(value instanceof List<?>)) {
                        throw new IllegalArgumentException("多选字段必须是数组：" + field.label());
                    }
                    List<?> values = value == null ? List.of() : (List<?>) value;
                    List<?> labels = label instanceof List<?> valuesList ? valuesList : List.of();
                    List<Object> storedValues = new ArrayList<>();
                    List<Object> shownValues = new ArrayList<>();
                    for (int i = 0; i < values.size(); i++) {
                        Object normalized = scalar(field, values.get(i));
                        storedValues.add(normalized);
                        shownValues.add(display(field, normalized, i < labels.size() ? labels.get(i) : null));
                    }
                    stored = storedValues;
                    shown = shownValues;
                } else {
                    stored = scalar(field, value);
                    shown = display(field, stored, label);
                }
                result.add(new WorkflowDataNode(field, "FIELD", stored, shown, List.of()));
            }
        }
        return List.copyOf(result);
    }

    /**
     * 将结构值转换为字符串键映射。
     *
     * @param value 原始对象
     * @param label 字段名称
     * @return 对象字段映射
     */
    private static Map<String, Object> object(Object value, String label) {
        if (value == null) {
            return Map.of();
        }
        if (!(value instanceof Map<?, ?> source)) {
            throw new IllegalArgumentException("字段必须是对象：" + label);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        source.forEach((key, item) -> result.put(String.valueOf(key), item));
        return result;
    }

    /**
     * 校验基础值并规范化日期和数字。
     *
     * @param field 字段定义
     * @param value 原始值
     * @return 类型明确的存储值
     */
    private static Object scalar(WorkflowFieldDefinition field, Object value) {
        if (value == null) {
            return null;
        }
        try {
            return switch (field.dataType()) {
                case STRING -> {
                    if (!(value instanceof String)) {
                        throw new IllegalArgumentException();
                    }
                    yield value;
                }
                case NUMBER -> {
                    if (!(value instanceof Number)) {
                        throw new IllegalArgumentException();
                    }
                    yield new BigDecimal(value.toString());
                }
                case BOOLEAN -> {
                    if (!(value instanceof Boolean)) {
                        throw new IllegalArgumentException();
                    }
                    yield value;
                }
                case DATE -> LocalDate.parse(String.valueOf(value)).toString();
                case DATETIME -> LocalDateTime.parse(String.valueOf(value).replace(' ', 'T')).format(DATE_TIME);
                default -> throw new IllegalArgumentException();
            };
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("字段类型或格式不正确：" + field.label());
        }
    }

    /**
     * 生成显示值，关系字段不允许回退显示技术标识。
     *
     * @param field 字段定义
     * @param value 存储值
     * @param submitted 提交时解析的展示值
     * @return 展示快照
     */
    private static Object display(WorkflowFieldDefinition field, Object value, Object submitted) {
        if (value == null) {
            return null;
        }
        if (!field.options().isEmpty()) {
            return field.options().stream().filter(option -> option.value().equals(String.valueOf(value)))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("下拉值不存在：" + field.label())).label();
        }
        if (field.sourceType() != WorkflowSourceType.NONE) {
            if (!(submitted instanceof String text) || text.isBlank()) {
                throw new IllegalArgumentException("缺少下拉显示名称：" + field.label());
            }
            return submitted;
        }
        if (field.dataType() == WorkflowDataType.BOOLEAN) {
            return Boolean.TRUE.equals(value) ? "是" : "否";
        }
        if (field.displayType() == WorkflowDisplayType.MONEY) {
            return "￥" + new DecimalFormat("#,##0.00").format(value);
        }
        if (!field.format().isBlank() && field.dataType() == WorkflowDataType.DATE) {
            return LocalDate.parse(value.toString()).format(DateTimeFormatter.ofPattern(field.format()));
        }
        if (!field.format().isBlank() && field.dataType() == WorkflowDataType.DATETIME) {
            return LocalDateTime.parse(value.toString(), DATE_TIME).format(DateTimeFormatter.ofPattern(field.format()));
        }
        return value;
    }

    /**
     * 从字段树重建业务对象，供条件判断、业务回调和专用页面使用。
     *
     * @param nodes 字段节点
     * @param display 是否读取展示值
     * @return 按字段编码组织的对象
     */
    public static Map<String, Object> decode(List<WorkflowDataNode> nodes, boolean display) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (WorkflowDataNode node : nodes) {
            Object value;
            if ("DATASET".equals(node.nodeType())) {
                value = node.children().stream().map(row -> decode(row.children(), display)).toList();
            } else if ("OBJECT".equals(node.nodeType())) {
                value = node.storageValue() == null ? null : decode(node.children(), display);
            } else {
                value = display ? node.displayValue() : node.storageValue();
            }
            result.put(node.field().key(), value);
        }
        return result;
    }
}
