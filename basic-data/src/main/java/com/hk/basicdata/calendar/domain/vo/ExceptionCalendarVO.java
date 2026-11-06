package com.hk.basicdata.calendar.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 异常日历视图对象。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
public class ExceptionCalendarVO extends BaseVO {

    /**
     * 记录标识。
     */
    private Long id;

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

    /**
     * 启停状态。
     */
    private String status;
}
