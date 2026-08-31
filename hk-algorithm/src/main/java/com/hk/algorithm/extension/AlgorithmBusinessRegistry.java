package com.hk.algorithm.extension;

import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 算法业务扩展注册中心。
 *
 * @author hk
 * @date 2026-08-31 00:00:00
 */
@Component
public class AlgorithmBusinessRegistry {
    private final Map<AlgorithmBusinessType, AlgorithmBusinessExtension> extensions =
            new EnumMap<>(AlgorithmBusinessType.class);

    /** 注册业务扩展。 */
    public AlgorithmBusinessRegistry(List<AlgorithmBusinessExtension> extensions) {
        for (AlgorithmBusinessExtension extension : extensions) {
            if (extension.businessType() == null
                    || this.extensions.put(extension.businessType(), extension) != null) {
                throw new ServiceException("算法业务扩展类型为空或重复注册");
            }
        }
    }

    /** 获取指定业务扩展。 */
    public AlgorithmBusinessExtension getRequired(AlgorithmBusinessType type) {
        AlgorithmBusinessExtension extension = extensions.get(type);
        if (extension == null) {
            throw new ServiceException("未注册算法业务扩展: " + type);
        }
        return extension;
    }

    /**
     * 按兼容调用命名获取业务扩展。
     *
     * @param type 业务类型
     * @return 业务扩展
     */
    public AlgorithmBusinessExtension getRequiredComponent(AlgorithmBusinessType type) {
        return getRequired(type);
    }
}
