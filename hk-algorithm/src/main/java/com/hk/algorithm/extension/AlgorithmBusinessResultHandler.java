package com.hk.algorithm.extension;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmParseResult;

/**
 * 强类型算法输出业务处理扩展点。
 *
 * @param <O> 算法输出业务对象类型
 * @author hk
 * @date 2026-07-28 17:23:35
 */
public interface AlgorithmBusinessResultHandler<O> {

    /**
     * 使用解析后的算法输出对象更新第三方业务数据。
     *
     * @param execution 当前算法执行日志
     * @param resultCode 算法进程结果编码
     * @param output 已解析的算法输出业务对象
     * @return 算法业务处理结果
     * @throws Exception 第三方业务数据处理失败时抛出
     */
    AlgorithmParseResult handle(AlgorithmExecutionLog execution,
                                String resultCode,
                                O output) throws Exception;
}
