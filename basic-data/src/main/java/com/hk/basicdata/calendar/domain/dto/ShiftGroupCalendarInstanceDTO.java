package com.hk.basicdata.calendar.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 班组日历实例请求与查询对象。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Getter
@Setter
public class ShiftGroupCalendarInstanceDTO extends BaseQueryDTO {

    /**
     * 班次规则编码。
     */
    @Size(max = 20, message = "班次规则编码不能超过20个字符")
    private String shiftRuleCode;

    /**
     * 班次规则名称。
     */
    @Size(max = 100, message = "班次规则名称不能超过100个字符")
    private String shiftRuleName;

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
     * 班次规则标识。
     */
    @NotNull(message = "班次规则标识不能为空")
    private Long shiftRuleId;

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
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0或1")
    public String getStatus() {
        return super.getStatus();
    }

    /**
     * 校验备注长度。
     *
     * @return 备注内容
     */
    @Override
    @Size(max = 500, message = "备注不能超过500个字符")
    public String getRemark() {
        return super.getRemark();
    }

    /**
     * 校验查询日期范围。
     *
     * @return 日期范围是否有效
     */
    @AssertTrue(message = "查询结束日期不能早于开始日期")
    public boolean isDateRangeValid() {
        return calDateStart == null || calDateEnd == null || !calDateEnd.isBefore(calDateStart);
    }
}
