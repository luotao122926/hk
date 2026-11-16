package com.hk.basicdata.material.domain.dto;

import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料组规格请求对象。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Getter
@Setter
public class ItemGroupSpecificationDTO extends BaseQueryDTO {

    /**
     * 物料组标识。
     */
    @NotNull(message = "物料组不能为空")
    private Long itemGroupId;

    /**
     * 物料组代码。
     */
    @Size(max = 64, message = "物料组代码不能超过64个字符")
    private String itemGroupCode;

    /**
     * 物料组名称。
     */
    @Size(max = 100, message = "物料组名称不能超过100个字符")
    private String itemGroupName;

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
