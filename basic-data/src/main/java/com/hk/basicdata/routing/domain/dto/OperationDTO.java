package com.hk.basicdata.routing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.validation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工序新增、修改及查询条件。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Getter
@Setter
public class OperationDTO extends BaseQueryDTO {

    /**
     * 工序编码。
     */
    @NotBlank(message = "工序编码不能为空")
    @Size(max = 20, message = "工序编码不能超过20个字符")
    private String operationCode;

    /**
     * 工序名称。
     */
    @NotBlank(message = "工序名称不能为空")
    @Size(max = 50, message = "工序名称不能超过50个字符")
    private String operationName;

    /**
     * 工序序号，可空，填写时必须为正整数。
     */
    @Positive(message = "工序序号必须为正整数")
    private Integer seqNo;

    /**
     * 校验工序启停状态。
     *
     * @return 统一状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }
}
