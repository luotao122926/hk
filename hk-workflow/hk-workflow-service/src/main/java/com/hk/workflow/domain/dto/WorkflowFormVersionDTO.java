package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流表单版本请求对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowFormVersionDTO extends BaseDTO {

    /**
     * 表单版本标识。
     */
    private Long id;

    /**
     * 业务类型编码。
     */
    @NotBlank(message = "业务类型不能为空")
    @Size(max = 64, message = "业务类型不能超过64个字符")
    private String businessType;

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
