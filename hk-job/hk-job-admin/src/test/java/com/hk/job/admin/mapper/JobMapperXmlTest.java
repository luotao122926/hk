package com.hk.job.admin.mapper;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.hk.common.core.config.BaseSqlAutoConfiguration;
import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.job.admin.domain.dto.JobGroupDTO;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.domain.dto.JobLogDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 调度查询公共映射与分页计数条件一致性测试。
 *
 * @author hk
 * @date 2026-11-02
 */
class JobMapperXmlTest {

    /**
     * 验证三个分页入口与计数语句都承接基础范围条件，调度锁仍正确绑定固定键。
     *
     * @throws Exception 映射资源加载失败时抛出
     */
    @Test
    void appliesSameBaseFiltersToPageAndCount() throws Exception {
        MybatisPlusProperties properties = new MybatisPlusProperties();
        new BaseSqlAutoConfiguration().baseSqlPropertiesCustomizer().customize(properties);
        MybatisConfiguration configuration = new MybatisConfiguration();
        for (var resource : properties.resolveMapperLocations()) {
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, resource.toString(), configuration.getSqlFragments()).parse();
            }
        }
        Map<String, BaseQueryDTO> queries = Map.of("JobGroup", new JobGroupDTO(),
                "JobInfo", new JobInfoDTO(), "JobLog", new JobLogDTO());
        for (var entry : queries.entrySet()) {
            BaseQueryDTO query = entry.getValue();
            query.setCreateTimeStart(new Date(1000));
            query.setCreateTimeEnd(new Date(2000));
            query.setUpdateTimeStart(new Date(3000));
            query.setUpdateTimeEnd(new Date(4000));
            String namespace = "com.hk.job.admin.mapper." + entry.getKey() + "Mapper.";
            String page = configuration.getMappedStatement(namespace + "pageList").getBoundSql(query)
                    .getSql().replaceAll("\\s+", " ").trim();
            String count = configuration.getMappedStatement(namespace + "pageListCount").getBoundSql(query)
                    .getSql().replaceAll("\\s+", " ").trim();
            assertTrue(page.contains("t.create_time >= ?"), namespace);
            assertTrue(page.contains("t.create_time <= ?"), namespace);
            assertTrue(page.contains("t.update_time >= ?"), namespace);
            assertTrue(page.contains("t.update_time <= ?"), namespace);
            String pageConditions = page.substring(page.indexOf("WHERE")).split("ORDER BY|LIMIT")[0].trim();
            assertEquals(count.substring(count.indexOf("WHERE")).trim(), pageConditions, namespace);
        }
        assertEquals(1, configuration.getMappedStatement(JobLockMapper.class.getName() + ".scheduleLock")
                .getBoundSql(null).getParameterMappings().size());
    }
}
