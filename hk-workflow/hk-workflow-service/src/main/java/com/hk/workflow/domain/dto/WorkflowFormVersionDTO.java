package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流表单版本请求对象。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowFormVersionDTO extends BaseDTO {

    /**
     * 表单版本标识。
     */
    private Long id;

    /**
     * 所属流程定义标识；后端允许使用稳定编码解析该关系。
     */
    private Long definitionId;

    /**
     * 流程定义稳定编码，用于避免前端传递雪花主键时的 JavaScript 精度损失。
     */
    private String definitionCode;

    /**
     * 表单版本号。
     */
    private Integer versionNo;

    /**
     * 表单版本状态。
     */
    private String versionStatus;

    /**
     * 完整表单结构 JSON。
     */
    @NotBlank(message = "表单结构不能为空")
    private String formSchemaJson;

    /**
     * 表单填写与详情布局 JSON。
     */
    @NotBlank(message = "表单布局不能为空")
    private String layoutJson;

    /**
     * 乐观锁版本。
     */
    private Integer version;
}
