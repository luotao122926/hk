package com.hk.basicdata.material.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 标准BOM数据响应对象。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@Getter
@Setter
public class BomVO extends BaseVO {

    /**
     * BOM标识。
     */
    private Long id;

    /**
     * 物料标识快照。
     */
    private Long materialId;

    /**
     * 物料编码。
     */
    private String materialCode;

    /**
     * 物料名称。
     */
    private String materialName;

    /**
     * BOM物料。
     */
    private ItemVO material;

    /**
     * 父件物料标识快照。
     */
    private Long parentMaterialId;

    /**
     * 父件编码。
     */
    private String parentMaterialCode;

    /**
     * 父件名称。
     */
    private String parentMaterialName;

    /**
     * BOM父件物料。
     */
    private ItemVO parentMaterial;

    /**
     * BOM用量。
     */
    private BigDecimal quantity;

    /**
     * 版本号。
     */
    private String version;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;

}
