package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流流程版本请求对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowProcessVersionDTO extends BaseDTO {

    /**
     * 流程版本标识。
     */
    private Long id;

    /**
     * 业务类型编码。
     */
    @NotBlank(message = "业务类型不能为空")
    @Size(max = 64, message = "业务类型不能超过64个字符")
    private String businessType;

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
