package com.hk.workflow.client.support;

import com.alibaba.fastjson2.JSON;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.security.auth.model.LoginIdentity;
import com.hk.workflow.core.command.WorkflowSubmitCommand;
import com.hk.workflow.core.model.WorkflowFieldDefinition;
import com.hk.workflow.core.model.WorkflowSubmitRequest;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 采集业务对象并补充认证信息的工作流提交请求工厂。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
public class WorkflowSubmitRequestFactory {

    private final WorkflowDataCollector collector;

    /**
     * 创建工作流提交请求工厂。
     *
     * @param collector 工作流对象字段采集器
     */
    public WorkflowSubmitRequestFactory(WorkflowDataCollector collector) {
        this.collector = collector;
    }

    /**
     * 校验并去除必填文本两侧的空白。
     *
     * @param value 原始文本
     * @param field 字段名称
     * @return 非空文本
     * @throws IllegalArgumentException 文本为空时抛出
     */
    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        return value.trim();
    }

    /**
     * 采集提交命令中的业务字段，并补充认证和幂等信息。
     *
     * @param command 提交命令
     * @param <T>     业务数据类型
     * @return 可直接校验及远程提交的请求
     */
    public <T> WorkflowSubmitRequest create(WorkflowSubmitCommand<T> command) {
        if (command == null) {
            throw new IllegalArgumentException("工作流提交命令不能为空");
        }
        String businessType = requireText(command.businessType(), "businessType").toUpperCase(Locale.ROOT);
        String businessId = requireText(command.businessId(), "businessId");
        LoginIdentity loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null || loginUser.getSysUser() == null) {
            throw new IllegalStateException("发起工作流前必须完成用户认证");
        }
        String userId = String.valueOf(loginUser.getUserid());
        String deptId = loginUser.getSysUser().getDeptId() == null
                ? null : String.valueOf(loginUser.getSysUser().getDeptId());
        Map<String, Object> data = collector.extract(command.data());
        List<WorkflowFieldDefinition> fields = collector.describe(command.data().getClass());
        return new WorkflowSubmitRequest(
                businessType, businessId, command.title(),
                JSON.toJSONString(data), command.displayData(), command.starterSelections(),
                UUID.randomUUID().toString(), userId, loginUser.getUsername(), deptId,
                UUID.randomUUID().toString(), fields);
    }
}
