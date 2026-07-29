package com.hk.algorithm.strategy.defaultstrategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;
import com.hk.algorithm.domain.model.DefaultAlgorithmInput;
import com.hk.algorithm.extension.AlgorithmDataAssembler;
import org.springframework.stereotype.Component;

/**
 * 默认算法输入数据组装器，将业务请求数据包装为基础算法输入对象。
 *
 * @author hk
 * @date 2026-07-28 15:52:43
 */
@Component
public class DefaultAlgorithmDataAssembler implements AlgorithmDataAssembler<JsonNode, DefaultAlgorithmInput> {

    /**
     * 将原始业务 JSON 数据包装为默认算法输入对象。
     *
     * @param context 算法输入数据组装上下文
     * @return 默认算法输入对象
     */
    @Override
    public DefaultAlgorithmInput assemble(AlgorithmAssemblyContext<JsonNode> context) {
        DefaultAlgorithmInput input = new DefaultAlgorithmInput();
        input.setInputData(context.getBusinessData().deepCopy());
        return input;
    }
}
