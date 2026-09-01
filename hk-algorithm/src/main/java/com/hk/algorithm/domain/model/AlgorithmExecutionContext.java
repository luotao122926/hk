package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import lombok.Builder;
import lombok.Getter;

import java.nio.file.Path;

/**
 * 算法业务扩展统一执行上下文。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Getter
@Builder
public class AlgorithmExecutionContext {
    /**
     * 算法执行日志。
     */
    private final AlgorithmExecutionLog execution;
    /**
     * 算法执行配置。
     */
    private final AlgorithmExecutionConfig config;
    /**
     * 算法输入类型。
     */
    private final AlgorithmInputType inputType;
    /**
     * 原始业务输入数据，文件输入时为文件标识字符串节点。
     */
    private final JsonNode businessData;
    /**
     * 算法工作目录。
     */
    private final Path workDirectory;
    /**
     * 算法输入目录。
     */
    private final Path inputDirectory;
    /**
     * 算法输出目录。
     */
    private final Path outputDirectory;
    /**
     * 算法状态文件路径。
     */
    private final Path statusPath;
    /**
     * 算法运行日志路径。
     */
    private final Path logPath;
    /**
     * 文件输入下载后的本地暂存文件。
     */
    private final Path stagedInputFile;
}
