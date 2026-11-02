package com.hk.system.mapper;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.hk.common.core.config.BaseSqlAutoConfiguration;
import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.system.api.domain.dto.DeptDTO;
import com.hk.system.api.domain.dto.DictDataDTO;
import com.hk.system.api.domain.dto.DictTypeDTO;
import com.hk.system.api.domain.dto.RoleDTO;
import com.hk.system.api.domain.dto.SystemDTO;
import com.hk.system.api.domain.dto.UserDTO;
import com.hk.system.domain.dto.BtnDTO;
import com.hk.system.domain.dto.CalculationRuleDTO;
import com.hk.system.domain.dto.ColumnDTO;
import com.hk.system.domain.dto.ConfigDTO;
import com.hk.system.domain.dto.NoticeDTO;
import com.hk.system.domain.dto.PostDTO;
import com.hk.system.domain.dto.TenantDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 系统服务查询 DTO 与公共 SQL 接入回归测试。
 *
 * @author hk
 * @date 2026-11-02
 */
class BaseQueryMappingTest {

    /**
     * 验证全部系统列表直接承接基础范围条件，不再依赖实体 params 查询。
     *
     * @throws Exception 资源加载失败时抛出
     */
    @Test
    void bindsRangesForSystemListsAndNamedQueries() throws Exception {
        MybatisPlusProperties properties = new MybatisPlusProperties();
        new BaseSqlAutoConfiguration().baseSqlPropertiesCustomizer().customize(properties);
        MybatisConfiguration configuration = new MybatisConfiguration();
        for (var resource : properties.resolveMapperLocations()) {
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, resource.toString(), configuration.getSqlFragments()).parse();
            }
        }
        Map<String, BaseQueryDTO> queries = Map.ofEntries(
                Map.entry("Dept", new DeptDTO()), Map.entry("Role", new RoleDTO()),
                Map.entry("DictType", new DictTypeDTO()), Map.entry("DictData", new DictDataDTO()),
                Map.entry("System", new SystemDTO()), Map.entry("User", new UserDTO()),
                Map.entry("Config", new ConfigDTO()), Map.entry("Notice", new NoticeDTO()),
                Map.entry("Post", new PostDTO()), Map.entry("Tenant", new TenantDTO()),
                Map.entry("CalculationRule", new CalculationRuleDTO()),
                Map.entry("Column", new ColumnDTO()), Map.entry("Btn", new BtnDTO()));
        for (var entry : queries.entrySet()) {
            BaseQueryDTO query = entry.getValue();
            query.setStatus("0");
            query.setCreateTimeStart(new Date(1000));
            query.setCreateTimeEnd(new Date(2000));
            query.setUpdateTimeStart(new Date(3000));
            query.setUpdateTimeEnd(new Date(4000));
            Object parameter = entry.getKey().equals("Column") || entry.getKey().equals("Btn")
                    ? Map.of("query", query) : query;
            String statement = "com.hk.system.mapper." + entry.getKey() + "Mapper.select" + entry.getKey() + "List";
            String sql = configuration.getMappedStatement(statement).getBoundSql(parameter).getSql().replaceAll("\\s+", " ");
            assertTrue(sql.contains("create_time >= ?"), statement);
            assertTrue(sql.contains("create_time <= ?"), statement);
            assertTrue(sql.contains("update_time >= ?"), statement);
            assertTrue(sql.contains("update_time <= ?"), statement);
            if (!entry.getKey().equals("Config")) {
                assertTrue(sql.contains("status = ?"), statement);
            }
        }
        UserDTO query = new UserDTO();
        query.setCreateTimeStart(new Date());
        for (String method : new String[]{"selectAllocatedList", "selectUnallocatedList"}) {
            String sql = configuration.getMappedStatement(UserMapper.class.getName() + "." + method)
                    .getBoundSql(Map.of("user", query, "roleId", 1L)).getSql().replaceAll("\\s+", " ");
            assertTrue(sql.contains("u.create_time >= ?"), method);
        }
    }
}
