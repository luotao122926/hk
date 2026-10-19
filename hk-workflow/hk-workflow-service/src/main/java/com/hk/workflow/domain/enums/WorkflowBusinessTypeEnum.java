package com.hk.workflow.domain.enums;

import com.hk.common.core.enums.BaseCodeEnum;

import java.util.Arrays;
import java.util.Locale;

/**
 * 工作流支持的业务类型。
 *
 * @author hk
 * @date 2026-10-08 10:12:59
 */
public enum WorkflowBusinessTypeEnum implements BaseCodeEnum {

    /**
     * 采购流程。
     */
    PURCHASE("PURCHASE", "采购流程");

    /**
     * 业务类型稳定编码。
     */
    private final String code;

    /**
     * 业务类型展示名称。
     */
    private final String value;

    /**
     * 业务类型编码值类型。
     */
    private final String valueType;

    /**
     * 创建工作流业务类型选项。
     *
     * @param code  业务类型稳定编码
     * @param value 业务类型展示名称
     */
    WorkflowBusinessTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
        this.valueType = "String";
    }

    /**
     * 判断编码是否属于工作流支持的业务类型。
     *
     * @param code 待校验业务类型编码
     * @return 是否为受支持的业务类型
     */
    public static boolean supports(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        String normalizedCode = code.trim().toUpperCase(Locale.ROOT);
        return Arrays.stream(values()).anyMatch(item -> item.code.equals(normalizedCode));
    }

    /**
     * 获取业务类型稳定编码。
     *
     * @return 业务类型稳定编码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 获取业务类型展示名称。
     *
     * @return 业务类型展示名称
     */
    @Override
    public String getValue() {
        return value;
    }

    /**
     * 获取业务类型编码值类型。
     *
     * @return 业务类型编码值类型
     */
    @Override
    public String getValueType() {
        return valueType;
    }
}
