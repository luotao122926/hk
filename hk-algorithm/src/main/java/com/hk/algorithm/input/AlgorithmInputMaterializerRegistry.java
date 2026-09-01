package com.hk.algorithm.input;

import com.hk.algorithm.domain.enums.AlgorithmInputType;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 算法输入物化策略注册中心。
 *
 * @author hk
 * @date 2026-09-01 10:00:00
 */
@Component
public class AlgorithmInputMaterializerRegistry {

    /**
     * 输入类型与物化策略映射。
     */
    private final Map<AlgorithmInputType, AlgorithmInputMaterializer> materializers =
            new EnumMap<>(AlgorithmInputType.class);

    /**
     * 创建算法输入物化策略注册中心。
     *
     * @param materializers Spring发现的输入物化策略
     */
    public AlgorithmInputMaterializerRegistry(List<AlgorithmInputMaterializer> materializers) {
        for (AlgorithmInputMaterializer materializer : materializers) {
            AlgorithmInputType inputType = materializer.getInputType();
            if (inputType == null || this.materializers.put(inputType, materializer) != null) {
                throw new ServiceException("算法输入物化策略类型为空或重复注册");
            }
        }
    }

    /**
     * 根据输入类型获取物化策略。
     *
     * @param inputType 算法输入类型
     * @return 输入物化策略
     */
    public AlgorithmInputMaterializer getRequired(AlgorithmInputType inputType) {
        AlgorithmInputMaterializer materializer = materializers.get(inputType);
        if (materializer == null) {
            throw new ServiceException("未注册算法输入物化策略: " + inputType);
        }
        return materializer;
    }
}
