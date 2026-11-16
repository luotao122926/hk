package com.hk.common.core.utils.concurrent;

import com.hk.common.core.trace.TraceContext;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 公共 IO 型和 CPU 型有界线程池，任务按工作特征选择线程池。
 *
 * @author hk
 * @date 2026-10-29 16:00:00
 */
public final class CommonThreadPools {

    /**
     * 当前运行环境的可用处理器数量。
     */
    private static final int PROCESSORS = Runtime.getRuntime().availableProcessors();

    /**
     * 公共线程池任务队列容量。
     */
    private static final int QUEUE_CAPACITY = 256;

    /**
     * 空闲线程回收秒数。
     */
    private static final long KEEP_ALIVE_SECONDS = 60L;

    /**
     * 标识共享 IO 池工作线程，防止嵌套提交等待导致饥饿。
     */
    private static final ThreadLocal<Boolean> IO_WORKER = new ThreadLocal<>();

    /**
     * IO 任务线程池，限制并发上限以控制外部服务压力。
     */
    private static ThreadPoolExecutor ioExecutor;

    /**
     * CPU 计算任务线程池，并发数与可用处理器保持一致。
     */
    private static ThreadPoolExecutor cpuExecutor;

    /**
     * 禁止实例化公共线程池入口。
     */
    private CommonThreadPools() {
    }

    /**
     * 获取共享 IO 线程池，调用方不得自行关闭。
     *
     * @return IO 型线程池
     */
    public static synchronized ThreadPoolExecutor ioExecutor() {
        if (ioExecutor == null || ioExecutor.isShutdown()) {
            ioExecutor = create(Math.max(4, Math.min(32, PROCESSORS * 2)), "hk-io-", true);
        }
        return ioExecutor;
    }

    /**
     * 获取共享 CPU 线程池，调用方不得自行关闭。
     *
     * @return CPU 型线程池
     */
    public static synchronized ThreadPoolExecutor cpuExecutor() {
        if (cpuExecutor == null || cpuExecutor.isShutdown()) {
            cpuExecutor = create(Math.max(1, PROCESSORS), "hk-cpu-", false);
        }
        return cpuExecutor;
    }

    /**
     * 判断当前是否在共享 IO 线程池中执行。
     *
     * @return 是否为 IO 工作线程
     */
    public static boolean isIoThread() {
        return Boolean.TRUE.equals(IO_WORKER.get());
    }

    /**
     * 创建有界线程池，饱和时由提交线程执行，关闭后明确拒绝任务。
     * 新线程不继承提交方的线程上下文，业务需要的上下文应显式传递。
     *
     * @param threads 工作线程数量
     * @param prefix 工作线程名称前缀
     * @param io 是否为 IO 型线程池
     * @return 有界线程池
     */
    private static ThreadPoolExecutor create(int threads, String prefix, boolean io) {
        AtomicInteger sequence = new AtomicInteger();
        ThreadFactory factory = task -> {
            Thread thread = new Thread(null, () -> {
                if (io) {
                    IO_WORKER.set(true);
                }
                try {
                    task.run();
                } finally {
                    IO_WORKER.remove();
                }
            }, prefix + sequence.incrementAndGet(), 0, false);
            thread.setDaemon(true);
            return thread;
        };
        ThreadPoolExecutor executor = new ThreadPoolExecutor(threads, threads, KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS, new LinkedBlockingQueue<>(QUEUE_CAPACITY), factory, (task, pool) -> {
                    if (pool.isShutdown()) {
                        throw new RejectedExecutionException("公共线程池已关闭");
                    }
                    task.run();
                }) {
            /**
             * 在提交时捕获编号，同时覆盖提交任务和直接执行任务两种入口。
             *
             * @param command 待执行任务
             */
            @Override
            public void execute(@NonNull Runnable command) {
                super.execute(TraceContext.wrap(command));
            }
        };
        executor.allowCoreThreadTimeOut(true);
        return executor;
    }
}
