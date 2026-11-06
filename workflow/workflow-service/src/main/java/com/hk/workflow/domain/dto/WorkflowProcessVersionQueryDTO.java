package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseQueryDTO;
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
public class WorkflowProcessVersionQueryDTO extends BaseQueryDTO {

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
     * 流程业务版本号。
     */
    private Integer versionNo;

    /**
     * 草稿、已发布或已替代状态。
     */
    private String versionStatus;

    /**
     * 创建时间查询值，接受公共查询栏的分钟或秒级时间文本。
     */
    private String createTime;
}
