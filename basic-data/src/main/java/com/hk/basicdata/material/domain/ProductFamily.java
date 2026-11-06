package com.hk.basicdata.material.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:47:34
 */
@Getter
@Setter
@TableName("product_family")
public class ProductFamily extends BaseEntity {

    /**
     * 产品组编码。
     */
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    private String productFamilyName;

    /**
     * 聚合层级，取值为1至99的整数。
     */
    private Integer aggLevel;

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
