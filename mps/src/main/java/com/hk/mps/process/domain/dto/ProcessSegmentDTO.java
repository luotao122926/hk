package com.hk.mps.process.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 工艺段保存与查询请求。
 *
 * @author hk
 * @date 2026-11-25 17:18:00
 */
@Getter
@Setter
public class ProcessSegmentDTO extends BaseQueryDTO {

    /**
     * 所属生产组织的技术主键快照。
     */
    @Positive(message = "组织标识必须为正整数")
    private Long orgId;

    /**
     * 所属生产组织编码。
     */
    @NotBlank(message = "组织编码不能为空")
    @Size(max = 20, message = "组织编码不能超过20个字符")
    private String orgCode;

    /**
     * 所属生产组织名称快照。
     */
    @Size(max = 50, message = "组织名称不能超过50个字符")
    private String orgName;

    /**
     * 全局唯一的工艺段编码。
     */
    @NotBlank(message = "工艺段编码不能为空")
    @Size(max = 20, message = "工艺段编码不能超过20个字符")
    private String processSegmentCode;

    /**
     * 工艺段名称。
     */
    @NotBlank(message = "工艺段名称不能为空")
    @Size(max = 50, message = "工艺段名称不能超过50个字符")
    private String processSegmentName;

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
