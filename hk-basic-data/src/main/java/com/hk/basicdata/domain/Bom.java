package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 标准BOM数据实体。
 *
 * @author hk
 * @date 2026-08-26 16:00:00
 */
@Getter
@Setter
@TableName("bom")
public class Bom extends BaseEntity {

    /**
     * BOM标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物料标识快照。
     */
    private Long materialId;

    /**
     * 物料编码。
     */
    private String materialCode;

    /**
     * 物料名称。
     */
    private String materialName;

    /**
     * 父件物料标识快照。
     */
    private Long parentMaterialId;

    /**
     * 父件编码。
     */
    private String parentMaterialCode;

    /**
     * 父件名称。
     */
    private String parentMaterialName;

    /**
     * BOM用量。
     */
    private BigDecimal quantity;

    /**
     * 版本号。
     */
    private String version;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

}
