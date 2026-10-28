package com.hk.basicdata.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.api.enums.ItemMakeOrBuy;
import com.hk.basicdata.api.enums.MaterialCategory;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 物料主数据响应对象。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
@Getter
@Setter
public class ItemVO extends BaseVO {

    /**
     * 物料技术标识。
     */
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
     * 产品组编码快照。
     */
    private String productFamilyCode;

    /**
     * 产品组名称。
     */
    private String productFamilyName;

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
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maintainValidFrom;

    /**
     * 维护有效期止。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maintainValidTo;

    /**
     * 替代标识。
     */
    private String substituteFlag;

    /**
     * 保质期。
     */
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
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private BigDecimal expiryCostRate;

    /**
     * 单位生产成本（元/件）。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private BigDecimal unitCost;

    /**
     * 数据状态。
     */
    private String status;

    /**
     * 所属产品组。
     */
    private ProductFamilyVO productFamily;

}
