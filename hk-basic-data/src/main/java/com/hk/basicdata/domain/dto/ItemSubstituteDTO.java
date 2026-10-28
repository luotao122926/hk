package com.hk.basicdata.domain.dto;

import com.hk.common.core.enums.CommonStatus;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 替代料请求及查询对象。
 *
 * @author hk
 * @date 2026-10-27 14:30:00
 */
@Getter
@Setter
public class ItemSubstituteDTO extends BaseDTO {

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
    @NotBlank(message = "主物料代码不能为空")
    @Size(max = 20, message = "主物料代码不能超过20个字符")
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
    @NotBlank(message = "替代物料代码不能为空")
    @Size(max = 20, message = "替代物料代码不能超过20个字符")
    private String substituteItemCode;

    /**
     * 替代物料名称快照。
     */
    private String substituteItemName;

    /**
     * 优先序，数值越小越优先。
     */
    @NotNull(message = "优先序不能为空")
    @Min(value = 0, message = "优先序不能小于0")
    @Max(value = 99, message = "优先序不能超过99")
    private Integer altPriority;

    /**
     * 用量比例，必须大于零。
     */
    @NotNull(message = "用量比例不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "用量比例必须大于0")
    @Digits(integer = 5, fraction = 4, message = "用量比例最多5位整数和4位小数")
    private BigDecimal drawQty;

    /**
     * 需求用法字典编码。
     */
    @Size(max = 20, message = "需求用法编码不能超过20个字符")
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
    @NotBlank(message = "是否启用不能为空")
    @EnumValue(value = YesOrNo.class, useValue = true, message = "是否启用只能为是或否")
    private String enabledFlag;

    /**
     * 替代附加成本，允许为空。
     */
    @Digits(integer = 16, fraction = 4, message = "附加成本最多16位整数和4位小数")
    private BigDecimal subExtraCost;

    /**
     * 日期区间查询条件effectiveFromStart。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFromStart;

    /**
     * 日期区间查询条件effectiveFromEnd。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFromEnd;

    /**
     * 日期区间查询条件effectiveToStart。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveToStart;

    /**
     * 日期区间查询条件effectiveToEnd。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveToEnd;

    /**
     * 校验主料、替代料不同以及有效日期顺序。
     *
     * @return 业务约束通过时返回真
     */
    @AssertTrue(message = "主料与替代料不能相同，失效日期不得早于生效日期")
    public boolean isRelationValid() {
        return (primaryItemCode == null || !primaryItemCode.equalsIgnoreCase(substituteItemCode))
                && (effectiveFrom == null || effectiveTo == null || !effectiveTo.isBefore(effectiveFrom));
    }

    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
