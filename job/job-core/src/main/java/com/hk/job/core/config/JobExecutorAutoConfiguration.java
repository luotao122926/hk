package com.hk.job.core.config;

import com.hk.job.core.executor.impl.JobSpringExecutor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Job 执行器自动配置。
 *
 * @author hk
 * @date 2026-09-17 00:00:00
 */
@AutoConfiguration
@EnableConfigurationProperties(JobExecutorProperties.class)
@ConditionalOnProperty(prefix = "hk.job.executor", name = "enabled", havingValue = "true")
public class JobExecutorAutoConfiguration {

    /**
     * 根据业务服务配置创建 Spring Job 执行器。
     *
     * @param properties 执行器配置属性
     * @return Spring Job 执行器
     */
    @Bean
    @ConditionalOnMissingBean(JobSpringExecutor.class)
    public JobSpringExecutor jobSpringExecutor(JobExecutorProperties properties) {
        JobSpringExecutor executor = new JobSpringExecutor();
        executor.setAdminAddresses(properties.getAdminAddresses());
        executor.setTimeout(properties.getTimeout());
        executor.setEnabled(properties.isEnabled());
        executor.setAppname(properties.getAppName());
        executor.setAccessToken(properties.getAccessToken());
        executor.setIp(properties.getIp());
        executor.setPort(properties.getPort());
        executor.setAddress(properties.getAddress());
        executor.setLogPath(properties.getLogPath());
        executor.setLogRetentionDays(properties.getLogRetentionDays());
        executor.setExcludedPackage(properties.getExcludedPackage());
        executor.setGlueEnabled(properties.isGlueEnabled());
        return executor;
    }
}
