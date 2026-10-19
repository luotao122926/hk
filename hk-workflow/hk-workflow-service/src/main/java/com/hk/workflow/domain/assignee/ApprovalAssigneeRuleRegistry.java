package com.hk.workflow.domain.assignee;

import com.hk.workflow.core.enums.ApprovalRuleCode;
import com.hk.workflow.core.enums.WorkflowNodeType;
import com.hk.workflow.core.model.ApprovalRuleDescriptor;
import com.hk.workflow.domain.WorkflowApplication;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流核心审批人规则注册中心。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
@Component
public class ApprovalAssigneeRuleRegistry {

    private final Map<ApprovalRuleCode, ApprovalAssigneeRule> rules;
    private final List<ApprovalRuleDescriptor> descriptors;

    /**
     * 从工作流服务内部规则 Bean 构造不可变注册表。
     *
     * @param beanFactory Spring Bean 工厂
     */
    public ApprovalAssigneeRuleRegistry(ListableBeanFactory beanFactory) {
        Map<String, ApprovalAssigneeRule> ruleBeans = beanFactory.getBeansOfType(ApprovalAssigneeRule.class);
        EnumMap<ApprovalRuleCode, ApprovalAssigneeRule> registered = new EnumMap<>(ApprovalRuleCode.class);
        ruleBeans.forEach((beanName, rule) -> {
            if (rule.code() == null || rule.descriptor() == null || rule.descriptor().code() != rule.code()) {
                throw new IllegalStateException("审批人规则编码或描述不一致: " + beanName);
            }
            if (registered.putIfAbsent(rule.code(), rule) != null) {
                throw new IllegalStateException("审批人规则重复注册: " + rule.code());
            }
        });
        if (registered.size() != ApprovalRuleCode.values().length) {
            throw new IllegalStateException("核心审批人规则未完整注册");
        }
        this.rules = Map.copyOf(registered);
        this.descriptors = registered.values().stream().map(ApprovalAssigneeRule::descriptor)
                .sorted(Comparator.comparing(value -> value.code().name())).toList();
    }

    /**
     * 返回设计器可选择的核心审批规则。
     *
     * @return 不可变审批规则列表
     */
    public List<ApprovalRuleDescriptor> descriptors() {
        return descriptors;
    }

    /**
     * 校验流程节点引用的核心规则配置。
     *
     * @param code       稳定规则编码
     * @param parameters 规则参数
     */
    public void validate(ApprovalRuleCode code, Map<String, Object> parameters) {
        require(code).validateConfig(parameters);
    }

    /**
     * 校验核心规则是否支持节点类型及其参数。
     *
     * @param code       稳定规则编码
     * @param nodeType   流程节点类型
     * @param parameters 规则参数
     */
    public void validate(ApprovalRuleCode code, WorkflowNodeType nodeType, Map<String, Object> parameters) {
        ApprovalAssigneeRule rule = require(code);
        if (!rule.descriptor().supportedNodes().contains(nodeType)) {
            throw new IllegalArgumentException("审批人规则不支持节点类型: " + code + " -> " + nodeType);
        }
        rule.validateConfig(parameters);
    }

    /**
     * 解析节点审批人。
     *
     * @param code              规则编码
     * @param application       工作流申请
     * @param formData          业务数据快照
     * @param starterSelections 发起人选人结果
     * @param parameters        规则参数
     * @return 审批人标识
     */
    public List<String> resolve(ApprovalRuleCode code, WorkflowApplication application,
                                Map<String, Object> formData, Map<String, List<String>> starterSelections,
                                Map<String, Object> parameters) {
        return require(code).resolve(application, formData, starterSelections, parameters);
    }

    private ApprovalAssigneeRule require(ApprovalRuleCode code) {
        ApprovalAssigneeRule rule = rules.get(code);
        if (rule == null) {
            throw new IllegalArgumentException("不支持的审批人规则: " + code);
        }
        return rule;
    }
}
