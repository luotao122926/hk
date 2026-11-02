package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.SupplyMethod;
import com.hk.basicdata.domain.dto.SupplyMethodDTO;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 供应方法映射、批量持久化及数据库默认项唯一约束测试。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
class SupplyMethodMapperTest {

    /**
     * 使用实际迁移DDL验证默认方法唯一性、非默认多方法和可选字段清空。
     *
     * @throws Exception 映射或建表失败时抛出
     */
    @Test
    void persistsBatchesAndEnforcesSingleDefault() throws Exception {
        var dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("supply", new JdbcTransactionFactory(), dataSource));
        String resource = "mapper/basicdata/SupplyMethodMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            Path root = Path.of(System.getProperty("user.dir"));
            if (!Files.exists(root.resolve("sql"))) {
                root = root.getParent();
            }
            String migration = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
            int start = migration.indexOf("CREATE TABLE IF NOT EXISTS `supply_method`");
            String ddl = migration.substring(start, migration.indexOf(';', start) + 1)
                    .replace(" STORED", "").replaceAll(" ENGINE=InnoDB[^;]+;", ";");
            try (var statement = session.getConnection().createStatement()) {
                statement.execute(ddl);
            }
            var mapper = session.getMapper(SupplyMethodMapper.class);
            SupplyMethod first = row("Y");
            SupplyMethod second = row("N");
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(row("Y"))));
            assertEquals(1, mapper.batchInsert(List.of(row("N"))));
            SupplyMethodDTO query = new SupplyMethodDTO();
            query.setItemCode("ITEM");
            query.setMethodType("PU");
            assertEquals(3, mapper.selectSupplyMethodList(query).size());
            first.setPlanLocationId(null);
            first.setPlanLocationCode(null);
            first.setPlanLocationName(null);
            first.setEffectiveFrom(null);
            first.setEffectiveTo(null);
            first.setFixedLeadTimeDays(null);
            first.setRemark("已更新");
            assertEquals(1, mapper.batchUpdate(List.of(first)));
            query.setId(first.getId());
            var actual = mapper.selectSupplyMethodList(query).get(0);
            assertNull(actual.getPlanLocationCode());
            assertNull(actual.getEffectiveFrom());
            assertNull(actual.getFixedLeadTimeDays());
            assertEquals("已更新", actual.getRemark());
            assertEquals(new BigDecimal("1.1234"), actual.getLotSizeInc());
            assertEquals("0", actual.getStatus());
            assertNotNull(actual.getCreateTime());
            assertNotNull(actual.getUpdateTime());
            query.setMethodType("TR");
            assertTrue(mapper.selectSupplyMethodList(query).isEmpty());
            SupplyMethod invalid = row("N");
            invalid.setYieldRate(new BigDecimal("1.0001"));
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
        }
    }

    /**
     * 创建测试用采购方法，使用统一物料验证默认项唯一性。
     *
     * @param flag 是否默认
     * @return 供应方法
     */
    private SupplyMethod row(String flag) {
        SupplyMethod row = new SupplyMethod();
        row.setItemId(1L);
        row.setItemCode("ITEM");
        row.setItemName("测试物料");
        row.setMethodType("PU");
        row.setSourceCode("SUPPLIER");
        row.setPlanLocationId(2L);
        row.setPlanLocationCode("LOC");
        row.setPlanLocationName("测试地点");
        row.setLotSizeMin(BigDecimal.ZERO);
        row.setLotSizeInc(new BigDecimal("1.1234"));
        row.setLotSizeMax(BigDecimal.TEN);
        row.setFixedLeadTimeDays(3);
        row.setYieldRate(BigDecimal.ONE);
        row.setEffectiveFrom(LocalDate.of(2026, 10, 30));
        row.setEffectiveTo(LocalDate.of(2026, 11, 1));
        row.setDefaultFlag(flag);
        row.setStatus("0");
        return row;
    }
}
