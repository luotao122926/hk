package com.hk.basicdata.routing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 标准工序新增、修改及查询条件。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Getter
@Setter
public class StandardRoutingDTO extends BaseQueryDTO {

    /**
     * 标准工序编码。
     */
    @NotBlank(message = "标准工序编码不能为空")
    @Size(max = 20, message = "标准工序编码不能超过20个字符")
    private String standardRoutingCode;

    /**
     * 标准工序名称。
     */
    @NotBlank(message = "标准工序名称不能为空")
    @Size(max = 50, message = "标准工序名称不能超过50个字符")
    private String standardRoutingName;

    /**
     * 校验标准工序启停状态。
     *
     * @return 统一状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }
}
