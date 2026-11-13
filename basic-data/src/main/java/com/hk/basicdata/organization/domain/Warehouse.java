package com.hk.basicdata.organization.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 仓库信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:36:00
 */
@Getter
@Setter
@TableName("warehouse")
public class Warehouse extends BaseEntity {

    /**
     * 仓库代码。
     */
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    private String warehouseName;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织代码。
     */
    private String orgCode;

    /**
     * 所属组织名称。
     */
    private String orgName;

    /**
     * 仓库地址。
     */
    private String warehouseAddress;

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
