package com.hk.common.security.web.config;

import com.hk.common.datasource.tenant.service.TenantRuntimeDataSourceManager;
import com.hk.common.security.web.interceptor.HeaderInterceptor;
import com.hk.common.security.web.interceptor.TenantBusinessDataSourceInterceptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 安全拦截器配置。
 *
 * @author hk
 * @date 2026-08-12 00:00:00
 */
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 租户运行时数据源管理器提供器。
     */
    private final ObjectProvider<TenantRuntimeDataSourceManager> tenantDataSourceManagerProvider;

    /**
     * 创建统一的 MVC 配置。
     *
     * @param tenantDataSourceManagerProvider 租户运行时数据源管理器提供器
     */
    public WebMvcConfig(
            ObjectProvider<TenantRuntimeDataSourceManager> tenantDataSourceManagerProvider) {
        this.tenantDataSourceManagerProvider = tenantDataSourceManagerProvider;
    }

    /**
     * 注册请求头安全上下文拦截器和租户业务数据源拦截器。
     *
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(getHeaderInterceptor())
                .addPathPatterns("/**")
                .order(-10);

        tenantDataSourceManagerProvider.ifAvailable(dataSourceManager ->
                registry.addInterceptor(new TenantBusinessDataSourceInterceptor(dataSourceManager))
                        .addPathPatterns("/**")
                        .order(100));
    }

    /**
     * 创建请求头安全上下文拦截器。
     *
     * @return 请求头安全上下文拦截器
     */
    public HeaderInterceptor getHeaderInterceptor() {
        return new HeaderInterceptor();
    }

}
