package com.hk.system.config;

import com.hk.common.datasource.domain.DynamicDataSourceRefreshResult;
import com.hk.system.service.ISysDataSourceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 动态数据源启动加载器。
 *
 * @author hk
 * @date 2026-07-24 16:00:00
 */
@Slf4j
@Component
public class DynamicDataSourceStartupLoader {
    /**
     * 动态数据源配置服务。
     */
    private final ISysDataSourceConfigService dataSourceConfigService;
    /**
     * 是否启用启动加载。
     */
    @Value("${hk.datasource.dynamic-loading.enabled:true}")
    private boolean enabled;

    /**
     * 创建动态数据源启动加载器。
     *
     * @param dataSourceConfigService 动态数据源配置服务
     */
    public DynamicDataSourceStartupLoader(ISysDataSourceConfigService dataSourceConfigService) {
        this.dataSourceConfigService = dataSourceConfigService;
    }

    /**
     * 应用启动完成后加载全部启用的动态数据源。
     *
     * @param event 应用启动完成事件
     */
    @EventListener(ApplicationReadyEvent.class)
    public void loadAfterApplicationReady(ApplicationReadyEvent event) {
        if (!enabled) {
            log.info("动态数据源启动加载已关闭");
            return;
        }
        try {
            DynamicDataSourceRefreshResult result = dataSourceConfigService.refreshEnabledDataSources();
            log.info("动态数据源启动加载完成，总数：{}，成功：{}，失败：{}",
                    result.getTotalCount(), result.getSuccessCount(), result.getFailureCount());
        } catch (Exception exception) {
            log.warn("动态数据源启动加载失败，系统将继续使用静态数据源", exception);
        }
    }
}
