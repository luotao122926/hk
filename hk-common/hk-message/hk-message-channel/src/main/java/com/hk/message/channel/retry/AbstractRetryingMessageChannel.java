package com.hk.message.channel.retry;

import com.hk.common.core.utils.StringUtils;
import com.hk.message.core.channel.MessageChannel;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

/**
 * 带有队列重试能力的消息通道基类。
 *
 * @author hk
 * @date 2026-07-24 19:30:00
 */
public abstract class AbstractRetryingMessageChannel implements MessageChannel {
    /**
     * 日志对象。
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 发件箱回写网关。
     */
    private final MessageOutboxGateway outboxGateway;

    /**
     * 重试队列。
     */
    private final DelayQueue<RetryTask> retryQueue = new DelayQueue<>();

    /**
     * 创建带重试能力的消息通道。
     *
     * @param outboxGateway 发件箱回写网关
     */
    protected AbstractRetryingMessageChannel(MessageOutboxGateway outboxGateway) {
        this.outboxGateway = outboxGateway;
        startWorker();
    }

    /**
     * 获取通道类型。
     *
     * @return 通道类型
     */
    @Override
    public abstract MessageChannelType getType();

    /**
     * 发送消息并进入通道自身的重试队列。
     *
     * @param envelope 消息信封
     */
    @Override
    public void send(MessageEnvelope envelope) {
        if (envelope == null) {
            return;
        }
        retryQueue.offer(new RetryTask(envelope, 0, System.currentTimeMillis()));
    }

    /**
     * 执行一次真实发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    protected abstract void doSend(MessageEnvelope envelope) throws Exception;

    /**
     * 计算下一次重试等待时长。
     *
     * @param retryCount 当前重试次数，第一次失败后为 1
     * @return 等待毫秒数
     */
    protected abstract long nextRetryDelayMillis(int retryCount);

    /**
     * 启动后台消费线程。
     */
    private void startWorker() {
        Thread worker = new Thread(this::drainQueue, "hk-message-retry-" + getClass().getSimpleName());
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * 持续消费重试队列。
     */
    private void drainQueue() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                RetryTask task = retryQueue.take();
                sendOnce(task);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            } catch (Exception exception) {
                logger.error("消息重试队列处理失败", exception);
            }
        }
    }

    /**
     * 处理单条消息发送。
     *
     * @param task 重试任务
     */
    private void sendOnce(RetryTask task) {
        MessageEnvelope envelope = task.envelope();
        MessageChannelType channelType = getType();
        try {
            doSend(envelope);
            if (outboxGateway != null) {
                outboxGateway.markSuccess(envelope.getMessageId(), channelType);
            }
        } catch (Exception exception) {
            int maxRetries = normalizeMaxRetries(envelope.getMaxRetries());
            int nextRetryCount = task.retryCount() + 1;
            long delayMillis = nextRetryDelayMillis(nextRetryCount);
            LocalDateTime nextRetryTime = nextRetryCount <= maxRetries
                    ? LocalDateTime.now().plusNanos(delayMillis * 1_000_000L)
                    : null;
            if (outboxGateway != null) {
                outboxGateway.markFailure(
                        envelope.getMessageId(),
                        channelType,
                        trimErrorMessage(exception.getMessage()),
                        nextRetryTime
                );
            }
            if (nextRetryCount <= maxRetries) {
                retryQueue.offer(new RetryTask(envelope, nextRetryCount, System.currentTimeMillis() + delayMillis));
            }
        }
    }

    /**
     * 规范化最大重试次数。
     *
     * @param maxRetries 原始重试次数
     * @return 规范化后的重试次数
     */
    private int normalizeMaxRetries(Integer maxRetries) {
        return Math.max(0, maxRetries == null ? 0 : maxRetries);
    }

    /**
     * 截断错误信息。
     *
     * @param errorMessage 错误信息
     * @return 截断后的错误信息
     */
    private String trimErrorMessage(String errorMessage) {
        if (StringUtils.isBlank(errorMessage)) {
            return "";
        }
        return errorMessage.length() > 2000 ? errorMessage.substring(0, 2000) : errorMessage;
    }

    /**
     * 重试任务。
     *
     * @param envelope 消息信封
     * @param retryCount 已重试次数
     * @param executeAtMillis 执行时间戳
     */
    private record RetryTask(MessageEnvelope envelope, int retryCount, long executeAtMillis)
            implements Delayed {
        /**
         * 获取剩余等待时长。
         *
         * @param unit 时间单位
         * @return 剩余等待时长
         */
        @Override
        public long getDelay(TimeUnit unit) {
            long delay = executeAtMillis - System.currentTimeMillis();
            return unit.convert(delay, TimeUnit.MILLISECONDS);
        }

        /**
         * 比较两个延迟任务。
         *
         * @param other 另一个任务
         * @return 比较结果
         */
        @Override
        public int compareTo(Delayed other) {
            if (other == this) {
                return 0;
            }
            if (other instanceof RetryTask retryTask) {
                return Long.compare(executeAtMillis, retryTask.executeAtMillis);
            }
            return 0;
        }

        /**
         * 创建重试任务。
         *
         * @param envelope 消息信封
         * @param retryCount 已重试次数
         * @param executeAtMillis 执行时间戳
         */
        private RetryTask {
            Objects.requireNonNull(envelope, "envelope");
        }
    }
}
