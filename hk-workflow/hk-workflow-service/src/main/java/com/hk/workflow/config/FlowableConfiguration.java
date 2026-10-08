package com.hk.workflow.config;

import org.flowable.engine.HistoryService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.spring.ProcessEngineFactoryBean;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * Flowable 引擎中心数据源配置。
 *
 * @author hk
 * @date 2026-09-29 10:00:00
 */
@Configuration(proxyBeanMethods = false)
public class FlowableConfiguration {

    /**
     * 创建与 HK 持久化共用事务管理器的 Flowable 配置。
     *
     * @param dataSource         中心数据源
     * @param transactionManager 中心事务管理器
     * @return Flowable Spring 配置
     */
    @Bean
    public SpringProcessEngineConfiguration springProcessEngineConfiguration(
            DataSource dataSource, PlatformTransactionManager transactionManager) {
        SpringProcessEngineConfiguration configuration = new SpringProcessEngineConfiguration();
        configuration.setDataSource(dataSource);
        configuration.setTransactionManager(transactionManager);
        configuration.setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE);
        configuration.setAsyncExecutorActivate(false);
        configuration.setDisableIdmEngine(true);
        configuration.setDisableEventRegistry(true);
        configuration.setHistory("audit");
        return configuration;
    }

    /**
     * 创建 Flowable 流程引擎工厂。
     *
     * @param configuration Flowable 配置
     * @return 引擎工厂
     */
    @Bean
    public ProcessEngineFactoryBean processEngineFactoryBean(SpringProcessEngineConfiguration configuration) {
        ProcessEngineFactoryBean factoryBean = new ProcessEngineFactoryBean();
        factoryBean.setProcessEngineConfiguration(configuration);
        return factoryBean;
    }

    /**
     * 获取流程定义服务。
     *
     * @param processEngine 流程引擎
     * @return 定义服务
     */
    @Bean
    public RepositoryService repositoryService(ProcessEngine processEngine) {
        return processEngine.getRepositoryService();
    }

    /**
     * 获取流程运行时服务。
     *
     * @param processEngine 流程引擎
     * @return 运行时服务
     */
    @Bean
    public RuntimeService runtimeService(ProcessEngine processEngine) {
        return processEngine.getRuntimeService();
    }

    /**
     * 获取流程任务服务。
     *
     * @param processEngine 流程引擎
     * @return 任务服务
     */
    @Bean
    public TaskService taskService(ProcessEngine processEngine) {
        return processEngine.getTaskService();
    }

    /**
     * 获取流程历史服务。
     *
     * @param processEngine 流程引擎
     * @return 历史服务
     */
    @Bean
    public HistoryService historyService(ProcessEngine processEngine) {
        return processEngine.getHistoryService();
    }
}
