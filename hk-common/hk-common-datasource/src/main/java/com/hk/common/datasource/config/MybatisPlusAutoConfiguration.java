package com.hk.common.datasource.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.hk.common.datasource.handler.AuditMetaObjectHandler;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * MyBatis-Plus 公共自动配置。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
@AutoConfiguration
@ConditionalOnClass({MetaObjectHandler.class, SqlSessionFactory.class})
public class MybatisPlusAutoConfiguration {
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
