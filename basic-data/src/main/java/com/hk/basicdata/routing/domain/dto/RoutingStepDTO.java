package com.hk.basicdata.routing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.validation.EnumValue;
import jakarta.validation.constraints.*;

/**
 * 工艺路径步骤保存和查询请求。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Getter
@Setter
public class RoutingStepDTO extends BaseQueryDTO {

    /**
     * 工艺路径主键，引用routing.id。
     */
    @NotNull(message = "请选择工艺路径")
    @Positive(message = "关联标识必须为正整数")
    private Long routingId;

    /**
     * 工艺路径编码快照。
     */
    @Size(max = 20, message = "编码不能超过20个字符")
    private String routingCode;

    /**
     * 工艺路径名称快照。
     */
    @Size(max = 50, message = "名称不能超过50个字符")
    private String routingName;

    /**
     * 工序主键，引用operation.id。
     */
    @NotNull(message = "请选择工序")
    @Positive(message = "工序标识必须为正整数")
    private Long operationId;

    /**
     * 工序编码快照。
     */
    @Size(max = 20, message = "工序编码不能超过20个字符")
    private String operationCode;

    /**
     * 工序名称快照。
     */
    @Size(max = 50, message = "工序名称不能超过50个字符")
    private String operationName;

    /**
     * 路径内顺序号，范围为1至9999。
     */
    @NotNull(message = "顺序号不能为空")
    @Min(value = 1, message = "顺序号必须为1至9999的整数")
    @Max(value = 9999, message = "顺序号必须为1至9999的整数")
    private Integer seqNo;

    /**
     * 喷砂层数。
     */
    private Integer sandblastingNumber;

    /**
     * 喷砂时间（分钟）。
     */
    private Integer sandblastingTime;

    /**
     * 干燥时间（小时）。
     */
    private Integer dryTime;

    /**
     * 校验公共启停状态。
     *
     * @return 状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为启用或停用")
    public String getStatus() {
        return super.getStatus();
    }
}
