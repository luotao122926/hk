package com.hk.basicdata.calendar.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;


/**
 * 假日规则数据库实体。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
@TableName("holiday_rule")
public class HolidayRule extends BaseEntity {

    /**
     * 组织标识。
     */
    private Long orgId;

    /**
     * 组织编码。
     */
    private String orgCode;

    /**
     * 组织名称。
     */
    private String orgName;

    /**
     * 规则。
     */
    private String holidayRule;

    /**
     * 是否假日。
     */
    private String isHolidayFlag;
}
