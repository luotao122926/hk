package com.hk.basicdata.domain.dto;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组信息请求对象。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Getter
@Setter
public class ProductFamilyDTO extends BaseDTO {

    /**
     * 产品组标识。
     */
    private Long id;

    /**
     * 产品组编码。
     */
    @NotBlank(message = "产品组编码不能为空")
    @Size(max = 20, message = "产品组编码不能超过20个字符")
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    @NotBlank(message = "产品组名称不能为空")
    @Size(max = 50, message = "产品组名称不能超过50个字符")
    private String productFamilyName;

    /**
     * 是否启用，取值为是或否。
     */
    @NotBlank(message = "是否启用不能为空")
    @EnumValue(value = YesOrNo.class, useValue = true, message = "是否启用只能为是或否")
    private String enabledFlag;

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
