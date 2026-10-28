package com.hk.basicdata.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 标准BOM数据请求对象。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@Getter
@Setter
public class BomDTO extends BaseDTO {

    /**
     * BOM标识。
     */
    private Long id;

    /**
     * 物料标识快照。
     */
    private Long materialId;

    /**
     * 物料编码。
     */
    @NotBlank(message = "物料编码不能为空")
    @Size(max = 64, message = "物料编码不能超过64个字符")
    private String materialCode;

    /**
     * 物料名称。
     */
    @NotBlank(message = "物料名称不能为空")
    @Size(max = 100, message = "物料名称不能超过100个字符")
    private String materialName;

    /**
     * 父件物料标识快照。
     */
    private Long parentMaterialId;

    /**
     * 父件编码。
     */
    @NotBlank(message = "父件编码不能为空")
    @Size(max = 64, message = "父件编码不能超过64个字符")
    private String parentMaterialCode;

    /**
     * 父件名称。
     */
    @NotBlank(message = "父件名称不能为空")
    @Size(max = 100, message = "父件名称不能超过100个字符")
    private String parentMaterialName;

    /**
     * BOM用量。
     */
    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.000001", message = "数量必须大于0")
    private BigDecimal quantity;

    /**
     * 版本号。
     */
    @NotBlank(message = "版本号不能为空")
    @Size(max = 64, message = "版本号不能超过64个字符")
    private String version;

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
