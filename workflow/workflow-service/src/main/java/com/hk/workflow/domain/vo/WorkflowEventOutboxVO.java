package com.hk.workflow.domain.vo;

import com.hk.common.core.web.domain.BaseVO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流事件发件箱响应对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowEventOutboxVO extends BaseVO {

    /**
     * 发件箱记录标识。
     */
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
     * 投递目标服务。
     */
    private String targetService;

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
