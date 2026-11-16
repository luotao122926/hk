package com.hk.common.datasource.utils;

import com.hk.common.core.web.domain.BaseQueryDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.scripting.defaults.DefaultParameterHandler;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证公共主键集合条件在直接及命名 DTO 入参中的 SQL 渲染与参数绑定。
 *
 * @author hk
 * @date 2026-11-09 16:47:24
 */
class BaseQueryConditionsTest {

    /**
     * 未提供有效集合时不附加条件，多值集合及单值主键均通过占位符绑定。
     *
     * @throws Exception XML 读取或参数绑定失败时抛出
     */
    @Test
    void filtersIdsForDirectAndNamedQueryParameters() throws Exception {
        var configuration = new Configuration();
        String resource = "mapper/common/BaseSqlMapper.xml";
        try (var stream = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(stream);
            new XMLMapperBuilder(stream, configuration, resource, configuration.getSqlFragments()).parse();
        }
        String mapper = """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
                <mapper namespace="test.BaseQuery">
                  <select id="rows" resultType="long">
                    select t.id from sample t
                    <where><include refid="com.hk.common.core.mybatis.mapper.BaseSql.baseQueryConditions">
                      <property name="alias" value="t."/>
                    </include></where>
                  </select>
                </mapper>
                """;
        new XMLMapperBuilder(new StringReader(mapper), configuration, "test-query.xml",
                configuration.getSqlFragments()).parse();
        var statement = configuration.getMappedStatement("test.BaseQuery.rows");
        var query = new BaseQueryDTO();
        for (Object parameter : List.of(query, Map.of("query", query), Map.of("user", query), Map.of("param1", query))) {
            query.setId(null);
            query.setIds(null);
            assertFalse(statement.getBoundSql(parameter).getSql().toLowerCase().contains("where"));
            query.setIds(List.of());
            BoundSql empty = statement.getBoundSql(parameter);
            assertFalse(empty.getSql().toLowerCase().contains("where"));
            assertTrue(empty.getParameterMappings().isEmpty());
            query.setIds(List.of(11L, 22L));
            BoundSql multiple = statement.getBoundSql(parameter);
            assertTrue(multiple.getSql().replaceAll("\\s+", " ").contains("t.id in ( ? , ? )"));
            var prepared = mock(PreparedStatement.class);
            new DefaultParameterHandler(statement, parameter, multiple).setParameters(prepared);
            verify(prepared).setLong(1, 11L);
            verify(prepared).setLong(2, 22L);
            query.setId(22L);
            query.setIds(List.of(22L));
            BoundSql intersection = statement.getBoundSql(parameter);
            assertTrue(intersection.getSql().replaceAll("\\s+", " ").contains("t.id = ? and t.id in ( ? )"));
            assertEquals(2, intersection.getParameterMappings().size());
        }
    }
}
