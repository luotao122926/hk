package com.hk.workflow.domain.enums;

import com.hk.common.core.enums.BaseCodeEnum;
import com.hk.workflow.core.enums.WorkflowApplicationStatus;

/**
 * 将工作流核心申请状态适配为公共接口可读取的中文枚举。
 *
 * @author hk
 * @date 2026-10-09 17:00:00
 */
public enum WorkflowApplicationStatusEnum implements BaseCodeEnum {

    /**
     * 审批中。
     */
    APPROVING(WorkflowApplicationStatus.APPROVING),

    /**
     * 已退回。
     */
    RETURNED(WorkflowApplicationStatus.RETURNED),

    /**
     * 已通过。
     */
    APPROVED(WorkflowApplicationStatus.APPROVED),

    /**
     * 已拒绝。
     */
    REJECTED(WorkflowApplicationStatus.REJECTED);

    /**
     * 核心申请状态。
     */
    private final WorkflowApplicationStatus status;

    /**
     * 创建公共枚举适配项。
     *
     * @param status 核心申请状态
     */
    WorkflowApplicationStatusEnum(WorkflowApplicationStatus status) {
        this.status = status;
    }

    /**
     * 获取申请状态编码。
     *
     * @return 状态编码
     */
    @Override
    public String getCode() {
        return status.name();
    }

    /**
     * 获取申请状态中文名称。
     *
     * @return 中文名称
     */
    @Override
    public String getValue() {
        return status.getValue();
    }

    /**
     * 获取状态编码的数据类型。
     *
     * @return 字符串类型
     */
    @Override
    public String getValueType() {
        return "String";
    }
}
