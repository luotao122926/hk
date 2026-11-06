package com.hk.basicdata.calendar.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 异常日历数据库实体。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
@TableName("exception_calendar")
public class ExceptionCalendar extends BaseEntity {

    /**
     * 资源标识。
     */
    private Long resourceId;

    /**
     * 资源编码。
     */
    private String resourceCode;

    /**
     * 资源名称。
     */
    private String resourceName;

    /**
     * 规则。
     */
    private String rule;

    /**
     * 维护保养时长（小时）。
     */
    private BigDecimal maintenanceHours;

    /**
     * 来源。
     */
    private String sourceType;
}
