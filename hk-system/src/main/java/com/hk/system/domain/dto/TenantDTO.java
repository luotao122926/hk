package com.hk.system.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 租户请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 14:57:19
 */
@Getter
@Setter
public class TenantDTO extends BaseDTO {

    /**
     * 租户标识。
     */
    private Long tenantId;

    /**
     * 租户编码。
     */
    @NotBlank(message = "租户编码不能为空")
    @Size(max = 64, message = "租户编码长度不能超过64个字符")
    private String tenantCode;

    /**
     * 租户名称。
     */
    @NotBlank(message = "租户名称不能为空")
    @Size(max = 128, message = "租户名称长度不能超过128个字符")
    private String tenantName;

    /**
     * 数据源配置标识快照。
     */
    private Long dataSourceId;

    /**
     * 关联的数据源键。
     */
    @NotBlank(message = "数据源键不能为空")
    @Size(max = 64, message = "数据源键长度不能超过64个字符")
    private String dataSourceKey;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
