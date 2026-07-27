package com.hk.algorithm.extension;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmParseResult;

import java.io.InputStream;

/**
 * 算法输出业务解析扩展点。
 *
 * @author hk
 * @date 2026-07-27 17:50:00
 */
public interface AlgorithmResultHandler {
    /**
     * 获取业务结果处理器编码。
     *
     * @return 业务结果处理器编码
     */
    String getHandlerCode();

    /**
     * 判断是否支持指定算法和业务类型。
     *
     * @param algorithmCode 算法编码
     * @param businessType 业务类型
     * @return 是否支持
     */
    boolean supports(String algorithmCode, String businessType);

    /**
     * 解析算法输出并更新第三方业务数据。
     *
     * @param execution 算法执行日志
     * @param outputStream 算法输出文件流
     * @return 业务解析结果
     * @throws Exception 业务解析失败时抛出
     */
    AlgorithmParseResult handle(AlgorithmExecutionLog execution, InputStream outputStream) throws Exception;
}
