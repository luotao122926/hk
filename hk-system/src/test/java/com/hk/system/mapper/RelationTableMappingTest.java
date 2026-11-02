package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.mapper.BaseSql;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.Connection;
import java.sql.Statement;
import java.util.UUID;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 使用真实关联表验证 MyBatis-Plus 原生查询不丢失系统表名前缀。
 *
 * @author hk
 * @date 2026-10-15 16:50:00
 */
class RelationTableMappingTest {

    /**
     * 验证系统菜单校验读取统一主键 id，并正确排除不存在的菜单及空集合。
     *
     * @throws Exception 映射加载或数据库执行失败时抛出
     */
    @Test
    void validatesMenusUsingUnifiedPrimaryKey() throws Exception {
        UnpooledDataSource source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("menu-primary-key", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        String resource = "mapper/system/SystemMenuMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (SqlSession session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
             Statement statement = session.getConnection().createStatement()) {
            statement.execute("create table sys_menu(id bigint primary key)");
            statement.execute("insert into sys_menu(id) values(10),(20)");
            SystemMenuMapper mapper = session.getMapper(SystemMenuMapper.class);
            assertEquals(List.of(10L), mapper.selectExistingMenuIds(List.of(10L, 99L)));
            assertEquals(List.of(), mapper.selectExistingMenuIds(List.of()));
        }
    }

    /**
     * 仅创建实际表名，验证原生列表和计数查询均可读取关系数据。
     *
     * @param mapperType 关联实体的数据库映射接口
     * @param tableName  XML 与数据库使用的真实表名
     * @throws Exception 测试数据库初始化或查询失败
     */
    @ParameterizedTest
    @CsvSource({
            "com.hk.system.mapper.UserRoleMapper, sys_user_role",
            "com.hk.system.mapper.UserPostMapper, sys_user_post",
            "com.hk.system.mapper.RoleBtnMapper, sys_role_btn",
            "com.hk.system.mapper.RoleColumnMapper, sys_role_column",
            "com.hk.system.mapper.RoleDeptMapper, sys_role_dept",
            "com.hk.system.mapper.RoleMenuMapper, sys_role_menu",
            "com.hk.system.mapper.RolePageMapper, sys_role_page",
            "com.hk.system.mapper.RoleSystemMapper, sys_role_system",
            "com.hk.system.mapper.RoleTenantMapper, sys_role_tenant",
            "com.hk.system.mapper.SystemMenuMapper, sys_system_menu",
            "com.hk.system.mapper.PageBtnMapper, sys_page_btn"
    })
    void queriesActualRelationTable(Class<? extends BatchMapper<?>> mapperType, String tableName) throws Exception {
        UnpooledDataSource source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table " + tableName + "(user_id bigint, role_id bigint, system_id bigint, "
                    + "menu_id bigint, page_id bigint, btn_id bigint, column_id bigint, dept_id bigint, "
                    + "post_id bigint, tenant_id bigint)");
            statement.execute("insert into " + tableName + " values(1,2,3,4,5,6,7,8,9,10)");
        }
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("relation-mapping", new JdbcTransactionFactory(), source));
        configuration.addMapper(mapperType);
        SqlSessionFactory factory = new MybatisSqlSessionFactoryBuilder().build(configuration);
        try (SqlSession session = factory.openSession()) {
            BatchMapper<?> mapper = session.getMapper(mapperType);
            assertEquals(1L, mapper.selectCount(null));
            assertEquals(1, mapper.selectList(null).size());
        }
    }
}
