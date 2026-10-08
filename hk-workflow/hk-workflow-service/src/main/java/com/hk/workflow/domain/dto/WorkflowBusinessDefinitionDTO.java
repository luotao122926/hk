package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流业务定义请求对象。
 *
 * @author hk
 * @date 2026-10-08 10:26:17
 */
@Getter
@Setter
public class WorkflowBusinessDefinitionDTO extends BaseDTO {

    /**
     * 业务类型记录标识。
     */
    private Long id;
    /**
     * 全局稳定业务类型编码。
     */
    @NotBlank(message = "业务类型编码不能为空")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_]{0,63}", message = "业务类型编码格式不正确")
    private String businessType;
    /**
     * 业务类型展示名称。
     */
    @NotBlank(message = "业务类型名称不能为空")
    @Size(max = 128, message = "业务类型名称不能超过128个字符")
    private String businessName;
    /**
     * 稳定表单编码。
     */
    @NotBlank(message = "表单编码不能为空")
    @Size(max = 64, message = "表单编码不能超过64个字符")
    private String formCode;
    /**
     * 表单展示名称。
     */
    @NotBlank(message = "表单名称不能为空")
    @Size(max = 128, message = "表单名称不能超过128个字符")
    private String formName;

    /**
     * 当前发布的表单版本号查询条件。
     */
    private Integer currentFormVersionNo;
    /**
     * 稳定流程编码。
     */
    @NotBlank(message = "流程编码不能为空")
    @Size(max = 64, message = "流程编码不能超过64个字符")
    private String processCode;
    /**
     * 流程展示名称。
     */
    @NotBlank(message = "流程名称不能为空")
    @Size(max = 128, message = "流程名称不能超过128个字符")
    private String processName;

    /**
     * 当前发布的流程版本号查询条件。
     */
    private Integer currentProcessVersionNo;
    /**
     * 业务扩展服务名称。
     */
    @NotBlank(message = "扩展服务名称不能为空")
    @Size(max = 64, message = "扩展服务名称不能超过64个字符")
    private String extensionService;
    /**
     * 用作申请标题的表单字段键。
     */
    @Size(max = 128, message = "标题字段键不能超过128个字符")
    private String titleField;
    /**
     * 乐观锁版本。
     */
    private Integer version;
}
