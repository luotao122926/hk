package com.hk.algorithm.extension;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * 算法输出业务处理器注册中心。
 *
 * @author hk
 * @date 2026-07-27 17:50:00
 */
@Component
public class AlgorithmResultHandlerRegistry {
    /**
     * 已注册的算法输出业务处理器。
     */
    private final List<AlgorithmResultHandler> handlers;

    /**
     * 创建算法输出业务处理器注册中心。
     *
     * @param handlers 算法输出业务处理器列表
     */
    public AlgorithmResultHandlerRegistry(List<AlgorithmResultHandler> handlers) {
        this.handlers = handlers;
    }

    /**
     * 查询支持指定算法和业务类型的处理器。
     *
     * @param algorithmCode 算法编码
     * @param businessType 业务类型
     * @return 匹配的业务处理器
     */
    public Optional<AlgorithmResultHandler> find(String algorithmCode, String businessType) {
        return handlers.stream()
                .filter(handler -> handler.supports(algorithmCode, businessType))
                .findFirst();
    }
}
