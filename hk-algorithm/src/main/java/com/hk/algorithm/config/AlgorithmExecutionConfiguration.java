package com.hk.algorithm.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 算法执行基础设施配置。
 *
 * @author hk
 * @date 2026-07-27 17:30:00
 */
@Configuration
@EnableScheduling
@EnableAsync
@EnableConfigurationProperties(AlgorithmExecutionProperties.class)
public class AlgorithmExecutionConfiguration {
    /**
     * 创建算法进程启动线程池。
     *
     * @param properties 算法执行配置
     * @return 算法进程启动线程池
     */
    @Bean("algorithmLauncherExecutor")
    public ThreadPoolTaskExecutor algorithmLauncherExecutor(AlgorithmExecutionProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.getLauncherThreads());
        executor.setMaxPoolSize(properties.getLauncherThreads());
        executor.setQueueCapacity(Math.max(1, properties.getMaxConcurrent() * 2));
        executor.setThreadNamePrefix("algorithm-launcher-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    /**
     * 创建算法业务结果解析线程池。
     *
     * @param properties 算法执行配置
     * @return 算法业务结果解析线程池
     */
    @Bean("algorithmResultExecutor")
    public ThreadPoolTaskExecutor algorithmResultExecutor(AlgorithmExecutionProperties properties) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Math.max(1, properties.getLauncherThreads()));
        executor.setMaxPoolSize(Math.max(1, properties.getLauncherThreads()));
        executor.setQueueCapacity(Math.max(10, properties.getPollingBatchSize()));
        executor.setThreadNamePrefix("algorithm-result-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
