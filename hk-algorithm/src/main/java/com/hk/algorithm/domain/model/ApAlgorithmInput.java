package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;

/**
 * AP 算法输入模型，用于包装 AP 业务提交的算法输入数据。
 *
 * @author hk
 * @date 2026-07-29 14:50:00
 */
@Getter
@Setter
public class ApAlgorithmInput extends AlgorithmInputBase {
    /**
     * 调用方提交的原始算法输入数据。
     */
    private JsonNode inputData;
}
