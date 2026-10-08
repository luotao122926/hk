package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

/**
 * 流程设计版本分页查询对象。
 *
 * @author hk
 * @date 2026-10-08 14:00:00
 */
@Getter
@Setter
public class WorkflowProcessVersionQueryDTO extends BaseDTO {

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
     * 绑定的表单版本标识。
     */
    private Long formVersionId;

    /**
     * 绑定的表单业务版本号。
     */
    private Integer formVersionNo;

    /**
     * 流程业务版本号。
     */
    private Integer versionNo;

    /**
     * 草稿或已发布状态。
     */
    private String versionStatus;

    /**
     * 创建时间查询值，接受公共查询栏的分钟或秒级时间文本。
     */
    private String createTime;
}
