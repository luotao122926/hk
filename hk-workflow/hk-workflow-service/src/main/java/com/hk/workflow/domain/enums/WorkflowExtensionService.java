package com.hk.workflow.domain.enums;

import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.enums.BaseCodeEnum;

import java.util.Arrays;

/**
 * 工作流可绑定的业务扩展服务。
 *
 * @author hk
 * @date 2026-09-29 15:20:00
 */
public enum WorkflowExtensionService implements BaseCodeEnum {

    /**
     * 系统服务。
     */
    SYSTEM(ServiceNameConstants.SYSTEM_SERVICE, "系统服务"),

    /**
     * 第三方集成服务。
     */
    INTEGRATION(ServiceNameConstants.INTEGRATION_SERVICE, "第三方集成服务"),

    /**
     * 算法服务。
     */
    ALGORITHM(ServiceNameConstants.ALGORITHM_SERVICE, "算法服务"),

    /**
     * 基础数据服务。
     */
    BASIC_DATA(ServiceNameConstants.BASIC_DATA_SERVICE, "基础数据服务"),

    /**
     * 需求服务。
     */
    DEMAND(ServiceNameConstants.DEMAND_SERVICE, "需求服务"),

    /**
     * 任务服务。
     */
    JOB(ServiceNameConstants.JOB_SERVICE, "任务服务");

    /**
     * 服务稳定编码。
     */
    private final String code;

    /**
     * 服务展示名称。
     */
    private final String value;

    /**
     * 服务编码值类型。
     */
    private final String valueType;

    /**
     * 创建工作流扩展服务选项。
     *
     * @param code  服务稳定编码
     * @param value 服务展示名称
     */
    WorkflowExtensionService(String code, String value) {
        this.code = code;
        this.value = value;
        this.valueType = "String";
    }

    /**
     * 判断服务编码是否属于可绑定的业务扩展服务。
     *
     * @param code 服务编码
     * @return 是否为受支持的扩展服务
     */
    public static boolean supports(String code) {
        return code != null && Arrays.stream(values()).anyMatch(item -> item.code.equals(code));
    }

    /**
     * 获取服务稳定编码。
     *
     * @return 服务稳定编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取服务展示名称。
     *
     * @return 服务展示名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取服务编码值类型。
     *
     * @return 服务编码值类型
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
