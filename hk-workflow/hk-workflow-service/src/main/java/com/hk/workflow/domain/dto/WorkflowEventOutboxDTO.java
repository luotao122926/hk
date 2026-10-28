package com.hk.workflow.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 工作流事件发件箱查询对象。
 *
 * @author hk
 * @date 2026-09-23 09:45:00
 */
@Getter
@Setter
public class WorkflowEventOutboxDTO extends BaseDTO {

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
    @Size(max = 64, message = "事件标识不能超过64个字符")
    private String eventId;

    /**
     * 事件类型。
     */
    @Size(max = 32, message = "事件类型不能超过32个字符")
    private String eventType;

    /**
     * 投递目标服务。
     */
    @Size(max = 64, message = "投递目标服务不能超过64个字符")
    private String targetService;

}
