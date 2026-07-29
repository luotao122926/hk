package com.hk.algorithm.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Getter;
import lombok.Setter;

/**
 * 默认算法输入模型，用于包装未配置专用数据组装器的业务输入数据。
 *
 * @author hk
 * @date 2026-07-27 16:50:00
 */
@Getter
@Setter
public class DefaultAlgorithmInput extends AlgorithmInputBase {
    /**
     * 调用方提交的原始算法输入数据。
     */
    private JsonNode inputData;
}
