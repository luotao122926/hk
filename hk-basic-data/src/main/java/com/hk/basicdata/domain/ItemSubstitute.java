package com.hk.basicdata.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 替代料数据实体。
 *
 * @author hk
 * @date 2026-10-27 14:30:00
 */
@Getter
@Setter
@TableName("item_substitute")
public class ItemSubstitute extends BaseEntity {

    /**
     * 替代关系技术主键。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 主物料标识快照。
     */
    private Long primaryItemId;

    /**
     * 主物料代码。
     */
    private String primaryItemCode;

    /**
     * 主物料名称快照。
     */
    private String primaryItemName;

    /**
     * 替代物料标识快照。
     */
    private Long substituteItemId;

    /**
     * 替代物料代码。
     */
    private String substituteItemCode;

    /**
     * 替代物料名称快照。
     */
    private String substituteItemName;

    /**
     * 优先序，数值越小越优先。
     */
    private Integer altPriority;

    /**
     * 用量比例，必须大于零。
     */
    private BigDecimal drawQty;

    /**
     * 需求用法字典编码。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String dmdUsageRule;

    /**
     * 生效日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate effectiveFrom;

    /**
     * 失效日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDate effectiveTo;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

    /**
     * 替代附加成本，允许为空。
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private BigDecimal subExtraCost;

    /**
     * 数据状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

}
