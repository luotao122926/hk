package com.hk.workflow.domain.enums;

import com.hk.common.core.enums.BaseCodeEnum;

/**
 * 工作流设计版本状态。
 *
 * @author hk
 * @date 2026-09-28 10:49:13
 */
public enum WorkflowVersionStatus implements BaseCodeEnum {

    /**
     * 可编辑的设计草稿。
     */
    DRAFT("草稿"),

    /**
     * 已发布且可用于发起流程的版本。
     */
    PUBLISHED("已发布"),

    /**
     * 已被更新版本替代，仅供历史记录查看。
     */
    SUPERSEDED("已替代");

    /**
     * 状态中文名称。
     */
    private final String label;

    /**
     * 创建工作流状态。
     *
     * @param label 状态中文名称
     */
    WorkflowVersionStatus(String label) {
        this.label = label;
    }

    /**
     * 获取持久化使用的状态编码。
     *
     * @return 状态编码
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 获取前端展示的中文名称。
     *
     * @return 状态中文名称
     */
    @Override
    public String getValue() {
        return label;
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
