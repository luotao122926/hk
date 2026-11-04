package com.hk.basicdata.calendar.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;


/**
 * 假日规则视图对象。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Getter
@Setter
public class HolidayRuleVO extends BaseVO {

    /**
     * 记录标识。
     */
    private Long id;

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

    /**
     * 启停状态。
     */
    private String status;
}
