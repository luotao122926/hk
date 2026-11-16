package com.hk.basicdata.demand.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 其他需求实体。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
@TableName("demand")
public class Demand extends BaseEntity {

    /**
     * 需求行编号。
     */
    private String demandRowId;

    /**
     * 计划单元标识。
     */
    private Long planUnitId;

    /**
     * 需求版本。
     */
    private String demandVersion;

    /**
     * 需求开始时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandStartDate;

    /**
     * 需求完成时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandEndDate;

    /**
     * 需求数量。
     */
    private BigDecimal demandQty;

    /**
     * 客户信息。
     */
    private String customerRef;

    /**
     * 优先级。
     */
    private Integer priority;

    /**
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
