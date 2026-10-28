package com.hk.demand.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;

/**
 * 其他需求请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class DemandDTO extends BaseDTO {

    /**
     * 其他需求标识。
     */
    private Long id;

    /**
     * 需求行编号。
     */
    @Size(max = 20, message = "需求行编号不能超过20个字符")
    private String demandRowId;

    /**
     * 计划单元编号。
     */
    @NotBlank(message = "计划单元编号不能为空")
    @Size(max = 20, message = "计划单元编号不能超过20个字符")
    private String planUnitId;

    /**
     * 需求版本。
     */
    @Size(max = 20, message = "需求版本不能超过20个字符")
    private String demandVersion;

    /**
     * 需求开始时间。
     */
    @NotNull(message = "需求开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandStartDate;

    /**
     * 需求完成时间。
     */
    @NotNull(message = "需求完成时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandEndDate;

    /**
     * 需求数量。
     */
    @NotNull(message = "需求数量不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "需求数量必须大于0")
    @Digits(integer = 16, fraction = 4, message = "需求数量最多16位整数、4位小数")
    private BigDecimal demandQty;

    /**
     * 客户信息。
     */
    @Size(max = 2, message = "客户信息不能超过2个字符")
    private String customerRef;

    /**
     * 优先级。
     */
    @Min(value = 0, message = "优先级不能小于0")
    @Max(value = 99, message = "优先级不能超过99")
    private Integer priority;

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
     * 需求开始时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandStartDateStart;

    /**
     * 需求开始时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandStartDateEnd;

    /**
     * 需求完成时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandEndDateStart;

    /**
     * 需求完成时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date demandEndDateEnd;

    /**
     * 校验需求日期区间。
     *
     * @return 开始时间不晚于完成时间时为真
     */
    @AssertTrue(message = "需求开始时间不能晚于需求完成时间")
    public boolean isDateRangeValid() {
        return demandStartDate == null || demandEndDate == null || !demandStartDate.after(demandEndDate);
    }
    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
