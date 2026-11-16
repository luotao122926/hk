package com.hk.basicdata.supplier.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 供应商主数据实体。
 *
 * @author hk
 * @date 2026-11-13 17:00:00
 */
@Getter
@Setter
@TableName("supplier")
public class Supplier extends BaseEntity {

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

}
