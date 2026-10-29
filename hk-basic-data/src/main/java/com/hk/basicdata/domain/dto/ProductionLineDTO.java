package com.hk.basicdata.domain.dto;

import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 产线信息请求对象。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@Getter
@Setter
public class ProductionLineDTO extends BaseDTO {

    /**
     * 产线标识。
     */
    private Long id;

    /**
     * 产线编码。
     */
    @NotBlank(message = "产线编码不能为空")
    @Size(max = 64, message = "产线编码不能超过64个字符")
    private String lineCode;

    /**
     * 产线名称。
     */
    @NotBlank(message = "产线名称不能为空")
    @Size(max = 100, message = "产线名称不能超过100个字符")
    private String lineName;

    /**
     * 所属组织标识。
     */
    @NotNull(message = "组织标识不能为空")
    private Long orgId;

    /**
     * 所属组织编码。
     */
    @NotBlank(message = "组织编码不能为空")
    @Size(max = 64, message = "组织编码不能超过64个字符")
    private String orgCode;

    /**
     * 所属组织名称。
     */
    @NotBlank(message = "组织名称不能为空")
    @Size(max = 100, message = "组织名称不能超过100个字符")
    private String orgName;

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
