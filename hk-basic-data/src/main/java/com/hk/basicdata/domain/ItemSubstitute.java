package com.hk.basicdata.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import com.baomidou.mybatisplus.annotation.*;
import com.hk.common.core.web.domain.BaseEntity;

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
     * 主物料代码。
     */
    private String primaryItemCode;

    /**
     * 替代物料代码。
     */
    private String substituteItemCode;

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
    private String status;
}
