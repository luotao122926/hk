package com.hk.basicdata.calendar.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 班组日历实例数据库实体。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Getter
@Setter
@TableName("shift_group_calendar_instance")
public class ShiftGroupCalendarInstance extends BaseEntity {

    /**
     * 班次规则编码。
     */
    private String shiftRuleCode;

    /**
     * 班次规则名称。
     */
    private String shiftRuleName;

    /**
     * 日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate calDate;

    /**
     * 有效可用小时数。
     */
    private BigDecimal effectiveAvailableHours;

    /**
     * 班次规则标识。
     */
    private Long shiftRuleId;

    /**
     * 日期内可用时间。
     */
    private String generatedAt;

}
