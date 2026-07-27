package com.hk.algorithm.extension;

import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 算法输入数据组装器注册中心。
 *
 * @author hk
 * @date 2026-07-27 17:50:00
 */
@Component
public class AlgorithmDataAssemblerRegistry {
    /**
     * 已注册的算法输入数据组装器。
     */
    private final List<AlgorithmDataAssembler> assemblers;

    /**
     * 创建算法输入数据组装器注册中心。
     *
     * @param assemblers 算法输入数据组装器列表
     */
    public AlgorithmDataAssemblerRegistry(List<AlgorithmDataAssembler> assemblers) {
        this.assemblers = assemblers;
    }

    /**
     * 获取支持指定算法和业务类型的组装器。
     *
     * @param algorithmCode 算法编码
     * @param businessType 业务类型
     * @return 算法输入数据组装器
     * @throws ServiceException 未找到支持的组装器时抛出
     */
    public AlgorithmDataAssembler getRequired(String algorithmCode, String businessType) {
        return assemblers.stream()
                .filter(assembler -> assembler.supports(algorithmCode, businessType))
                .findFirst()
                .orElseThrow(() -> new ServiceException("未找到算法输入数据组装器: " + algorithmCode));
    }
}
