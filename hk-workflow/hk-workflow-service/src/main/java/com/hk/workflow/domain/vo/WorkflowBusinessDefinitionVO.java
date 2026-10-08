package com.hk.workflow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流业务定义响应对象。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowBusinessDefinitionVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;
    /**
     * 流程定义标识，按字符串返回以避免浏览器丢失雪花标识精度。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;
    /**
     * 全局稳定业务类型编码。
     */
    private String businessType;
    /**
     * 稳定流程定义编码。
     */
    private String definitionCode;
    /**
     * 流程定义名称。
     */
    private String definitionName;

    /**
     * 发起流程入口图标。
     */
    private String icon;
    /**
     * 业务扩展服务名称。
     */
    private String extensionService;
    /**
     * 用作申请标题的表单字段键。
     */
    private String titleField;
    /**
     * 启用状态。
     */
    private String status;
    /**
     * 乐观锁版本。
     */
    private Integer version;
}
