package com.hk.algorithm.strategy.apstrategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.hk.algorithm.domain.model.AlgorithmAssemblyContext;
import com.hk.algorithm.domain.model.ApAlgorithmInput;
import com.hk.algorithm.extension.AlgorithmDataAssembler;
import org.springframework.stereotype.Component;

/**
 * AP 算法输入数据组装器，将业务请求数据包装为 AP 算法输入对象。
 *
 * @author hk
 * @date 2026-07-29 14:50:00
 */
@Component
public class ApAlgorithmDataAssembler implements AlgorithmDataAssembler<JsonNode, ApAlgorithmInput> {

    /**
     * 将原始业务 JSON 数据包装为 AP 算法输入对象。
     *
     * @param context 算法输入数据组装上下文
     * @return AP 算法输入对象
     */
    @Override
    public ApAlgorithmInput assemble(AlgorithmAssemblyContext<JsonNode> context) {
        ApAlgorithmInput input = new ApAlgorithmInput();
        input.setInputData(context.getBusinessData().deepCopy());
        return input;
    }
}
