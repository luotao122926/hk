package com.hk.algorithm.input;

import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.algorithm.domain.model.AlgorithmExecutionContext;
import com.hk.algorithm.extension.AlgorithmBusinessExtension;

/**
 * 算法输入物化策略，将不同来源的输入转换为业务算法可读取的本地文件。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
public interface AlgorithmInputMaterializer {

    /**
     * 获取当前策略支持的输入类型。
     *
     * @return 算法输入类型
     */
    AlgorithmInputType getInputType();

    /**
     * 准备输入来源并调用业务扩展生成算法输入文件。
     *
     * @param context 算法执行上下文
     * @param extension 算法业务扩展
     * @throws Exception 输入下载、转换或写入失败时抛出
     */
    void materialize(AlgorithmExecutionContext context,
                     AlgorithmBusinessExtension extension) throws Exception;
}
