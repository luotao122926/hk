package com.hk.basicdata.calendar.domain.vo;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;

/**
 * 资源日历实例返回对象。
 *
 * @author hk
 * @date 2026-11-11
 */
@Getter
@Setter
public class ResourceCalendarInstanceVO extends BaseVO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 对象类型。
     */
    private String objectType;

    /**
     * 对象标识。
     */
    private Long objectId;

    /**
     * 对象编码。
     */
    private String objectCode;

    /**
     * 对象名称。
     */
    private String objectName;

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
     * 日期内可用时间。
     */
    private String generatedAt;
}
