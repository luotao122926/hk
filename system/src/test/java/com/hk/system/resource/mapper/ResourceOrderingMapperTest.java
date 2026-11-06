package com.hk.system.resource.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.system.resource.domain.MenuPage;
import com.hk.system.resource.domain.SystemMenu;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.mapper.RoleMenuMapper;
import com.hk.system.permission.mapper.RolePageMapper;
import com.hk.system.permission.mapper.RoleBtnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 执行真实资源关联映射，验证 SQL 使用业务序号且空序号置后。
 *
 * @author hk
 * @date 2026-11-04 16:00:00
 */
class ResourceOrderingMapperTest {

    /**
     * 系统菜单、菜单页面和页面按钮关系必须按关联资源的序号查询。
     *
     * @throws Exception 数据库初始化或映射执行失败时抛出
     */
    @Test
    void ordersRelationsByResourceSequenceInsteadOfForeignKeys() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:resource_order;MODE=MySQL;DB_CLOSE_DELAY=-1");
        try (var connection = source.getConnection(); var statement = connection.createStatement()) {
            for (String sql : List.of(
                    "create table sys_system(id bigint primary key, order_num int)",
                    "create table sys_menu(id bigint primary key, order_num int, status varchar(1) default '0')",
                    "create table sys_page(id bigint primary key, order_num int)",
                    "create table sys_btn(id bigint primary key, order_num int)",
                    "create table sys_system_menu(system_id bigint, menu_id bigint)",
                    "create table sys_menu_page(menu_id bigint, page_id bigint)",
                    "create table sys_page_btn(system_id bigint, menu_id bigint, page_id bigint, btn_id bigint)",
                    "create table sys_role(id bigint, role_name varchar(50), role_key varchar(50), role_sort int, "
                            + "data_scope varchar(2), menu_check_strictly boolean, dept_check_strictly boolean, "
                            + "status varchar(1), del_flag varchar(1), create_by varchar(50), create_time timestamp, "
                            + "update_by varchar(50), update_time timestamp, remark varchar(50))",
                    "create table sys_user_role(user_id bigint, role_id bigint)",
                    "create table sys_role_menu(role_id bigint, system_id bigint, menu_id bigint)",
                    "create table sys_role_page(role_id bigint, system_id bigint, menu_id bigint, page_id bigint)",
                    "create table sys_role_btn(role_id bigint, system_id bigint, menu_id bigint, page_id bigint, btn_id bigint)",
                    "create table sys_role_column(role_id bigint, system_id bigint, menu_id bigint, page_id bigint, column_id bigint)",
                    "insert into sys_system values(1, 20), (2, 10)",
                    "insert into sys_menu(id, order_num) values(10, 20), (20, 10), (30, null), (40, 10)",
                    "insert into sys_page values(100, 20), (200, 10), (300, null), (400, 10)",
                    "insert into sys_btn values(1, 20), (2, 10), (3, null), (4, 10)",
                    "insert into sys_system_menu values(1, 10), (1, 20), (1, 30), (1, 40), (2, 10)",
                    "insert into sys_menu_page values(10, 100), (10, 200), (10, 300), (10, 400), (20, 100)",
                    "insert into sys_page_btn values(1, 10, 100, 1), (1, 10, 100, 2), (1, 10, 100, 3), (1, 10, 100, 4)",
                    "insert into sys_role(id, role_key, status, del_flag) values(11, 'active', '0', '0'), "
                            + "(12, 'disabled', '1', '0'), (13, 'deleted', '0', '2')",
                    "insert into sys_user_role values(2,11), (2,11), (2,12), (2,13)",
                    "insert into sys_role_menu values(11,1,10), (11,2,20), (12,2,30)",
                    "insert into sys_role_page values(11,1,10,100), (11,2,20,200), (12,2,30,300)",
                    "insert into sys_role_btn values(11,1,10,100,1), (11,2,20,200,2), (12,2,30,300,3)",
                    "insert into sys_role_column values(11,1,10,100,1), (11,2,20,200,2), (12,2,30,300,3)")) {
                statement.execute(sql);
            }
        }
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        var resolver = new PathMatchingResourcePatternResolver();
        for (var resource : resolver.getResources("classpath*:mapper/system/**/*.xml")) {
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, resource.getURL().toString(),
                        configuration.getSqlFragments()).parse();
            }
        }
        var factory = new MybatisSqlSessionFactoryBuilder().build(configuration);
        try (var session = factory.openSession()) {
            SystemMenuMapper systems = session.getMapper(SystemMenuMapper.class);
            assertEquals(List.of(20L, 40L, 10L, 30L), systems.selectMenuListBySystemId(1L));
            assertEquals(List.of(20L, 40L, 10L, 30L), systems.selectMenuIdsBySystemAndMenuIds(
                    1L, List.of(10L, 20L, 30L, 40L)));
            assertEquals(List.of(10L, 20L, 40L, 10L, 30L), systems.selectSystemMenuAll().stream()
                    .map(SystemMenu::getMenuId).toList());
            assertEquals(List.of(10L, 20L, 40L, 10L, 30L), systems.selectBySystemIds(List.of(1L, 2L)).stream()
                    .map(SystemMenu::getMenuId).toList());
            MenuPageMapper pages = session.getMapper(MenuPageMapper.class);
            assertEquals(List.of(200L, 400L, 100L, 300L), pages.selectByMenuIds(List.of(10L)).stream()
                    .map(MenuPage::getPageId).toList());
            MenuPage query = new MenuPage();
            query.setMenuId(10L);
            assertEquals(List.of(200L, 400L, 100L, 300L), pages.selectMenuPageList(query).stream()
                    .map(MenuPage::getPageId).toList());
            assertEquals(List.of(20L, 10L), pages.selectMenuIds(100L));
            assertEquals(20L, pages.selectByPageId(100L).getMenuId());
            assertEquals(List.of(2L, 4L, 1L, 3L), session.getMapper(PageBtnMapper.class).selectBtnIds(1L, 100L));
            var roles = session.getMapper(RoleMapper.class).selectRolePermissionByUserId(2L);
            assertEquals(1, roles.size());
            assertEquals(11L, roles.get(0).getId());
            var menuGrants = session.getMapper(RoleMenuMapper.class).selectByRoleIds(List.of(11L), List.of(2L));
            assertEquals(1, menuGrants.size());
            assertEquals(20L, menuGrants.get(0).getMenuId());
            var pageGrants = session.getMapper(RolePageMapper.class).selectByRoleIds(List.of(11L), List.of(2L));
            assertEquals(1, pageGrants.size());
            assertEquals(200L, pageGrants.get(0).getPageId());
            var buttonGrants = session.getMapper(RoleBtnMapper.class).selectByRoleIds(List.of(11L), List.of(2L));
            assertEquals(1, buttonGrants.size());
            assertEquals(2L, buttonGrants.get(0).getBtnId());
            var columnGrants = session.getMapper(RoleColumnMapper.class).selectByRoleIds(List.of(11L), List.of(2L));
            assertEquals(1, columnGrants.size());
            assertEquals(2L, columnGrants.get(0).getColumnId());
        }
    }
}
