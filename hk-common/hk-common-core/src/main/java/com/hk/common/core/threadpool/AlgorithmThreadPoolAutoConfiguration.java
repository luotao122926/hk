package com.hk.common.core.threadpool;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 算法专用线程池自动配置。
 *
 * @author hk
 * @date 2026-09-01 00:00:00
 */
@AutoConfiguration
@ConditionalOnClass(name = "com.hk.algorithm.service.AlgorithmExecutionCoordinator")
public class AlgorithmThreadPoolAutoConfiguration {

    /**
     * 创建算法进程启动专用线程池。
     *
     * @param launcherThreads 算法进程启动线程数量
     * @param maxConcurrent   算法最大并发数量
     * @return 算法进程启动线程池
     */
    @Bean("algorithmLauncherExecutor")
    public ThreadPoolTaskExecutor algorithmLauncherExecutor(
            @Value("${hk.algorithm.launcher-threads:4}") int launcherThreads,
            @Value("${hk.algorithm.max-concurrent:2}") int maxConcurrent) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(launcherThreads);
        executor.setMaxPoolSize(launcherThreads);
        executor.setQueueCapacity(Math.max(1, maxConcurrent * 2));
        executor.setThreadNamePrefix("algorithm-launcher-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
