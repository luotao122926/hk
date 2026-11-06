package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.workflow.convert.WorkflowBusinessDefinitionConvert;
import com.hk.workflow.domain.dto.WorkflowBusinessDefinitionDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 流程入口图标的转换、持久化及已发布列表投影测试。
 *
 * @author hk
 * @date 2026-10-08 16:30:00
 */
class WorkflowDefinitionIconMappingTest {

    /**
     * 验证图标穿过 DTO、实体和 VO 转换后保持原值。
     */
    @Test
    void shouldPreserveIconAcrossConversion() {
        var converter = Mappers.getMapper(WorkflowBusinessDefinitionConvert.class);
        var dto = new WorkflowBusinessDefinitionDTO();
        dto.setIcon("/files/leave.png");
        var entity = converter.toEntity(dto);
        assertEquals(dto.getIcon(), entity.getIcon());
        assertEquals(dto.getIcon(), converter.toVo(entity).getIcon());
    }

    /**
     * 验证定义读取与已发布流程入口均读取数据库图标。
     *
     * @throws Exception 映射文件读取或解析失败时抛出
     */
    @Test
    void shouldProjectDefinitionIconInCatalog() throws Exception {
        var configuration = new Configuration();
        for (String resource : new String[]{"mapper/workflow/WorkflowBusinessDefinitionMapper.xml",
                "mapper/workflow/WorkflowProcessVersionMapper.xml"}) {
            try (var input = Resources.getResourceAsStream(resource)) {
                BaseSql.register(configuration);
                new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }
        var definitions = configuration.getMappedStatement(WorkflowBusinessDefinitionMapper.class.getName()
                + ".selectWorkflowBusinessDefinitionList");
        assertTrue(definitions.getBoundSql(new WorkflowBusinessDefinitionDTO()).getSql().contains("bt.icon"));
        var catalog = configuration.getMappedStatement(WorkflowProcessVersionMapper.class.getName() + ".selectPublishedList");
        assertTrue(catalog.getBoundSql(null).getSql().contains("definition.icon"));
        assertTrue(catalog.getResultMaps().get(0).getResultMappings().stream()
                .anyMatch(mapping -> "icon".equals(mapping.getProperty())));
    }
}
