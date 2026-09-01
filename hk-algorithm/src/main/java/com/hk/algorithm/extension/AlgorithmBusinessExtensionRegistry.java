package com.hk.algorithm.extension;

import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmBusinessType;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 按业务类型管理算法扩展，避免为每个业务拆分多组处理器。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@Component
public class AlgorithmBusinessExtensionRegistry {

    /**
     * 业务类型与扩展实现的索引。
     */
    private final Map<AlgorithmBusinessType, AlgorithmBusinessExtension> extensions =
            new EnumMap<>(AlgorithmBusinessType.class);

    /**
     * 创建算法业务扩展注册中心。
     *
     * @param extensions Spring发现的业务扩展列表
     */
    public AlgorithmBusinessExtensionRegistry(List<AlgorithmBusinessExtension> extensions) {
        for (AlgorithmBusinessExtension extension : extensions) {
            AlgorithmBusinessType businessType = extension.getBusinessType();
            if (businessType == null || this.extensions.put(businessType, extension) != null) {
                throw new ServiceException("算法业务扩展类型为空或重复注册");
            }
        }
        for (AlgorithmBusinessType businessType : AlgorithmBusinessType.values()) {
            if (!this.extensions.containsKey(businessType)) {
                throw new ServiceException("未注册算法业务扩展: " + businessType.getCode());
            }
        }
    }

    /**
     * 根据业务类型获取算法扩展。
     *
     * @param businessType 业务类型
     * @return 算法业务扩展
     */
    public AlgorithmBusinessExtension getRequired(AlgorithmBusinessType businessType) {
        AlgorithmBusinessExtension extension = extensions.get(businessType);
        if (extension == null) {
            throw new ServiceException("未注册算法业务扩展: " + businessType);
        }
        return extension;
    }

    /**
     * 根据执行日志获取算法扩展。
     *
     * @param execution 算法执行日志
     * @return 算法业务扩展
     */
    public AlgorithmBusinessExtension getRequired(AlgorithmExecutionLog execution) {
        return getRequired(AlgorithmBusinessType.fromCode(execution.getBusinessType()));
    }
}
