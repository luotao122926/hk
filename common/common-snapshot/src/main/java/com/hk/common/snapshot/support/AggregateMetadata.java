package com.hk.common.snapshot.support;

import com.hk.common.snapshot.annotation.SnapshotData;
import com.hk.common.snapshot.model.BaseCalculationData;
import org.springframework.beans.BeanUtils;
import org.springframework.core.ResolvableType;
import org.springframework.util.ReflectionUtils;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 按消费方具体整体类型缓存字段读取计划，注解始终从本地类型读取。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
public final class AggregateMetadata {

    private final SnapshotRegistry registry;

    /**
     * 每个具体整体类型只解析一次的只读计划。
     */
    private final ConcurrentMap<Class<?>, AggregatePlan> plans = new ConcurrentHashMap<>();

    /**
     * 创建整体元数据管理器。
     *
     * @param registry 标准服务注册表
     */
    public AggregateMetadata(SnapshotRegistry registry) {
        this.registry = registry;
    }

    /**
     * 获取或创建整体计划，首次使用时执行严格校验。
     *
     * @param dataType 具体的本地整体类型
     * @return 不可变读取计划
     * @throws IllegalArgumentException 类型或字段声明错误时抛出
     */
    public AggregatePlan requirePlan(Class<? extends BaseCalculationData> dataType) {
        if (dataType == null || !BaseCalculationData.class.isAssignableFrom(dataType)
                || Modifier.isAbstract(dataType.getModifiers()) || dataType.getTypeParameters().length != 0) {
            throw new IllegalArgumentException("整体类型必须为不带未绑定泛型的具体类");
        }
        return plans.computeIfAbsent(dataType, type -> {
            List<SelectedProperty> properties = new ArrayList<>();
            Set<String> codes = new HashSet<>();
            Set<String> names = new HashSet<>();
            for (Class<?> current = type; current != BaseCalculationData.class; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    SnapshotData annotation = field.getAnnotation(SnapshotData.class);
                    if (annotation == null) {
                        continue;
                    }
                    if (Modifier.isStatic(field.getModifiers()) || field.getType() != List.class
                            || !(field.getGenericType() instanceof ParameterizedType parameterized)
                            || parameterized.getActualTypeArguments()[0] instanceof WildcardType) {
                        throw new IllegalArgumentException("快照字段必须为非静态、明确元素类型的List：" + field);
                    }
                    Class<?> source = ResolvableType.forField(field, type).getGeneric(0).resolve();
                    SnapshotBinding<?> binding = registry.require(annotation.value());
                    if (source == null || source != binding.sourceType()) {
                        throw new IllegalArgumentException("快照字段元素类型与目标声明不一致：" + field);
                    }
                    if (!codes.add(annotation.value()) || !names.add(field.getName())) {
                        throw new IllegalArgumentException("整体快照字段或数据集重复：" + field);
                    }
                    PropertyDescriptor property = BeanUtils.getPropertyDescriptor(type, field.getName());
                    if (property == null || property.getReadMethod() == null) {
                        throw new IllegalArgumentException("快照字段必须提供普通getter：" + field);
                    }
                    Method reader = property.getReadMethod();
                    ReflectionUtils.makeAccessible(reader);
                    properties.add(new SelectedProperty(reader, binding));
                }
            }
            return new AggregatePlan(List.copyOf(properties));
        });
    }

    /**
     * 整体类型中已标记字段的固定读取计划。
     *
     * @param properties 字段getter与目标绑定
     * @author hk
     * @date 2026-11-13 12:56:44
     */
    public record AggregatePlan(List<SelectedProperty> properties) {

        /**
         * 一次校验所有选中数据集，契约错误时不提交任何后台任务。
         *
         * @param aggregate 已反序列化的整体
         * @return 全部已校验的原始集合
         * @throws IllegalArgumentException 集合缺失、元素为空或类型不符时抛出
         */
        public List<SelectedRows> readAndValidate(BaseCalculationData aggregate) {
            List<SelectedRows> selected = new ArrayList<>(properties.size());
            for (SelectedProperty property : properties) {
                Object value = ReflectionUtils.invokeMethod(property.reader(), aggregate);
                if (!(value instanceof List<?> rows)) {
                    throw new IllegalArgumentException("快照字段缺失，空数据应使用空数组：" + property.reader().getName());
                }
                for (Object row : rows) {
                    if (!property.binding().sourceType().isInstance(row)) {
                        throw new IllegalArgumentException("快照集合存在空元素或错误类型：" + property.binding().code());
                    }
                }
                selected.add(new SelectedRows(property.binding(), rows));
            }
            return List.copyOf(selected);
        }
    }

    /**
     * 单个已标记属性的固定读取器。
     *
     * @param reader 本地getter
     * @param binding 标准服务绑定
     * @author hk
     * @date 2026-11-13 12:56:44
     */
    public record SelectedProperty(Method reader, SnapshotBinding<?> binding) {
    }

    /**
     * 当次读取到的一个原始数据集。
     *
     * @param binding 目标存储绑定
     * @param rows 当次整体中的原始记录
     * @author hk
     * @date 2026-11-13 12:56:44
     */
    public record SelectedRows(SnapshotBinding<?> binding, List<?> rows) {
    }
}
