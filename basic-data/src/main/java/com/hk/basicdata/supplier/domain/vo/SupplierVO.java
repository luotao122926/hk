package com.hk.basicdata.supplier.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 供应商响应对象。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Getter
@Setter
public class SupplierVO extends BaseVO {

    /**
     * 供应商标识。
     */
    private Long id;

    /**
     * 供应商唯一编码。
     */
    private String supplierCode;

    /**
     * 供应商名称。
     */
    private String supplierName;

    /**
     * 供应商类别。
     */
    private String supplierType;

    /**
     * 供应商等级，仅作为管理属性。
     */
    private String supplierGrade;

    /**
     * 所属组织标识，可空。
     */
    private Long orgId;

    /**
     * 所属组织编码快照，可空。
     */
    private String orgCode;

    /**
     * 所属组织名称快照，可空。
     */
    private String orgName;

    /**
     * 数据状态。
     */
    private String status;

}
