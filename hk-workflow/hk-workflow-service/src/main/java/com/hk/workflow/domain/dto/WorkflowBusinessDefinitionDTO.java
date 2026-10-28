package com.hk.workflow.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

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
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowBusinessDefinitionDTO extends BaseDTO {

    /**
     * 流程定义标识。
     */
    private Long id;

    /**
     * 全局稳定业务类型编码。
     */
    @NotBlank(message = "业务类型编码不能为空")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_]{0,63}", message = "业务类型编码格式不正确")
    private String businessType;

    /**
     * 稳定流程定义编码。
     */
    @NotBlank(message = "流程定义编码不能为空")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_-]{0,63}", message = "流程定义编码格式不正确")
    private String definitionCode;

    /**
     * 流程定义名称。
     */
    @NotBlank(message = "流程定义名称不能为空")
    @Size(max = 128, message = "流程定义名称不能超过128个字符")
    private String definitionName;

    /**
     * 发起流程入口图标，空字符串表示恢复默认图标。
     */
    @Size(max = 512, message = "流程图标配置不能超过512个字符")
    private String icon;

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
    /**
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
