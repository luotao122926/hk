package com.hk.basicdata.domain;

import com.hk.basicdata.api.enums.MaterialCategory;
import com.hk.basicdata.api.enums.ItemMakeOrBuy;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.hk.common.core.web.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 物料主数据实体。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
@Getter
@Setter
@TableName("item")
public class Item extends BaseEntity {

    /**
     * 物料技术标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物料代码。
     */
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 产品组标识。
     */
    private String productFamilyId;

    /**
     * 物料类别。
     */
    private MaterialCategory itemCategory;

    /**
     * 计量单位编码。
     */
    private String uom;

    /**
     * 获取方式。
     */
    private ItemMakeOrBuy makeOrBuy;

    /**
     * 制造周期（天）。
     */
    private Integer mfgLeadTimeDays;

    /**
     * 采购周期（天）。
     */
    private Integer purLeadTimeDays;

    /**
     * 维护有效期起。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maintainValidFrom;

    /**
     * 维护有效期止。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maintainValidTo;

    /**
     * 替代标识。
     */
    private String substituteFlag;

    /**
     * 保质期。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String shelfLife;

    /**
     * 是否启用。
     */
    private String enabledFlag;

    /**
     * 虚拟件。
     */
    private Boolean phantomFlag;

    /**
     * 包装类型标识。
     */
    private Boolean packagingFlag;

    /**
     * 关键物料。
     */
    private Boolean criticalItemFlag;

    /**
     * 过期成本率（元/件·天）。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal expiryCostRate;

    /**
     * 单位生产成本（元/件）。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal unitCost;

    /**
     * 数据状态。
     */
    private String status;
}
