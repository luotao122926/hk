package com.hk.basicdata.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.PlanParameter;
import com.hk.basicdata.domain.dto.PlanUnitDTO;
import com.hk.basicdata.domain.dto.PlanParameterDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 计划单元及参数映射、批量持久化和数据库唯一约束测试。
 *
 * @author hk
 * @date 2026-10-28 14:00:00
 */
class PlanningMapperTest {

    /**
     * 验证计划单元批量插入、分批修改、查询条件及唯一约束。
     *
     * @throws Exception 映射或数据库异常时抛出
     */
    @Test
    void persistsPlanUnitBatches() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("planning", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/PlanUnitMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table plan_unit (id bigint auto_increment primary key, plan_unit_id varchar(100), item_id bigint, item_code varchar(100), item_name varchar(100), plan_location_id bigint, plan_location_code varchar(100), plan_location_name varchar(100), growth_rule varchar(100), status varchar(100), create_by varchar(100), create_time timestamp, update_by varchar(100), update_time timestamp, remark varchar(100), unique(plan_unit_id), unique(item_code, plan_location_code))");
            }
            PlanUnitMapper mapper = session.getMapper(PlanUnitMapper.class);
            PlanUnit first = new PlanUnit();
            first.setPlanUnitId("UNIT-A");
            first.setStatus("0");
            first.setCreateTime(new Date());
            first.setItemCode("ITEM");
            first.setPlanLocationCode("LOC");
            first.setGrowthRule("DEMAND");
            PlanUnit second = new PlanUnit();
            second.setPlanUnitId("UNIT-B");
            second.setStatus("0");
            second.setItemCode("ITEM");
            second.setPlanLocationCode("LOC-B");
            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setStatus("1");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            PlanUnitDTO query = new PlanUnitDTO();
            query.setPlanUnitId("UNIT-A");
            query.setStatus("1");
            query.setCreateTimeStart(new Date(0));
            var rows = mapper.selectPlanUnitList(query);
            assertEquals(1, rows.size());
            assertEquals("UNIT-A", rows.get(0).getPlanUnitId());

            query.setCreateTimeEnd(new Date(0));
            assertTrue(mapper.selectPlanUnitList(query).isEmpty());
            PlanUnit duplicate = new PlanUnit();
            duplicate.setPlanUnitId("UNIT-A");
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }

    /**
     * 验证计划参数批量插入、分批修改、查询条件及唯一约束。
     *
     * @throws Exception 映射或数据库异常时抛出
     */
    @Test
    void persistsPlanParameterBatches() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("planning", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/PlanParameterMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table plan_parameter (id bigint auto_increment primary key, plan_unit_record_id bigint, plan_unit_id varchar(100), lot_size_rule varchar(100), lot_size_base decimal(24,4), lot_size_max decimal(24,4), safety_stock_level decimal(24,4), safety_coverage_days int, frozen_days int, slushy_days int, plan_bucket_granularity varchar(100), inventory_target decimal(24,4), holding_cost_rate decimal(24,4), max_inventory decimal(24,4), status varchar(100), create_by varchar(100), create_time timestamp, update_by varchar(100), update_time timestamp, remark varchar(100), unique(plan_unit_id))");
            }
            PlanParameterMapper mapper = session.getMapper(PlanParameterMapper.class);
            PlanParameter first = new PlanParameter();
            first.setPlanUnitId("UNIT-A");
            first.setStatus("0");
            first.setCreateTime(new Date());
            first.setPlanUnitRecordId(10L);
            first.setLotSizeRule("LFL");
            first.setPlanBucketGranularity("DAY");
            first.setLotSizeBase(new BigDecimal("12.3456"));
            PlanParameter second = new PlanParameter();
            second.setPlanUnitId("UNIT-B");
            second.setStatus("0");

            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setStatus("1");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            PlanParameterDTO query = new PlanParameterDTO();
            query.setPlanUnitId("UNIT-A");
            query.setStatus("1");
            query.setCreateTimeStart(new Date(0));
            var rows = mapper.selectPlanParameterList(query);
            assertEquals(1, rows.size());
            assertEquals("UNIT-A", rows.get(0).getPlanUnitId());
            assertEquals(new BigDecimal("12.3456"), rows.get(0).getLotSizeBase());
            query.setCreateTimeEnd(new Date(0));
            assertTrue(mapper.selectPlanParameterList(query).isEmpty());
            PlanParameter duplicate = new PlanParameter();
            duplicate.setPlanUnitId("UNIT-A");
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }
}

