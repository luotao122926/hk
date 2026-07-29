package com.hk.algorithm.extension;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmInputBase;

import java.nio.file.Path;
import java.util.List;

/**
 * 算法输入文件生成扩展点。
 *
 * @param <I> 算法输入对象类型
 * @author hk
 * @date 2026-07-28 15:52:43
 */
public interface AlgorithmInputFileGenerator<I extends AlgorithmInputBase> {

    /**
     * 将算法输入对象生成为算法实际读取的文件。
     *
     * @param execution 当前算法执行日志
     * @param input 已组装的算法输入对象
     * @param inputDirectory 当前执行任务的受控输入目录
     * @return 已生成的输入文件路径列表
     * @throws Exception 输入文件生成失败时抛出
     */
    List<Path> generate(AlgorithmExecutionLog execution, I input, Path inputDirectory) throws Exception;
}
