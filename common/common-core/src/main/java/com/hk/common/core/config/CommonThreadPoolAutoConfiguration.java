package com.hk.common.core.config;

import com.hk.common.core.utils.concurrent.CommonThreadPools;

import com.hk.common.core.trace.TraceContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 统一注册公共 IO、CPU 和算法启动线程池，由容器负责初始化和关闭。
 *
 * @author hk
 * @date 2026-10-29 16:00:00
 */
@AutoConfiguration
public class CommonThreadPoolAutoConfiguration {

    /**
     * 注册公共 IO 型线程池。
     *
     * @return 共享 IO 线程池
     */
    @Bean(name = "ioExecutor", destroyMethod = "shutdown")
    public ThreadPoolExecutor ioExecutor() {
        return CommonThreadPools.ioExecutor();
    }

    /**
     * 注册公共 CPU 型线程池。
     *
     * @return 共享 CPU 线程池
     */
    @Bean(name = "cpuExecutor", destroyMethod = "shutdown")
    public ThreadPoolExecutor cpuExecutor() {
        return CommonThreadPools.cpuExecutor();
    }

    /**
     * 按需注册算法进程启动专用线程池，由容器统一初始化。
     *
     * @param launcherThreads 算法进程启动线程数量
     * @param maxConcurrent 算法最大并发数量
     * @return 算法进程启动线程池
     */
    @Bean("algorithmLauncherExecutor")
    @ConditionalOnClass(name = "com.hk.algorithm.service.AlgorithmExecutionCoordinator")
    public ThreadPoolTaskExecutor algorithmLauncherExecutor(
            @Value("${hk.algorithm.launcher-threads:4}") int launcherThreads,
            @Value("${hk.algorithm.max-concurrent:2}") int maxConcurrent) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setTaskDecorator(TraceContext::wrap);
        executor.setCorePoolSize(launcherThreads);
        executor.setMaxPoolSize(launcherThreads);
        executor.setQueueCapacity(Math.max(1, maxConcurrent * 2));
        executor.setThreadNamePrefix("algorithm-launcher-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }
}
