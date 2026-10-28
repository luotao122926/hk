package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流不可变操作日志实体。
 *
 * @author hk
 * @date 2026-09-24 13:45:00
 */
@Getter
@Setter
@TableName("wf_operation_log")
public class WorkflowOperationLog extends BaseEntity {

    /**
     * 日志标识。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 申请标识。
     */
    private Long applicationId;

    /**
     * 申请业务编码快照。
     */
    private String applicationBusinessId;

    /**
     * 申请标题快照。
     */
    private String applicationTitle;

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
