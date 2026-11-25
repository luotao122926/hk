package com.hk.mps.outsourcing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.mps.outsourcing.enums.OutsourcingQuotaUnit;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 外协限额保存及查询请求。
 *
 * @author hk
 * @date 2026-11-25 15:00:00
 */
@Getter
@Setter
public class OutsourcingQuotaDTO extends BaseQueryDTO {

    /**
     * 公司编码，来源为生产组织编码。
     */
    @NotBlank(message = "公司编码不能为空")
    @Size(max = 20, message = "公司编码不能超过20个字符")
    private String companyCode;

    /**
     * 公司名称，保存生产组织名称快照。
     */
    @Size(max = 50, message = "公司名称不能超过50个字符")
    private String companyName;

    /**
     * 单月外协数量上限。
     */
    @NotNull(message = "单月上限不能为空")
    @DecimalMin(value = "0", message = "单月上限不能小于零")
    @Digits(integer = 14, fraction = 6, message = "单月上限最多14位整数和6位小数")
    private BigDecimal monthlyLimit;

    /**
     * 数量单位编码。
     */
    @NotBlank(message = "单位不能为空")
    @EnumValue(value = OutsourcingQuotaUnit.class, useCode = true, message = "单位必须为有效的计量单位")
    private String unit;

    /**
     * 校验公共启停状态。
     *
     * @return 默认状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }
}
