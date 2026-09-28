package com.hk.workflow.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流流程版本响应对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowProcessVersionVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 流程版本标识。
     */
    private Long id;

    /**
     * 业务类型编码。
     */
    private String businessType;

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
