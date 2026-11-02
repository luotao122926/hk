package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.InTransitInventory;
import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.WipInventory;
import com.hk.basicdata.domain.dto.InTransitInventoryDTO;
import com.hk.basicdata.domain.dto.InventoryBalanceDTO;
import com.hk.basicdata.domain.dto.WipInventoryDTO;
import jakarta.validation.Validation;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 库存供应批量映射、范围查询及业务约束测试。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
class InventorySupplyTest {

    /**
     * 验证库存余额批量写入、更新和日期范围查询。
     */
    @Test
    void persistsInventoryBalance() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("inventory", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/InventoryBalanceMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table inventory_balance (id bigint auto_increment primary key,plan_unit_id bigint,item_id bigint,item_code varchar(500),item_name varchar(500),plan_location_id bigint,plan_location_code varchar(500),plan_location_name varchar(500),warehouse_id bigint,warehouse_code varchar(500),warehouse_name varchar(500),org_id bigint,org_code varchar(500),org_name varchar(500),lot_no varchar(500),shelf_life_until date,on_hand_qty decimal(24,4),allocated_qty decimal(24,4),inventory_type varchar(500),inventory_upper_limit decimal(24,4),status varchar(500),create_by varchar(500),create_time timestamp,update_by varchar(500),update_time timestamp,remark varchar(500), unique(plan_unit_id,warehouse_id,lot_no))");
            }
            InventoryBalanceMapper mapper = session.getMapper(InventoryBalanceMapper.class);
            InventoryBalance first = new InventoryBalance();
            first.setPlanUnitId(10L);
            first.setOnHandQty(new BigDecimal("1.2345"));
            first.setShelfLifeUntil(LocalDate.of(2026, 10, 28));
            first.setStatus("0");
            first.setWarehouseId(1L);
            first.setLotNo("");
            InventoryBalance second = new InventoryBalance();
            second.setPlanUnitId(20L);
            second.setOnHandQty(BigDecimal.TEN);
            second.setStatus("0");
            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setOnHandQty(new BigDecimal("2.3456"));
            first.setStatus("1");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            InventoryBalanceDTO query = new InventoryBalanceDTO();
            query.setPlanUnitId(10L);
            query.setStatus("1");
            query.setShelfLifeUntilStart(LocalDate.of(2026, 10, 1));
            query.setShelfLifeUntilEnd(LocalDate.of(2026, 10, 31));
            var rows = mapper.selectInventoryBalanceList(query);
            assertEquals(1, rows.size());
            assertEquals(new BigDecimal("2.3456"), rows.get(0).getOnHandQty());
            query.setShelfLifeUntilEnd(LocalDate.of(2026, 10, 27));
            assertTrue(mapper.selectInventoryBalanceList(query).isEmpty());
            InventoryBalance duplicate = new InventoryBalance();
            duplicate.setPlanUnitId(10L);
            duplicate.setWarehouseId(1L);
            duplicate.setLotNo("");
            assertThrows(RuntimeException.class, () -> mapper.batchInsert(List.of(duplicate)));
        }
    }

    /**
     * 验证在途库存批量写入、更新和日期范围查询。
     */
    @Test
    void persistsInTransitInventory() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("inventory", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/InTransitInventoryMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table in_transit_inventory (id bigint auto_increment primary key,plan_unit_id bigint,item_id bigint,item_code varchar(500),item_name varchar(500),plan_location_id bigint,plan_location_code varchar(500),plan_location_name varchar(500),doc_type varchar(500),doc_no varchar(500),receipt_qty decimal(24,4),expected_date date,receipt_status varchar(500),status varchar(500),create_by varchar(500),create_time timestamp,update_by varchar(500),update_time timestamp,remark varchar(500))");
            }
            InTransitInventoryMapper mapper = session.getMapper(InTransitInventoryMapper.class);
            InTransitInventory first = new InTransitInventory();
            first.setPlanUnitId(10L);
            first.setReceiptQty(new BigDecimal("1.2345"));
            first.setExpectedDate(LocalDate.of(2026, 10, 28));
            first.setStatus("0");
            InTransitInventory second = new InTransitInventory();
            second.setPlanUnitId(20L);
            second.setReceiptQty(BigDecimal.TEN);
            second.setStatus("0");
            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setReceiptQty(new BigDecimal("2.3456"));
            first.setStatus("1");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            InTransitInventoryDTO query = new InTransitInventoryDTO();
            query.setPlanUnitId(10L);
            query.setStatus("1");
            query.setExpectedDateStart(LocalDate.of(2026, 10, 1));
            query.setExpectedDateEnd(LocalDate.of(2026, 10, 31));
            var rows = mapper.selectInTransitInventoryList(query);
            assertEquals(1, rows.size());
            assertEquals(new BigDecimal("2.3456"), rows.get(0).getReceiptQty());
            query.setExpectedDateEnd(LocalDate.of(2026, 10, 27));
            assertTrue(mapper.selectInTransitInventoryList(query).isEmpty());
        }
    }

    /**
     * 验证在制库存批量写入、更新和日期范围查询。
     */
    @Test
    void persistsWipInventory() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("inventory", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/WipInventoryMapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("create table wip_inventory (id bigint auto_increment primary key,plan_unit_id bigint,item_id bigint,item_code varchar(500),item_name varchar(500),plan_location_id bigint,plan_location_code varchar(500),plan_location_name varchar(500),wip_qty decimal(24,4),expected_completion_date date,wip_status varchar(500),source_prod_order_no varchar(500),status varchar(500),create_by varchar(500),create_time timestamp,update_by varchar(500),update_time timestamp,remark varchar(500))");
            }
            WipInventoryMapper mapper = session.getMapper(WipInventoryMapper.class);
            WipInventory first = new WipInventory();
            first.setPlanUnitId(10L);
            first.setWipQty(new BigDecimal("1.2345"));
            first.setExpectedCompletionDate(LocalDate.of(2026, 10, 28));
            first.setStatus("0");
            WipInventory second = new WipInventory();
            second.setPlanUnitId(20L);
            second.setWipQty(BigDecimal.TEN);
            second.setStatus("0");
            assertEquals(2, mapper.batchInsert(List.of(first, second), 1));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            first.setWipQty(new BigDecimal("2.3456"));
            first.setStatus("1");
            assertEquals(2, mapper.batchUpdate(List.of(first, second), 1));
            WipInventoryDTO query = new WipInventoryDTO();
            query.setPlanUnitId(10L);
            query.setStatus("1");
            query.setExpectedCompletionDateStart(LocalDate.of(2026, 10, 1));
            query.setExpectedCompletionDateEnd(LocalDate.of(2026, 10, 31));
            var rows = mapper.selectWipInventoryList(query);
            assertEquals(1, rows.size());
            assertEquals(new BigDecimal("2.3456"), rows.get(0).getWipQty());
            query.setExpectedCompletionDateEnd(LocalDate.of(2026, 10, 27));
            assertTrue(mapper.selectWipInventoryList(query).isEmpty());
        }
    }

    /**
     * 验证分配量、批次保质期、正数数量及枚举约束。
     */
    @Test
    void validatesBusinessConstraints() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            InventoryBalanceDTO inventory = new InventoryBalanceDTO();
            inventory.setPlanUnitId(10L);
            inventory.setWarehouseCode("WH");
            inventory.setInventoryType("GOOD");
            inventory.setOnHandQty(BigDecimal.ONE);
            inventory.setAllocatedQty(BigDecimal.TEN);
            assertTrue(validator.validate(inventory).stream().anyMatch(v -> v.getPropertyPath().toString().equals("allocatedQuantityValid")));
            inventory.setAllocatedQty(BigDecimal.ZERO);
            inventory.setLotNo("LOT");
            assertTrue(validator.validate(inventory).stream().anyMatch(v -> v.getPropertyPath().toString().equals("lotShelfLifeValid")));
            inventory.setShelfLifeUntil(LocalDate.now());
            assertTrue(validator.validate(inventory).isEmpty());
            InTransitInventoryDTO receipt = new InTransitInventoryDTO();
            receipt.setPlanUnitId(10L);
            receipt.setDocType("UNKNOWN");
            receipt.setDocNo("DOC");
            receipt.setReceiptQty(BigDecimal.ZERO);
            receipt.setExpectedDate(LocalDate.now());
            receipt.setReceiptStatus("OPEN");
            var errors = validator.validate(receipt);
            assertTrue(errors.stream().anyMatch(v -> v.getPropertyPath().toString().equals("docType")));
            assertTrue(errors.stream().anyMatch(v -> v.getPropertyPath().toString().equals("receiptQty")));
            assertFalse(errors.stream().anyMatch(v -> v.getPropertyPath().toString().equals("receiptStatus")));
            receipt.setReceiptStatus("UNKNOWN");
            assertTrue(validator.validate(receipt).stream()
                    .anyMatch(v -> v.getPropertyPath().toString().equals("receiptStatus")));
            WipInventoryDTO wip = new WipInventoryDTO();
            wip.setPlanUnitId(10L);
            wip.setWipStatus("PROCESSING");
            wip.setWipQty(new BigDecimal("0.0001"));
            wip.setExpectedCompletionDate(LocalDate.now());
            assertTrue(validator.validate(wip).isEmpty());
            wip.setWipQty(new BigDecimal("0.00001"));
            assertFalse(validator.validate(wip).isEmpty());
        }
    }
}

