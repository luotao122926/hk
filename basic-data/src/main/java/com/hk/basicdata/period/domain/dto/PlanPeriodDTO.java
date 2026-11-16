package com.hk.basicdata.period.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.basicdata.period.enums.PlanPeriodUnit;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 计划周期预览与保存参数，结束日期不作为可写配置。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
@Getter
@Setter
public class PlanPeriodDTO extends BaseDTO {

    /**
     * 周期开始日期，包含当天。
     */
    @NotNull(message = "周期开始日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 冻结期时长，允许为零。
     */
    @NotNull(message = "冻结期时长不能为空")
    @Min(value = 0, message = "冻结期时长不能小于零")
    private Integer frozenDuration;

    /**
     * 冻结期单位，支持日、周、月、年。
     */
    @NotBlank(message = "冻结期单位不能为空")
    @EnumValue(value = PlanPeriodUnit.class, message = "冻结期单位必须为日、周、月或年")
    private String frozenUnit;

    /**
     * 展望期时长，必须大于零。
     */
    @NotNull(message = "展望期时长不能为空")
    @Min(value = 1, message = "展望期时长必须大于零")
    private Integer outlookDuration;

    /**
     * 展望期单位，支持日、周、月、年。
     */
    @NotBlank(message = "展望期单位不能为空")
    @EnumValue(value = PlanPeriodUnit.class, message = "展望期单位必须为日、周、月或年")
    private String outlookUnit;

    /**
     * 读取配置时的修改时间，仅用于防止覆盖其他用户已经保存的调整。
     */
    private String expectedUpdateTime;

    /**
     * 限制继承的备注长度，避免数据库截断。
     *
     * @return 周期备注
     */
    @Override
    @Size(max = 500, message = "备注不能超过500个字符")
    public String getRemark() {
        return super.getRemark();
    }
}
