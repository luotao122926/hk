package com.hk.common.core.concurrent;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 并发工具迁移兼容性测试。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
class ConcurrentUtilityTest {

    /**
     * 验证周期线程首次立即执行并可停止。
     *
     * @throws InterruptedException 等待首次执行被中断时抛出
     */
    @Test
    void cyclicThreadRunsImmediatelyAndStops() throws InterruptedException {
        AtomicInteger executionCount = new AtomicInteger();
        CountDownLatch firstExecution = new CountDownLatch(1);
        CyclicThread cyclicThread = new CyclicThread("cyclic-thread-test", true, () -> {
            executionCount.incrementAndGet();
            firstExecution.countDown();
        }, 1000L, false);

        cyclicThread.start();
        assertTrue(firstExecution.await(1, TimeUnit.SECONDS));
        cyclicThread.stop();
        int countAfterStop = executionCount.get();
        TimeUnit.MILLISECONDS.sleep(50L);

        assertEquals(countAfterStop, executionCount.get());
    }

    /**
     * 验证消息队列停止时处理已经接受的消息。
     */
    @Test
    void messageQueueDrainsAcceptedMessagesOnStop() {
        List<Integer> consumed = new CopyOnWriteArrayList<>();
        MessageQueue<Integer> queue = new MessageQueue<>("message-queue-test", consumed::addAll, 1, 3);

        assertTrue(queue.produce(1));
        assertTrue(queue.produce(2));
        assertTrue(queue.produce(3));
        queue.stop();

        assertEquals(List.of(1, 2, 3), consumed);
        assertFalse(queue.produce(4));
    }

    /**
     * 验证预热令牌桶会拒绝超出即时容量的请求。
     */
    @Test
    void tokenBucketHonorsZeroTimeout() {
        TokenBucket tokenBucket = TokenBucket.create(1.0D, Duration.ofSeconds(10));

        assertTrue(tokenBucket.tryAcquire(1, Duration.ZERO));
        assertFalse(tokenBucket.tryAcquire(1, Duration.ZERO));
    }
}
