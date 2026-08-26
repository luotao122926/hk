package com.hk.basicdata.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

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
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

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
     * 上级组织标识，0表示根组织。
     */
    private Long parentId;

    /**
     * 上级组织。
     */
    private OrganizationVO parent;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
