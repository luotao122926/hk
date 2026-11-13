package com.hk.basicdata.material.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 物料规格实体。
 *
 * @author hk
 * @date 2026-08-19 10:00:00
 */
@Getter
@Setter
@TableName("item_specification")
public class ItemSpecification extends BaseEntity {

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料代码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 物料类型。
     */
    private String materialType;

    /**
     * 物料来源。
     */
    private String materialSource;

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
