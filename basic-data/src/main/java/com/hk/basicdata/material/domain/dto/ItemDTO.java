package com.hk.basicdata.material.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.hk.basicdata.material.enums.ItemMakeOrBuy;
import com.hk.basicdata.material.enums.ProductType;
import com.hk.basicdata.material.enums.ProcessType;
import com.hk.basicdata.material.enums.MaterialCategory;
import com.hk.basicdata.material.enums.ItemMaterial;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import com.hk.common.core.utils.DateUtils;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 物料主数据请求对象。
 *
 * @author hk
 * @date 2026-10-26 17:00:00
 */
@Getter
@Setter
public class ItemDTO extends BaseQueryDTO {

    /**
     * 图号。
     */
    @Size(max = 100, message = "图号不能超过100个字符")
    private String drawingNo;

    /**
     * 产品类型。
     */
    private ProductType productType;

    /**
     * 工艺类型。
     */
    private ProcessType processType;

    /**
     * 规格。
     */
    @Size(max = 200, message = "规格不能超过200个字符")
    private String specification;

    /**
     * 型号。
     */
    @Size(max = 100, message = "型号不能超过100个字符")
    private String model;

    /**
     * 单件重量。
     */
    @DecimalMin(value = "0", message = "单件重量不能小于0")
    @Digits(integer = 14, fraction = 6, message = "单件重量最多14位整数、6位小数")
    private BigDecimal unitWeight;

    /**
     * 材料。
     */
    private ItemMaterial material;

    /**
     * 组数。
     */
    @Min(value = 1, message = "组数必须为正整数")
    private Integer groupCount;

    /**
     * 精确接收组数，拒绝小数截断。
     *
     * @param value 请求组数
     * @throws IllegalArgumentException 组数不是整数时抛出
     */
    @JsonSetter("groupCount")
    public void readGroupCount(BigDecimal value) {
        try {
            groupCount = value == null ? null : value.intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("组数必须为正整数", exception);
        }
    }

    /**
     * 合格率。
     */
    @DecimalMin(value = "0", message = "合格率不能小于0")
    @DecimalMax(value = "1", message = "合格率不能大于1")
    @Digits(integer = 1, fraction = 6, message = "合格率最多6位小数")
    private BigDecimal yieldRate;

    /**
     * 订单可串。
     */
    @EnumValue(value = YesOrNo.class, useCode = true, message = "订单可串必须为YES或NO")
    private String orderMergeFlag;

    /**
     * 物料代码。
     */
    @NotBlank(message = "物料代码不能为空")
    @Size(max = 20, message = "物料代码不能超过20个字符")
    private String itemCode;

    /**
     * 物料名称。
     */
    @NotBlank(message = "物料名称不能为空")
    @Size(max = 50, message = "物料名称不能超过50个字符")
    private String itemName;

    /**
     * 产品大类标识。
     */
    @NotBlank(message = "产品大类不能为空")
    private String itemFamilyId;

    /**
     * 产品大类编码快照。
     */
    private String itemFamilyCode;

    /**
     * 产品大类名称查询条件。
     */
    @Size(max = 100, message = "产品大类名称不能超过100个字符")
    private String itemFamilyName;

    /**
     * 物料类型。
     */
    @NotNull(message = "物料类型不能为空")
    private MaterialCategory itemCategory;

    /**
     * 计量单位编码。
     */
    @NotBlank(message = "计量单位不能为空")
    @Size(max = 20, message = "计量单位不能超过20个字符")
    private String uom;

    /**
     * 获取方式。
     */
    @NotNull(message = "获取方式不能为空")
    private ItemMakeOrBuy makeOrBuy;

    /**
     * 制造周期（天）。
     */
    @NotNull(message = "制造周期不能为空")
    @Min(value = 0, message = "制造周期不能小于0")
    @Max(value = 999999999, message = "制造周期不能超过9位整数")
    private Integer mfgLeadTimeDays;

    /**
     * 采购周期（天）。
     */
    @NotNull(message = "采购周期不能为空")
    @Min(value = 0, message = "采购周期不能小于0")
    @Max(value = 999999999, message = "采购周期不能超过9位整数")
    private Integer purLeadTimeDays;

    /**
     * 维护有效期起。
     */
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate maintainValidFrom;

    /**
     * 维护有效期止。
     */
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate maintainValidTo;

    /**
     * 替代标识。
     */
    @NotBlank(message = "替代标识不能为空")
    @EnumValue(value = YesOrNo.class, useValue = true, message = "替代标识必须为是或否")
    private String substituteFlag;

    /**
     * 保质期。
     */
    @Size(max = 2, message = "保质期不能超过2个字符")
    private String shelfLife;

    /**
     * 虚拟件。
     */
    @NotNull(message = "虚拟件不能为空")
    private Boolean phantomFlag;

    /**
     * 包装类型标识。
     */
    @NotNull(message = "包装类型标识不能为空")
    private Boolean packagingFlag;

    /**
     * 关键物料。
     */
    @NotNull(message = "关键物料不能为空")
    private Boolean criticalItemFlag;

    /**
     * 过期成本率（元/件·天）。
     */
    @DecimalMin(value = "0", message = "过期成本率不能小于0")
    @Digits(integer = 1, fraction = 4, message = "过期成本率最多1位整数、4位小数")
    private BigDecimal expiryCostRate;

    /**
     * 单位生产成本（元/件）。
     */
    @DecimalMin(value = "0", message = "单位生产成本不能小于0")
    @Digits(integer = 16, fraction = 4, message = "单位生产成本最多16位整数、4位小数")
    private BigDecimal unitCost;

    /**
     * 维护有效期起查询范围开始值。
     */
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate maintainValidFromStart;

    /**
     * 维护有效期起查询范围结束值。
     */
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate maintainValidFromEnd;

    /**
     * 维护有效期止查询范围开始值。
     */
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate maintainValidToStart;

    /**
     * 维护有效期止查询范围结束值。
     */
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate maintainValidToEnd;

    /**
     * 校验维护有效期结束日期不早于开始日期。
     *
     * @return 有效期顺序合法时返回真
     */
    @JsonIgnore
    @AssertTrue(message = "维护有效期止不能早于维护有效期起")
    public boolean isMaintenancePeriodValid() {
        return maintainValidFrom == null || maintainValidTo == null || !maintainValidTo.isBefore(maintainValidFrom);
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
