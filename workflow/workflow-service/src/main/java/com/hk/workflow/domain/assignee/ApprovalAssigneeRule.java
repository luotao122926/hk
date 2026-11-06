package com.hk.workflow.domain.assignee;

import com.hk.common.core.exception.ServiceException;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.model.ApprovalRuleDescriptor;
import com.hk.workflow.domain.WorkflowApplication;

import java.util.List;
import java.util.Map;

/**
 * 工作流服务内部核心审批人规则。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
public interface ApprovalAssigneeRule {

    /**
     * 获取稳定规则编码。
     *
     * @return 稳定规则编码
     */
    ApprovalRuleCode code();

    /**
     * 获取设计器可用的规则描述。
     *
     * @return 设计器规则描述
     */
    ApprovalRuleDescriptor descriptor();

    /**
     * 校验节点的审批人规则配置。
     *
     * @param parameters 规则参数
     * @throws IllegalArgumentException 配置缺失或不合法时抛出
     */
    void validateConfig(Map<String, Object> parameters);

    /**
     * 根据申请及其数据快照解析审批人。
     *
     * @param application       工作流申请
     * @param formData          业务数据快照
     * @param starterSelections 发起人选人结果
     * @param parameters        规则参数
     * @return 审批人标识列表
     * @throws IllegalArgumentException 规则配置不合法时抛出
     * @throws ServiceException         无有效审批人或选人人数不合法时抛出
     */
    List<String> resolve(WorkflowApplication application, Map<String, Object> formData,
                         Map<String, List<String>> starterSelections, Map<String, Object> parameters);
}
