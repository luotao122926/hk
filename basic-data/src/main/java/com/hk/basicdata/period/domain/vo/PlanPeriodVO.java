package com.hk.basicdata.period.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 计划周期配置及计算后的区间视图，日期范围均包含首尾日期。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
@Getter
@Setter
public class PlanPeriodVO {

    /**
     * 周期开始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    /**
     * 冻结期时长。
     */
    private Integer frozenDuration;

    /**
     * 冻结期单位。
     */
    private String frozenUnit;

    /**
     * 展望期时长。
     */
    private Integer outlookDuration;

    /**
     * 展望期单位。
     */
    private String outlookUnit;

    /**
     * 冻结区开始日期，未冻结时为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate frozenStartDate;

    /**
     * 冻结区结束日期，未冻结时为空。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate frozenEndDate;

    /**
     * 展望区开始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate outlookStartDate;

    /**
     * 展望区结束日期，同时也是整个周期的结束日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    /**
     * 冻结区自然日数。
     */
    private Long frozenDays;

    /**
     * 展望区自然日数。
     */
    private Long outlookDays;

    /**
     * 整个周期的自然日数。
     */
    private Long totalDays;

    /**
     * 最后修改人。
     */
    private String updateBy;

    /**
     * 毫秒精度修改时间，保存时原样回传用于并发校验。
     */
    private String updateTime;

    /**
     * 周期备注。
     */
    private String remark;
}
