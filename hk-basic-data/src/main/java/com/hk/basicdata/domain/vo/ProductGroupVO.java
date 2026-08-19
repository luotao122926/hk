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
public class ProductGroupVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 产品组标识。
     */
    private Long id;

    /**
     * 产品组代码。
     */
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    private String productGroupName;

    /**
     * 是否启用自定义规格，0表示否，1表示是。
     */
    private String customSpecEnabled;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
