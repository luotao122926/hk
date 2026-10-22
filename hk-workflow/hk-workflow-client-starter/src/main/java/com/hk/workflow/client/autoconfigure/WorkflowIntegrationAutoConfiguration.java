package com.hk.workflow.client.autoconfigure;

import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.workflow.api.WorkflowApi;
import com.hk.workflow.client.service.WorkflowIntegrationService;
import com.hk.workflow.client.service.WorkflowSubmissionClient;
import com.hk.workflow.client.support.WorkflowDataCollector;
import com.hk.workflow.client.support.WorkflowDataDefinition;
import com.hk.workflow.client.support.WorkflowSubmitRequestFactory;
import com.hk.workflow.core.registry.WorkflowExtensionRegistry;
import com.hk.workflow.core.registry.WorkflowExtensionRegistryFactory;
import com.hk.workflow.core.spi.WorkflowCallback;
import com.hk.workflow.core.spi.WorkflowSubmissionValidator;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.cloud.openfeign.FeignClientBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 业务服务工作流统一集成自动配置。
 *
 * @author hk
 * @date 2026-10-13 15:49:22
 */
@AutoConfiguration(after = FeignAutoConfiguration.class)
@ConditionalOnProperty(prefix = "hk.workflow.client", name = "enabled", havingValue = "true", matchIfMissing = true)
public class WorkflowIntegrationAutoConfiguration {

    /**
     * 构建不可变扩展注册中心。
     *
     * @param beanFactory Spring Bean 工厂
     * @return 扩展注册中心
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkflowExtensionRegistry workflowExtensionRegistry(ListableBeanFactory beanFactory) {
        return WorkflowExtensionRegistryFactory.create(
                beanFactory.getBeansOfType(WorkflowSubmissionValidator.class),
                beanFactory.getBeansOfType(WorkflowCallback.class));
    }

    /**
     * 注册业务侧工作流提交请求工厂。
     *
     * @param collector 业务对象字段采集器
     * @return 提交请求工厂
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkflowSubmitRequestFactory workflowSubmitRequestFactory(WorkflowDataCollector collector) {
        return new WorkflowSubmitRequestFactory(collector);
    }

    /**
     * 注册业务对象字段注解采集能力。
     *
     * @return 业务对象采集器
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkflowDataCollector workflowDataCollector() {
        return new WorkflowDataCollector();
    }

    /**
     * 创建固定指向中心工作流服务的 Feign 客户端。
     *
     * @param applicationContext Spring 应用上下文
     * @return 工作流统一远程契约
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkflowApi workflowApi(ApplicationContext applicationContext) {
        return new FeignClientBuilder(applicationContext)
                .forType(WorkflowApi.class, ServiceNameConstants.WORKFLOW_SERVICE)
                .contextId("workflowApi")
                .build();
    }

    /**
     * 注册业务服务工作流统一集成入口。
     *
     * @param registry    扩展注册中心
     * @param collector   业务对象字段采集器
     * @param definitions 注册的工作流业务对象定义
     * @return 工作流统一集成服务
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkflowIntegrationService workflowIntegrationService(
            WorkflowExtensionRegistry registry, WorkflowDataCollector collector,
            List<WorkflowDataDefinition> definitions) {
        return new WorkflowIntegrationService(registry, collector, definitions);
    }

    /**
     * 注册业务对象提交入口。
     *
     * @param factory  提交请求工厂
     * @param registry 业务扩展注册中心
     * @param api      工作流远程接口
     * @return 提交客户端
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkflowSubmissionClient workflowSubmissionClient(
            WorkflowSubmitRequestFactory factory, WorkflowExtensionRegistry registry, WorkflowApi api) {
        return new WorkflowSubmissionClient(factory, registry, api);
    }
}
