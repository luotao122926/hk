package com.hk.mps.outsourcing.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 外协限额数据库实体。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Getter
@Setter
@TableName("outsourcing_quota")
public class OutsourcingQuota extends BaseEntity {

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
}
