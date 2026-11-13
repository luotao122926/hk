package com.hk.common.snapshot.model;

import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 标准快照实体基类，保留全部公共基础字段并关联计算版本和来源记录。
 *
 * @author hk
 * @date 2026-11-13 12:56:44
 */
@Getter
@Setter
public abstract class BaseSnapshotEntity extends BaseEntity {

    /**
     * 本次逻辑计算版本，与原始记录的业务版本相互独立。
     */
    private String calcVersion;

    /**
     * 原始记录主键，快照自身主键重新生成。
     */
    private Long sourceId;
}
