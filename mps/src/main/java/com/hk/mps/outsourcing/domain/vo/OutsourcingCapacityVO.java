package com.hk.mps.outsourcing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 外协产能接口响应。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Getter
@Setter
public class OutsourcingCapacityVO extends BaseVO {

    /**
     * 默认技术主键。
     */
    private Long id;

    /**
     * 厂家供应商默认主键，每个供应商一条产能记录。
     */
    private Long supplierId;

    /**
     * 厂家编码快照。
     */
    private String supplierCode;

    /**
     * 厂家名称快照。
     */
    private String supplierName;

    /**
     * 厂家所属组织标识快照，可空。
     */
    private Long supplierOrgId;

    /**
     * 厂家所属组织编码快照，导入时用于区分重码厂家。
     */
    private String supplierOrgCode;

    /**
     * 厂家所属组织名称快照。
     */
    private String supplierOrgName;

    /**
     * 产能类型枚举编码。
     */
    private String capacityType;

    /**
     * 每日产能数量，无限产能为空。
     */
    private BigDecimal capacityValue;

    /**
     * 产能计量单位，无限产能为空。
     */
    private String unit;

    /**
     * 交付周期天数，零表示当天。
     */
    private Integer leadTimeDays;

    /**
     * 公共启停状态。
     */
    private String status;
}
