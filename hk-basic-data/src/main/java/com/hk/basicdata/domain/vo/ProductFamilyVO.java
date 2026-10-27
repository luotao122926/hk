package com.hk.basicdata.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组信息响应对象。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Getter
@Setter
public class ProductFamilyVO extends BaseVO {

    /**
     * 产品组标识。
     */
    private Long id;

    /**
     * 产品组编码。
     */
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    private String productFamilyName;

    /**
     * 聚合层级。
     */
    private Integer aggLevel;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
