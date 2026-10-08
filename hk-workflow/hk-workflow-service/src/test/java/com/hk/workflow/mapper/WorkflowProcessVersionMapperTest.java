package com.hk.workflow.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 流程设计列表数据来源与查询条件映射测试。
 *
 * @author hk
 * @date 2026-10-08 14:20:00
 */
class WorkflowProcessVersionMapperTest {

    /**
     * 验证列表从流程版本表查询并应用版本、表单和定义筛选条件。
     *
     * @throws Exception 映射资源读取或解析失败时抛出
     */
    @Test
    void shouldQueryProcessVersionsWithSelectedFilters() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        String resource = "mapper/workflow/WorkflowProcessVersionMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        WorkflowProcessVersionQueryDTO query = new WorkflowProcessVersionQueryDTO();
        query.setDefinitionCode("LEAVE");
        query.setVersionNo(2);
        query.setFormVersionNo(3);
        query.setVersionStatus("DRAFT");
        var sql = configuration.getMappedStatement(
                WorkflowProcessVersionMapper.class.getName() + ".selectProcessVersionList").getBoundSql(query);
        assertTrue(sql.getSql().contains("from wf_process_version pv"));
        assertTrue(sql.getSql().contains("pv.version_no = ?"));
        assertTrue(sql.getSql().contains("form_version.version_no = ?"));
        assertTrue(sql.getSql().contains("pv.version_status = ?"));
        assertTrue(sql.getParameterMappings().stream().anyMatch(item -> "definitionCode".equals(item.getProperty())));
    }
}
