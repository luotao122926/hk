package com.hk.basicdata.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 仓库信息请求对象。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
@Getter
@Setter
public class WarehouseDTO extends BaseDTO {

    /**
     * 仓库标识。
     */
    private Long id;

    /**
     * 仓库代码。
     */
    @NotBlank(message = "仓库代码不能为空")
    @Size(max = 64, message = "仓库代码不能超过64个字符")
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    @NotBlank(message = "仓库名称不能为空")
    @Size(max = 100, message = "仓库名称不能超过100个字符")
    private String warehouseName;

    /**
     * 所属组织标识。
     */
    @NotNull(message = "所属组织不能为空")
    private Long orgId;

    /**
     * 所属组织代码。
     */
    @Size(max = 64, message = "组织代码不能超过64个字符")
    private String orgCode;

    /**
     * 所属组织名称。
     */
    @Size(max = 100, message = "组织名称不能超过100个字符")
    private String orgName;

    /**
     * 仓库地址。
     */
    @Size(max = 255, message = "仓库地址不能超过255个字符")
    private String warehouseAddress;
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
