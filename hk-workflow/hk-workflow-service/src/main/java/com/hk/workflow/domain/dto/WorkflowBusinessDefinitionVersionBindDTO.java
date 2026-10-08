package com.hk.workflow.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流业务定义当前版本绑定请求对象。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
@Getter
@Setter
public class WorkflowBusinessDefinitionVersionBindDTO {

    /**
     * 当前表单版本标识。
     */
    @NotNull(message = "表单版本不能为空")
    private Long formVersionId;

    /**
     * 当前流程版本标识。
     */
    @NotNull(message = "流程版本不能为空")
    private Long processVersionId;

    /**
     * 业务定义乐观锁版本。
     */
    @NotNull(message = "业务类型版本不能为空")
    private Integer version;
}
