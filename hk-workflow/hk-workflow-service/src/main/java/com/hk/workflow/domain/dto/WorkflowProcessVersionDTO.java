package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流流程版本请求对象。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowProcessVersionDTO extends BaseDTO {

    /**
     * 流程版本标识。
     */
    private Long id;

    /**
     * 所属流程定义标识。
     */
    private Long definitionId;

    /**
     * 流程定义稳定编码，优先用于解析所属定义。
     */
    private String definitionCode;

    /**
     * 绑定的表单版本标识。
     */
    private Long formVersionId;

    /**
     * 当前定义下绑定的表单版本号，优先用于解析表单。
     */
    private Integer formVersionNo;

    /**
     * 流程版本号。
     */
    private Integer versionNo;

    /**
     * 流程版本状态。
     */
    private String versionStatus;

    /**
     * 流程画布模型 JSON。
     */
    @NotBlank(message = "流程模型不能为空")
    private String modelJson;

    /**
     * 乐观锁版本。
     */
    private Integer version;
}
