package com.hk.mps.routing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 物料工艺路线保存及查询请求。
 *
 * @author hk
 * @date 2026-11-25 18:12:00
 */
@Getter
@Setter
public class ItemRoutingStageDTO extends BaseQueryDTO {

    /**
     * 关联物料默认主键快照。
     */
    @Positive(message = "物料标识必须为正整数")
    private Long itemId;

    /**
     * 物料编码，来源物料主数据。
     */
    @NotBlank(message = "物料编码不能为空")
    @Size(max = 20, message = "物料编码不能超过20个字符")
    private String itemCode;

    /**
     * 物料名称快照。
     */
    @Size(max = 50, message = "物料名称不能超过50个字符")
    private String itemName;

    /**
     * 工艺路线版本，同一物料可维护多个版本。
     */
    @NotBlank(message = "工艺路线版本不能为空")
    @Size(max = 20, message = "工艺路线版本不能超过20个字符")
    private String routingVersion;

    /**
     * 关联工艺段默认主键快照。
     */
    @Positive(message = "工艺段标识必须为正整数")
    private Long processSegmentId;

    /**
     * 工艺段编码，来源工艺段主数据。
     */
    @NotBlank(message = "工艺段编码不能为空")
    @Size(max = 20, message = "工艺段编码不能超过20个字符")
    private String processSegmentCode;

    /**
     * 工艺段名称快照。
     */
    @Size(max = 50, message = "工艺段名称不能超过50个字符")
    private String processSegmentName;

    /**
     * 该物料在当前工艺段的周期天数，支持小数。
     */
    @NotNull(message = "周期不能为空")
    @DecimalMin(value = "0", message = "周期不能小于零")
    @Digits(integer = 6, fraction = 6, message = "周期最多6位整数和6位小数")
    private BigDecimal cycleDays;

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
