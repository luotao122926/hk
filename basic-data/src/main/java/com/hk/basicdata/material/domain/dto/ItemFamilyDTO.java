package com.hk.basicdata.material.domain.dto;

import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料组信息请求对象。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Getter
@Setter
public class ItemFamilyDTO extends BaseQueryDTO {

    /**
     * 物料组编码。
     */
    @NotBlank(message = "物料组编码不能为空")
    @Size(max = 20, message = "物料组编码不能超过20个字符")
    private String itemFamilyCode;

    /**
     * 物料组名称。
     */
    @NotBlank(message = "物料组名称不能为空")
    @Size(max = 50, message = "物料组名称不能超过50个字符")
    private String itemFamilyName;

    /**
     * 聚合层级，取值为1至99的整数。
     */
    @NotNull(message = "聚合层级不能为空")
    @Min(value = 1, message = "聚合层级不能小于1")
    @Max(value = 99, message = "聚合层级不能大于99")
    private Integer aggLevel;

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
