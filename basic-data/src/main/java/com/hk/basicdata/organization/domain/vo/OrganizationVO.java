package com.hk.basicdata.organization.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

/**
 * 组织信息响应对象。
 *
 * @author hk
 * @date 2026-08-18 16:26:00
 */
@Getter
@Setter
public class OrganizationVO extends BaseVO {

    /**
     * 组织标识。
     */
    private Long id;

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
     * 上级组织。
     */
    private OrganizationVO parent;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;

    /**
     * 组织层级，取值为1至99。
     */
    private Integer orgLevel;

    /**
     * 下级组织，树形接口使用，叶节点返回空集合。
     */
    private List<OrganizationVO> children = new ArrayList<>();

}
