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
 * 物料规格请求对象。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Getter
@Setter
public class ItemSpecificationDTO extends BaseDTO {

    /**
     * 物料规格标识。
     */
    private Long id;

    /**
     * 物料标识。
     */
    @NotNull(message = "物料不能为空")
    private Long itemId;

    /**
     * 物料代码。
     */
    @Size(max = 64, message = "物料代码不能超过64个字符")
    private String itemCode;

    /**
     * 物料名称。
     */
    @Size(max = 100, message = "物料名称不能超过100个字符")
    private String itemName;

    /**
     * 物料类型。
     */
    @Size(max = 32, message = "物料类型不能超过32个字符")
    private String materialType;

    /**
     * 物料来源。
     */
    @Size(max = 64, message = "物料来源不能超过64个字符")
    private String materialSource;

    /**
     * 规格名称。
     */
    @NotBlank(message = "规格不能为空")
    @Size(max = 255, message = "规格不能超过255个字符")
    private String specification;

    /**
     * 规格数据。
     */
    @Size(max = 10000, message = "规格数据不能超过10000个字符")
    private String specificationData;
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
