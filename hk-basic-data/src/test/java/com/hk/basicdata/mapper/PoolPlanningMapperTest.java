package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.PoolCapacityBucket;
import com.hk.basicdata.domain.PoolItemMatrix;
import com.hk.basicdata.domain.dto.PoolCapacityBucketDTO;
import com.hk.basicdata.domain.dto.PoolItemMatrixDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 消耗矩阵、池产能桶映射及批量持久化测试。
 *
 * @author hk
 * @date 2026-10-29 16:00:00
 */
class PoolPlanningMapperTest {

    /**
     * 验证矩阵批量写入、更新、关联字段查询和组合唯一约束。
     *
     * @throws Exception 映射或数据库操作失败时抛出
     */
    @Test
    void persistsAndFiltersMatrices() throws Exception {
        try (var session = openSession("PoolItemMatrix")) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table pool_item_matrix (id bigint auto_increment primary key, pool_id bigint not null, pool_code varchar(20), pool_name varchar(100), item_id bigint not null, item_code varchar(20), item_name varchar(100), std_hours_per_unit decimal(13,4), setup_time decimal(13,4), yield_rate decimal(9,4), changeover_cost decimal(16,4), status varchar(1), create_by varchar(64), create_time timestamp, update_by varchar(64), update_time timestamp, remark varchar(500), unique(pool_id, item_id))");
            }
            var mapper = session.getMapper(PoolItemMatrixMapper.class);
            PoolItemMatrix first = new PoolItemMatrix();
            first.setPoolId(1L);
            first.setPoolCode("POOL");
            first.setItemId(2L);
            first.setItemCode("ITEM");
            first.setStdHoursPerUnit(new BigDecimal("1.2345"));
            PoolItemMatrix second = new PoolItemMatrix();
            second.setPoolId(1L);
            second.setItemId(3L);
            second.setItemCode("OTHER");
            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setYieldRate(new BigDecimal("0.9500"));
            first.setItemName("更新物料名称");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            PoolItemMatrixDTO query = new PoolItemMatrixDTO();
            query.setPoolId(1L);
            query.setItemCode("ITEM");
            var rows = mapper.selectPoolItemMatrixList(query);
            assertEquals(1, rows.size());
            assertEquals("更新物料名称", rows.get(0).getItemName());
            assertEquals(new BigDecimal("1.2345"), rows.get(0).getStdHoursPerUnit());
            assertEquals(new BigDecimal("0.9500"), rows.get(0).getYieldRate());
            PoolItemMatrix duplicate = new PoolItemMatrix();
            duplicate.setPoolId(1L);
            duplicate.setItemId(2L);
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }

    /**
     * 验证产能桶日期范围、批量更新和资源池日期粒度组合唯一约束。
     *
     * @throws Exception 映射或数据库操作失败时抛出
     */
    @Test
    void persistsAndFiltersBuckets() throws Exception {
        try (var session = openSession("PoolCapacityBucket")) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table pool_capacity_bucket (id bigint auto_increment primary key, pool_id bigint not null, pool_code varchar(20), pool_name varchar(100), bucket_start_date date not null, bucket_granularity varchar(10) not null, available_hours decimal(16,4), source_type varchar(20), status varchar(1), create_by varchar(64), create_time timestamp, update_by varchar(64), update_time timestamp, remark varchar(500), unique(pool_id, bucket_start_date, bucket_granularity))");
            }
            var mapper = session.getMapper(PoolCapacityBucketMapper.class);
            LocalDate date = LocalDate.of(2026, 10, 29);
            PoolCapacityBucket first = new PoolCapacityBucket();
            first.setPoolId(1L);
            first.setBucketStartDate(date);
            first.setBucketGranularity("DAY");
            first.setAvailableHours(new BigDecimal("8.0000"));
            PoolCapacityBucket second = new PoolCapacityBucket();
            second.setPoolId(1L);
            second.setBucketStartDate(date);
            second.setBucketGranularity("WEEK");
            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setAvailableHours(new BigDecimal("7.1234"));
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            PoolCapacityBucketDTO query = new PoolCapacityBucketDTO();
            query.setPoolId(1L);
            query.setBucketGranularity("DAY");
            query.setBucketStartDateStart(date);
            query.setBucketStartDateEnd(date);
            var rows = mapper.selectPoolCapacityBucketList(query);
            assertEquals(1, rows.size());
            assertEquals(new BigDecimal("7.1234"), rows.get(0).getAvailableHours());
            query.setBucketStartDateEnd(date.minusDays(1));
            assertTrue(mapper.selectPoolCapacityBucketList(query).isEmpty());
            PoolCapacityBucket duplicate = new PoolCapacityBucket();
            duplicate.setPoolId(1L);
            duplicate.setBucketStartDate(date);
            duplicate.setBucketGranularity("DAY");
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }

    /**
     * 为指定映射创建隔离的内存数据库会话。
     *
     * @param model 映射模型名称
     * @return 测试数据库会话
     * @throws Exception 映射解析失败时抛出
     */
    private SqlSession openSession(String model) throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("pools", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/" + model + "Mapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        return new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
    }
}
