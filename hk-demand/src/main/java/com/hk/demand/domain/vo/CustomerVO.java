package com.hk.demand.domain.vo;

import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.web.domain.BaseVO;

/**
 * 客户信息视图对象。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class CustomerVO extends BaseVO {

    /**
     * 客户信息标识。
     */
    private Long id;

    /**
     * 客户编码。
     */
    private String customerCode;

    /**
     * 客户名称。
     */
    private String customerName;

    /**
     * 客户等级。
     */
    private String customerGrade;

    /**
     * 是否启用。
     */
    private String enabledFlag;

    /**
     * 联系方式。
     */
    private String contactPhone;

    /**
     * 客户地址。
     */
    private String address;

    /**
     * 数据状态。
     */
    private String status;
}
