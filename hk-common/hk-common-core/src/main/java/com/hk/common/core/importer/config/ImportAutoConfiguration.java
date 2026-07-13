package com.hk.common.core.importer.config;

import com.hk.common.core.importer.controller.CommonImportController;
import com.hk.common.core.importer.mapper.ImportLogMapper;
import com.hk.common.core.importer.service.ImportLogService;
import com.hk.common.core.importer.service.impl.ImportLogServiceImpl;
import com.hk.common.core.importer.strategy.ImportStrategy;
import com.hk.common.core.importer.strategy.ImportStrategyRegistry;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.multipart.MultipartFile;

/**
 * 公共导入自动装配
 */
@AutoConfiguration
@ConditionalOnClass({DataSource.class, MultipartFile.class})
@ConditionalOnBean(DataSource.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ImportAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public ImportStrategyRegistry importStrategyRegistry(ObjectProvider<ImportStrategy<?>> strategyProvider) {
        List<ImportStrategy<?>> strategies = strategyProvider.orderedStream().toList();
        return new ImportStrategyRegistry(strategies);
    }

    @Bean
    @ConditionalOnMissingBean
    public ImportLogService importLogService(ImportLogMapper importLogMapper) {
        return new ImportLogServiceImpl(importLogMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public CommonImportController commonImportController(ImportStrategyRegistry importStrategyRegistry) {
        return new CommonImportController(importStrategyRegistry);
    }
}
