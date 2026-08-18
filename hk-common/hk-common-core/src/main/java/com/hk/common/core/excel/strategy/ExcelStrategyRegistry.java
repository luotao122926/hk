package com.hk.common.core.excel.strategy;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.exporter.strategy.ExportStrategy;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.utils.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves all import and export operations through one business registry.
 */
public class ExcelStrategyRegistry {
    private final Map<String, ExcelStrategy> strategyMap = new LinkedHashMap<>();

    public ExcelStrategyRegistry(List<ExcelStrategy> strategies) {
        for (ExcelStrategy strategy : strategies) {
            String businessType = strategy.getBusinessType();
            if (StringUtils.isEmpty(businessType)) {
                throw new ServiceException("存在未配置业务类型的Excel策略");
            }
            if (strategyMap.putIfAbsent(businessType, strategy) != null) {
                throw new ServiceException("Excel策略重复注册: " + businessType);
            }
        }
    }

    public ExcelStrategy getStrategy(String businessType) {
        ExcelStrategy strategy = strategyMap.get(businessType);
        if (strategy == null) {
            throw new ServiceException("未找到对应的Excel策略: " + businessType);
        }
        return strategy;
    }

    public ImportStrategy<?> requireImportStrategy(String businessType) {
        ExcelStrategy strategy = getStrategy(businessType);
        if (strategy instanceof ImportStrategy<?> importStrategy) {
            return importStrategy;
        }
        throw new IllegalStateException("Excel strategy does not support import: " + businessType);
    }

    public ExportStrategy<?> requireExportStrategy(String businessType) {
        ExcelStrategy strategy = getStrategy(businessType);
        if (strategy instanceof ExportStrategy<?> exportStrategy) {
            return exportStrategy;
        }
        throw new IllegalStateException("Excel strategy does not support export: " + businessType);
    }
}
