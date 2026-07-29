package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmFileScene;
import lombok.Builder;
import lombok.Getter;

/**
 * 算法输入、输出和文件操作上下文。
 *
 * @author hk
 * @date 2026-07-29 11:30:00
 */
@Getter
@Builder
public class AlgorithmFileContext {

    /**
     * 当前算法执行日志。
     */
    private final AlgorithmExecutionLog execution;

    /**
     * 当前文件生命周期场景。
     */
    private final AlgorithmFileScene scene;

    /**
     * 输入组装使用的业务请求数据。
     */
    private final JsonNode businessData;

    /**
     * 算法进程完成结果编码。
     */
    private final String resultCode;
}
