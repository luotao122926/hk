package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/**
 * 工作流 Mapper XML 结构测试。
 *
 * @author hk
 * @date 2026-09-23 11:20:00
 */
class WorkflowMapperXmlTest {

    /**
     * 工作流 Mapper XML 资源路径。
     */
    private static final List<String> MAPPER_RESOURCES = List.of(
            "mapper/workflow/WorkflowApplicationMapper.xml",
            "mapper/workflow/WorkflowBusinessDefinitionMapper.xml",
            "mapper/workflow/WorkflowEventOutboxMapper.xml",
            "mapper/workflow/WorkflowOperationLogMapper.xml",
            "mapper/workflow/WorkflowProcessVersionMapper.xml");

    /**
     * 解析单个 Mapper XML。
     *
     * @param resource      Mapper XML 资源路径
     * @param configuration MyBatis 配置
     * @throws Exception 资源读取或映射解析失败时抛出
     */
    private static void parse(String resource, Configuration configuration) throws Exception {
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            XMLMapperBuilder builder = new XMLMapperBuilder(
                    input, configuration, resource, configuration.getSqlFragments());
            builder.parse();
        }
    }

    /**
     * 验证全部工作流 Mapper XML 能被 MyBatis 正常解析。
     */
    @Test
    void shouldParseAllWorkflowMapperXmlFiles() {
        Configuration configuration = new Configuration();
        for (String resource : MAPPER_RESOURCES) {
            assertDoesNotThrow(() -> parse(resource, configuration), resource);
        }
    }
}
