package com.hk.common.snapshot.support;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.snapshot.model.BaseSnapshotEntity;
import com.hk.common.snapshot.model.SnapshotContext;
import org.springframework.beans.BeanUtils;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.MonthDay;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Period;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 缓存源属性与目标持久化属性的严格复制计划，只复制同名业务字段。
 *
 * @param <T> 标准快照实体类型
 * @author hk
 * @date 2026-11-13 12:56:44
 */
public final class SnapshotCopier<T extends BaseSnapshotEntity> {

    /**
     * 可直接共享的不可变标量类型。
     */
    private static final Set<Class<?>> SCALAR_TYPES = Set.of(String.class, Boolean.class, Character.class,
            Byte.class, Short.class, Integer.class, Long.class, Float.class, Double.class,
            BigDecimal.class, BigInteger.class, UUID.class, Instant.class, LocalDate.class, LocalTime.class,
            LocalDateTime.class, OffsetTime.class, OffsetDateTime.class, ZonedDateTime.class,
            Year.class, YearMonth.class, MonthDay.class, Duration.class, Period.class, ZoneId.class, ZoneOffset.class);

    /**
     * 由框架统一初始化、不从源记录复制的字段。
     */
    private static final Set<String> BASE_PROPERTIES = Arrays.stream(BeanUtils.getPropertyDescriptors(BaseEntity.class))
            .map(PropertyDescriptor::getName).collect(Collectors.toUnmodifiableSet());

    /**
     * 原始记录类型。
     */
    private final Class<?> sourceType;

    /**
     * 快照实体类型。
     */
    private final Class<T> targetType;

    /**
     * 原始记录主键读取方法。
     */
    private final Method sourceIdReader;

    /**
     * 已校验的业务属性复制计划。
     */
    private final List<PropertyCopy> properties;

    /**
     * 校验实体映射与字段兼容性，配置错误在注册阶段暴露。
     *
     * @param sourceType 原始记录具体类型
     * @param targetType 标准快照实体类型
     * @throws IllegalArgumentException 映射、主键或业务字段不合法时抛出
     */
    public SnapshotCopier(Class<?> sourceType, Class<T> targetType) {
        this.sourceType = sourceType;
        this.targetType = targetType;
        if (Modifier.isAbstract(targetType.getModifiers())) {
            throw new IllegalArgumentException("快照实体不能为抽象类：" + targetType.getName());
        }
        try {
            targetType.getDeclaredConstructor();
        } catch (NoSuchMethodException exception) {
            throw new IllegalArgumentException("快照实体必须提供无参构造方法：" + targetType.getName(), exception);
        }
        TableInfo table = TableInfoHelper.getTableInfo(targetType);
        if (table == null || !"id".equals(table.getKeyProperty())) {
            throw new IllegalArgumentException("快照实体必须具有标准主键映射和已注册的Mapper：" + targetType.getName());
        }
        PropertyDescriptor id = BeanUtils.getPropertyDescriptor(sourceType, "id");
        if (id == null || id.getReadMethod() == null || id.getPropertyType() != Long.class) {
            throw new IllegalArgumentException("快照来源必须提供可读取的Long类型id：" + sourceType.getName());
        }
        sourceIdReader = id.getReadMethod();
        ReflectionUtils.makeAccessible(sourceIdReader);
        List<PropertyCopy> copies = new ArrayList<>();
        Set<String> persistent = new HashSet<>();
        table.getFieldList().forEach(field -> persistent.add(field.getProperty()));
        if (!persistent.containsAll(Set.of("calcVersion", "sourceId"))) {
            throw new IllegalArgumentException("快照实体缺少计算版本或来源主键映射：" + targetType.getName());
        }
        for (String name : persistent) {
            if (BASE_PROPERTIES.contains(name) || name.equals("calcVersion") || name.equals("sourceId")) {
                continue;
            }
            PropertyDescriptor source = BeanUtils.getPropertyDescriptor(sourceType, name);
            PropertyDescriptor target = BeanUtils.getPropertyDescriptor(targetType, name);
            if (source == null || source.getReadMethod() == null || target == null || target.getWriteMethod() == null) {
                throw new IllegalArgumentException("快照业务字段必须有同名来源及写入方法：" + targetType.getName() + "." + name);
            }
            Class<?> sourceProperty = ClassUtils.resolvePrimitiveIfNecessary(source.getPropertyType());
            Class<?> targetProperty = ClassUtils.resolvePrimitiveIfNecessary(target.getPropertyType());
            boolean date = sourceProperty == Date.class;
            boolean scalar = SCALAR_TYPES.contains(sourceProperty) || sourceProperty.isEnum();
            if (!targetProperty.equals(sourceProperty) || (!date && !scalar)
                    || (target.getPropertyType().isPrimitive() && !source.getPropertyType().isPrimitive())) {
                throw new IllegalArgumentException("快照字段不支持隐式转换或共享可变对象：" + targetType.getName() + "." + name);
            }
            ReflectionUtils.makeAccessible(source.getReadMethod());
            ReflectionUtils.makeAccessible(target.getWriteMethod());
            copies.add(new PropertyCopy(source.getReadMethod(), target.getWriteMethod(), date));
        }
        properties = List.copyOf(copies);
    }

    /**
     * 从当次原始记录创建独立快照并重新初始化全部基础字段。
     *
     * @param source 当次原始记录
     * @param context 可信计算上下文
     * @param capturedAt 统一采集时刻
     * @return 不共享可变业务对象的新快照
     * @throws IllegalArgumentException 来源类型或主键不合法时抛出
     */
    public T copy(Object source, SnapshotContext context, long capturedAt) {
        if (!sourceType.isInstance(source)) {
            throw new IllegalArgumentException("快照记录类型不匹配：" + sourceType.getName());
        }
        Long sourceId = (Long) ReflectionUtils.invokeMethod(sourceIdReader, source);
        if (sourceId == null) {
            throw new IllegalArgumentException("快照来源主键不能为空");
        }
        T target = BeanUtils.instantiateClass(targetType);
        for (PropertyCopy property : properties) {
            Object value = ReflectionUtils.invokeMethod(property.reader(), source);
            if (property.date() && value != null) {
                value = new Date(((Date) value).getTime());
            }
            ReflectionUtils.invokeMethod(property.writer(), target, value);
        }
        target.setId(IdWorker.getId());
        target.setSourceId(sourceId);
        target.setCalcVersion(context.calcVersion());
        target.setStatus(CommonStatus.ENABLED.getCode());
        target.setCreateBy(context.operator());
        target.setCreateTime(new Date(capturedAt));
        target.setUpdateBy(context.operator());
        target.setUpdateTime(new Date(capturedAt));
        target.setRemark(context.remark());
        target.setSearchValue(null);
        target.setParams(null);
        return target;
    }

    /**
     * 单个业务字段的复制步骤。
     *
     * @param reader 来源读取方法
     * @param writer 目标写入方法
     * @param date 是否需要复制可变日期
     * @author hk
     * @date 2026-11-13 12:56:44
     */
    private record PropertyCopy(Method reader, Method writer, boolean date) {
    }
}
