package com.hk.algorithm.strategy.defaultstrategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.model.AlgorithmParseResult;
import com.hk.algorithm.extension.AlgorithmBusinessResultHandler;
import org.springframework.stereotype.Component;

/**
 * 默认算法业务结果处理器，为未接入专用业务服务的示例策略保留纯解析链路。
 *
 * @author hk
 * @date 2026-07-28 17:23:35
 */
@Component
public class DefaultAlgorithmBusinessResultHandler implements AlgorithmBusinessResultHandler<JsonNode> {

    /**
     * 完成默认算法输出解析，不执行任何第三方业务数据变更。
     *
     * @param execution 当前算法执行日志
     * @param resultCode 算法进程结果编码
     * @param output 已解析的算法输出 JSON 树
     * @return 默认算法业务处理结果
     */
    @Override
    public AlgorithmParseResult handle(AlgorithmExecutionLog execution,
                                       String resultCode,
                                       JsonNode output) {
        return new AlgorithmParseResult(true, "算法输出解析完成");
    }
}
