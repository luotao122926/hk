package com.hk.workflow.client.support;

import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.workflow.core.command.WorkflowSubmitCommand;
import com.hk.workflow.core.context.WorkflowOperator;
import com.hk.workflow.core.context.WorkflowValidationContext;

import java.util.Locale;
import java.util.UUID;

/**
 * 业务侧工作流上下文工厂。
 *
 * @author hk
 * @date 2026-10-08 11:01:10
 */
public class WorkflowContextFactory {

    /**
     * 为提交命令补充认证和幂等上下文。
     *
     * @param command 提交命令
     * @return 提交校验上下文
     */
    public WorkflowValidationContext create(WorkflowSubmitCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("工作流提交命令不能为空");
        }
        String businessType = requireText(command.businessType(), "businessType").toUpperCase(Locale.ROOT);
        if (command.processVersionId() == null) {
            throw new IllegalArgumentException("processVersionId 不能为空");
        }
        String businessId = requireText(command.businessId(), "businessId");
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getSysUser() == null) {
            throw new IllegalStateException("发起工作流前必须完成用户认证");
        }
        String userId = String.valueOf(loginUser.getUserid());
        String deptId = loginUser.getSysUser().getDeptId() == null
                ? null : String.valueOf(loginUser.getSysUser().getDeptId());
        WorkflowOperator operator = new WorkflowOperator(
                userId, loginUser.getUsername(), deptId, UUID.randomUUID().toString());
        return new WorkflowValidationContext(
                businessType, command.processVersionId(), businessId, command.title(),
                command.formData(), command.displayData(),
                command.starterSelections(),
                UUID.randomUUID().toString(), operator);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        return value.trim();
    }
}
