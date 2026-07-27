package com.hk.algorithm.extension;

import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 直接使用提交数据的默认算法输入组装器。
 *
 * @author hk
 * @date 2026-07-27 17:50:00
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class DefaultAlgorithmDataAssembler implements AlgorithmDataAssembler {
    /**
     * 默认组装器支持所有未被专用组装器处理的请求。
     *
     * @param algorithmCode 算法编码
     * @param businessType 业务类型
     * @return 始终返回 true
     */
    @Override
    public boolean supports(String algorithmCode, String businessType) {
        return true;
    }

    /**
     * 直接返回请求中的输入数据。
     *
     * @param request 算法执行提交请求
     * @return 请求中的输入数据
     */
    @Override
    public Object assemble(AlgorithmSubmitRequest request) {
        return request.getInputData();
    }
}
