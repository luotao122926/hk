package com.hk.basicdata.routing.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.dto.RoutingDTO;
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
 * 使用实际建表定义与 Mapper 验证工序查询、批量持久化和唯一约束。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
class RoutingMapperTest {

    /**
     * 当前测试的隔离数据库会话。
     */
    private SqlSession session;

    /**
     * 实际工序映射代理。
     */
    private RoutingMapper mapper;

    /**
     * 装载真实 XML 及仓库中的建表定义。
     *
     * @throws Exception 映射或数据库初始化失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:routing_" + UUID.randomUUID() + ";MODE=MySQL");
        var configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/routing/RoutingMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(RoutingMapper.class);
        Path root = Path.of("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("sql"))) {
            root = root.getParent();
        }
        var ddl = Pattern.compile("CREATE TABLE IF NOT EXISTS `routing`.*?;", Pattern.DOTALL)
                .matcher(Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql")));
        assertTrue(ddl.find());
        try (var statement = session.getConnection().createStatement()) {
            statement.execute(ddl.group());
        }
    }

    /**
     * 关闭会话并回滚测试事务。
     */
    @AfterEach
    void close() {
        if (session != null) {
            session.close();
        }
    }

    /**
     * 验证批量新增、默认主键、主键集合查询和字段筛选。
     */
    @Test
    void insertsAndQueriesByIdsAndBusinessFields() {
        Routing first = row("ROUTE_A", "切割工序");
        Routing second = row("ROUTE_B", "组装工序");
        assertEquals(2, mapper.batchInsert(List.of(first, second)));
        assertNotNull(first.getId());
        assertNotEquals(first.getId(), second.getId());
        RoutingDTO query = new RoutingDTO();
        query.setIds(List.of(first.getId()));
        assertEquals("ROUTE_A", mapper.selectRoutingList(query).get(0).getRoutingCode());
        query.setRoutingName("组装");
        assertTrue(mapper.selectRoutingList(query).isEmpty());
        query.setIds(null);
        assertEquals(second.getId(), mapper.selectRoutingList(query).get(0).getId());
    }

    /**
     * 验证单条 CASE 批量更新、编码查询和删除。
     */
    @Test
    void updatesAndDeletesPersistedRows() {
        Routing first = row("ROUTE_A", "切割");
        Routing second = row("ROUTE_B", "组装");
        mapper.batchInsert(List.of(first, second));
        first.setRoutingName("切割更新");
        second.setRoutingName("组装更新");
        assertEquals(2, mapper.batchUpdate(List.of(first, second)));
        assertEquals("切割更新", mapper.selectByRoutingCode("ROUTE_A").getRoutingName());
        assertEquals("组装更新", mapper.selectByRoutingCode("ROUTE_B").getRoutingName());
        assertEquals(1, mapper.deleteById(first.getId()));
        assertNull(mapper.selectByRoutingCode("ROUTE_A"));
    }

    /**
     * 验证新增和修改都受数据库编码唯一约束保护。
     */
    @Test
    void rejectsDuplicateCodeOnInsertAndUpdate() {
        Routing first = row("ROUTE_A", "切割");
        Routing second = row("ROUTE_B", "组装");
        mapper.batchInsert(List.of(first, second));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("ROUTE_A", "重复"))));
        second.setRoutingCode("ROUTE_A");
        assertThrows(PersistenceException.class, () -> mapper.batchUpdate(List.of(second)));
    }

    /**
     * 验证名称必填及数据库长度约束。
     */
    @Test
    void rejectsBlankNameAndOversizedCode() {
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("ROUTE_A", " "))));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("A".repeat(21), "切割"))));
    }

    /**
     * 构造不指定主键的工序。
     *
     * @param code 工序编码
     * @param name 工序名称
     * @return 待持久化工序
     */
    private Routing row(String code, String name) {
        Routing row = new Routing();
        row.setRoutingCode(code);
        row.setRoutingName(name);
        row.setStatus("0");
        return row;
    }
}
