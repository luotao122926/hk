package com.hk.basicdata.mapper;

import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.domain.TransferPath;
import com.hk.basicdata.domain.dto.TransferPathDTO;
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
 * 转运路径实际映射、可空字段更新与表约束测试。
 *
 * @author hk
 * @date 2026-10-30 15:43:46
 */
class TransferPathMapperTest {

    /**
     * 使用原始建表脚本验证相同组合可新增多条、可选字段清空和非法数据拒绝。
     *
     * @throws Exception 建表或映射失败时抛出
     */
    @Test
    void persistsRepeatedRoutesAndEnforcesConstraints() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        var configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setEnvironment(new Environment("transfer", new JdbcTransactionFactory(), source));
        String resource = "mapper/basicdata/TransferPathMapper.xml";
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
            int start = migration.indexOf("CREATE TABLE IF NOT EXISTS `transfer_path`");
            String ddl = migration.substring(start, migration.indexOf(';', start) + 1)
                    .replaceAll(" ENGINE=InnoDB[^;]+;", ";");
            try (var statement = session.getConnection().createStatement()) {
                statement.execute(ddl);
            }
            var mapper = session.getMapper(TransferPathMapper.class);
            TransferPath first = row();
            TransferPath second = row();
            assertEquals(2, mapper.batchInsert(List.of(first, second)));
            assertNotNull(first.getId());
            assertNotEquals(first.getId(), second.getId());
            TransferPathDTO query = new TransferPathDTO();
            query.setFromPlanLocation("FROM");
            query.setToPlanLocation("TO");
            query.setItemCode("ITEM");
            assertEquals(2, mapper.selectTransferPathList(query).size());
            query.setId(first.getId());
            var actual = mapper.selectTransferPathList(query).get(0);
            assertEquals(new BigDecimal("1.1234"), actual.getTransitTimeDays());
            assertEquals("来源地点", actual.getFromPlanLocationName());
            assertEquals("测试物料", actual.getItemName());
            first.setUnitTransferCost(null);
            first.setMinTransferQty(null);
            first.setMaxTransferQty(null);
            first.setEffectiveFrom(null);
            first.setEffectiveTo(null);
            assertEquals(1, mapper.batchUpdate(List.of(first)));
            actual = mapper.selectTransferPathList(query).get(0);
            assertNull(actual.getUnitTransferCost());
            assertNull(actual.getMinTransferQty());
            assertNull(actual.getMaxTransferQty());
            assertNull(actual.getEffectiveFrom());
            assertNull(actual.getEffectiveTo());
            assertNotNull(actual.getCreateTime());
            assertNotNull(actual.getUpdateTime());
            query.setToPlanLocation("OTHER");
            assertTrue(mapper.selectTransferPathList(query).isEmpty());
            TransferPath invalid = row();
            invalid.setToPlanLocationId(invalid.getFromPlanLocationId());
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
            invalid.setToPlanLocationId(2L);
            invalid.setTransitTimeDays(BigDecimal.ZERO);
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
            invalid.setTransitTimeDays(BigDecimal.ONE);
            invalid.setMinTransferQty(BigDecimal.TEN);
            invalid.setMaxTransferQty(BigDecimal.ONE);
            assertThrows(Exception.class, () -> mapper.batchInsert(List.of(invalid)));
        }
    }

    /**
     * 创建具有可选数值和日期的合法路径。
     *
     * @return 路径实体
     */
    private TransferPath row() {
        TransferPath row = new TransferPath();
        row.setFromPlanLocationId(1L);
        row.setFromPlanLocation("FROM");
        row.setFromPlanLocationName("来源地点");
        row.setToPlanLocationId(2L);
        row.setToPlanLocation("TO");
        row.setToPlanLocationName("终点地点");
        row.setItemId(3L);
        row.setItemCode("ITEM");
        row.setItemName("测试物料");
        row.setTransitTimeDays(new BigDecimal("1.1234"));
        row.setUnitTransferCost(BigDecimal.ONE);
        row.setMinTransferQty(BigDecimal.ZERO);
        row.setMaxTransferQty(BigDecimal.TEN);
        row.setEffectiveFrom(LocalDate.of(2026, 10, 30));
        row.setEffectiveTo(LocalDate.of(2026, 11, 1));
        row.setStatus("0");
        return row;
    }
}
