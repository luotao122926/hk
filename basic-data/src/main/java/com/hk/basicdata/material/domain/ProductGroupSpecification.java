package com.hk.basicdata.material.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组规格实体。
 *
 * @author hk
 * @date 2026-08-19 09:35:00
 */
@Getter
@Setter
@TableName("product_group_specification")
public class ProductGroupSpecification extends BaseEntity {

    /**
     * 产品组标识。
     */
    private Long productGroupId;

    /**
     * 产品组代码。
     */
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    private String productGroupName;

    /**
     * 规格名称。
     */
    private String specification;

    /**
     * 规格数据。
     */
    private String specificationData;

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
