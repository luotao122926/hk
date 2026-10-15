package com.hk.system.mapper;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.executor.keygen.Jdbc3KeyGenerator;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.defaults.DefaultSqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 数据权限映射文件的启动解析及批量写入校验。
 *
 * @author hk
 * @date 2026-10-14 16:00:00
 */
class DataScopeMapperXmlTest {

    /**
     * 确认主表和条件表映射均可解析，批量插入保留回填主键所需的映射。
     */
    @Test
    void parsesBothMappersAndBuildsBatchStatements() {
        Configuration configuration = new Configuration();
        parse(configuration, "mapper/system/DataScopeMapper.xml");
        parse(configuration, "mapper/system/DataScopeColumnMapper.xml");

        verifyBatch(configuration, DataScopeMapper.class.getName(), "sys_data_scope");
        verifyBatch(configuration, DataScopeColumnMapper.class.getName(), "sys_data_scope_column");
    }

    /**
     * 验证角色资源查询隔离角色并匹配完整上下文，不拼接不同系统的页面与列授权。
     *
     * @throws Exception 数据库初始化或查询失败
     */
    @Test
    void matchesRolePageAndColumnGrantsInTheSameContext() throws Exception {
        UnpooledDataSource source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : List.of(
                    "create table sys_role_system(role_id bigint, system_id bigint)",
                    "create table sys_role_menu(role_id bigint, system_id bigint, menu_id bigint)",
                    "create table sys_role_page(role_id bigint, system_id bigint, menu_id bigint, page_id bigint)",
                    "create table sys_role_column(role_id bigint, system_id bigint, menu_id bigint, page_id bigint, column_id bigint)",
                    "create table sys_system_menu(system_id bigint, menu_id bigint)",
                    "create table sys_menu_page(menu_id bigint, page_id bigint)",
                    "create table sys_system(system_id bigint, status varchar(1))",
                    "create table sys_menu(menu_id bigint, status varchar(1))",
                    "create table sys_column(column_id bigint, page_id bigint)",
                    "insert into sys_system values(100,'0'),(101,'0'),(102,'1')",
                    "insert into sys_menu values(200,'0'),(201,'0'),(202,'0')",
                    "insert into sys_system_menu values(100,200),(101,201),(102,202)",
                    "insert into sys_menu_page values(200,10),(201,10),(202,11)",
                    "insert into sys_column values(20,10),(21,10),(22,11),(23,99)",
                    "insert into sys_role_system values(2,100),(2,101),(2,102),(3,101)",
                    "insert into sys_role_menu values(2,100,200),(2,101,201),(2,102,202),(3,101,201)",
                    "insert into sys_role_page values(2,100,200,10),(2,100,200,10),(2,102,202,11),(3,101,201,10)",
                    "insert into sys_role_column values(2,100,200,10,20),(2,100,200,10,20),(2,101,201,10,21),"
                            + "(2,102,202,11,22),(2,100,200,10,23),(3,101,201,10,21)")) {
                statement.execute(sql);
            }
        }
        Configuration configuration = new Configuration(new Environment("role-grants-test",
                new JdbcTransactionFactory(), source));
        parse(configuration, "mapper/system/RolePageMapper.xml");
        parse(configuration, "mapper/system/RoleColumnMapper.xml");
        try (SqlSession session = new DefaultSqlSessionFactory(configuration).openSession()) {
            assertEquals(List.of(10L), session.selectList(RolePageMapper.class.getName() + ".selectDataScopePageIds", Map.of("roleId", 2L)));
            assertEquals(List.of(20L), session.selectList(RoleColumnMapper.class.getName() + ".selectDataScopeColumnIds", Map.of("roleId", 2L)));
            assertEquals(List.of(21L), session.selectList(RoleColumnMapper.class.getName() + ".selectDataScopeColumnIds", Map.of("roleId", 3L)));
            assertTrue(session.selectList(RolePageMapper.class.getName() + ".selectDataScopePageIds", Map.of("roleId", 4L)).isEmpty());
        }
    }

    /**
     * 从类路径解析指定映射文件。
     *
     * @param configuration MyBatis 配置
     * @param path 类路径下的映射位置
     */
    private void parse(Configuration configuration, String path) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(path)) {
            assertTrue(input != null, "映射文件不存在：" + path);
            new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
        } catch (Exception ex) {
            throw new AssertionError("映射文件解析失败：" + path, ex);
        }
    }

    /**
     * 验证插入和更新各使用单条 SQL，且新增可回填列表元素的主键。
     *
     * @param configuration MyBatis 配置
     * @param mapperName Mapper 完整名称
     * @param tableName 数据库表名
     */
    private void verifyBatch(Configuration configuration, String mapperName, String tableName) {
        MappedStatement insert = configuration.getMappedStatement(mapperName + ".executeBatchInsert");
        assertInstanceOf(Jdbc3KeyGenerator.class, insert.getKeyGenerator());
        assertEquals("list.id", insert.getKeyProperties()[0]);
        BoundSql insertSql = insert.getBoundSql(Map.of("list", List.of(Map.of("id", 1), Map.of("id", 2))));
        assertTrue(insertSql.getSql().contains("insert into " + tableName));
        assertTrue(insertSql.getSql().matches("(?s).*values\\s*\\(.*\\)\\s*,\\s*\\(.*\\).*"));

        BoundSql updateSql = configuration.getMappedStatement(mapperName + ".executeBatchUpdate")
                .getBoundSql(Map.of("list", List.of(Map.of("id", 1), Map.of("id", 2))));
        assertTrue(updateSql.getSql().contains("update " + tableName));
        assertTrue(updateSql.getSql().contains("case id"));
        assertTrue(updateSql.getSql().contains("where id in"));
    }
}
