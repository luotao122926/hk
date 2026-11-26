package com.hk.mps.outsourcing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.mps.outsourcing.enums.OutsourcingCapacityType;
import com.hk.mps.outsourcing.enums.OutsourcingQuotaUnit;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 外协产能保存与查询请求。
 *
 * @author hk
 * @date 2026-11-25 17:52:00
 */
@Getter
@Setter
public class OutsourcingCapacityDTO extends BaseQueryDTO {

    /**
     * 厂家供应商默认主键，每个供应商一条产能记录。
     */
    @NotNull(message = "厂家不能为空")
    @Positive(message = "厂家标识必须为正整数")
    private Long supplierId;

    /**
     * 厂家编码快照。
     */
    @Size(max = 20, message = "厂家编码不能超过20个字符")
    private String supplierCode;

    /**
     * 厂家名称快照。
     */
    @Size(max = 50, message = "厂家名称不能超过50个字符")
    private String supplierName;

    /**
     * 厂家所属组织标识快照，可空。
     */
    private Long supplierOrgId;

    /**
     * 厂家所属组织编码快照，导入时用于区分重码厂家。
     */
    @Size(max = 20, message = "厂家组织编码不能超过20个字符")
    private String supplierOrgCode;

    /**
     * 厂家所属组织名称快照。
     */
    @Size(max = 100, message = "厂家组织名称不能超过100个字符")
    private String supplierOrgName;

    /**
     * 产能类型枚举编码。
     */
    @NotBlank(message = "产能类型不能为空")
    @EnumValue(value = OutsourcingCapacityType.class, useCode = true, message = "产能类型必须为有限产能或无限产能")
    private String capacityType;

    /**
     * 每日产能数量，无限产能为空。
     */
    @DecimalMin(value = "0", message = "产能值不能小于零")
    @Digits(integer = 14, fraction = 6, message = "产能值最多14位整数和6位小数")
    private BigDecimal capacityValue;

    /**
     * 产能计量单位，无限产能为空。
     */
    @EnumValue(value = OutsourcingQuotaUnit.class, useCode = true, message = "单位必须为有效的计量单位")
    private String unit;

    /**
     * 交付周期天数，零表示当天。
     */
    @NotNull(message = "周期不能为空")
    @Min(value = 0, message = "周期天数不能小于零")
    private Integer leadTimeDays;

    /**
     * 有限产能要求数量及单位，无限产能要求两者均为空。
     *
     * @return 产能字段是否符合类型规则
     */
    @JsonIgnore
    @AssertTrue(message = "有限产能必须填写产能值和单位，无限产能的产能值和单位必须为空")
    public boolean isCapacityConfigurationValid() {
        if (OutsourcingCapacityType.FINITE.getCode().equals(capacityType)) {
            return capacityValue != null && unit != null && !unit.isBlank();
        }
        if (OutsourcingCapacityType.INFINITE.getCode().equals(capacityType)) {
            return capacityValue == null && (unit == null || unit.isBlank());
        }
        return true;
    }

    /**
     * 校验公共启停状态。
     *
     * @return 公共状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }
}
