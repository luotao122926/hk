package com.hk.basicdata.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料规格响应对象。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Getter
@Setter
public class ItemSpecificationVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 物料规格标识。
     */
    private Long id;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料代码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 所属物料。
     */
    private ItemVO item;

    /**
     * 物料类型。
     */
    private String materialType;

    /**
     * 物料来源。
     */
    private String materialSource;

    /**
     * 规格名称。
     */
    private String specification;

    /**
     * 规格数据。
     */
    private String specificationData;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
