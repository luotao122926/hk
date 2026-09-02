package com.hk.common.core.importer.config;

import com.hk.common.core.common.controller.CommonController;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.common.service.CommonServiceImpl;
import com.hk.common.core.excel.strategy.ExcelStrategy;
import com.hk.common.core.excel.strategy.ExcelStrategyRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.util.List;

/**
 * 公共导入导出组件自动配置。
 *
 * @author hk
 * @date 2026-08-13 00:00:00
 */
@AutoConfiguration
@ConditionalOnClass({DataSource.class, MultipartFile.class})
@ConditionalOnBean(DataSource.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ImportAutoConfiguration {

    /**
     * 创建 Excel 策略注册中心。
     *
     * @param strategyProvider Excel 策略提供器
     * @return Excel 策略注册中心
     */
    @Bean
    @ConditionalOnMissingBean
    public ExcelStrategyRegistry excelStrategyRegistry(ObjectProvider<ExcelStrategy> strategyProvider) {
        List<ExcelStrategy> strategies = strategyProvider.orderedStream().toList();
        return new ExcelStrategyRegistry(strategies);
    }

}
