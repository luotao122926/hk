package com.hk.algorithm.support;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 当前节点算法进程运行信息注册表。
 *
 * @author hk
 * @date 2026-07-27 18:30:00
 */
@Component
public class AlgorithmProcessRegistry {
    /**
     * 执行日志与进程运行信息映射。
     */
    private final Map<Long, ProcessEntry> processes = new ConcurrentHashMap<>();

    /**
     * 注册已经启动的算法进程。
     *
     * @param executionId 执行日志主键
     * @param process 算法进程
     */
    public void register(Long executionId, Process process) {
        ProcessEntry entry = new ProcessEntry(process);
        processes.put(executionId, entry);
        process.onExit().thenAccept(exited -> entry.markExited(exited.exitValue()));
    }

    /**
     * 查询算法进程运行信息。
     *
     * @param executionId 执行日志主键
     * @return 算法进程运行信息
     */
    public Optional<ProcessEntry> find(Long executionId) {
        return Optional.ofNullable(processes.get(executionId));
    }

    /**
     * 移除算法进程运行信息。
     *
     * @param executionId 执行日志主键
     */
    public void remove(Long executionId) {
        processes.remove(executionId);
    }

    /**
     * 终止指定执行任务在当前节点上的进程。
     *
     * @param executionId 执行日志主键
     */
    public void terminate(Long executionId) {
        ProcessEntry entry = processes.get(executionId);
        if (entry != null && entry.isAlive()) {
            entry.process.destroyForcibly();
        }
    }

    /**
     * 算法进程运行信息。
     *
     * @author hk
     * @date 2026-07-27 18:30:00
     */
    public static class ProcessEntry {
        /**
         * 算法进程对象。
         */
        private final Process process;
        /**
         * 进程退出时间。
         */
        private volatile LocalDateTime exitTime;
        /**
         * 进程退出编码。
         */
        private volatile Integer exitCode;

        /**
         * 创建算法进程运行信息。
         *
         * @param process 算法进程对象
         */
        public ProcessEntry(Process process) {
            this.process = process;
        }

        /**
         * 判断算法进程是否仍在运行。
         *
         * @return 算法进程是否仍在运行
         */
        public boolean isAlive() {
            return process.isAlive();
        }

        /**
         * 获取进程退出时间。
         *
         * @return 进程退出时间
         */
        public LocalDateTime getExitTime() {
            return exitTime;
        }

        /**
         * 获取进程退出编码。
         *
         * @return 进程退出编码
         */
        public Integer getExitCode() {
            return exitCode;
        }

        /**
         * 记录算法进程退出信息。
         *
         * @param code 进程退出编码
         */
        private void markExited(int code) {
            this.exitCode = code;
            this.exitTime = LocalDateTime.now();
        }
    }
}
