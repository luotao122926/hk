package com.hk.algorithm.extension;

import com.hk.algorithm.domain.AlgorithmExecutionLog;

import java.nio.file.Path;

/**
 * 算法输出文件解析扩展点。
 *
 * @param <O> 算法输出业务对象类型
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public interface AlgorithmOutputParser<O> {

    /**
     * 将算法输出文件解析为强类型业务对象。
     *
     * @param execution 当前算法执行日志
     * @param outputDirectory 当前执行任务的受控输出目录
     * @return 解析后的算法输出业务对象
     * @throws Exception 输出文件解析失败时抛出
     */
    O parse(AlgorithmExecutionLog execution, Path outputDirectory) throws Exception;
}
