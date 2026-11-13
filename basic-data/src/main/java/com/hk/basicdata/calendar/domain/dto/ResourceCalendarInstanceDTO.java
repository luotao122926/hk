package com.hk.basicdata.calendar.domain.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.*;
import com.hk.common.core.validation.EnumValue;
import com.hk.basicdata.calendar.enums.CalendarObjectType;

/**
 * 资源日历实例请求与查询对象。
 *
 * @author hk
 * @date 2026-11-11
 */
@Getter
@Setter
public class ResourceCalendarInstanceDTO extends BaseQueryDTO {

    /**
     * 对象类型。
     */
    @NotBlank(message = "对象类型不能为空")
    @EnumValue(value = CalendarObjectType.class, useCode = true, message = "对象类型只能为资源池或资源")
    private String objectType;

    /**
     * 对象标识。
     */
    @NotNull(message = "对象标识不能为空")
    private Long objectId;

    /**
     * 对象编码。
     */
    @NotBlank(message = "对象编码不能为空")
    @Size(max = 20, message = "对象编码不能超过20个字符")
    private String objectCode;

    /**
     * 对象名称。
     */
    @Size(max = 100, message = "对象名称不能超过100个字符")
    private String objectName;

    /**
     * 日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "日期不能为空")
    private LocalDate calDate;

    /**
     * 有效可用小时数。
     */
    @NotNull(message = "有效可用小时数不能为空")
    @DecimalMin(value = "0", message = "有效可用小时数不能小于0")
    @Digits(integer = 6, fraction = 6, message = "有效可用小时数最多6位整数和6位小数")
    private BigDecimal effectiveAvailableHours;

    /**
     * 日期内可用时间。
     */
    @Size(max = 2000, message = "日期内可用时间不能超过2000个字符")
    private String generatedAt;

    /**
     * 查询开始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate calDateStart;

    /**
     * 查询结束日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate calDateEnd;

    /**
     * 校验启停状态。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = com.hk.common.core.enums.CommonStatus.class, useCode = true, message = "状态只能为0或1")
    public String getStatus() { return super.getStatus(); }

    /**
     * 校验备注长度。
     *
     * @return 备注文本
     */
    @Override
    @Size(max = 500, message = "备注不能超过500个字符")
    public String getRemark() { return super.getRemark(); }

    /**
     * 校验查询时间范围。
     *
     * @return 日期范围是否有效
     */
    @AssertTrue(message = "查询结束时间不能早于开始时间")
    public boolean isDateRangeValid() {
        return (calDateStart == null || calDateEnd == null || !calDateEnd.isBefore(calDateStart));
    }
}
