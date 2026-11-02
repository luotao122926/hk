package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.dto.ResourceDTO;
import com.hk.basicdata.domain.dto.ResourcePoolDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 资源池与资源真实映射、唯一约束及筛选回归测试。
 *
 * @author hk
 * @date 2026-10-28 17:00:00
 */
class ResourceDataTest {

    /**
     * 验证资源池批量新增更新、来源快照、唯一性及筛选。
     *
     * @throws Exception 映射或数据库执行失败时抛出
     */
    @Test
    void persistsResourcePool() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        var config = new MybatisConfiguration();
        config.setMapUnderscoreToCamelCase(true);
        config.setEnvironment(new Environment("resource", new JdbcTransactionFactory(), dataSource));
        String path = "mapper/basicdata/ResourcePoolMapper.xml";
        try (var input = Resources.getResourceAsStream(path)) {
            BaseSql.register(config);
            new XMLMapperBuilder(input, config, path, config.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(config).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table resource_pool (id bigint auto_increment primary key,pool_code varchar(20) unique,pool_name varchar(50),pool_type varchar(20),plan_location_id bigint,plan_location_code varchar(20),plan_location_name varchar(50),critical_resource_flag varchar(2),status varchar(1),create_by varchar(64),create_time timestamp,update_by varchar(64),update_time timestamp,remark varchar(500))");
            }
            var mapper = session.getMapper(ResourcePoolMapper.class);
            var first = new ResourcePool();
            first.setPoolCode("A");
            first.setPoolName("名称");
            first.setPlanLocationCode("FK");
            first.setPlanLocationName("来源名称");
            first.setStatus("0");
            first.setCriticalResourceFlag("否");
            var second = new ResourcePool();
            second.setPoolCode("B");
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setPlanLocationName("更新来源");
            first.setStatus("1");
            first.setCriticalResourceFlag("是");
            assertEquals(2, mapper.batchUpdate(List.of(first, second)));
            var query = new ResourcePoolDTO();
            query.setPoolCode("A");
            query.setStatus("1");
            query.setCriticalResourceFlag("是");
            var rows = mapper.selectResourcePoolList(query);
            assertEquals(1, rows.size());
            assertEquals("更新来源", rows.get(0).getPlanLocationName());
            query.setPlanLocationCode("MISSING");
            assertTrue(mapper.selectResourcePoolList(query).isEmpty());
            var duplicate = new ResourcePool();
            duplicate.setPoolCode("A");
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }

    /**
     * 验证资源批量新增更新、来源快照、唯一性及筛选。
     *
     * @throws Exception 映射或数据库执行失败时抛出
     */
    @Test
    void persistsResource() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        var config = new MybatisConfiguration();
        config.setMapUnderscoreToCamelCase(true);
        config.setEnvironment(new Environment("resource", new JdbcTransactionFactory(), dataSource));
        String path = "mapper/basicdata/ResourceMapper.xml";
        try (var input = Resources.getResourceAsStream(path)) {
            BaseSql.register(config);
            new XMLMapperBuilder(input, config, path, config.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(config).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table resource (id bigint auto_increment primary key,resource_code varchar(20) unique,resource_name varchar(50),resource_type varchar(20),pool_id bigint,pool_code varchar(20),pool_name varchar(50),status varchar(1),create_by varchar(64),create_time timestamp,update_by varchar(64),update_time timestamp,remark varchar(500))");
            }
            var mapper = session.getMapper(ResourceMapper.class);
            var first = new Resource();
            first.setResourceCode("A");
            first.setResourceName("名称");
            first.setPoolCode("FK");
            first.setPoolName("来源名称");
            first.setStatus("0");

            var second = new Resource();
            second.setResourceCode("B");
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setPoolName("更新来源");
            first.setStatus("1");

            assertEquals(2, mapper.batchUpdate(List.of(first, second)));
            var query = new ResourceDTO();
            query.setResourceCode("A");
            query.setStatus("1");

            var rows = mapper.selectResourceList(query);
            assertEquals(1, rows.size());
            assertEquals("更新来源", rows.get(0).getPoolName());
            query.setPoolCode("MISSING");
            assertTrue(mapper.selectResourceList(query).isEmpty());
            var duplicate = new Resource();
            duplicate.setResourceCode("A");
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }
}
