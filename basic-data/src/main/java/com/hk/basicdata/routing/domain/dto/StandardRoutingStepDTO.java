package com.hk.basicdata.routing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.validation.EnumValue;

/**
 * 标准工艺路径步骤请求与查询条件
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Getter
@Setter
public class StandardRoutingStepDTO extends BaseQueryDTO {

    /**
     * 标准工艺路径编号，同一编号的行组成一条路径。
     */
    @NotBlank(message = "标准工艺路径编号不能为空")
    @Size(max = 20, message = "标准工艺路径编号不能超过20个字符")
    private String standardRoutingStepCode;

    /**
     * 路径内顺序号，小号先做。
     */
    @NotNull(message = "顺序号不能为空")
    @Min(value = 1, message = "顺序号必须在1至9999之间")
    @Max(value = 9999, message = "顺序号必须在1至9999之间")
    private Integer seqNo;

    /**
     * 标准工序标识。
     */
    @NotNull(message = "请选择标准工序")
    private Long standardRoutingId;

    /**
     * 标准工序编码快照。
     */
    @Size(max = 20, message = "标准工序编码不能超过20个字符")
    private String standardRoutingCode;

    /**
     * 标准工序名称快照。
     */
    @Size(max = 50, message = "标准工序名称不能超过50个字符")
    private String standardRoutingName;

    /**
     * 校验统一启停状态。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }
}
