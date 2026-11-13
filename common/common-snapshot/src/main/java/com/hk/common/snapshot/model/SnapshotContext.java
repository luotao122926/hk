package com.hk.common.snapshot.model;

import com.hk.common.core.trace.TraceContext;

/**
 * 由业务入口从可信服务端上下文创建，不携带登录对象或请求对象。
 *
 * @param calcVersion 本次计算版本
 * @param operator 当前操作人
 * @param dataSourceKey 当前服务已鉴权的数据源键，空值表示主数据源
 * @param traceId 当前链路编号
 * @param remark 快照备注
 * @author hk
 * @date 2026-11-13 12:56:44
 */
public record SnapshotContext(String calcVersion, String operator, String dataSourceKey,
                              String traceId, String remark) {

    /**
     * 校验版本和操作人，链路编号为空时保留无链路语义。
     *
     * @param calcVersion 本次计算版本
     * @param operator 当前操作人
     * @param dataSourceKey 可信本地数据源键
     * @param traceId 链路编号
     * @param remark 快照备注
     * @throws IllegalArgumentException 必要字段缺失或链路编号非法时抛出
     */
    public SnapshotContext {
        if (calcVersion == null || calcVersion.isBlank()) {
            throw new IllegalArgumentException("计算版本不能为空");
        }
        if (operator == null || operator.isBlank()) {
            throw new IllegalArgumentException("快照操作人不能为空");
        }
        if (traceId != null && !TraceContext.isValid(traceId)) {
            throw new IllegalArgumentException("快照链路编号不合法");
        }
        dataSourceKey = dataSourceKey == null || dataSourceKey.isBlank() ? "" : dataSourceKey;
    }
}
