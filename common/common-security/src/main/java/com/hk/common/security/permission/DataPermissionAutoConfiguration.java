package com.hk.common.security.permission;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 数据权限公共组件自动配置。
 *
 * @author hk
 * @date 2026-10-14 14:10:00
 */
@AutoConfiguration
public class DataPermissionAutoConfiguration {

    /**
     * 为公共基础服务提供权限查询执行器，避免核心组件反向依赖安全模块。
     *
     * @return 权限查询执行器
     */
    @Bean
    public BaseServiceImpl.PermissionQueryExecutor dataPermissionQueryExecutor() {
        return new DataPermissionSqlUtils.QueryExecutor();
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
