package com.hk.basicdata.routing.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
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
 * 使用真实表定义与映射验证路径位置唯一、工序重入及引用完整性。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
class RoutingStepMapperTest {

    /**
     * 当前用例的隔离数据库会话。
     */
    private SqlSession session;

    /**
     * 真实路径步骤映射代理。
     */
    private RoutingStepMapper mapper;

    /**
     * 加载真实 XML，并按依赖顺序创建工序及路径步骤表。
     *
     * @throws Exception 初始化失败时抛出
     */
    @BeforeEach
    void prepare() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:routing_step_" + UUID.randomUUID() + ";MODE=MySQL");
        var configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/basicdata/routing/RoutingStepMapper.xml";
        try (var input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(RoutingStepMapper.class);
        Path root = Path.of("").toAbsolutePath();
        if (!Files.isDirectory(root.resolve("sql"))) root = root.getParent();
        String ddl = Files.readString(root.resolve("sql/mysql/hk-basic/01_基础主数据/DDL.sql"));
        try (var statement = session.getConnection().createStatement()) {
            for (String table : List.of("routing", "routing_step")) {
                var match = Pattern.compile("CREATE TABLE IF NOT EXISTS `" + table + "`.*?;", Pattern.DOTALL).matcher(ddl);
                assertTrue(match.find());
                statement.execute(match.group());
            }
            statement.execute("INSERT INTO routing(id,routing_code,routing_name) VALUES(11,'R01','切割')");
        }
    }

    /**
     * 回滚测试数据并关闭会话。
     */
    @AfterEach
    void close() {
        if (session != null) session.close();
    }

    /**
     * 同工序不同位置可重入，不同路径允许相同顺序；查询条件及默认主键均生效。
     */
    @Test
    void permitsReentryAndFiltersByPathPositionAndIds() {
        var first = row("P01", 1);
        var second = row("P01", 2);
        var other = row("P02", 1);
        assertEquals(3, mapper.batchInsert(List.of(first, second, other)));
        assertNotNull(first.getId());
        assertNotEquals(first.getId(), second.getId());
        var query = new RoutingStepDTO();
        query.setRoutingStepCode("P01");
        query.setRoutingId(11L);
        assertEquals(2, mapper.selectRoutingStepList(query).size());
        query.setIds(List.of(second.getId()));
        query.setSeqNo(2);
        query.setRoutingCode("R01");
        query.setRoutingName("切");
        assertEquals(second.getId(), mapper.selectRoutingStepList(query).get(0).getId());
    }

    /**
     * 数据库拦截同一路径同一位置的新增及修改冲突。
     */
    @Test
    void rejectsDuplicatePositionOnInsertAndUpdate() {
        var first = row("P01", 1);
        var second = row("P01", 2);
        mapper.batchInsert(List.of(first, second));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("P01", 1))));
        second.setSeqNo(1);
        assertThrows(PersistenceException.class, () -> mapper.batchUpdate(List.of(second)));
    }

    /**
     * 顺序号范围、必填路径编号和工序外键在数据库层仍不可绕过。
     */
    @Test
    void rejectsInvalidSequenceAndMissingOperation() {
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("P01", 0))));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row("P01", 10000))));
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(row(" ", 1))));
        var invalid = row("P01", 1);
        invalid.setRoutingId(99L);
        assertThrows(PersistenceException.class, () -> mapper.batchInsert(List.of(invalid)));
    }

    /**
     * 批量修改与删除保持路径编号、关联快照和唯一位置一致。
     */
    @Test
    void updatesAndDeletesPersistedSteps() {
        var item = row("P01", 1);
        mapper.batchInsert(List.of(item));
        item.setSeqNo(3);
        item.setRemark("调整位置");
        assertEquals(1, mapper.batchUpdate(List.of(item)));
        var query = new RoutingStepDTO();
        query.setRoutingStepCode("P01");
        query.setSeqNo(3);
        assertEquals("调整位置", mapper.selectByPathAndSequence(query).getRemark());
        assertEquals(1, mapper.deleteById(item.getId()));
        assertTrue(mapper.selectRoutingStepList(query).isEmpty());
    }

    /**
     * 构造引用有效工序的路径步骤。
     *
     * @param code 路径编号
     * @param sequence 顺序号
     * @return 路径步骤
     */
    private RoutingStep row(String code, int sequence) {
        var row = new RoutingStep();
        row.setRoutingStepCode(code);
        row.setSeqNo(sequence);
        row.setRoutingId(11L);
        row.setRoutingCode("R01");
        row.setRoutingName("切割");
        row.setStatus("0");
        return row;
    }
}
