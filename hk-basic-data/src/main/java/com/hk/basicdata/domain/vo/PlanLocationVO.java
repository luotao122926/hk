package com.hk.basicdata.domain.vo;

import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.web.domain.BaseVO;

/**
 * 计划地点视图对象。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
public class PlanLocationVO extends BaseVO {

    /**
     * 计划地点标识。
     */
    private Long id;

    /**
     * 计划地点代码。
     */
    private String planLocationCode;

    /**
     * 地点名称。
     */
    private String locationName;

    /**
     * 地点类型，工厂、仓或DC。
     */
    private String locationType;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织编码，空值表示多组织挂点。
     */
    private String orgCode;

    /**
     * 所属组织名称。
     */
    private String orgName;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

    /**
     * 数据状态，0启用、1停用。
     */
    private String status;
}

