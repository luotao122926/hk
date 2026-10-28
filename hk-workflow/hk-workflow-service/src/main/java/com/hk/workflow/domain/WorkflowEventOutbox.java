package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流可靠事件发件箱实体。
 *
 * @author hk
 * @date 2026-09-24 13:45:00
 */
@Getter
@Setter
@TableName("wf_event_outbox")
public class WorkflowEventOutbox extends BaseEntity {

    /**
     * 记录标识。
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
     * 事件幂等标识。
     */
    private String eventId;

    /**
     * 事件类型。
     */
    private String eventType;

    /**
     * 申请内事件顺序号。
     */
    private Long seq;

    /**
     * 事件协议版本。
     */
    private Integer eventVersion;

    /**
     * 发布的目标服务。
     */
    private String targetService;

    /**
     * 完整事件 JSON。
     */
    private String payloadJson;

    /**
     * 投递状态。
     */
    private String status;

    /**
     * 重试次数。
     */
    private Integer retryCount;

    /**
     * 最近错误。
     */
    private String lastError;

    /**
     * 投递完成时间。
     */
    private Date deliveredAt;

}
