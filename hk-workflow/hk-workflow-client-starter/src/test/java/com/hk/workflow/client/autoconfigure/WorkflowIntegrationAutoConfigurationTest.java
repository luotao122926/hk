package com.hk.workflow.client.autoconfigure;

import com.hk.workflow.api.WorkflowApi;
import com.hk.workflow.core.event.WorkflowEvent;
import com.hk.workflow.core.model.SubmissionResult;
import com.hk.workflow.core.model.WorkflowCallbackResult;
import com.hk.workflow.core.model.WorkflowSubmitRequest;
import com.hk.workflow.core.enums.WorkflowEventType;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 工作流统一集成自动配置测试。
 *
 * @author hk
 * @date 2026-09-28 09:45:57
 */
class WorkflowIntegrationAutoConfigurationTest {

    /**
     * 验证业务服务未注册可选扩展时仍可创建集成上下文。
     */
    @Test
    void shouldStartWithoutOptionalExtensionBeans() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(WorkflowApi.class, WorkflowIntegrationAutoConfigurationTest::workflowApi);
            context.register(WorkflowIntegrationAutoConfiguration.class);

            context.refresh();

            WorkflowExtensionRegistry registry = context.getBean(WorkflowExtensionRegistry.class);
            assertTrue(registry.submissionValidators("PURCHASE").isEmpty());
            assertTrue(registry.callbacks("PURCHASE", WorkflowEventType.PROCESS_APPROVED).isEmpty());
        }
    }

    /**
     * 验证不扫描 Feign 接口时自动配置仍会创建工作流客户端。
     */
    @Test
    void shouldCreateWorkflowApiWithoutFeignClientScanning() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            TestPropertyValues.of("spring.cloud.openfeign.client.config.workflowApi.url=http://localhost")
                    .applyTo(context);
            context.register(FeignAutoConfiguration.class);
            context.register(WorkflowIntegrationAutoConfiguration.class);

            context.refresh();

            assertNotNull(context.getBean(WorkflowApi.class));
        }
    }

    /**
     * 创建工作流统一远程契约测试替身。
     *
     * @return 工作流统一远程契约
     */
    private static WorkflowApi workflowApi() {
        return new WorkflowApi() {
            @Override
            public SubmissionResult submit(WorkflowSubmitRequest request) {
                return null;
            }

            @Override
            public WorkflowCallbackResult handleCallback(WorkflowEvent event) {
                return WorkflowCallbackResult.success();
            }
        };
    }
}
