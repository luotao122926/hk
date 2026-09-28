package com.hk.workflow.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流操作日志响应对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowOperationLogVO extends BaseVO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 日志标识。
     */
    private Long id;

    /**
     * 申请标识。
     */
    private Long applicationId;

    /**
     * 动作幂等标识。
     */
    private String actionId;

    /**
     * Flowable 任务标识。
     */
    private String taskId;

    /**
     * 节点编码。
     */
    private String nodeCode;

    /**
     * 动作编码。
     */
    private String action;

    /**
     * 动作结果 JSON。
     */
    private String resultJson;

    /**
     * 审批意见。
     */
    private String comment;

    /**
     * 附件标识 JSON。
     */
    private String fileIdsJson;

    /**
     * 字段变更 JSON。
     */
    private String fieldChangesJson;

    /**
     * 操作人标识。
     */
    private String operatorId;

    /**
     * 操作人名称。
     */
    private String operatorName;

    /**
     * 发生时间。
     */
    private Date occurredAt;
}
