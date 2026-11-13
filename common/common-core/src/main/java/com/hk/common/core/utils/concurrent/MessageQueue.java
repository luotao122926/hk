package com.hk.common.core.utils.concurrent;

import com.hk.common.core.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 支持批量消费和停机排空的消息队列。
 *
 * @param <T> 消息类型
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public class MessageQueue<T> {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(MessageQueue.class);

    /**
     * 队列名称。
     */
    private final String name;

    /**
     * 消息存储队列。
     */
    private final LinkedBlockingQueue<T> queue;

    /**
     * 消费线程池。
     */
    private final ExecutorService consumerExecutor;

    /**
     * 接收消息标记。
     */
    private volatile boolean running = true;

    /**
     * 创建无界批量消息队列。
     *
     * @param name          队列名称
     * @param consumer      批量消费者
     * @param consumerCount 消费线程数量
     * @param batchSize     单批最大数量
     */
    public MessageQueue(String name, MessageConsumer<T> consumer, int consumerCount, int batchSize) {
        this(name, Integer.MAX_VALUE, consumer, consumerCount, batchSize);
    }

    /**
     * 创建批量消息队列。
     *
     * @param name          队列名称
     * @param capacity      队列容量
     * @param consumer      批量消费者
     * @param consumerCount 消费线程数量
     * @param batchSize     单批最大数量
     */
    public MessageQueue(String name, int capacity, MessageConsumer<T> consumer, int consumerCount, int batchSize) {
        validateArguments(name, capacity, consumer, consumerCount, batchSize);
        this.name = name;
        this.queue = new LinkedBlockingQueue<>(capacity);
        this.consumerExecutor = Executors.newFixedThreadPool(consumerCount);
        for (int index = 0; index < consumerCount; index++) {
            consumerExecutor.submit(() -> consumeLoop(consumer, batchSize));
        }
        Runtime.getRuntime().addShutdownHook(new Thread(this::stop, name + "-shutdown"));
    }

    /**
     * 在最多二十毫秒内提交消息。
     *
     * @param message 待提交消息
     * @return 是否提交成功
     */
    public boolean produce(T message) {
        if (message == null || !running) {
            return false;
        }
        try {
            boolean accepted = queue.offer(message, 20, TimeUnit.MILLISECONDS);
            if (!accepted) {
                LOGGER.warn("消息队列已满，name={}", name);
            }
            return accepted;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.warn("提交消息时被中断，name={}", name, exception);
            return false;
        }
    }

    /**
     * 停止接收新消息并在十秒内排空已有消息。
     */
    public void stop() {
        if (!running) {
            return;
        }
        running = false;
        consumerExecutor.shutdown();
        try {
            if (!consumerExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                consumerExecutor.shutdownNow();
            }
        } catch (InterruptedException exception) {
            consumerExecutor.shutdownNow();
            Thread.currentThread().interrupt();
            LOGGER.warn("停止消息队列时被中断，name={}", name, exception);
        }
    }

    /**
     * 校验队列构造参数。
     *
     * @param name          队列名称
     * @param capacity      队列容量
     * @param consumer      消费者
     * @param consumerCount 消费线程数量
     * @param batchSize     单批最大数量
     */
    private void validateArguments(String name, int capacity, MessageConsumer<T> consumer,
                                   int consumerCount, int batchSize) {
        if (StringUtils.isBlank(name) || capacity < 1 || consumer == null || consumerCount < 1 || batchSize < 1) {
            throw new IllegalArgumentException("消息队列参数无效");
        }
    }

    /**
     * 持续批量消费消息，停止后继续处理队列中的剩余数据。
     *
     * @param consumer  消费者
     * @param batchSize 单批最大数量
     */
    private void consumeLoop(MessageConsumer<T> consumer, int batchSize) {
        while (running || !queue.isEmpty()) {
            try {
                T first = queue.poll(3, TimeUnit.SECONDS);
                if (first != null) {
                    List<T> messages = new ArrayList<>(batchSize);
                    messages.add(first);
                    queue.drainTo(messages, batchSize - 1);
                    consumer.consume(messages);
                }
            } catch (InterruptedException exception) {
                if (running) {
                    LOGGER.warn("消费线程被中断，name={}", name, exception);
                }
                Thread.currentThread().interrupt();
                return;
            } catch (Throwable throwable) {
                if (running) {
                    LOGGER.error("批量消费消息失败，name={}", name, throwable);
                }
            }
        }
    }

    /**
     * 批量消息消费者。
     *
     * @param <T> 消息类型
     * @author hk
     * @date 2026-09-16 00:00:00
     */
    @FunctionalInterface
    public interface MessageConsumer<T> {

        /**
         * 消费一批消息。
         *
         * @param messages 消息列表
         */
        void consume(List<T> messages);
    }
}
