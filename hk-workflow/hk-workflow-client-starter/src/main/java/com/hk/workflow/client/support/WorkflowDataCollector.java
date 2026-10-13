package com.hk.workflow.client.support;

import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.workflow.core.annotation.WorkflowField;
import com.hk.workflow.core.enums.WorkflowDataType;
import com.hk.workflow.core.enums.WorkflowSourceType;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.model.WorkflowFieldOption;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 在业务服务读取字段注解并提取原始业务数据，不执行字段值校验或展示值解析。
 *
 * @author hk
 * @date 2026-10-12 15:00:00
 */
public class WorkflowDataCollector {

    /**
     * 创建工作流对象字段采集器。
     */
    public WorkflowDataCollector() {
    }

    /**
     * 读取对象类型的声明，不依赖表单设计。
     *
     * @param type 业务对象类型
     * @return 字段契约
     */
    public List<WorkflowFieldDefinition> describe(Class<?> type) {
        return describe(type, new HashSet<>());
    }

    /**
     * 递归采集定义并拒绝循环类型。
     *
     * @param type 当前对象类型
     * @param ancestors 祖先类型
     * @return 当前字段定义
     */
    private List<WorkflowFieldDefinition> describe(Class<?> type, Set<Class<?>> ancestors) {
        if (ancestors.size() >= 8 || !ancestors.add(type)) {
            throw new IllegalArgumentException("工作流对象包含循环类型或层级超限");
        }
        List<WorkflowFieldDefinition> result = new ArrayList<>();
        for (Field field : fields(type)) {
            WorkflowField annotation = field.getAnnotation(WorkflowField.class);
            if (annotation == null) {
                continue;
            }
            Class<?> valueType = field.getType();
            boolean collection = Collection.class.isAssignableFrom(valueType);
            if (collection) {
                if (!(field.getGenericType() instanceof ParameterizedType parameterized)
                        || !(parameterized.getActualTypeArguments()[0] instanceof Class<?> itemType)) {
                    throw new IllegalArgumentException("子数据集或多选字段必须声明具体泛型：" + field.getName());
                }
                valueType = itemType;
            }
            WorkflowDataType dataType = annotation.type();
            if (dataType == WorkflowDataType.AUTO) {
                dataType = inferDataType(annotation, valueType, collection);
            }
            List<WorkflowFieldDefinition> children = Set.of(WorkflowDataType.OBJECT, WorkflowDataType.DATASET).contains(dataType)
                    ? describe(valueType, new HashSet<>(ancestors)) : List.of();
            List<WorkflowFieldOption> options = new ArrayList<>();
            if (annotation.source() == WorkflowSourceType.ENUM) {
                Object[] constants = annotation.enumClass().getEnumConstants();
                if (constants == null) {
                    throw new IllegalArgumentException("枚举来源必须声明枚举类型");
                }
                for (Object constant : constants) {
                    if (!(constant instanceof BaseCodeEnum option)) {
                        throw new IllegalArgumentException("工作流枚举必须实现 BaseCodeEnum");
                    }
                    options.add(new WorkflowFieldOption(option.getCode(), option.getValue()));
                }
            }
            String sourceKey = switch (annotation.source()) {
                case DICT -> "dict:" + annotation.dictType();
                case BUSINESS -> annotation.resolver();
                case ENUM -> annotation.enumClass().getSimpleName();
                default -> "";
            };
            result.add(new WorkflowFieldDefinition(annotation.key().isBlank() ? field.getName() : annotation.key(),
                    annotation.name(), dataType, annotation.display(), annotation.source(), sourceKey,
                    annotation.multiple(), annotation.required(), annotation.conditionEnabled(), annotation.format(),
                    annotation.order(), options, children));
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("工作流对象没有声明字段：" + type.getSimpleName());
        }
        return List.copyOf(result);
    }

    /**
     * 根据字段声明推断工作流字段类型。
     *
     * @param annotation 字段注解
     * @param valueType 字段值类型
     * @param collection 是否为集合字段
     * @return 工作流字段类型
     */
    private static WorkflowDataType inferDataType(WorkflowField annotation, Class<?> valueType,
                                                   boolean collection) {
        if (annotation.source() != WorkflowSourceType.NONE || valueType == String.class || valueType.isEnum()) {
            return WorkflowDataType.STRING;
        }
        if (valueType == boolean.class || valueType == Boolean.class) {
            return WorkflowDataType.BOOLEAN;
        }
        if (Number.class.isAssignableFrom(valueType)
                || Set.of(byte.class, short.class, int.class, long.class, float.class, double.class).contains(valueType)) {
            return WorkflowDataType.NUMBER;
        }
        if (valueType == LocalDate.class) {
            return WorkflowDataType.DATE;
        }
        if (valueType == LocalDateTime.class || valueType == Date.class) {
            return WorkflowDataType.DATETIME;
        }
        return collection ? WorkflowDataType.DATASET : WorkflowDataType.OBJECT;
    }

    /**
     * 提取带注解字段中的原始业务值。
     *
     * @param data 业务提交数据
     * @return 按字段编码组织的原始业务数据
     */
    public <T> Map<String, Object> extract(T data) {
        if (data == null) {
            throw new IllegalArgumentException("工作流数据不能为空");
        }
        return values(data);
    }

    /**
     * 读取带注解属性的值并转换为中立对象。
     *
     * @param object 业务对象
     * @return 编码和值的映射
     */
    private Map<String, Object> values(Object object) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (Field field : fields(object.getClass())) {
            WorkflowField annotation = field.getAnnotation(WorkflowField.class);
            if (annotation == null) {
                continue;
            }
            try {
                if (!field.trySetAccessible()) {
                    throw new IllegalArgumentException("无法读取工作流字段：" + field.getName());
                }
                Object value = field.get(object);
                boolean identifier = annotation.source() != WorkflowSourceType.NONE;
                result.put(annotation.key().isBlank() ? field.getName() : annotation.key(), value(value, identifier));
            } catch (IllegalAccessException exception) {
                throw new IllegalArgumentException("无法读取工作流字段：" + field.getName(), exception);
            }
        }
        return result;
    }

    /**
     * 递归转换集合和对象，保留基础值供中心服务按发布契约校验。
     *
     * @param source 原始值
     * @return 可传输值
     */
    private Object value(Object source, boolean identifier) {
        if (source == null) {
            return null;
        }
        if (source instanceof Collection<?> collection) {
            return collection.stream().map(item -> value(item, identifier)).toList();
        }
        if (source instanceof BaseCodeEnum option) {
            return option.getCode();
        }
        if (source instanceof Enum<?> enumeration) {
            return enumeration.name();
        }
        if (identifier) {
            return String.valueOf(source);
        }
        if (source instanceof LocalDate || source instanceof LocalDateTime) {
            return source.toString();
        }
        if (source instanceof Date date) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        if (source instanceof String || source instanceof Number || source instanceof Boolean) {
            return source;
        }
        return values(source);
    }

    /**
     * 遍历当前类型及父类字段。
     *
     * @param type 当前类型
     * @return 实例字段集合
     */
    private static List<Field> fields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    fields.add(field);
                }
            }
        }
        return fields;
    }

}
