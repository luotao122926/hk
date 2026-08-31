package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmInputType;
import lombok.Builder;
import lombok.Getter;

/**
 * 算法业务扩展统一执行上下文。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Getter
@Builder
public class AlgorithmExecutionContext {
    /** 算法执行日志。 */
    private final AlgorithmExecutionLog execution;
    /** 算法执行配置。 */
    private final AlgorithmExecutionConfig config;
    /** 算法输入类型。 */
    private final AlgorithmInputType inputType;
    /** 原始业务输入数据。 */
    private final JsonNode businessData;
    /** 算法文件工作上下文。 */
    private final AlgorithmDataContext<?> dataContext;
}
