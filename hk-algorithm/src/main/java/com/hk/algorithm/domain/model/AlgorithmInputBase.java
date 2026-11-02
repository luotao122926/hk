package com.hk.algorithm.domain.model;

import lombok.Getter;
import lombok.Setter;

/**
 * 算法输入基础模型，统一承载每种算法输入都需要的执行上下文。
 *
 * @author hk
 * @date 2026-07-28 10:51:53
 */
@Getter
@Setter
public class AlgorithmInputBase {

    /**
     * 算法执行日志主键。
     */
    private Long executionId;

    /**
     * 算法编码。
     */
    private String algorithmCode;

    /**
     * 业务类型。
     */
    private String businessType;
}
