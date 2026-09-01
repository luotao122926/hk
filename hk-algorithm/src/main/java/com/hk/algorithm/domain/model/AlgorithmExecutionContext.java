package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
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
public class AlgorithmExecutionContext {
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
     * 原始业务输入数据，文件输入时为文件标识字符串节点。
     */
    private JsonNode businessData;
    /**
     * 算法工作目录。
     */
    private AlgorithmWorkspace workspace;
    /**
     * 文件输入下载后的本地暂存文件。
     */
    private Path inputFile;
}
