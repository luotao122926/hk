package com.hk.algorithm.config;

import com.hk.common.core.threadpool.CommonThreadPoolAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 算法启动线程池合并后的自动注册和配置绑定测试。
 *
 * @author hk
 * @date 2026-10-29 16:30:00
 */
class AlgorithmThreadPoolConfigurationTest {

    /**
     * 算法模块存在时自动注册可直接执行任务的专用线程池，关闭容器后释放线程。
     */
    @Test
    void registersAndInitializesAlgorithmExecutor() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(CommonThreadPoolAutoConfiguration.class))
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    ThreadPoolTaskExecutor executor =
                            context.getBean("algorithmLauncherExecutor", ThreadPoolTaskExecutor.class);
                    assertEquals(4, executor.getCorePoolSize());
                    assertEquals(4, executor.getMaxPoolSize());
                    assertEquals(4, executor.getQueueCapacity());
                    assertEquals("algorithm-launcher-", executor.getThreadNamePrefix());
                    assertInstanceOf(ThreadPoolExecutor.AbortPolicy.class,
                            executor.getThreadPoolExecutor().getRejectedExecutionHandler());
                    String threadName = executor.submit(() -> Thread.currentThread().getName())
                            .get(10, TimeUnit.SECONDS);
                    assertTrue(threadName.startsWith("algorithm-launcher-"));
                    assertNotSame(context.getBean("ioExecutor"), executor.getThreadPoolExecutor());
                    assertNotSame(context.getBean("cpuExecutor"), executor.getThreadPoolExecutor());
                    context.close();
                    assertTrue(executor.getThreadPoolExecutor().isShutdown());
                });
    }

    /**
     * 保持原有算法配置项对线程数量和等待队列容量的控制。
     */
    @Test
    void preservesAlgorithmThreadPoolProperties() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(CommonThreadPoolAutoConfiguration.class))
                .withPropertyValues("hk.algorithm.launcher-threads=3", "hk.algorithm.max-concurrent=5")
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    ThreadPoolTaskExecutor executor =
                            context.getBean("algorithmLauncherExecutor", ThreadPoolTaskExecutor.class);
                    assertEquals(3, executor.getCorePoolSize());
                    assertEquals(3, executor.getMaxPoolSize());
                    assertEquals(10, executor.getQueueCapacity());
                });
    }
}
