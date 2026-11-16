package com.hk.basicdata.routing.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.routing.domain.RoutingResourcePool;
import com.hk.basicdata.routing.domain.dto.RoutingResourcePoolDTO;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 通过真实关联表定义和映射验证多对多关联、主备及外键约束。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
class RoutingResourcePoolMapperTest {

    /**
     * 当前隔离数据库会话。
     */
    private SqlSession session;

    /**
     * 真实关联映射代理。
     */
    private RoutingResourcePoolMapper mapper;

    /**
     * 装载真实新表定义与 XML，引用方使用最小资源池数据夹具。
     *
     * @throws Exception 初始化失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:routing_pool_" + UUID.randomUUID() + ";MODE=MySQL");
        var configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/routing/RoutingResourcePoolMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(RoutingResourcePoolMapper.class);
        Path root = Path.of("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("sql"))) root = root.getParent();
        String ddl = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
        try (var statement = session.getConnection().createStatement()) {
            statement.execute("CREATE TABLE resource_pool(id bigint PRIMARY KEY, pool_code varchar(20) NOT NULL UNIQUE)");
            for (String table : List.of("routing", "routing_resource_pool")) {
                var match = Pattern.compile("CREATE TABLE IF NOT EXISTS `" + table + "`.*?;", Pattern.DOTALL).matcher(ddl);
                assertTrue(match.find());
                statement.execute(match.group());
            }
            statement.execute("INSERT INTO routing(id,routing_code,routing_name) VALUES(11,'R01','切割'),(12,'R02','装配')");
            statement.execute("INSERT INTO resource_pool(id,pool_code) VALUES(21,'P01'),(22,'P02')");
        }
    }

    /**
     * 回滚并关闭测试会话。
     */
    @AfterEach
    void close() {
        if (session != null) session.close();
    }

    /**
     * 支持工序与资源池多对多，并保留默认主键及全部业务查询条件。
     */
    @Test
    void persistsManyToManyAssociationsAndFilters() {
        var first = row(11L, "P01");
        var alternate = row(11L, "P02");
        alternate.setPriorityFlag("BACK");
        var other = row(12L, "P01");
        assertEquals(3, mapper.batchInsert(List.of(first, alternate, other)));
        assertNotNull(first.getId());
        assertNotEquals(first.getId(), alternate.getId());
        var query = new RoutingResourcePoolDTO();
        query.setRoutingId(11L);
        assertEquals(2, mapper.selectRoutingResourcePoolList(query).size());
        query.setIds(List.of(alternate.getId()));
        query.setPriorityFlag("BACK");
        query.setPoolId(22L);
        query.setPoolCode("P02");
        query.setPoolName("池");
        query.setRoutingCode("R01");
        query.setRoutingName("切");
        assertEquals(alternate.getId(), mapper.selectRoutingResourcePoolList(query).get(0).getId());
    }

    /**
     * 同一工序不能重复关联同一资源池，修改为已有组合也拒绝。
     */
    @Test
    void rejectsDuplicateAssociationOnInsertAndUpdate() {
        var first = row(11L, "P01");
        var second = row(11L, "P02");
        mapper.batchInsert(List.of(first, second));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row(11L, "P01"))));
        second.setPoolCode("P01");
        second.setPoolId(21L);
        assertThrows(PersistenceException.class, () -> mapper.batchUpdate(List.of(second)));
    }

    /**
     * 数据库拒绝非法主备值和不存在的关联对象。
     */
    @Test
    void rejectsInvalidPriorityAndReferences() {
        var invalidPriority = row(11L, "P01");
        invalidPriority.setPriorityFlag("NONE");
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(invalidPriority)));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row(99L, "P01"))));
        var missingPool = row(11L, "P01");
        missingPool.setPoolId(99L);
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(missingPool)));
        var missingCode = row(11L, "P01");
        missingCode.setPoolCode("MISSING");
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(missingCode)));
    }

    /**
     * 批量修改主备与备注、查询唯一关联及删除使用真实 SQL。
     */
    @Test
    void updatesAndDeletesAssociation() {
        var item = row(11L, "P01");
        mapper.batchInsert(List.of(item));
        item.setPriorityFlag("BACK");
        item.setRemark("改为备用");
        assertEquals(1, mapper.batchUpdate(List.of(item)));
        var query = new RoutingResourcePoolDTO();
        query.setRoutingId(11L);
        query.setPoolCode("P01");
        assertEquals("BACK", mapper.selectByRoutingAndPool(query).getPriorityFlag());
        assertEquals(1, mapper.deleteById(item.getId()));
        assertTrue(mapper.selectRoutingResourcePoolList(query).isEmpty());
    }

    /**
     * 创建引用有效工序和资源池的关联。
     *
     * @param routingId 工序主键
     * @param poolCode 资源池编码
     * @return 关联实体
     */
    private RoutingResourcePool row(Long routingId, String poolCode) {
        var row = new RoutingResourcePool();
        row.setRoutingId(routingId);
        row.setRoutingCode(routingId == 12L ? "R02" : "R01");
        row.setRoutingName(routingId == 12L ? "装配" : "切割");
        row.setPoolId("P02".equals(poolCode) ? 22L : 21L);
        row.setPoolCode(poolCode);
        row.setPoolName("资源池");
        row.setPriorityFlag("MAIN");
        row.setStatus("0");
        return row;
    }
}
