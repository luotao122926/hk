package com.hk.common.datasource.utils;

import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.dynamic.datasource.tx.TransactionContext;
import com.github.pagehelper.PageHelper;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.threadpool.CommonThreadPools;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 批量关联查询的分片、事务和租户上下文隔离测试。
 *
 * @author hk
 * @date 2026-10-29 14:00:00
 */
class BatchQueryUtilsTest {

    /**
     * 清除测试线程的分页、事务和身份上下文。
     */
    @AfterEach
    void clearContext() {
        PageHelper.clearPage();
        DynamicDataSourceContextHolder.clear();
        SecurityContextHolder.remove();
        TransactionSynchronizationManager.clear();
        TransactionContext.remove();
    }

    /**
     * 空集合不查询，小集合去重后只查询一次。
     */
    @Test
    void queriesSmallCollectionsOnce() {
        AtomicInteger calls = new AtomicInteger();
        Thread caller = Thread.currentThread();
        assertTrue(BatchQueryUtils.query(List.of(), batch -> {
            fail("空集合不应查询");
            return batch;
        }).isEmpty());
        assertEquals(List.of(3, 1, 2), BatchQueryUtils.query(List.of(3, 1, 3, 2), batch -> {
            calls.incrementAndGet();
            assertSame(caller, Thread.currentThread());
            return batch;
        }));
        assertEquals(1, calls.get());
    }

    /**
     * 大集合使用多个查询线程，每片最多五百条，按输入分片顺序汇总。
     */
    @Test
    void queriesLargeCollectionsConcurrentlyInOrder() {
        List<Integer> keys = IntStream.range(0, 1601).boxed().toList();
        CountDownLatch started = new CountDownLatch(4);
        AtomicInteger calls = new AtomicInteger();
        Thread caller = Thread.currentThread();
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            List<Integer> actual = BatchQueryUtils.query(keys, batch -> {
                assertNotSame(caller, Thread.currentThread());
                assertTrue(CommonThreadPools.isIoThread());
                assertTrue(batch.size() <= 500);
                calls.incrementAndGet();
                started.countDown();
                try {
                    assertTrue(started.await(5, TimeUnit.SECONDS));
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(exception);
                }
                return new ArrayList<>(batch);
            });
            assertEquals(keys, actual);
        });
        assertEquals(4, calls.get());
    }

    /**
     * 每次调用独立传播租户和用户，分片修改不污染调用线程或后续调用。
     */
    @Test
    void propagatesAndIsolatesTenantAndSecurity() {
        List<Integer> keys = IntStream.range(0, 1001).boxed().toList();
        for (String tenant : List.of("tenant-a", "tenant-b")) {
            DynamicDataSourceContextHolder.push(tenant);
            SecurityContextHolder.setUserName(tenant);
            assertEquals(keys, BatchQueryUtils.query(keys, batch -> {
                assertEquals(tenant, DynamicDataSourceContextHolder.peek());
                assertEquals(tenant, SecurityContextHolder.getUserName());
                SecurityContextHolder.setUserName("分片内部身份");
                return batch;
            }));
            assertEquals(tenant, DynamicDataSourceContextHolder.peek());
            assertEquals(tenant, SecurityContextHolder.getUserName());
            DynamicDataSourceContextHolder.poll();
        }
        SecurityContextHolder.remove();
        assertEquals(keys, BatchQueryUtils.query(keys, batch -> {
            assertEquals("", DynamicDataSourceContextHolder.peek());
            assertEquals("", SecurityContextHolder.getUserName());
            return batch;
        }));
    }

    /**
     * 调用方存在事务时仍按正常规则分片查询，不向工作线程传递或修改调用方事务。
     */
    @Test
    void queriesIndependentlyOfCallerTransaction() {
        List<Integer> keys = IntStream.range(0, 1001).boxed().toList();
        Thread caller = Thread.currentThread();
        TransactionSynchronizationManager.setActualTransactionActive(true);
        assertEquals(keys, BatchQueryUtils.query(keys, batch -> {
            assertNotSame(caller, Thread.currentThread());
            assertTrue(CommonThreadPools.isIoThread());
            assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
            return batch;
        }));
        assertTrue(TransactionSynchronizationManager.isActualTransactionActive());
        TransactionSynchronizationManager.setActualTransactionActive(false);
        TransactionContext.bind("batch-query-test");
        assertEquals(keys, BatchQueryUtils.query(keys, batch -> {
            assertNotSame(caller, Thread.currentThread());
            assertTrue(CommonThreadPools.isIoThread());
            assertNull(TransactionContext.getXID());
            return batch;
        }));
        assertEquals("batch-query-test", TransactionContext.getXID());
    }

    /**
     * 分片查询失败时等待当前窗口全部结束，并传播原异常。
     */
    @Test
    void propagatesFailureWithoutPartialResults() {
        IllegalStateException failure = new IllegalStateException("数据库查询失败");
        AtomicInteger finished = new AtomicInteger();
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> BatchQueryUtils.query(IntStream.range(0, 1201).boxed().toList(), batch -> {
                    finished.incrementAndGet();
                    if (batch.get(0) == 500) {
                        throw failure;
                    }
                    return batch;
                })));
        assertEquals(3, finished.get());
    }

    /**
     * 并行分片中的嵌套大集合查询保持当前工作线程，避免线程池饥饿。
     */
    @Test
    void executesNestedQueriesWithoutDeadlock() {
        List<Integer> keys = IntStream.range(0, 1601).boxed().toList();
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> assertEquals(keys,
                BatchQueryUtils.query(keys, batch -> {
                    Thread worker = Thread.currentThread();
                    assertEquals(keys, BatchQueryUtils.query(keys, nested -> {
                        assertSame(worker, Thread.currentThread());
                        return nested;
                    }));
                    return batch;
                })));
    }

    /**
     * 从公共 IO 池进入批量查询时同步执行分片，不等待同池子任务。
     *
     * @throws Exception 执行失败或等待超时时抛出
     */
    @Test
    void executesQueriesOnExistingIoWorker() throws Exception {
        List<Integer> keys = IntStream.range(0, 1201).boxed().toList();
        var future = CommonThreadPools.ioExecutor().submit(() -> {
            Thread worker = Thread.currentThread();
            return BatchQueryUtils.query(keys, batch -> {
                assertSame(worker, Thread.currentThread());
                return batch;
            });
        });
        assertEquals(keys, future.get(10, TimeUnit.SECONDS));
    }

    /**
     * 拒绝携带分页的关联查询，防止关联数据被截断。
     */
    @Test
    void rejectsPagination() {
        PageHelper.startPage(1, 10);
        assertThrows(IllegalStateException.class,
                () -> BatchQueryUtils.query(List.of(1), batch -> batch));
    }
}
