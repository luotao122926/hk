package com.hk.basicdata.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 替代料响应对象。
 *
 * @author hk
 * @date 2026-10-27 14:30:00
 */
@Getter
@Setter
public class ItemSubstituteVO extends BaseVO {

    /**
     * 替代关系技术主键。
     */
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
     * 主物料名称。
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
     * 替代物料名称。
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
    private String dmdUsageRule;

    /**
     * 生效日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;

    /**
     * 失效日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveTo;

    /**
     * 是否启用，取值为是或否。
     */
    private String enabledFlag;

    /**
     * 替代附加成本，允许为空。
     */
    private BigDecimal subExtraCost;

    /**
     * 主物料。
     */
    private ItemVO item;

    /**
     * 替代物料。
     */
    private ItemVO substituteItem;

    /**
     * 数据状态。
     */
    private String status;

}
