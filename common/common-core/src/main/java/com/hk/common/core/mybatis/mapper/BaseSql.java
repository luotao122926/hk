package com.hk.common.core.mybatis.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;

import java.io.IOException;
import java.io.InputStream;

/**
 * 公共基础 SQL 注册入口，每个会话工厂独立加载一次。
 *
 * @author hk
 * @date 2026-11-02
 */
public final class BaseSql {

    /**
     * 公共映射资源路径。
     */
    private static final String RESOURCE = "mapper/common/BaseSqlMapper.xml";

    private BaseSql() {
    }

    /**
     * 在业务映射解析前注册公共片段，兼容手动创建会话工厂的场景。
     *
     * @param configuration 当前会话工厂配置
     */
    public static void register(Configuration configuration) {
        if (configuration.isResourceLoaded(RESOURCE)) {
            return;
        }
        try (InputStream input = BaseSql.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("公共基础 SQL 资源不存在：" + RESOURCE);
            }
            new XMLMapperBuilder(input, configuration, RESOURCE, configuration.getSqlFragments()).parse();
        } catch (IOException exception) {
            throw new IllegalStateException("加载公共基础 SQL 资源失败", exception);
        }
    }
}
