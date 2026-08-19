package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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
public class ProductGroupDTO extends BaseDTO {

    /**
     * 产品组标识。
     */
    private Long id;

    /**
     * 产品组代码。
     */
    @NotBlank(message = "产品组代码不能为空")
    @Size(max = 64, message = "产品组代码不能超过64个字符")
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    @NotBlank(message = "产品组名称不能为空")
    @Size(max = 100, message = "产品组名称不能超过100个字符")
    private String productGroupName;

    /**
     * 是否启用自定义规格，0表示否，1表示是。
     */
    @NotBlank(message = "是否启用自定义规格不能为空")
    @Pattern(regexp = "[01]", message = "是否启用自定义规格取值不正确")
    private String customSpecEnabled;
}
