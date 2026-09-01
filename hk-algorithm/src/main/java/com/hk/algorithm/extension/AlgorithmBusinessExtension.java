package com.hk.algorithm.extension;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.domain.model.AlgorithmProcessSpec;

/**
 * 算法业务扩展契约，仅承载业务输入格式、执行命令和结果解析差异。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
public interface AlgorithmBusinessExtension {

    /**
     * 获取业务类型。
     *
     * @return 业务类型
     */
    AlgorithmBusinessType getBusinessType();

    /**
     * 将统一输入来源转换为当前业务算法要求的输入文件。
     *
     * @param context 算法执行上下文
     * @throws Exception 输入文件生成失败时抛出
     */
    void prepareInput(AlgorithmExecutionContext context) throws Exception;

    /**
     * 根据当前业务算法协议构建进程启动说明。
     *
     * @param context 算法执行上下文
     * @return 算法进程启动说明
     */
    AlgorithmProcessSpec buildCommand(AlgorithmExecutionContext context);

    /**
     * 解析算法输出并完成业务处理。
     *
     * @param context 算法执行上下文
     * @return 输出解析结果
     * @throws Exception 输出解析或业务处理失败时抛出
     */
    AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception;
}
