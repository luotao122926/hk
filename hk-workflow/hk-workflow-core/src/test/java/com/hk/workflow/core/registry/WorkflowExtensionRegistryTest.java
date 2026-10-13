package com.hk.workflow.core.registry;

import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.model.WorkflowValidationResult;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 工作流扩展注册中心测试。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
class WorkflowExtensionRegistryTest {

    /**
     * 验证通用和业务校验器按顺序及 Bean 名稳定合并。
     */
    @Test
    void shouldMergeAndOrderValidators() {
        WorkflowSubmissionValidator business = validator(Set.of(" purchase "), 100);
        WorkflowSubmissionValidator common = validator(Set.of("*"), 20);
        WorkflowSubmissionValidator first = validator(Set.of("PURCHASE"), 100);

        WorkflowExtensionRegistry registry = WorkflowExtensionRegistryFactory.create(
                Map.of("zBusiness", business, "common", common, "aBusiness", first), Map.of());

        assertEquals(java.util.List.of(common, first, business), registry.submissionValidators("purchase"));
        assertThrows(UnsupportedOperationException.class,
                () -> registry.submissionValidators("PURCHASE").add(common));
    }

    /**
     * 验证通用标识不能和具体业务类型混用。
     */
    @Test
    void shouldRejectMixedWildcard() {
        WorkflowSubmissionValidator invalid = validator(Set.of("*", "PURCHASE"), 100);
        assertThrows(IllegalArgumentException.class,
                () -> WorkflowExtensionRegistryFactory.create(Map.of("invalid", invalid), Map.of()));
    }

    private static WorkflowSubmissionValidator validator(Set<String> businessTypes, int order) {
        return new WorkflowSubmissionValidator() {
            @Override
            public Set<String> businessTypes() {
                return businessTypes;
            }

            @Override
            public int order() {
                return order;
            }

            @Override
            public WorkflowValidationResult validate(WorkflowSubmitRequest request) {
                return WorkflowValidationResult.success();
            }
        };
    }
}
