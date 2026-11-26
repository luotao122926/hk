package com.hk.basicdata.api.domain.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 跨服务使用的生产组织编码及名称快照。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Getter
@Setter
public class OrganizationApiVO {

    /**
     * 生产组织的默认技术主键，用于关联快照持久化。
     */
    private Long id;

    /**
     * 组织编码。
     */
    private String orgCode;

    /**
     * 组织名称。
     */
    private String orgName;
}
