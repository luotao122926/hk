package com.hk.basicdata.material.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组规格响应对象。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Getter
@Setter
public class ProductGroupSpecificationVO extends BaseVO {

    /**
     * 产品组规格标识。
     */
    private Long id;

    /**
     * 产品组标识。
     */
    private Long productGroupId;

    /**
     * 产品组代码。
     */
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    private String productGroupName;

    /**
     * 所属产品组。
     */
    private ProductFamilyVO productFamily;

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
