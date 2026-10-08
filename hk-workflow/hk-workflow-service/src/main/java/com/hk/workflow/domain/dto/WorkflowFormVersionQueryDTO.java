package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流表单版本列表查询对象。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
@Getter
@Setter
public class WorkflowFormVersionQueryDTO extends BaseDTO {

    /**
     * 流程定义标识。
     */
    private Long definitionId;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 流程定义编码。
     */
    private String definitionCode;

    /**
     * 流程定义名称。
     */
    private String definitionName;

    /**
     * 表单版本号。
     */
    private Integer versionNo;

    /**
     * 表单版本状态。
     */
    private String versionStatus;
}
