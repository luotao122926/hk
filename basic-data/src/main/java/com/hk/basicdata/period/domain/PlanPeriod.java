package com.hk.basicdata.period.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * 全局唯一的计划周期配置，区间边界由冻结期和展望期顺序计算。
 *
 * @author hk
 * @date 2026-11-16 10:00:00
 */
@Getter
@Setter
@TableName("plan_period")
public class PlanPeriod extends BaseEntity {

    /**
     * 全局单例标识，固定为一，不接受客户端修改。
     */
    private Integer singletonKey;

    /**
     * 周期开始日期，包含当天。
     */
    private LocalDate startDate;

    /**
     * 冻结期时长，零表示不设置冻结区。
     */
    private Integer frozenDuration;

    /**
     * 冻结期单位编码。
     */
    private String frozenUnit;

    /**
     * 展望期时长，必须大于零。
     */
    private Integer outlookDuration;

    /**
     * 展望期单位编码。
     */
    private String outlookUnit;
}
