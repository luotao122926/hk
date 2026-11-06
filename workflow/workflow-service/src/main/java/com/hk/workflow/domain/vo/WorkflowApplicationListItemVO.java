package com.hk.workflow.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流申请列表项响应对象。
 *
 * @author hk
 * @date 2026-09-28 11:32:12
 */
@Getter
@Setter
public class WorkflowApplicationListItemVO {

    /**
     * 申请标识。
     */
    private String applicationId;

    /**
     * 业务类型编码。
     */
    private String businessType;

    /**
     * 全局业务标识。
     */
    private String businessId;

    /**
     * 申请标题。
     */
    private String title;

    /**
     * 申请状态。
     */
    private String status;

    /**
     * 申请人名称。
     */
    private String applicantName;

    /**
     * 提交时间。
     */
    private Date submittedAt;

    /**
     * 完成时间。
     */
    private Date finishedAt;

    /**
     * 乐观锁版本。
     */
    private Integer version;
}
