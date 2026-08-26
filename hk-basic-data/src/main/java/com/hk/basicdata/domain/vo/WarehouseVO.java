package com.hk.basicdata.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 仓库信息响应对象。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
@Getter
@Setter
public class WarehouseVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 仓库标识。
     */
    private Long id;

    /**
     * 仓库代码。
     */
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    private String warehouseName;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织代码。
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
     * 仓库地址。
     */
    private String warehouseAddress;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
