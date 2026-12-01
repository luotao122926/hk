package com.hk.basicdata.organization.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import com.hk.basicdata.organization.enums.OrganizationType;

/**
 * 组织信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Getter
@Setter
@TableName("production_org")
public class Organization extends BaseEntity {

    /**
     * 组织代码。
     */
    private String orgCode;

    /**
     * 组织名称。
     */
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
    private String parentOrgCode;

    /**
     * 上级组织名称快照。
     */
    private String parentOrgName;

    /**
     * 组织层级，取值为1至99。
     */
    private Integer orgLevel;

    /**
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
