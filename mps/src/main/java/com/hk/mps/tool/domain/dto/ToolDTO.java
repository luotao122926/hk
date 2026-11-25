package com.hk.mps.tool.domain.dto;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.mps.tool.enums.ToolType;
import jakarta.validation.constraints.*;

/**
 * 模具工装请求和查询条件。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Getter
@Setter
public class ToolDTO extends BaseQueryDTO {

    /**
     * 类型。
     */
    @NotBlank(message = "类型不能为空")
    @EnumValue(value = ToolType.class, useCode = true, message = "类型只能为模具或工装")
    private String toolType;

    /**
     * 编码。
     */
    @NotBlank(message = "编码不能为空")
    @Size(max = 20, message = "编码长度超过限制")
    private String toolCode;

    /**
     * 名称。
     */
    @NotBlank(message = "名称不能为空")
    @Size(max = 100, message = "名称长度超过限制")
    private String toolName;

    /**
     * 可用数量。
     */
    @NotNull(message = "可用数量不能为空")
    @Min(value = 0, message = "可用数量不能小于零")
    private Integer availableQty;

    /**
     * 投产比，可空。
     */
    @DecimalMin(value = "0", inclusive = false, message = "投产比必须大于零")
    @Digits(integer = 14, fraction = 6, message = "投产比最多14位整数和6位小数")
    private BigDecimal productionRatio;

    /**
     * 校验统一启停状态。
     *
     * @return 统一状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }

}
