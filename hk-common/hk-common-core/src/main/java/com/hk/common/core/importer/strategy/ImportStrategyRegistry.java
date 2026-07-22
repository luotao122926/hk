package com.hk.common.core.importer.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 导入策略注册器
 */
public class ImportStrategyRegistry {
    private final Map<String, ImportStrategy<?>> strategyMap = new LinkedHashMap<>();

    public ImportStrategyRegistry(List<ImportStrategy<?>> strategies) {
        if (strategies == null) {
            return;
        }
        for (ImportStrategy<?> strategy : strategies) {
            String businessType = strategy.getBusinessType();
            if (StringUtils.isEmpty(businessType)) {
                throw new ServiceException("存在未配置业务类型的导入策略");
            }
            if (strategyMap.containsKey(businessType)) {
                throw new ServiceException("导入策略重复注册: " + businessType);
            }
            strategyMap.put(businessType, strategy);
        }
    }

    public ImportStrategy<?> getStrategy(String businessType) {
        ImportStrategy<?> strategy = strategyMap.get(businessType);
        if (strategy == null) {
            throw new ServiceException("未找到对应的导入策略: " + businessType);
        }
        return strategy;
    }
}
