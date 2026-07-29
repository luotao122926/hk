package com.hk.algorithm.strategy.apstrategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.extension.AlgorithmBusinessResultHandler;
import org.springframework.stereotype.Component;

/**
 * AP 算法业务结果处理器，负责承接 AP 输出解析后的业务处理。
 *
 * @author hk
 * @date 2026-07-29 14:50:00
 */
@Component
public class ApAlgorithmBusinessResultHandler implements AlgorithmBusinessResultHandler<JsonNode> {

    /**
     * 完成 AP 算法输出解析，当前不执行第三方业务数据变更。
     *
     * @param execution 当前算法执行日志
     * @param resultCode 算法进程结果编码
     * @param output 已解析的算法输出 JSON 树
     * @return AP 算法业务处理结果
     */
    @Override
    public AlgorithmParseResult handle(AlgorithmExecutionLog execution,
                                       String resultCode,
                                       JsonNode output) {
        return new AlgorithmParseResult(true, "算法输出解析完成");
    }
}
