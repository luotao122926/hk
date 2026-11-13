package com.hk.basicdata.planning.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 计划地点实体。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Getter
@Setter
@TableName("plan_location")
public class PlanLocation extends BaseEntity {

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
     * 获取业务状态，并按当前业务规则校验。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}

