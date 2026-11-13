package com.hk.common.snapshot.support;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.snapshot.annotation.SnapshotTable;
import com.hk.common.snapshot.model.BaseSnapshotEntity;
import org.springframework.core.annotation.AnnotatedElementUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 自动发现已有标准服务，按实体注解注册存储目标并在首次使用时拒绝配置冲突。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
public final class SnapshotRegistry {

    private final Supplier<List<IService<?>>> services;

    /**
     * 初始化后只读的存储绑定，延迟收集避免服务构造阶段循环依赖。
     */
    private volatile Map<String, SnapshotBinding<?>> bindings;

    /**
     * 接收容器服务提供器，不自行创建实体服务。
     *
     * @param services Spring标准服务提供器
     */
    public SnapshotRegistry(Supplier<List<IService<?>>> services) {
        this.services = services;
    }

    /**
     * 首次使用时建立不可变注册表，重复调用不重复注册。
     *
     * @throws IllegalArgumentException 注解、实体或编码冲突时抛出
     */
    public synchronized void initialize() {
        if (bindings != null) {
            return;
        }
        Map<String, SnapshotBinding<?>> discovered = new LinkedHashMap<>();
        for (IService<?> service : services.get()) {
            Class<?> entityType = service.getEntityClass();
            SnapshotTable annotation = AnnotatedElementUtils.findMergedAnnotation(entityType, SnapshotTable.class);
            if (annotation == null) {
                continue;
            }
            if (annotation.code().isBlank() || !BaseSnapshotEntity.class.isAssignableFrom(entityType)) {
                throw new IllegalArgumentException("快照编码不能为空且实体必须继承BaseSnapshotEntity：" + entityType.getName());
            }
            SnapshotBinding<?> binding = bind(annotation, entityType, service);
            if (discovered.putIfAbsent(annotation.code(), binding) != null) {
                throw new IllegalArgumentException("快照编码重复或同一实体存在多个服务：" + annotation.code());
            }
        }
        bindings = Map.copyOf(discovered);
    }

    /**
     * 按数据集编码取得已校验目标，禁止静默忽略缺失目标。
     *
     * @param code 数据集编码
     * @return 已绑定的标准服务与复制计划
     * @throws IllegalArgumentException 编码未注册时抛出
     */
    public SnapshotBinding<?> require(String code) {
        initialize();
        SnapshotBinding<?> binding = bindings.get(code);
        if (binding == null) {
            throw new IllegalArgumentException("快照数据集未注册：" + code);
        }
        return binding;
    }

    /**
     * 在运行时实体校验后集中收敛泛型转换，始终保留原Spring代理。
     *
     * @param annotation 实体声明
     * @param entityType 服务报告的实体类型
     * @param service 原标准服务代理
     * @param <T> 快照实体类型
     * @return 强类型存储绑定
     */
    private <T extends BaseSnapshotEntity> SnapshotBinding<T> bind(
            SnapshotTable annotation, Class<?> entityType, IService<?> service) {
        return new SnapshotBinding<>(annotation.code(), annotation.source(), (Class<T>) entityType, (IService<T>) service);
    }
}
