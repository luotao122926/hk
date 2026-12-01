package com.hk.basicdata.organization.domain.dto;

import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import com.hk.basicdata.organization.enums.OrganizationType;

/**
 * 组织信息请求对象。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Getter
@Setter
public class OrganizationDTO extends BaseQueryDTO {

    /**
     * 组织代码。
     */
    @NotBlank(message = "组织代码不能为空")
    @Size(max = 20, message = "组织代码不能超过20个字符")
    private String orgCode;

    /**
     * 组织名称。
     */
    @NotBlank(message = "组织名称不能为空")
    @Size(max = 50, message = "组织名称不能超过50个字符")
    private String orgName;

    /**
     * 组织类型，集团、子公司或生产部门；历史未分类数据可为空。
     */
    @EnumValue(value = OrganizationType.class, useCode = true, message = "组织类型不合法")
    private String orgType;

    /**
     * 上级组织标识快照。
     */
    private Long parentOrgId;

    /**
     * 上级组织编码，空值表示根组织。
     */
    @Size(max = 20, message = "上级组织编码不能超过20个字符")
    private String parentOrgCode;

    /**
     * 上级组织名称快照。
     */
    private String parentOrgName;

    /**
     * 组织层级，取值为1至99。
     */
    @NotNull(message = "组织层级不能为空")
    @Min(value = 1, message = "组织层级不能小于1")
    @Max(value = 99, message = "组织层级不能超过99")
    private Integer orgLevel;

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
