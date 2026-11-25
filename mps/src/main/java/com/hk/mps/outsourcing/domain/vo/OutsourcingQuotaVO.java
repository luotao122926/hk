package com.hk.mps.outsourcing.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 外协限额接口响应。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Getter
@Setter
public class OutsourcingQuotaVO extends BaseVO {

    /**
     * 默认技术主键。
     */
    private Long id;

    /**
     * 公司编码，来源为生产组织编码。
     */
    private String companyCode;

    /**
     * 公司名称，保存生产组织名称快照。
     */
    private String companyName;

    /**
     * 单月外协数量上限。
     */
    private BigDecimal monthlyLimit;

    /**
     * 数量单位编码。
     */
    private String unit;

    /**
     * 公共启停状态。
     */
    private String status;
}
