package com.hk.workflow.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 工作流申请中心投影实体。
 *
 * @author hk
 * @date 2026-09-22 15:10:00
 */
@Getter
@Setter
@TableName("wf_application")
public class WorkflowApplication extends BaseEntity {

    /**
     * 申请标识，同时作为 Flowable businessKey。
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 业务类型。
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
     * 申请人标识。
     */
    private String applicantId;

    /**
     * 申请人账号快照。
     */
    private String applicantCode;

    /**
     * 申请人名称。
     */
    private String applicantName;

    /**
     * 申请人部门标识。
     */
    private String applicantDeptId;

    /**
     * 申请人部门名称快照。
     */
    private String applicantDeptName;

    /**
     * 提交时间。
     */
    private Date submittedAt;

    /**
     * 完成时间。
     */
    private Date finishedAt;

    /**
     * 累计退回次数。
     */
    private Integer returnCount;

    /**
     * 最近退回目标节点。
     */
    private String returnTargetNode;

    /**
     * 发布流程版本标识。
     */
    private Long processVersionId;

    /**
     * Flowable 流程定义标识。
     */
    private String processDefinitionId;

    /**
     * Flowable 流程实例标识。
     */
    private String processInstanceId;

    /**
     * 发起人选人结果快照。
     */
    private String starterSelectionsJson;

    /**
     * 提交请求幂等标识。
     */
    private String requestId;

    /**
     * 申请创建时发布的业务扩展服务。
     */
    private String extensionService;

    /**
     * 链路追踪标识。
     */
    private String traceId;

    /**
     * 乐观锁版本。
     */
    @Version
    private Integer version;

    /**
     * 业务定义标识快照。
     */
    private Long definitionId;

    /**
     * 业务定义编码快照。
     */
    private String definitionCode;

    /**
     * 业务定义名称快照。
     */
    private String definitionName;

}

