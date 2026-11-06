package com.hk.workflow.domain.assignee;

import com.hk.workflow.config.ApprovalAssigneeRuleConfiguration;
import com.hk.workflow.core.enums.ApprovalRuleCode;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 工作流核心审批规则注册中心测试。
 *
 * @author hk
 * @date 2026-09-24 17:00:00
 */
class ApprovalAssigneeRuleRegistryTest {

    /**
     * 验证 Spring 上下文中的全部核心规则均可被注册中心发现。
     */
    @Test
    void shouldRegisterAllCoreApprovalRules() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(OrganizationDirectoryPort.class, () -> query -> List.of());
            context.register(ApprovalAssigneeRuleConfiguration.class, ApprovalAssigneeRuleRegistry.class);

            context.refresh();

            ApprovalAssigneeRuleRegistry registry = context.getBean(ApprovalAssigneeRuleRegistry.class);
            assertEquals(ApprovalRuleCode.values().length, registry.descriptors().size());
        }
    }
}
