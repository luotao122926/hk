package com.hk.common.core.trace;

import com.hk.common.core.utils.concurrent.CommonThreadPools;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证嵌套作用域、线程复用及线程池饱和时的上下文隔离。
 *
 * @author hk
 * @date 2026-11-10 16:00:00
 */
class TraceContextTest {

    /**
     * 清理测试线程的日志上下文。
     */
    @AfterEach
    void cleanup() {
        MDC.clear();
    }

    /**
     * 非法编号不能进入链路，嵌套异常退出必须恢复其他日志字段及外层编号。
     */
    @Test
    void restoresNestedScopeAfterFailure() {
        String outer = TraceContext.generate();
        MDC.put("other", "preserved");
        try (TraceContext.Scope ignored = TraceContext.open(outer)) {
            assertThrows(IllegalStateException.class, () -> {
                try (TraceContext.Scope nested = TraceContext.open(TraceContext.generate())) {
                    throw new IllegalStateException("测试异常");
                }
            });
            assertEquals(outer, TraceContext.current());
            assertEquals("preserved", MDC.get("other"));
        }
        assertNull(TraceContext.current());
        assertTrue(TraceContext.isValid(TraceContext.resolve("bad\r\nheader")));
        assertFalse(TraceContext.isValid("a".repeat(33)));
    }

    /**
     * 多个并发请求提交的任务必须保留各自编号，后续无上下文任务不得继承旧编号。
     *
     * @throws Exception 任务执行或等待失败时抛出
     */
    @Test
    void isolatesConcurrentTasksAndThreadReuse() throws Exception {
        ThreadPoolExecutor pool = CommonThreadPools.ioExecutor();
        List<String> expected = new ArrayList<>();
        List<Future<String>> results = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            String id = TraceContext.generate();
            expected.add(id);
            try (TraceContext.Scope ignored = TraceContext.open(id)) {
                results.add(pool.submit(TraceContext::current));
            }
        }
        for (int i = 0; i < results.size(); i++) {
            assertEquals(expected.get(i), results.get(i).get(5, TimeUnit.SECONDS));
        }
        assertNull(pool.submit(TraceContext::current).get(5, TimeUnit.SECONDS));
    }

    /**
     * 饱和时调用者执行任务仍须恢复原线程编号，任务异常不得污染下一次执行。
     *
     * @throws Exception 任务等待失败时抛出
     */
    @Test
    void restoresCallerContextWhenPoolIsSaturated() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.CallerRunsPolicy());
        try {
            pool.execute(() -> {
                try {
                    release.await();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            });
            pool.execute(() -> { });
            String captured = TraceContext.generate();
            Runnable task;
            try (TraceContext.Scope ignored = TraceContext.open(captured)) {
                task = TraceContext.wrap(() -> {
                    assertEquals(captured, TraceContext.current());
                    throw new IllegalStateException("测试异常");
                });
            }
            String caller = TraceContext.generate();
            try (TraceContext.Scope ignored = TraceContext.open(caller)) {
                assertThrows(IllegalStateException.class, () -> pool.execute(task));
                assertEquals(caller, TraceContext.current());
            }
        } finally {
            release.countDown();
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
        }
    }
}
