package com.hk.common.datasource.mybatis.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.hk.common.datasource.audit.handler.AuditMetaObjectHandler;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * MyBatis-Plus 公共自动配置。
 *
 * @author hk
 * @date 2026-10-08 13:56:18
 */
@AutoConfiguration
@ConditionalOnClass({MetaObjectHandler.class, SqlSessionFactory.class})
public class MybatisPlusAutoConfiguration {

    /**
     * 创建公共乐观锁拦截器，为版本更新提供原始版本参数并递增版本。
     *
     * @return MyBatis-Plus 拦截器；业务服务自定义拦截器时自行配置乐观锁
     */
    @Bean
    @ConditionalOnMissingBean(MybatisPlusInterceptor.class)
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }

    /**
     * 创建审计字段自动填充处理器。
     *
     * @return 审计字段自动填充处理器
     */
    @Bean
    @ConditionalOnMissingBean(MetaObjectHandler.class)
    public MetaObjectHandler auditMetaObjectHandler() {
        return new AuditMetaObjectHandler();
    }
}
