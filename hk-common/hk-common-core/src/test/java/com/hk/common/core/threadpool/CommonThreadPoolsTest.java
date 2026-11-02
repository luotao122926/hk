package com.hk.common.core.threadpool;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 公共线程池类型隔离、上下文边界和容器生命周期测试。
 *
 * @author hk
 * @date 2026-10-29 16:00:00
 */
class CommonThreadPoolsTest {

    /**
     * IO 和 CPU 任务使用各自线程池，不继承调用线程的可继承上下文。
     *
     * @throws Exception 执行失败或等待超时时抛出
     */
    @Test
    void separatesWorkloadsAndDoesNotInheritContext() throws Exception {
        InheritableThreadLocal<String> context = new InheritableThreadLocal<>();
        context.set("请求上下文");
        try {
            assertNotSame(CommonThreadPools.ioExecutor(), CommonThreadPools.cpuExecutor());
            CommonThreadPools.ioExecutor().submit(() -> {
                assertTrue(CommonThreadPools.isIoThread());
                assertTrue(Thread.currentThread().getName().startsWith("hk-io-"));
                assertNull(context.get());
            }).get(10, TimeUnit.SECONDS);
            CommonThreadPools.cpuExecutor().submit(() -> {
                assertFalse(CommonThreadPools.isIoThread());
                assertTrue(Thread.currentThread().getName().startsWith("hk-cpu-"));
                assertNull(context.get());
            }).get(10, TimeUnit.SECONDS);
            assertFalse(CommonThreadPools.isIoThread());
        } finally {
            context.remove();
        }
    }

    /**
     * 容器注入与静态工具共用线程池，关闭容器后允许新容器重新初始化。
     */
    @Test
    void registersSharedPoolsAndClosesThemWithContext() {
        ThreadPoolExecutor io;
        ThreadPoolExecutor cpu;
        try (var context = new AnnotationConfigApplicationContext(CommonThreadPoolAutoConfiguration.class)) {
            assertFalse(context.containsBean("algorithmLauncherExecutor"));
            io = context.getBean("ioExecutor", ThreadPoolExecutor.class);
            cpu = context.getBean("cpuExecutor", ThreadPoolExecutor.class);
            assertSame(CommonThreadPools.ioExecutor(), io);
            assertSame(CommonThreadPools.cpuExecutor(), cpu);
            assertTrue(io.getQueue().remainingCapacity() > 0);
            assertTrue(cpu.getQueue().remainingCapacity() > 0);
        }
        assertTrue(io.isShutdown());
        assertTrue(cpu.isShutdown());
        try (var context = new AnnotationConfigApplicationContext(CommonThreadPoolAutoConfiguration.class)) {
            assertNotSame(io, context.getBean("ioExecutor"));
            assertNotSame(cpu, context.getBean("cpuExecutor"));
        }
    }
}
