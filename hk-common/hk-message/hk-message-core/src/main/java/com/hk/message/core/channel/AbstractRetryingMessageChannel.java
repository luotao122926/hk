package com.hk.message.core.channel;

import com.hk.common.core.utils.StringUtils;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.gateway.MessageOutboxGateway;
import com.hk.message.core.model.MessageEnvelope;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

import static com.hk.message.core.constant.MessageCoreConstants.DEFAULT_RETRY_COUNT;
import static com.hk.message.core.constant.MessageCoreConstants.ERROR_MESSAGE_MAX_LENGTH;
import static com.hk.message.core.constant.MessageCoreConstants.MILLIS_TO_NANOS;
import static com.hk.message.core.constant.MessageCoreConstants.MIN_RETRY_COUNT;
import static com.hk.message.core.constant.MessageCoreConstants.RETRY_COUNT_INCREMENT;
import static com.hk.message.core.constant.MessageCoreConstants.RETRY_THREAD_NAME_PREFIX;

/**
 * 带有发件箱状态管理和可选队列重试能力的消息通道基类。
 *
 * @author hk
 * @date 2026-07-29 13:20:00
 */
public abstract class AbstractRetryingMessageChannel extends AbstractMessageChannel {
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
     * 创建带有发件箱状态管理能力的消息通道。
     *
     * @param outboxGateway 发件箱回写网关
     */
    protected AbstractRetryingMessageChannel(MessageOutboxGateway outboxGateway) {
        this.outboxGateway = outboxGateway;
        startWorker();
    }

    /**
     * 将消息提交到当前通道的统一发送队列。
     *
     * @param envelope 消息信封
     */
    @Override
    protected final void doSend(MessageEnvelope envelope) {
        retryQueue.offer(new RetryTask(envelope, DEFAULT_RETRY_COUNT, System.currentTimeMillis()));
    }

    /**
     * 执行一次真实发送。
     *
     * @param envelope 消息信封
     * @throws Exception 发送失败时抛出
     */
    protected abstract void sendOnce(MessageEnvelope envelope) throws Exception;

    /**
     * 计算下一次重试等待时长。
     *
     * @param retryCount 当前重试次数，第一次失败后为 1
     * @return 等待毫秒数
     */
    protected abstract long nextRetryDelayMillis(int retryCount);

    /**
     * 判断当前消息是否允许进入自动重试。
     *
     * @param envelope 消息信封
     * @return 是否允许自动重试
     */
    protected boolean retryEnabled(MessageEnvelope envelope) {
        return envelope.isAllowRetry();
    }

    /**
     * 启动后台消费线程。
     */
    private void startWorker() {
        Thread worker = new Thread(this::drainQueue, RETRY_THREAD_NAME_PREFIX + getClass().getSimpleName());
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * 持续消费统一发送队列。
     */
    private void drainQueue() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                RetryTask task = retryQueue.take();
                sendOnce(task);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            } catch (Exception exception) {
                logger.error("消息发送队列处理失败", exception);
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
            sendOnce(envelope);
            if (outboxGateway != null) {
                outboxGateway.markSuccess(envelope.getMessageId(), channelType);
            }
        } catch (Exception exception) {
            int maxRetries = retryEnabled(envelope)
                    ? normalizeMaxRetries(envelope.getMaxRetries())
                    : DEFAULT_RETRY_COUNT;
            int nextRetryCount = task.retryCount() + RETRY_COUNT_INCREMENT;
            long delayMillis = nextRetryDelayMillis(nextRetryCount);
            LocalDateTime nextRetryTime = nextRetryCount <= maxRetries
                    ? LocalDateTime.now().plusNanos(delayMillis * MILLIS_TO_NANOS)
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
        return Math.max(MIN_RETRY_COUNT, maxRetries == null ? DEFAULT_RETRY_COUNT : maxRetries);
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
        return errorMessage.length() > ERROR_MESSAGE_MAX_LENGTH
                ? errorMessage.substring(0, ERROR_MESSAGE_MAX_LENGTH)
                : errorMessage;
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
        public int compareTo(@NonNull Delayed other) {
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
