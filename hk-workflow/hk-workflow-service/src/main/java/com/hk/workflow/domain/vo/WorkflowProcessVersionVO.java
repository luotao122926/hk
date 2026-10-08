package com.hk.workflow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流流程版本响应对象。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowProcessVersionVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 流程版本标识，按字符串返回以避免浏览器丢失雪花标识精度。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 所属流程定义标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long definitionId;

    /**
     * 流程定义编码。
     */
    private String definitionCode;

    /**
     * 流程定义名称。
     */
    private String definitionName;

    /**
     * 所属流程定义的入口图标。
     */
    private String icon;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 业务扩展服务名称。
     */
    private String extensionService;

    /**
     * 标题字段键。
     */
    private String titleField;

    /**
     * 绑定的表单版本标识。
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long formVersionId;

    /**
     * 绑定的表单版本号。
     */
    private Integer formVersionNo;

    /**
     * 流程版本号。
     */
    private Integer versionNo;

    /**
     * 版本状态。
     */
    private String versionStatus;

    /**
     * 流程画布模型 JSON。
     */
    private String modelJson;

    /**
     * 生成后的 BPMN XML。
     */
    private String bpmnXml;

    /**
     * Flowable 部署标识。
     */
    private String deploymentId;

    /**
     * Flowable 流程定义标识。
     */
    private String processDefinitionId;

    /**
     * 乐观锁版本。
     */
    private Integer version;

    /**
     * 发布人标识。
     */
    private String publishedBy;

    /**
     * 发布时间。
     */
    private Date publishedAt;
}
