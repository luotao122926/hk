package com.hk.basicdata.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 产线信息响应对象。
 *
 * @author hk
 * @date 2026-08-18 00:00:00
 */
@Getter
@Setter
public class ProductionLineVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 产线标识。
     */
    private Long id;

    /**
     * 产线编码。
     */
    private String lineCode;

    /**
     * 产线名称。
     */
    private String lineName;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织编码。
     */
    private String orgCode;

    /**
     * 所属组织名称。
     */
    private String orgName;

    /**
     * 所属组织。
     */
    private OrganizationVO organization;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
