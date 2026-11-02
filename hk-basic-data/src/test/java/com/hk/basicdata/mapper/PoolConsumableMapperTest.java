package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.PoolConsumable;
import com.hk.basicdata.domain.dto.PoolConsumableDTO;
import com.hk.basicdata.enums.ConsumptionBaseType;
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
 * 资源池耗材真实映射、日期查询、可空字段清理及数据库约束测试。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
class PoolConsumableMapperTest {

    /**
     * 使用固定 DDL 基线执行批量新增、条件查询与清空更新，并拒绝非法系数、日期和枚举。
     *
     * @throws Exception 建表或映射失败时抛出
     */
    @Test
    void persistsSnapshotsClearsOutputAndEnforcesConstraints() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        var configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("pool-consumable", new JdbcTransactionFactory(), source));
        String resource = "mapper/basicdata/PoolConsumableMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            BaseSql.register(configuration);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            Path root = Path.of(System.getProperty("user.dir"));
            if (!Files.exists(root.resolve("sql"))) {
                root = root.getParent();
            }
            String baseline = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
            int start = baseline.indexOf("CREATE TABLE IF NOT EXISTS `pool_consumable`");
            String ddl = baseline.substring(start, baseline.indexOf(';', start) + 1)
                    .replaceAll(" ENGINE=InnoDB[^;]+;", ";");
            try (var statement = session.getConnection().createStatement()) {
                statement.execute(ddl);
            }
            var mapper = session.getMapper(PoolConsumableMapper.class);
            PoolConsumable first = row();
            PoolConsumable second = row();
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            PoolConsumableDTO query = new PoolConsumableDTO();
            query.setPoolCode("POOL");
            query.setConsumableItemCode("SPARE");
            query.setEffectiveFromStart(LocalDate.of(2026, 10, 30));
            assertEquals(2, mapper.selectPoolConsumableList(query).size());
            query.setId(first.getId());
            var actual = mapper.selectPoolConsumableList(query).get(0);
            assertEquals(new BigDecimal("1.2345"), actual.getConsumptionRate());
            assertEquals("资源池", actual.getPoolName());
            assertEquals("产出物料", actual.getOutputItemName());
            assertEquals("耗材", actual.getConsumableItemName());
            var created = actual.getCreateTime();
            first.setOutputItemId(null);
            first.setOutputItemCode(null);
            first.setOutputItemName(null);
            first.setEffectiveFrom(null);
            first.setEffectiveTo(null);
            first.setCreateBy(null);
            first.setCreateTime(null);
            assertEquals(1, mapper.batchUpdate(List.of(first)));
            query.setEffectiveFromStart(null);
            actual = mapper.selectPoolConsumableList(query).get(0);
            assertNull(actual.getOutputItemId());
            assertNull(actual.getOutputItemCode());
            assertNull(actual.getOutputItemName());
            assertNull(actual.getEffectiveFrom());
            assertNull(actual.getEffectiveTo());
            assertEquals(created, actual.getCreateTime());
            assertNotNull(actual.getUpdateTime());
            query.setConsumptionBaseType(ConsumptionBaseType.MAINTENANCE.getCode());
            assertTrue(mapper.selectPoolConsumableList(query).isEmpty());
            PoolConsumable invalid = row();
            invalid.setConsumptionRate(BigDecimal.ZERO);
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
            invalid.setConsumptionRate(BigDecimal.ONE);
            invalid.setConsumptionBaseType("INVALID");
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
            invalid.setConsumptionBaseType(ConsumptionBaseType.RUN_HOURS.getCode());
            invalid.setEffectiveTo(LocalDate.of(2026, 10, 29));
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
        }
    }

    /**
     * 构造完整关联快照和可选产出物料的合法数据。
     *
     * @return 耗材消耗记录
     */
    private PoolConsumable row() {
        PoolConsumable row = new PoolConsumable();
        row.setPoolId(1L);
        row.setPoolCode("POOL");
        row.setPoolName("资源池");
        row.setOutputItemId(2L);
        row.setOutputItemCode("OUTPUT");
        row.setOutputItemName("产出物料");
        row.setConsumableItemId(3L);
        row.setConsumableItemCode("SPARE");
        row.setConsumableItemName("耗材");
        row.setConsumptionBaseType(ConsumptionBaseType.RUN_HOURS.getCode());
        row.setConsumptionRate(new BigDecimal("1.2345"));
        row.setEffectiveFrom(LocalDate.of(2026, 10, 30));
        row.setEffectiveTo(LocalDate.of(2026, 11, 1));
        row.setStatus("0");
        return row;
    }
}
