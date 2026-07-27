package com.hk.algorithm.extension;

import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;

/**
 * 算法输入数据组装扩展点。
 *
 * @author hk
 * @date 2026-07-27 17:50:00
 */
public interface AlgorithmDataAssembler {
    /**
     * 判断是否支持指定算法和业务类型。
     *
     * @param algorithmCode 算法编码
     * @param businessType 业务类型
     * @return 是否支持
     */
    boolean supports(String algorithmCode, String businessType);

    /**
     * 组装算法输入数据。
     *
     * @param request 算法执行提交请求
     * @return 可序列化的算法输入数据
     */
    Object assemble(AlgorithmSubmitRequest request);
}
