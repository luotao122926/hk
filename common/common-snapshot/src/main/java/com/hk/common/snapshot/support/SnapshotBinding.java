package com.hk.common.snapshot.support;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.snapshot.model.BaseSnapshotEntity;
import com.hk.common.snapshot.model.SnapshotContext;

import java.util.ArrayList;
import java.util.List;

/**
 * 绑定标准服务的Spring代理与复制计划，不要求业务实现快照专用接口。
 *
 * @param <T> 标准快照实体类型
 * @author hk
 * @date 2026-11-13 12:56:44
 */
public final class SnapshotBinding<T extends BaseSnapshotEntity> {

    /**
     * 当前服务内唯一的数据集编码。
     */
    private final String code;

    /**
     * 集合元素的具体来源类型。
     */
    private final Class<?> sourceType;

    private final IService<T> service;

    private final SnapshotCopier<T> copier;

    /**
     * 创建单个目标绑定，服务必须是容器中的代理。
     *
     * @param code 数据集编码
     * @param sourceType 来源类型
     * @param targetType 目标实体类型
     * @param service 标准服务代理
     */
    public SnapshotBinding(String code, Class<?> sourceType, Class<T> targetType, IService<T> service) {
        this.code = code;
        this.sourceType = sourceType;
        this.service = service;
        this.copier = new SnapshotCopier<>(sourceType, targetType);
    }

    /**
     * 获取数据集编码。
     *
     * @return 数据集编码
     */
    public String code() {
        return code;
    }

    /**
     * 获取来源元素类型。
     *
     * @return 来源类型
     */
    public Class<?> sourceType() {
        return sourceType;
    }

    /**
     * 在后台从独立来源对象构造快照，返回只负责存储的动作。
     *
     * @param context 可信上下文
     * @param sources 当次收到的原始集合
     * @param capturedAt 整体统一采集时刻
     * @return 调用标准服务代理的批量存储动作
     */
    public Runnable prepare(SnapshotContext context, List<?> sources, long capturedAt) {
        List<T> snapshots = new ArrayList<>(sources.size());
        for (Object source : sources) {
            snapshots.add(copier.copy(source, context, capturedAt));
        }
        List<T> captured = List.copyOf(snapshots);
        return () -> {
            if (!service.saveBatch(captured)) {
                throw new IllegalStateException("快照批量保存未成功：" + code);
            }
        };
    }
}
