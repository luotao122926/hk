package com.hk.basicdata.routing.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import jakarta.validation.constraints.*;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.validation.EnumValue;
import com.hk.basicdata.routing.enums.OperationPoolPriority;

/**
 * 工序资源池请求及查询条件。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Getter
@Setter
public class OperationResourcePoolDTO extends BaseQueryDTO {

    /**
     * 工序标识。
     */
    @NotNull(message = "请选择工序")
    private Long operationId;

    /**
     * 批量查询的工序主键集合，仅作为查询条件。
     */
    private List<Long> operationIds;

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
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    @NotBlank(message = "请选择资源池")
    @Size(max = 20, message = "资源池编码不能超过20个字符")
    private String poolCode;

    /**
     * 资源池名称快照。
     */
    @Size(max = 50, message = "资源池名称不能超过50个字符")
    private String poolName;

    /**
     * 主备优先级。
     */
    @NotBlank(message = "请选择主备优先级")
    @EnumValue(value = OperationPoolPriority.class, useCode = true, message = "优先级只能为主或备")
    private String priorityFlag;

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
