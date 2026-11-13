package com.hk.system.permission.service.impl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.system.api.model.LoginUser;
import com.hk.common.security.permission.model.PermissionResource;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.permission.domain.dto.PermissionResourceQueryDTO;
import com.hk.system.permission.domain.dto.PermissionResourceQueryDTO.ResourceContext;
import com.hk.system.permission.mapper.RoleMapper;
import com.hk.system.permission.service.IDataScopeService;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 执行登录资源的真实 Mapper SQL，验证授权隔离、层级组装和数据库查询次数。
 *
 * @author hk
 * @date 2026-11-06 10:11:50
 */
class PermissionResourceLoadingTest {

    /**
     * 每个用例独立的数据库会话。
     */
    private SqlSession session;

    /**
     * 当前会话执行的查询记录。
     */
    private QueryCounter counter;

    /**
     * 使用真实角色 Mapper 的权限服务。
     */
    private PermissionServiceImpl service;

    /**
     * 与本次资源查询无关的数据权限协作组件。
     */
    private IDataScopeService dataScopes;

    /**
     * 初始化包含重复授权、无效挂载、停用资源和多个平台的独立数据集。
     *
     * @throws Exception 数据库或 Mapper 初始化失败时抛出
     */
    @BeforeEach
    void setUp() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:permission_" + UUID.randomUUID() + ";MODE=MySQL");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("test", new JdbcTransactionFactory(), source));
        BaseSql.register(configuration);
        var resource = new ClassPathResource("mapper/system/permission/RoleMapper.xml");
        try (var input = resource.getInputStream()) {
            new XMLMapperBuilder(input, configuration, resource.getPath(), configuration.getSqlFragments()).parse();
        }
        counter = new QueryCounter();
        configuration.addInterceptor(counter);
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        try (var statement = session.getConnection().createStatement();
             var input = new ClassPathResource("permission-resource-loading.sql").getInputStream()) {
            String fixture = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            for (String sql : fixture.split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
        service = new PermissionServiceImpl();
        dataScopes = mock(IDataScopeService.class);
        ReflectionTestUtils.setField(service, "roleMapper", session.getMapper(RoleMapper.class));
        ReflectionTestUtils.setField(service, "dataScopeService", dataScopes);
    }

    /**
     * 关闭数据库会话并释放当前用例的内存数据库。
     */
    @AfterEach
    void tearDown() {
        if (session != null) {
            session.close();
        }
    }

    /**
     * 多角色独立合并各层授权，同页在不同系统和菜单下的按钮、列互不串用。
     */
    @Test
    void mergesRolesAndKeepsFullResourceContextsWithFiveResourceQueries() {
        LoginUser login = login(2L, "00");
        service.loadPermissions(login);
        var systems = login.getPermissionResource().getSystems();
        assertEquals(List.of(2L, 1L), systems.stream().map(PermissionResource.SystemResource::getSystemId).toList());
        var first = page(login, 1L, 10L, 200L);
        var otherMenu = page(login, 1L, 20L, 200L);
        var otherSystem = page(login, 2L, 10L, 200L);
        assertEquals(List.of(2L, 1L), first.getBtns().stream().map(PermissionResource.BtnResource::getBtnId).toList());
        assertEquals(List.of(2L), otherMenu.getBtns().stream().map(PermissionResource.BtnResource::getBtnId).toList());
        assertEquals(List.of(3L), otherSystem.getBtns().stream().map(PermissionResource.BtnResource::getBtnId).toList());
        assertEquals(List.of(2L, 1L), first.getColumns().stream().map(PermissionResource.ColumnResource::getColumnId).toList());
        assertTrue(otherMenu.getColumns().isEmpty());
        assertTrue(otherMenu.isColumnPermissionConfigured());
        assertEquals(List.of(3L), otherSystem.getColumns().stream().map(PermissionResource.ColumnResource::getColumnId).toList());
        assertEquals(6, counter.queries.size());
        assertEquals(5, counter.queries.stream().filter(id -> id.contains(".selectPermission")).count());
        assertEquals(Set.of("role-a", "role-b"), login.getRoles());
        verify(dataScopes).getDataScope(login.getSysUser(), List.of(11L, 12L));
        var column = first.getColumns().get(0);
        assertEquals("column-2", column.getCode());
        assertEquals("Column 2", column.getName());
        assertEquals("string", column.getDataType());
        assertEquals("source-2", column.getDataSource());
        assertEquals("{}", column.getDataSourceParams());
        assertEquals(1L, column.getParentId());
        assertEquals("page-200", first.getPath());
        assertEquals("Page200", first.getRouteName());
        assertEquals("pages/200", first.getComponent());
        assertEquals("page-icon", first.getIcon());
        assertEquals("system-one", systems.get(1).getCode());
    }

    /**
     * 根节点、子节点和缺失父节点均保序，页面列配置不依赖当前用户是否获得列授权。
     */
    @Test
    void preservesHierarchyOrderingAndIndependentColumnConfiguration() {
        LoginUser login = login(2L, "00");
        service.loadPermissions(login);
        var menus = login.getPermissionResource().getSystems().get(1).getMenus();
        assertEquals(List.of(20L, 70L, 80L, 10L), menus.stream().map(PermissionResource.MenuResource::getMenuId).toList());
        var main = menus.get(3);
        assertEquals(List.of(40L, 50L), main.getChildren().stream().map(PermissionResource.MenuResource::getMenuId).toList());
        assertEquals(List.of(200L, 800L, 100L, 300L), main.getPages().stream().map(PermissionResource.PageResource::getPageId).toList());
        assertEquals(List.of(400L, 500L), main.getPages().get(0).getChildren().stream()
                .map(PermissionResource.PageResource::getPageId).toList());
        assertFalse(page(login, 1L, 10L, 100L).isColumnPermissionConfigured());
        assertTrue(page(login, 1L, 10L, 300L).isColumnPermissionConfigured());
        assertTrue(page(login, 1L, 10L, 300L).getColumns().isEmpty());
    }

    /**
     * 管理员跳过角色授权但保留平台、状态、真实挂载及资源排序约束。
     */
    @Test
    void loadsAdministratorResourcesWithoutRoleQueriesOrDuplicateRows() {
        LoginUser login = login(1L, "00");
        service.loadPermissions(login);
        assertEquals(List.of(2L, 1L), login.getPermissionResource().getSystems().stream()
                .map(PermissionResource.SystemResource::getSystemId).toList());
        var page = page(login, 1L, 10L, 200L);
        assertEquals(List.of(2L, 1L, 3L), page.getBtns().stream().map(PermissionResource.BtnResource::getBtnId).toList());
        assertEquals(List.of(2L, 1L, 3L), page.getColumns().stream().map(PermissionResource.ColumnResource::getColumnId).toList());
        assertEquals(5, counter.queries.size());
        assertTrue(counter.queries.stream().allMatch(id -> id.contains(".selectPermission")));
    }

    /**
     * 业务平台用户仅加载业务系统，即使角色同时授权管理平台系统也不能混入。
     */
    @Test
    void restrictsAllResourcesToTheCurrentPlatform() {
        LoginUser login = login(2L, "01");
        service.loadPermissions(login);
        assertEquals(List.of(3L), login.getPermissionResource().getSystems().stream()
                .map(PermissionResource.SystemResource::getSystemId).toList());
        assertEquals(List.of(1L), page(login, 3L, 10L, 200L).getBtns().stream()
                .map(PermissionResource.BtnResource::getBtnId).toList());
    }

    /**
     * 无角色和无系统授权用户均保持空资源，并跳过无效的后续查询。
     */
    @Test
    void stopsLoadingWhenRolesOrSystemsAreMissing() {
        LoginUser withoutRoles = login(4L, "00");
        service.loadPermissions(withoutRoles);
        assertTrue(withoutRoles.getPermissionResource().getSystems().isEmpty());
        assertEquals(1, counter.queries.size());
        counter.queries.clear();
        LoginUser withoutSystems = login(3L, "00");
        service.loadPermissions(withoutSystems);
        assertTrue(withoutSystems.getPermissionResource().getSystems().isEmpty());
        assertEquals(2, counter.queries.size());
        verify(dataScopes).getDataScope(withoutRoles.getSysUser(), List.of());
        verify(dataScopes).getDataScope(withoutSystems.getSysUser(), List.of(15L));
    }

    /**
     * 仅有系统或菜单授权时保留上级资源，不读取无页面上下文的按钮和列。
     */
    @Test
    void stopsAtTheLastAuthorizedResourceLevel() {
        LoginUser menuOnly = login(5L, "00");
        service.loadPermissions(menuOnly);
        assertEquals(List.of(70L), menuOnly.getPermissionResource().getSystems().get(0).getMenus().stream()
                .map(PermissionResource.MenuResource::getMenuId).toList());
        assertEquals(4, counter.queries.size());
        counter.queries.clear();
        LoginUser systemOnly = login(6L, "00");
        service.loadPermissions(systemOnly);
        assertTrue(systemOnly.getPermissionResource().getSystems().get(0).getMenus().isEmpty());
        assertEquals(3, counter.queries.size());
    }

    /**
     * 直接传入空角色查询条件时，每类资源均拒绝返回授权数据。
     */
    @Test
    void rejectsEmptyRoleFiltersInEveryResourceQuery() {
        RoleMapper mapper = session.getMapper(RoleMapper.class);
        PermissionResourceQueryDTO query = new PermissionResourceQueryDTO();
        query.setSystemType("0");
        assertTrue(mapper.selectPermissionSystems(query).isEmpty());
        assertTrue(mapper.selectPermissionMenus(query).isEmpty());
        assertTrue(mapper.selectPermissionPages(query).isEmpty());
        assertTrue(mapper.selectPermissionButtons(query).isEmpty());
        assertTrue(mapper.selectPermissionColumns(query).isEmpty());
    }

    /**
     * 各层查询仅在上一层实际返回的范围内加载下级资源，并保持完整上下文隔离。
     */
    @Test
    void restrictsEachQueryToItsSuppliedParentContexts() {
        RoleMapper mapper = session.getMapper(RoleMapper.class);
        PermissionResourceQueryDTO query = new PermissionResourceQueryDTO();
        query.setRoleIds(List.of(11L, 12L));
        query.setSystemType("0");
        query.setSystemIds(List.of(2L));
        var menus = mapper.selectPermissionMenus(query);
        assertEquals(1, menus.size());
        assertEquals(2L, menus.get(0).getSystemId());
        assertEquals(10L, menus.get(0).getMenuId());
        query.setContexts(List.of(new ResourceContext(1L, 20L, null)));
        var pages = mapper.selectPermissionPages(query);
        assertEquals(1, pages.size());
        assertEquals(1L, pages.get(0).getSystemId());
        assertEquals(20L, pages.get(0).getMenuId());
        assertEquals(200L, pages.get(0).getPageId());
        query.setContexts(List.of(new ResourceContext(1L, 20L, 200L)));
        assertEquals(List.of(2L), mapper.selectPermissionButtons(query).stream()
                .map(row -> row.getBtn().getBtnId()).toList());
        assertTrue(mapper.selectPermissionColumns(query).isEmpty());
        query.setContexts(List.of(new ResourceContext(1L, 10L, 200L)));
        assertEquals(List.of(2L, 1L), mapper.selectPermissionColumns(query).stream()
                .map(row -> row.getColumn().getColumnId()).toList());
        query.setRoleIds(List.of());
        assertTrue(mapper.selectPermissionColumns(query).isEmpty());
        assertTrue(mapper.selectPermissionButtons(query).isEmpty());
    }

    /**
     * 即使是管理员，缺失上一层范围时也不能将下级查询退化为全量资源查询。
     */
    @Test
    void rejectsMissingParentScopesForAdministratorQueries() {
        RoleMapper mapper = session.getMapper(RoleMapper.class);
        PermissionResourceQueryDTO query = new PermissionResourceQueryDTO();
        query.setAllAccess(true);
        assertTrue(mapper.selectPermissionMenus(query).isEmpty());
        assertTrue(mapper.selectPermissionPages(query).isEmpty());
        assertTrue(mapper.selectPermissionButtons(query).isEmpty());
        assertTrue(mapper.selectPermissionColumns(query).isEmpty());
    }

    /**
     * 页面上下文超过单批上限时完整合并各批结果，大整数标识在派生表中保持精度。
     *
     * @throws Exception 测试资源写入失败时抛出
     */
    @Test
    void batchesLargePageScopesWithoutLosingResourcesOrLongIdentifiers() throws Exception {
        long firstPageId = 9_007_199_254_740_993L;
        try (var statement = session.getConnection().createStatement()) {
            for (int offset = 0; offset < 210; offset++) {
                long id = firstPageId + offset;
                statement.addBatch("insert into sys_page(id,page_name,parent_id,order_num,status) values("
                        + id + ",'Batch page',0,1,'0')");
                statement.addBatch("insert into sys_menu_page values(10," + id + ")");
                statement.addBatch("insert into sys_role_page values(11,1,10," + id + ")");
                statement.addBatch("insert into sys_btn values(" + id + "," + id + ",'Batch button',1,'0')");
                statement.addBatch("insert into sys_role_btn values(11,1,10," + id + "," + id + ")");
                statement.addBatch("insert into sys_column(id,page_id,column_code,column_name,order_num,status) values("
                        + id + "," + id + ",'batch-column','Batch column',1,'0')");
                statement.addBatch("insert into sys_role_column values(11,1,10," + id + "," + id + ")");
            }
            statement.executeBatch();
        }
        LoginUser login = login(2L, "00");
        service.loadPermissions(login);
        var loaded = login.getPermissionResource().getSystems().stream().filter(s -> s.getSystemId().equals(1L))
                .flatMap(s -> s.getMenus().stream()).filter(m -> m.getMenuId().equals(10L))
                .flatMap(m -> m.getPages().stream()).filter(p -> p.getPageId() >= firstPageId).toList();
        assertEquals(210, loaded.size());
        assertTrue(loaded.stream().allMatch(p -> p.getBtns().size() == 1
                && p.getPageId().equals(p.getBtns().get(0).getBtnId())
                && p.getColumns().size() == 1 && p.getPageId().equals(p.getColumns().get(0).getColumnId())));
        assertEquals(2, counter.queries.stream().filter(id -> id.endsWith(".selectPermissionButtons")).count());
        assertEquals(2, counter.queries.stream().filter(id -> id.endsWith(".selectPermissionColumns")).count());
    }

    /**
     * 创建指定用户及平台类型的登录上下文。
     *
     * @param userId 用户标识
     * @param userType 用户平台类型
     * @return 未加载权限的登录上下文
     */
    private LoginUser login(Long userId, String userType) {
        UserVO user = new UserVO();
        user.setId(userId);
        user.setUserType(userType);
        LoginUser login = new LoginUser();
        login.setSysUser(user);
        return login;
    }

    /**
     * 查找指定完整上下文中的根页面，页面必须已通过真实 SQL 和树组装返回。
     *
     * @param login 已加载权限的用户
     * @param systemId 系统标识
     * @param menuId 菜单标识
     * @param pageId 页面标识
     * @return 对应上下文的页面
     */
    private PermissionResource.PageResource page(LoginUser login, Long systemId, Long menuId, Long pageId) {
        return login.getPermissionResource().getSystems().stream().filter(s -> systemId.equals(s.getSystemId()))
                .flatMap(s -> s.getMenus().stream()).filter(m -> menuId.equals(m.getMenuId()))
                .flatMap(m -> m.getPages().stream()).filter(p -> pageId.equals(p.getPageId())).findFirst().orElseThrow();
    }

    /**
     * 记录真实执行的顶层 Mapper 查询，验证没有逐资源查询或额外授权查询。
     *
     * @author hk
     * @date 2026-11-06 10:11:50
     */
    @Intercepts(@Signature(type = Executor.class, method = "query",
            args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}))
    private static class QueryCounter implements Interceptor {

        /**
         * 按执行顺序保存的查询标识。
         */
        private final List<String> queries = new ArrayList<>();

        /**
         * 记录并继续执行当前查询。
         *
         * @param invocation 当前查询调用
         * @return 查询结果
         * @throws Throwable Mapper 执行异常原样传播
         */
        @Override
        public Object intercept(Invocation invocation) throws Throwable {
            queries.add(((MappedStatement) invocation.getArgs()[0]).getId());
            return invocation.proceed();
        }
    }
}
