package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 班次规则请求及查询对象。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
public class ShiftRuleDTO extends BaseDTO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    @NotBlank(message = "资源池编码不能为空")
    @Size(max = 20, message = "资源池编码不能超过20个字符")
    private String poolCode;

    /**
     * 资源池名称。
     */
    @Size(max = 100, message = "资源池名称不能超过100个字符")
    private String poolName;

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
    @NotNull(message = "每天班次时长（小时）不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "每天班次时长（小时）必须大于0")
    @Digits(integer = 5, fraction = 4, message = "每天班次时长（小时）最多5位整数和4位小数")
    private BigDecimal shiftHoursPerDay;

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 起始日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDateStart;

    /**
     * 起始日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDateEnd;

    /**
     * 截止日期查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDateStart;

    /**
     * 截止日期查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDateEnd;

    /**
     * 创建时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeStart;

    /**
     * 创建时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;

    /**
     * 更新时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeStart;

    /**
     * 更新时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeEnd;

    /**
     * 校验已填写的生效日期顺序，空日期表示默认规则。
     *
     * @return 截止日期不早于起始日期时返回真
     */
    @AssertTrue(message = "截止日期不能早于起始日期")
    public boolean isDateRangeValid() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    /**
     * 校验通用启停状态。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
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
}
