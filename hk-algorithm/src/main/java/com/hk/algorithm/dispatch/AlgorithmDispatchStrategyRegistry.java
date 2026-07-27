package com.hk.algorithm.dispatch;

import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * 算法调度触发策略注册中心。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
 */
@Component
public class AlgorithmDispatchStrategyRegistry {
    /**
     * 调度方式与触发策略映射。
     */
    private final Map<AlgorithmDispatchMode, AlgorithmDispatchStrategy> strategies =
            new EnumMap<>(AlgorithmDispatchMode.class);

    /**
     * 创建算法调度触发策略注册中心。
     *
     * @param strategyList 调度触发策略列表
     */
    public AlgorithmDispatchStrategyRegistry(List<AlgorithmDispatchStrategy> strategyList) {
        for (AlgorithmDispatchStrategy strategy : strategyList) {
            strategies.put(strategy.getMode(), strategy);
        }
    }

    /**
     * 获取指定方式的调度触发策略。
     *
     * @param mode 调度触发方式
     * @return 调度触发策略
     * @throws ServiceException 未注册指定策略时抛出
     */
    public AlgorithmDispatchStrategy getRequired(AlgorithmDispatchMode mode) {
        AlgorithmDispatchStrategy strategy = strategies.get(mode);
        if (strategy == null) {
            throw new ServiceException("未注册算法调度策略: " + mode);
        }
        return strategy;
    }
}
