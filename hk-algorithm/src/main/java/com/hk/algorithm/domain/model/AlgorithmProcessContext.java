package com.hk.algorithm.domain.model;

import com.hk.algorithm.config.AlgorithmExecutionProperties;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import lombok.Builder;
import lombok.Getter;

import java.nio.file.Path;

/**
 * 算法进程命令构建上下文。
 *
 * @author hk
 * @date 2026-07-28 16:33:34
 */
@Getter
@Builder
public class AlgorithmProcessContext {

    /**
     * 当前算法执行日志。
     */
    private final AlgorithmExecutionLog execution;

    /**
     * 当前算法运行协议定义。
     */
    private final AlgorithmExecutionProperties.Definition definition;

    /**
     * 本次算法执行工作目录。
     */
    private final Path workDirectory;

    /**
     * 已物化到本地的算法输入文件路径。
     */
    private final Path inputDirectory;

    /**
     * 算法输出文件路径。
     */
    private final Path outputDirectory;

    /**
     * 算法状态文件路径。
     */
    private final Path statusPath;

    /**
     * 算法运行日志文件路径。
     */
    private final Path logPath;
}
