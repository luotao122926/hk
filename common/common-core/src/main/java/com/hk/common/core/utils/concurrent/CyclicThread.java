package com.hk.common.core.utils.concurrent;

import com.hk.common.core.trace.TraceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

/**
 * 支持固定间隔和墙钟对齐的周期工作线程。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
public class CyclicThread {

    /**
     * 日志记录器。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(CyclicThread.class);

    /**
     * 线程名称。
     */
    private final String name;

    /**
     * 周期任务。
     */
    private final Runnable runnable;

    /**
     * 周期间隔毫秒数。
     */
    private final long intervalMillis;

    /**
     * 是否按墙钟时间对齐执行。
     */
    private final boolean alignTime;

    /**
     * 生命周期同步锁。
     */
    private final Object lifecycleLock = new Object();

    /**
     * 实际工作线程。
     */
    private final Thread workerThread;

    /**
     * 运行标记。
     */
    private volatile boolean running;

    /**
     * 创建周期工作线程。
     *
     * @param name           线程名称
     * @param daemon         是否为守护线程
     * @param runnable       周期任务
     * @param intervalMillis 周期间隔毫秒数
     * @param alignTime      是否按墙钟时间对齐执行
     */
    public CyclicThread(String name, boolean daemon, Runnable runnable, long intervalMillis, boolean alignTime) {
        if (runnable == null) {
            throw new IllegalArgumentException("周期任务不能为空");
        }
        if (intervalMillis <= 0) {
            throw new IllegalArgumentException("周期间隔必须大于零");
        }
        this.name = name;
        this.runnable = runnable;
        this.intervalMillis = intervalMillis;
        this.alignTime = alignTime;
        this.workerThread = new Thread(this::runLoop, name);
        this.workerThread.setDaemon(daemon);
    }

    /**
     * 启动工作线程并注册 JVM 停机钩子。
     */
    public void start() {
        synchronized (lifecycleLock) {
            if (running) {
                return;
            }
            running = true;
            workerThread.start();
            Runtime.getRuntime().addShutdownHook(new Thread(this::stop, name + "-shutdown"));
        }
    }

    /**
     * 停止工作线程并等待当前任务退出。
     */
    public void stop() {
        synchronized (lifecycleLock) {
            if (!running) {
                return;
            }
            running = false;
            if (workerThread.getState() != Thread.State.TERMINATED) {
                workerThread.interrupt();
                try {
                    workerThread.join();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LOGGER.warn("等待周期线程停止时被中断，name={}", name, exception);
                }
            }
        }
    }

    /**
     * 执行周期循环；首次立即执行，后续根据配置等待固定间隔或下一个对齐点。
     */
    private void runLoop() {
        LOGGER.info("周期线程启动，name={}", name);
        while (running) {
            try (TraceContext.Scope ignored = TraceContext.open(TraceContext.generate())) {
                try {
                    runnable.run();
                } catch (Throwable throwable) {
                    if (running) {
                        LOGGER.error("周期任务执行失败，name={}", name, throwable);
                    }
                }
            }
            if (running) {
                waitForNextCycle();
            }
        }
        LOGGER.info("周期线程停止，name={}", name);
    }

    /**
     * 等待下一个执行周期。
     */
    private void waitForNextCycle() {
        long waitMillis = alignTime
                ? intervalMillis - System.currentTimeMillis() % intervalMillis
                : intervalMillis;
        try {
            TimeUnit.MILLISECONDS.sleep(waitMillis);
        } catch (InterruptedException exception) {
            if (running) {
                LOGGER.warn("周期线程等待被中断，name={}", name, exception);
            }
        }
    }
}
