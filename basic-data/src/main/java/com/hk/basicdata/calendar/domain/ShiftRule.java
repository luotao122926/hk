package com.hk.basicdata.calendar.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 班次规则数据库实体。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@Getter
@Setter
@TableName("shift_rule")
public class ShiftRule extends BaseEntity {

    /**
     * 班次编码。
     */
    private String shiftCode;

    /**
     * 班次名称。
     */
    private String shiftName;

    /**
     * 起始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 截止日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 每天班次时长（小时）。
     */
    private BigDecimal shiftHoursPerDay;
}
