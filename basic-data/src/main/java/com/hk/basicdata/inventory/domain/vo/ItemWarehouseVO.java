package com.hk.basicdata.inventory.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料仓库关系响应对象。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Getter
@Setter
public class ItemWarehouseVO extends BaseVO {

    /**
     * 关系记录标识。
     */
    private Long id;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 仓库标识。
     */
    private Long warehouseId;

    /**
     * 仓库编码。
     */
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    private String warehouseName;

    /**
     * 生产组织标识。
     */
    private Long orgId;

    /**
     * 生产组织编码。
     */
    private String orgCode;

    /**
     * 生产组织名称。
     */
    private String orgName;

    /**
     * 状态，0启用、1停用。
     */
    private String status;
}
