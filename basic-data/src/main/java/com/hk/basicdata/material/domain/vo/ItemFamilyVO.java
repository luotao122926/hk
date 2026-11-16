package com.hk.basicdata.material.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料组信息响应对象。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Getter
@Setter
public class ItemFamilyVO extends BaseVO {

    /**
     * 物料组标识。
     */
    private Long id;

    /**
     * 物料组编码。
     */
    private String itemFamilyCode;

    /**
     * 物料组名称。
     */
    private String itemFamilyName;

    /**
     * 聚合层级。
     */
    private Integer aggLevel;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
