package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 组织信息请求对象。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Getter
@Setter
public class OrganizationDTO extends BaseDTO {

    /**
     * 组织标识。
     */
    private Long id;

    /**
     * 组织代码。
     */
    @NotBlank(message = "组织代码不能为空")
    @Size(max = 64, message = "组织代码不能超过64个字符")
    private String orgCode;

    /**
     * 组织名称。
     */
    @NotBlank(message = "组织名称不能为空")
    @Size(max = 100, message = "组织名称不能超过100个字符")
    private String orgName;

    /**
     * 上级组织标识，0表示根组织。
     */
    @NotNull(message = "上级组织不能为空")
    private Long parentId;
}
