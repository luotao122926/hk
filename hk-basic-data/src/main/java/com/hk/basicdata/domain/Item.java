package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料主数据信息实体。
 *
 * @author hk
 * @date 2026-08-18 16:58:43
 */
@Getter
@Setter
@TableName("item")
public class Item extends BaseEntity {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 物料标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物料代码。
     */
    private String materialCode;

    /**
     * 物料名称。
     */
    private String materialName;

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
     * 是否具有制造属性，0表示否，1表示是。
     */
    private String manufacturingEnabled;

    /**
     * 是否具有采购属性，0表示否，1表示是。
     */
    private String purchasingEnabled;

    /**
     * 物料类别。
     */
    private String materialCategory;

    /**
     * 计量单位。
     */
    private String unit;

    /**
     * 物料等级。
     */
    private Integer grade;

    /**
     * 包装类型。
     */
    private String packagingType;

    /**
     * 制造周期。
     */
    private Integer manufacturingCycle;

    /**
     * 采购周期。
     */
    private Integer purchasingCycle;

    /**
     * 是否为关键物料，0表示否，1表示是。
     */
    private String keyMaterial;

    /**
     * 是否启用自定义规格，0表示否，1表示是。
     */
    private String customSpecEnabled;

    /**
     * 物料优先级，数值越小优先级越高。
     */
    private Integer priority;

    /**
     * 有效期开始时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validStartTime;

    /**
     * 有效期结束时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime validEndTime;

    /**
     * 启用状态，0表示启用，1表示停用。
     */
    private String status;
}
