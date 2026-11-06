package com.hk.system.api.organization.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作流审批人组织目录投影。
 *
 * @author hk
 * @date 2026-09-23 15:02:00
 */
@Data
public class WorkflowOrganizationUserVO implements Serializable {

    /**
     * 用户标识。
     */
    private String userId;

    /**
     * 用户账号。
     */
    private String userName;

    /**
     * 用户显示名称。
     */
    private String displayName;

    /**
     * 所属部门标识。
     */
    private String departmentId;

    /**
     * 所属部门名称。
     */
    private String departmentName;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 用户手机号码。
     */
    private String phoneNumber;
}
