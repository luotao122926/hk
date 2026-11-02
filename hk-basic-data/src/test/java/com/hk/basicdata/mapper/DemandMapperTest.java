package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.basicdata.domain.Customer;
import com.hk.basicdata.domain.Demand;
import com.hk.basicdata.domain.SalesOrder;
import com.hk.basicdata.domain.dto.CustomerDTO;
import com.hk.basicdata.domain.dto.DemandDTO;
import com.hk.basicdata.domain.dto.SalesOrderDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 需求模块实际映射、批量写入及数据库分页测试。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
class DemandMapperTest {

    /**
     * 验证客户信息多值插入、分批更新、条件查询和分页总数。
     *
     * @throws Exception 映射或数据库操作失败时抛出
     */
    @Test
    void persistsCustomerAndPaginates() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("demand", new JdbcTransactionFactory(), dataSource));
        configuration.addInterceptor(new PageInterceptor());
        String resource = "mapper/basicdata/CustomerMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table `customer` (id bigint auto_increment primary key, customer_code varchar(20) unique, customer_name varchar(50), customer_grade varchar(10), contact_phone varchar(32), address varchar(500), status char(1), create_by varchar(64), create_time datetime, update_by varchar(64), update_time datetime, remark varchar(500))");
            }
            CustomerMapper mapper = session.getMapper(CustomerMapper.class);
            Customer row = new Customer();
            row.setCustomerCode("测试");
            row.setCustomerName("测试");
            row.setStatus("0");
            row.setCustomerCode("CODE-A");
            row.setStatus("0");
            row.setCreateBy("admin");
            row.setCreateTime(new Date());
            assertEquals(1, mapper.batchInsert(List.of(row)));
            assertNotNull(row.getId());
            Customer other = new Customer();
            other.setCustomerCode("CODE-B");
            other.setStatus("0");
            assertEquals(1, mapper.batchInsert(List.of(other), 1));
            PageHelper.startPage(1, 1);
            List<?> page = mapper.selectCustomerList(new CustomerDTO());
            assertEquals(1, page.size());
            assertEquals(2L, new PageInfo<>(page).getTotal());
            row.setRemark("已修改");
            assertEquals(1, mapper.batchUpdate(List.of(row), 1));
            CustomerDTO query = new CustomerDTO();
            query.setCustomerCode("CODE-A");
            assertEquals("已修改", mapper.selectCustomerList(query).get(0).getRemark());
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(row)));
            assertThrows(IllegalArgumentException.class, () -> mapper.batchInsert(List.of(row), 0));
        } finally {
            PageHelper.clearPage();
        }
    }

    /**
     * 验证客户订单行多值插入、分批更新、条件查询和分页总数。
     *
     * @throws Exception 映射或数据库操作失败时抛出
     */
    @Test
    void persistsSalesOrderAndPaginates() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("demand", new JdbcTransactionFactory(), dataSource));
        configuration.addInterceptor(new PageInterceptor());
        String resource = "mapper/basicdata/SalesOrderMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table `Sales_order` (id bigint auto_increment primary key, order_line_id varchar(20) unique, customer_id bigint, customer_code varchar(20), customer_name varchar(50), plan_unit_id bigint, order_qty decimal(20,4), delivery_date date, priority int, accept_early_flag boolean, early_tolerance_days int, late_tolerance_days int, delay_cost_rate decimal(9,4), customer_order_no varchar(30), status char(1), create_by varchar(64), create_time datetime, update_by varchar(64), update_time datetime, remark varchar(500))");
            }
            SalesOrderMapper mapper = session.getMapper(SalesOrderMapper.class);
            SalesOrder row = new SalesOrder();
            row.setCustomerCode("测试");
            row.setPlanUnitId(10L);
            row.setOrderQty(new BigDecimal("1.2345"));
            row.setDeliveryDate(new Date());
            row.setOrderLineId("CODE-A");
            row.setStatus("0");
            row.setCreateBy("admin");
            row.setCreateTime(new Date());
            assertEquals(1, mapper.batchInsert(List.of(row)));
            assertNotNull(row.getId());
            SalesOrder other = new SalesOrder();
            other.setOrderLineId("CODE-B");
            other.setStatus("0");
            assertEquals(1, mapper.batchInsert(List.of(other), 1));
            PageHelper.startPage(1, 1);
            List<?> page = mapper.selectSalesOrderList(new SalesOrderDTO());
            assertEquals(1, page.size());
            assertEquals(2L, new PageInfo<>(page).getTotal());
            row.setRemark("已修改");
            assertEquals(1, mapper.batchUpdate(List.of(row), 1));
            SalesOrderDTO query = new SalesOrderDTO();
            query.setOrderLineId("CODE-A");
            assertEquals("已修改", mapper.selectSalesOrderList(query).get(0).getRemark());
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(row)));
            assertThrows(IllegalArgumentException.class, () -> mapper.batchInsert(List.of(row), 0));
        } finally {
            PageHelper.clearPage();
        }
    }

    /**
     * 验证其他需求多值插入、分批更新、条件查询和分页总数。
     *
     * @throws Exception 映射或数据库操作失败时抛出
     */
    @Test
    void persistsDemandAndPaginates() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("demand", new JdbcTransactionFactory(), dataSource));
        configuration.addInterceptor(new PageInterceptor());
        String resource = "mapper/basicdata/DemandMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table `demand` (id bigint auto_increment primary key, demand_row_id varchar(20) unique, plan_unit_id bigint, demand_version varchar(20), demand_start_date date, demand_end_date date, demand_qty decimal(20,4), customer_ref varchar(2), priority int, status char(1), create_by varchar(64), create_time datetime, update_by varchar(64), update_time datetime, remark varchar(500))");
            }
            DemandMapper mapper = session.getMapper(DemandMapper.class);
            Demand row = new Demand();
            row.setPlanUnitId(10L);
            row.setDemandStartDate(new Date());
            row.setDemandEndDate(new Date());
            row.setDemandQty(new BigDecimal("1.2345"));
            row.setDemandRowId("CODE-A");
            row.setStatus("0");
            row.setCreateBy("admin");
            row.setCreateTime(new Date());
            assertEquals(1, mapper.batchInsert(List.of(row)));
            assertNotNull(row.getId());
            Demand other = new Demand();
            other.setDemandRowId("CODE-B");
            other.setStatus("0");
            assertEquals(1, mapper.batchInsert(List.of(other), 1));
            PageHelper.startPage(1, 1);
            List<?> page = mapper.selectDemandList(new DemandDTO());
            assertEquals(1, page.size());
            assertEquals(2L, new PageInfo<>(page).getTotal());
            row.setRemark("已修改");
            assertEquals(1, mapper.batchUpdate(List.of(row), 1));
            DemandDTO query = new DemandDTO();
            query.setDemandRowId("CODE-A");
            assertEquals("已修改", mapper.selectDemandList(query).get(0).getRemark());
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(row)));
            assertThrows(IllegalArgumentException.class, () -> mapper.batchInsert(List.of(row), 0));
        } finally {
            PageHelper.clearPage();
        }
    }
}
