package com.hk.common.file.executor;

import com.hk.common.core.trace.TraceContext;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 公共文件组件批量操作线程池。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
public final class FileThreadPool {

    /**
     * 文件批量操作最大并发线程数。
     */
    private static final int MAX_THREADS = 10;

    /**
     * 文件批量操作线程池实例。
     */
    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
            MAX_THREADS, MAX_THREADS, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(500), new FileThreadFactory(),
            new ThreadPoolExecutor.CallerRunsPolicy()) {
        /**
         * 为批量文件任务传递提交线程的链路编号。
         *
         * @param command 文件操作任务
         */
        @Override
        public void execute(@NonNull Runnable command) {
            super.execute(TraceContext.wrap(command));
        }
    };

    private FileThreadPool() {
    }

    /**
     * 获取文件批量操作线程池。
     *
     * @return 文件批量操作线程池
     */
    public static ThreadPoolExecutor executor() {
        return EXECUTOR;
    }

    /**
     * 文件线程工厂，统一设置线程名称和守护属性。
     *
     * @author hk
     * @date 2026-09-01 10:00:00
     */
    private static final class FileThreadFactory implements ThreadFactory {

        private final AtomicInteger sequence = new AtomicInteger(1);

        /**
         * 创建文件批量操作线程。
         *
         * @param runnable 线程执行任务
         * @return 新建线程
         */
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "hk-file-" + sequence.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        }
    }
}
