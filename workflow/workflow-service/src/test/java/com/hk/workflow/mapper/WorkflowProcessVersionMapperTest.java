package com.hk.workflow.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.hk.workflow.domain.dto.WorkflowProcessVersionQueryDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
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
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        WorkflowProcessVersionQueryDTO query = new WorkflowProcessVersionQueryDTO();
        query.setDefinitionCode("LEAVE");
        query.setVersionNo(2);
        query.setVersionStatus("DRAFT");
        var sql = configuration.getMappedStatement(
                WorkflowProcessVersionMapper.class.getName() + ".selectProcessVersionList").getBoundSql(query);
        assertTrue(sql.getSql().contains("from wf_process_version pv"));
        assertTrue(sql.getSql().contains("pv.version_no = ?"));
        assertTrue(sql.getSql().contains("pv.version_status = ?"));
        assertTrue(sql.getParameterMappings().stream().anyMatch(item -> "definitionCode".equals(item.getProperty())));
    }

    /**
     * 验证已发布入口仅查询当前已发布状态，不依赖时间排序排除旧版本。
     *
     * @throws Exception 映射资源读取或解析失败时抛出
     */
    @Test
    void shouldSelectOnlyCurrentPublishedVersions() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        String resource = "mapper/workflow/WorkflowProcessVersionMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }

        String sql = configuration.getMappedStatement(
                WorkflowProcessVersionMapper.class.getName() + ".selectPublishedList").getBoundSql(null).getSql();

        assertTrue(sql.contains("pv.version_status = 'PUBLISHED'"));
        assertFalse(sql.contains("not exists"));
    }

    /**
     * 验证替代更新覆盖同一业务类型的其他发布版本，同时推进乐观锁。
     *
     * @throws Exception 映射资源读取或解析失败时抛出
     */
    @Test
    void shouldSupersedeOnlyOtherPublishedVersions() throws Exception {
        MybatisConfiguration configuration = new MybatisConfiguration();
        String resource = "mapper/workflow/WorkflowProcessVersionMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }

        var statement = configuration.getMappedStatement(
                WorkflowProcessVersionMapper.class.getName() + ".supersedePublishedVersions");
        var parameters = new java.util.HashMap<String, Object>();
        parameters.put("businessType", "LEAVE");
        parameters.put("currentVersionId", 201L);
        parameters.put("status", "SUPERSEDED");
        String sql = statement.getBoundSql(parameters).getSql();

        assertTrue(sql.contains("version_status = 'PUBLISHED'"));
        assertTrue(sql.contains("id != ?"));
        assertTrue(sql.contains("definition.business_type = ?"));
        assertTrue(sql.contains("pv.version = pv.version + 1"));
    }
}
