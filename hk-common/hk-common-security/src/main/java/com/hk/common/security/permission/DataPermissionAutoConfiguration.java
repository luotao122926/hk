package com.hk.common.security.permission;

import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 数据权限公共组件自动配置。
 *
 * @author hk
 * @date 2026-10-14 14:10:00
 */
@AutoConfiguration
@EnableAspectJAutoProxy
public class DataPermissionAutoConfiguration {

    /**
     * 注册接口资源切面。
     *
     * @return 数据权限切面
     */
    @Bean
    public DataPermissionAspect dataPermissionAspect() {
        return new DataPermissionAspect();
    }

    /**
     * 在分页插件初始化后注册外层权限插件，避免插件顺序影响分页。
     *
     * @param factories 会话工厂提供器
     * @return 插件初始化回调
     */
    @Bean
    public SmartInitializingSingleton dataPermissionMybatisConfigurer(ObjectProvider<SqlSessionFactory> factories) {
        return () -> factories.orderedStream().forEach(factory ->
                factory.getConfiguration().addInterceptor(new DataPermissionSqlInterceptor()));
    }
}
