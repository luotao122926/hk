package com.hk.algorithm.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

/**
 * 算法模块MyBatis映射文件解析测试。
 *
 * @author hk
 * @date 2026-08-28 10:45:00
 */
class AlgorithmMapperXmlTest {

    /**
     * 验证算法执行配置和执行日志映射文件可以被MyBatis完整解析。
     *
     * @throws Exception 映射资源读取或解析失败时抛出
     */
    @Test
    void shouldParseAlgorithmMapperXml() throws Exception {
        Configuration configuration = new Configuration();
        parse(configuration, "mapper/algorithm/AlgorithmExecutionConfigMapper.xml");
        parse(configuration, "mapper/algorithm/AlgorithmExecutionLogMapper.xml");
    }

    /**
     * 使用MyBatis解析指定映射资源。
     *
     * @param configuration MyBatis配置
     * @param resource      映射资源路径
     * @throws Exception 映射资源读取或解析失败时抛出
     */
    private void parse(Configuration configuration, String resource) throws Exception {
        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            XMLMapperBuilder builder = new XMLMapperBuilder(
                    inputStream, configuration, resource, configuration.getSqlFragments());
            builder.parse();
        }
    }
}
