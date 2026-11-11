package com.hk.basicdata.calendar.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 班次规则视图对象。
 *
 * @author hk
 * @date 2026-11-11 10:11:36
 */
@Getter
@Setter
public class ShiftRuleVO extends BaseVO {

    /**
     * 班次编码。
     */
    private String shiftCode;

    /**
     * 班次名称。
     */
    private String shiftName;

    /**
     * 记录标识。
     */
    private Long id;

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

    /**
     * 启停状态。
     */
    private String status;
}
