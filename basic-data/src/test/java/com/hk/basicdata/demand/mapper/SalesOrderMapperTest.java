package com.hk.basicdata.demand.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.demand.domain.SalesOrder;
import com.hk.basicdata.demand.domain.dto.SalesOrderDTO;
import com.hk.common.core.mybatis.mapper.BaseSql;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 使用隔离数据库验证订单行字段映射、查询过滤和联合唯一约束。
 *
 * @author hk
 * @date 2026-11-04 11:00:00
 */
class SalesOrderMapperTest {

    /**
     * 当前测试独享的数据库会话。
     */
    private SqlSession session;

    private SalesOrderMapper mapper;

    /**
     * 加载真实公共与业务 XML，在隔离数据库中创建订单表。
     *
     * @throws Exception 数据库初始化或映射加载失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:sales_order_" + UUID.randomUUID() + ";MODE=MySQL");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/demand/SalesOrderMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("CREATE TABLE Sales_order (id bigint primary key, order_code varchar(20) not null, "
                    + "order_line_no varchar(20) not null, customer_id bigint, customer_code varchar(20), "
                    + "customer_name varchar(50), plan_unit_id bigint, order_qty decimal(20,4), delivery_date date, "
                    + "priority int, accept_early_flag boolean, early_tolerance_days int, late_tolerance_days int, "
                    + "delay_cost_rate decimal(9,4), customer_order_no varchar(30), status char(1), "
                    + "create_by varchar(64), create_time timestamp, update_by varchar(64), update_time timestamp, "
                    + "remark varchar(500), UNIQUE(order_code, order_line_no))");
        }
        mapper = session.getMapper(SalesOrderMapper.class);
    }

    /**
     * 释放当前测试的会话及内存数据库。
     */
    @AfterEach
    void close() {
        if (session != null) {
            session.close();
        }
    }

    /**
     * 同一订单不同订单行可批量写入，并按行号精确查询返回新字段。
     */
    @Test
    void insertsAndFiltersOrderLines() {
        assertEquals(2, mapper.executeBatchInsert(List.of(row(1L, "10"), row(2L, "20"))));
        SalesOrderDTO query = new SalesOrderDTO();
        query.setOrderCode("SO1");
        query.setOrderLineNo("20");
        var rows = mapper.selectSalesOrderList(query);
        assertEquals(1, rows.size());
        assertEquals(2L, rows.get(0).getId());
        assertEquals("20", rows.get(0).getOrderLineNo());
    }

    /**
     * 批量更新订单行号后，新行号可查询而原行号不再命中。
     */
    @Test
    void updatesOrderLineNumber() {
        mapper.executeBatchInsert(List.of(row(1L, "10")));
        assertEquals(1, mapper.executeBatchUpdate(List.of(row(1L, "30"))));
        SalesOrderDTO query = new SalesOrderDTO();
        query.setOrderLineNo("10");
        assertTrue(mapper.selectSalesOrderList(query).isEmpty());
        query.setOrderLineNo("30");
        assertEquals("30", mapper.selectSalesOrderList(query).get(0).getOrderLineNo());
    }

    /**
     * 数据库拒绝相同订单编码与行号的重复写入。
     */
    @Test
    void rejectsDuplicateCompositeKey() {
        mapper.executeBatchInsert(List.of(row(1L, "10")));
        assertThrows(PersistenceException.class,
                () -> mapper.executeBatchInsert(List.of(row(2L, "10"))));
    }

    /**
     * 创建拥有默认基础字段及订单业务字段的待保存实体。
     *
     * @param id 技术主键
     * @param line 订单行号
     * @return 订单行实体
     */
    private SalesOrder row(Long id, String line) {
        SalesOrder row = new SalesOrder();
        row.setId(id);
        row.setOrderCode("SO1");
        row.setOrderLineNo(line);
        row.setCustomerCode("C001");
        row.setPlanUnitId(1L);
        row.setOrderQty(BigDecimal.ONE);
        row.setDeliveryDate(new Date());
        row.setPriority(1);
        row.setStatus("0");
        return row;
    }
}
