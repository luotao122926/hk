package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 表单草稿独立发布请求，使用定义编码和版本号定位表单。
 *
 * @author hk
 * @date 2026-10-08 14:00:00
 */
@Getter
@Setter
public class WorkflowFormPublishDTO extends BaseDTO {

    /**
     * 流程定义稳定编码。
     */
    @NotBlank(message = "流程定义编码不能为空")
    private String definitionCode;

    /**
     * 待发布表单的业务版本号。
     */
    @NotNull(message = "表单版本号不能为空")
    private Integer versionNo;

    /**
     * 用户加载草稿时的乐观锁版本。
     */
    @NotNull(message = "表单版本不能为空，请刷新后重试")
    private Integer version;
}
