package com.hk.basicdata.material.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料组规格响应对象。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Getter
@Setter
public class ItemGroupSpecificationVO extends BaseVO {

    /**
     * 物料组规格标识。
     */
    private Long id;

    /**
     * 物料组标识。
     */
    private Long itemGroupId;

    /**
     * 物料组代码。
     */
    private String itemGroupCode;

    /**
     * 物料组名称。
     */
    private String itemGroupName;

    /**
     * 所属物料组。
     */
    private ItemFamilyVO itemFamily;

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
