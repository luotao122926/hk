package com.hk.basicdata.api.domain.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * 跨服务使用的厂家及所属组织快照。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Getter
@Setter
public class SupplierApiVO {

    /**
     * 供应商默认技术主键。
     */
    private Long id;

    /**
     * 供应商编码。
     */
    private String supplierCode;

    /**
     * 供应商名称。
     */
    private String supplierName;

    /**
     * 供应商所属组织标识，可空。
     */
    private Long orgId;

    /**
     * 供应商所属组织编码，可空。
     */
    private String orgCode;

    /**
     * 供应商所属组织名称，可空。
     */
    private String orgName;
}
