package com.hk.algorithm.extension;

import com.hk.algorithm.domain.AlgorithmExecutionConfig;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;

import java.nio.file.Path;

/**
 * 算法业务扩展契约，仅承载业务输入物化和输出解析差异。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
public interface AlgorithmBusinessExtension {

    /**
     * 获取业务类型。
     *
     * @return 业务类型
     */
    AlgorithmBusinessType getBusinessType();

    /**
     * 获取业务输入文件目录。
     *
     * @param execution 执行日志
     * @param config 执行配置
     * @return 输入文件目录
     */
    Path resolveInputDirectory(AlgorithmExecutionLog execution, AlgorithmExecutionConfig config);

    /**
     * 获取业务输出文件目录。
     *
     * @param execution 执行日志
     * @param config 执行配置
     * @return 输出文件目录
     */
    Path resolveOutputDirectory(AlgorithmExecutionLog execution, AlgorithmExecutionConfig config);

    /**
     * 将业务输入物化为算法输入文件。
     *
     * @param context 算法执行上下文
     * @throws Exception 输入文件生成失败时抛出
     */
    void prepareInput(AlgorithmExecutionContext context) throws Exception;

    /**
     * 解析算法输出并完成业务处理。
     *
     * @param context 算法执行上下文
     * @return 输出解析结果
     * @throws Exception 输出解析或业务处理失败时抛出
     */
    AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception;
}
