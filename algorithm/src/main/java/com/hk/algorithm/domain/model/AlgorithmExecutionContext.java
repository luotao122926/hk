package com.hk.algorithm.domain.model;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.nio.file.Path;

/**
 * 算法业务扩展统一执行上下文。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Getter
@Setter
@Builder
public class AlgorithmExecutionContext<T> {

    /**
     * 算法执行日志。
     */
    private AlgorithmExecutionLog execution;

    /**
     * 算法执行配置。
     */
    private AlgorithmExecutionConfig config;

    /**
     * 算法输入类型。
     */
    private AlgorithmInputType inputType;

    /**
     * 原始业务输入数据，文件输入时为本地文件路径字符串，结构化输入时为业务输入模型。
     */
    private T businessData;

    /**
     * 算法工作目录。
     */
    private AlgorithmWorkspace workspace;

    /**
     * 文件输入对应的本地执行文件。
     */
    private Path inputFile;
}
