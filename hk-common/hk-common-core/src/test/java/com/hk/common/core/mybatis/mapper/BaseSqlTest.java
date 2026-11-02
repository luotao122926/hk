package com.hk.common.core.mybatis.mapper;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusProperties;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.hk.common.core.config.BaseSqlAutoConfiguration;
import com.hk.common.core.web.domain.BaseQueryDTO;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.BoundSql;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 公共 SQL 范围过滤、参数绑定和自动加载回归测试。
 *
 * @author hk
 * @date 2026-11-02
 */
class BaseSqlTest {

    /**
     * 验证完整范围、单边范围以及联表别名均正确绑定，不生成精确时间查询。
     */
    @Test
    void filtersAuditFieldsWithInclusiveRanges() {
        MybatisConfiguration configuration = configuration();
        BaseQueryDTO query = new BaseQueryDTO();
        query.setId(12L);
        query.setStatus("0");
        query.setCreateBy("创建人");
        query.setUpdateBy("修改人");
        query.setRemark("备注");
        query.setCreateTimeStart(new Date(1000));
        query.setCreateTimeEnd(new Date(2000));
        query.setUpdateTimeStart(new Date(3000));
        query.setUpdateTimeEnd(new Date(4000));
        BoundSql bound = configuration.getMappedStatement("test.base.select").getBoundSql(query);
        String sql = normalize(bound);
        assertTrue(sql.contains("t.create_time >= ?"));
        assertTrue(sql.contains("t.id = ?"));
        assertTrue(sql.contains("t.status = ?"));
        assertTrue(sql.contains("t.create_time <= ?"));
        assertTrue(sql.contains("t.update_time >= ?"));
        assertTrue(sql.contains("t.update_time <= ?"));
        assertFalse(sql.contains("t.create_time ="));
        assertEquals(9, bound.getParameterMappings().size());
        assertSame(query, bound.getAdditionalParameter("_baseQuery"));
        query.setCreateTimeEnd(null);
        query.setUpdateTimeStart(null);
        sql = normalize(configuration.getMappedStatement("test.base.select").getBoundSql(query));
        assertFalse(sql.contains("t.create_time <="));
        assertFalse(sql.contains("t.update_time >="));
    }

    /**
     * 验证命名参数、空参数和没有审计字段的关系表不会误生成条件。
     */
    @Test
    void supportsNamedParametersWithoutUnsafeMapAccess() {
        MybatisConfiguration configuration = configuration();
        BaseQueryDTO query = new BaseQueryDTO();
        query.setStatus("0");
        query.setCreateTimeStart(new Date());
        MapperMethod.ParamMap<Object> named = new MapperMethod.ParamMap<>();
        named.put("query", query);
        named.put("param1", query);
        assertTrue(normalize(configuration.getMappedStatement("test.base.select").getBoundSql(named))
                .contains("t.create_time >= ?"));
        MapperMethod.ParamMap<Object> other = new MapperMethod.ParamMap<>();
        other.put("ids", List.of(1L));
        assertFalse(normalize(configuration.getMappedStatement("test.base.select").getBoundSql(other))
                .contains("WHERE"));
        assertFalse(normalize(configuration.getMappedStatement("test.base.relation").getBoundSql(query))
                .contains("WHERE"));
    }

    /**
     * 验证空主键集合仍保留删除条件，且锁表使用静态集合时正确生成占位符。
     */
    @Test
    void keepsDeleteBoundedForEmptyKeys() {
        MybatisConfiguration configuration = configuration();
        BoundSql empty = configuration.getMappedStatement("test.base.delete").getBoundSql(Map.of("ids", List.of()));
        assertEquals("delete from sample where id in (null )", normalize(empty));
        BoundSql populated = configuration.getMappedStatement("test.base.delete").getBoundSql(Map.of("ids", List.of(1L, 2L)));
        assertEquals(2, populated.getParameterMappings().size());
        assertEquals(1, configuration.getMappedStatement("test.base.lock").getBoundSql(null).getParameterMappings().size());
    }

    /**
     * 验证公共 XML 按实际路径去重，默认扫描与显式扫描并存时不会重复注册映射。
     *
     * @throws Exception 资源读取失败时抛出
     */
    @Test
    void loadsCommonXmlOnceBeforeBusinessMappings() throws Exception {
        MybatisPlusProperties properties = new MybatisPlusProperties();
        properties.setMapperLocations(new String[]{"classpath*:mapper/**/*.xml", "classpath:mapper/common/BaseSqlMapper.xml"});
        new BaseSqlAutoConfiguration().baseSqlPropertiesCustomizer().customize(properties);
        MybatisConfiguration configuration = new MybatisConfiguration();
        int commonCount = 0;
        for (Resource resource : properties.resolveMapperLocations()) {
            if ("BaseSqlMapper.xml".equals(resource.getFilename())) {
                commonCount++;
            }
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, resource.toString(), configuration.getSqlFragments()).parse();
            }
        }
        assertEquals(1, commonCount);
        assertTrue(configuration.hasResultMap("com.hk.common.core.mybatis.mapper.BaseSql.baseResult"));
    }

    /**
     * 创建仅使用公共片段的隔离映射配置。
     *
     * @return 隔离配置
     */
    private MybatisConfiguration configuration() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        BaseSql.register(configuration);
        BaseSql.register(configuration);
        String xml = """
                <!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
                <mapper namespace="test.base">
                  <select id="select" resultType="long">
                    select t.id from sample t <where>
                    <include refid="com.hk.common.core.mybatis.mapper.BaseSql.baseQueryConditions">
                      <property name="alias" value="t."/>
                    </include></where>
                  </select>
                  <select id="relation" resultType="long">
                    select menu_id from menu_page
                  </select>
                  <delete id="delete">
                    <include refid="com.hk.common.core.mybatis.mapper.BaseSql.deleteByIds">
                      <property name="tableName" value="sample"/><property name="keyColumn" value="id"/>
                      <property name="collection" value="ids"/>
                    </include>
                  </delete>
                  <select id="lock" resultType="string">
                    select lock_name from job_lock where
                    <include refid="com.hk.common.core.mybatis.mapper.BaseSql.keyCondition">
                      <property name="keyColumn" value="lock_name"/><property name="collection" value="{'schedule_lock'}"/>
                    </include> for update
                  </select>
                </mapper>
                """;
        new XMLMapperBuilder(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)), configuration,
                "test/base.xml", configuration.getSqlFragments()).parse();
        return configuration;
    }

    /**
     * 合并空白后检查实际 SQL，不依赖 XML 排版。
     *
     * @param sql 实际 SQL
     * @return 合并空白后的语句
     */
    private String normalize(BoundSql sql) {
        return sql.getSql().replaceAll("\\s+", " ").trim();
    }
}
