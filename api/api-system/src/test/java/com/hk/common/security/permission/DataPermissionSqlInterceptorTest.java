package com.hk.common.security.permission;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.config.JacksonAutoConfiguration;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.security.permission.model.DataPermissionConditionSnapshot;
import com.hk.common.security.permission.model.DataScopePermission;
import com.hk.common.security.permission.model.DataScopePermissionBranch;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.common.core.web.domain.BaseQueryDTO;
import com.hk.system.api.model.LoginUser;
import jakarta.validation.Validator;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.builder.StaticSqlSource;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.*;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.defaults.DefaultSqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据权限与真实 MyBatis/PageHelper 查询链的集成校验。
 *
 * @author hk
 * @date 2026-10-14 14:30:00
 */
class DataPermissionSqlInterceptorTest {

    /**
     * 后端开关只影响当前调用，默认查询仍过滤，跳过时保留分页且异常会清理分页状态。
     */
    @Test
    void skipsOnlyExplicitServerSideQueries() {
        var query = new BaseQueryDTO();
        assertFalse(query.isSkipDataPermission());
        assertEquals(List.of(1L, 3L, 4L), permissionService.queryWithDataPermission(
                query.isSkipDataPermission(), "all", () -> session.<Long>selectList("all")));
        query.setSkipDataPermission(true);
        assertEquals(List.of(1L, 2L, 3L, 4L), permissionService.queryWithDataPermission(
                query.isSkipDataPermission(), "all", () -> session.<Long>selectList("all")));
        PageHelper.startPage(1, 2);
        List<Long> page = permissionService.queryWithDataPermission(true, "all", () -> session.selectList("all"));
        assertEquals(List.of(1L, 2L), page);
        assertEquals(4, new PageInfo<>(page).getTotal());
        assertEquals(List.of(1L, 3L, 4L), permissionService.queryWithDataPermission(
                false, "all", () -> session.<Long>selectList("all")));
        PageHelper.startPage(1, 2);
        assertThrows(IllegalStateException.class, () -> permissionService.queryWithDataPermission(true, "all", () -> {
            throw new IllegalStateException("业务查询失败");
        }));
        assertNull(PageHelper.getLocalPage());
    }

    /**
     * 隔离的内存数据库会话。
     */
    private SqlSession session;
    /**
     * 测试配置。
     */
    private Configuration configuration;
    /**
     * 通过真实公共基础服务发起权限查询的业务入口。
     */
    private PermissionService permissionService;

    /**
     * 注册测试查询使用的真实实体映射，不依赖静态业务资源清单。
     */
    @BeforeAll
    static void registerTableMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "permissions");
        TableInfoHelper.initTableInfo(assistant, ItemRow.class);
        TableInfoHelper.initTableInfo(assistant, UserRow.class);
    }

    /**
     * 为每个测试创建独立数据，分页插件先注册、权限插件后注册。
     *
     * @throws Exception 初始化数据库失败
     */
    @BeforeEach
    void setUp() throws Exception {
        UnpooledDataSource dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table item(id bigint, material_code varchar(100), status varchar(10), create_by varchar(100))");
            statement.execute("insert into item values(1,'A','0','alice'),(2,'B','1','bob'),(3,'C','0','alice'),(4,'D','0','bob')");
            statement.execute("create table sys_user(id bigint, dept_id bigint, status varchar(10))");
            statement.execute("insert into sys_user values(1,10,'0'),(2,10,'1'),(3,20,'1'),(4,20,'0')");
        }
        configuration = new Configuration(new Environment("test", new JdbcTransactionFactory(), dataSource));
        PageInterceptor page = new PageInterceptor();
        Properties properties = new Properties();
        properties.setProperty("helperDialect", "h2");
        page.setProperties(properties);
        configuration.addInterceptor(page);
        configuration.addInterceptor(new DataPermissionSqlInterceptor());
        mapped("items", "select id from item where material_code = ? or material_code <> ? order by id",
                List.of(new ParameterMapping.Builder(configuration, "left", String.class).build(),
                        new ParameterMapping.Builder(configuration, "right", String.class).build()));
        mapped("all", "select id from item order by id", List.of());
        mapped("unmarked", "select id from item order by id", List.of());
        mapped("auxiliary", "select id from sys_user order by id", List.of());
        mapped("users", "select id from sys_user order by id", List.of());
        mapped("helper", "select 1", List.of());
        mapped("nested", "select id from item where id in (select id from item)", List.of());
        mapped("union", "select id from item union all select id from item", List.of());
        mapped("joined", "select a.id from item a left join item b on a.id=b.id", List.of());
        mapped("mixed", "select item.id from item join sys_user on item.id=sys_user.id", List.of());
        configuration.addMapper(QueryMapper.class);
        session = new DefaultSqlSessionFactory(configuration).openSession();
        permissionService = new PermissionService();
        ReflectionTestUtils.setField(permissionService, "baseMapper", session.getMapper(QueryMapper.class));
        ReflectionTestUtils.setField(permissionService, "permissionQueryExecutor", new DataPermissionSqlUtils.QueryExecutor());
        login(List.of(branch(1L, 10L, true, false, List.of(), "0")));
        selectPage(10L);
    }

    /**
     * 清理线程上下文及分页状态。
     */
    @AfterEach
    void tearDown() {
        session.close();
        PageHelper.clearPage();
        SecurityContextHolder.remove();
        DynamicDataSourceContextHolder.clear();
    }

    /**
     * 查询前已选定租户数据源时，权限过滤和分页沿用当前库，不改变路由。
     *
     * @throws Exception 数据库初始化失败
     */
    @Test
    void filtersOnCurrentDataSourceWithoutChangingRoute() throws Exception {
        UnpooledDataSource tenant = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection connection = tenant.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table item(id bigint, material_code varchar(100), status varchar(10), create_by varchar(100))");
            statement.execute("insert into item values(11,'TA','0','alice'),(12,'TB','1','bob'),(13,'TC','0','alice')");
        }
        DynamicRoutingDataSource routing = new DynamicRoutingDataSource(List.of());
        routing.setPrimary("primary");
        routing.setStrict(true);
        routing.addDataSource("primary", configuration.getEnvironment().getDataSource());
        routing.addDataSource("tenant:7", tenant);
        session.close();
        configuration.setEnvironment(new Environment("tenant-test", new JdbcTransactionFactory(), routing));
        SqlSessionFactory factory = new DefaultSqlSessionFactory(configuration);
        session = factory.openSession();
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        session.close();

        DynamicDataSourceContextHolder.push("tenant:7");
        session = factory.openSession();
        assertEquals(List.of(11L, 13L), selectList("all"));
        PageHelper.startPage(1, 1);
        List<Long> rows = selectList("all");
        assertEquals(List.of(11L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
        assertEquals("tenant:7", DynamicDataSourceContextHolder.peek());
        session.close();

        DynamicDataSourceContextHolder.poll();
        session = factory.openSession();
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
    }

    /**
     * COUNT 与行数据均被过滤，原有 OR 条件及绑定参数保持语义。
     */
    @Test
    void filtersBeforePageHelperCountAndRows() {
        PageHelper.startPage(1, 2);
        List<Long> rows = selectList("items", Map.of("left", "B", "right", "NONE"));
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(3L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 普通查询不启用权限过滤。
     */
    @Test
    void leavesUnmarkedQueriesUnchanged() {
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("unmarked"));
    }

    /**
     * 未配置权限时，受保护查询也保持原查询，不要求页面字段或表映射。
     */
    @Test
    void leavesProtectedQueriesUnfilteredWithoutConfiguredRules() {
        login(List.of());
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, null);
        PageHelper.startPage(1, 2);

        List<Long> rows = selectList("all");

        assertEquals(List.of(1L, 2L), rows);
        assertEquals(4L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 无过滤的全部范围不解析或改写 SQL，保留原始嵌套查询能力。
     */
    @Test
    void leavesUnrestrictedQueriesUnchanged() {
        login(List.of(branch(1L, null, true, false, List.of(), null)));

        assertEquals(List.of(1L, 2L, 3L, 4L), selectList("nested"));
    }

    /**
     * 全部部门范围只配置其他页面条件时，当前页面不解析或改写原始复杂查询。
     */
    @Test
    void skipsParsingWhenOnlyOtherPagesHaveConditions() {
        DataScopePermissionBranch rule = branch(1L, 20L, true, false, List.of(), "1");
        login(List.of(rule));
        assertEquals(List.of(1L, 2L, 3L, 4L), selectList("nested"));
        assertEquals(1, rule.getPageConditions().size());
        assertFalse(rule.getPageConditions().containsKey(10L));
        selectPage(20L);
        assertEquals(List.of(2L, 3L), selectList("users"));
        assertThrows(RuntimeException.class, () -> selectList("nested"));
    }

    /**
     * 其他页面条件不替代当前页面的部门范围，重复查询不复制或修改快照分支。
     */
    @Test
    void keepsDepartmentScopeWithoutCurrentPageConditions() {
        DataScopePermissionBranch rule = branch(1L, 10L, false, false, List.of(10L), "0");
        login(List.of(rule));
        List<DataPermissionConditionSnapshot> original = rule.getConditions(10L);
        selectPage(20L);
        assertEquals(List.of(1L, 2L), selectList("users"));
        selectPage(10L);
        assertEquals(List.of(1L), selectList("users"));
        LoginUser user = SecurityContextHolder.get(SecurityConstants.LOGIN_USER, LoginUser.class);
        assertSame(rule, user.getDataPermission().getBranches().get(0));
        assertSame(original, rule.getConditions(10L));
        assertFalse(rule.getPageConditions().containsKey(20L));
    }

    /**
     * 页面索引快照经过公共 Jackson 配置序列化后，长整型页面键和权限过滤保持一致。
     */
    @Test
    void preservesPageIndexAfterSnapshotSerialization() {
        new ApplicationContextRunner().withConfiguration(AutoConfigurations.of(JacksonAutoConfiguration.class,
                        org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration.class))
                .run(context -> {
                    JsonMapper mapper = context.getBean(JsonMapper.class);
                    LoginUser user = SecurityContextHolder.get(SecurityConstants.LOGIN_USER, LoginUser.class);
                    String json = mapper.writeValueAsString(user.getDataPermission());
                    DataScopePermission restored = mapper.readValue(json, DataScopePermission.class);
                    assertEquals(DataScopePermission.CURRENT_FORMAT_VERSION, restored.getFormatVersion());
                    assertTrue(restored.getBranches().get(0).getPageConditions().containsKey(10L));
                    assertFalse(json.contains("\"conditions\""));
                    assertFalse(json.contains("\"pageId\""));
                    assertFalse(json.contains("\"columnId\""));
                    RedisSerializer<Object> serializer = RedisSerializer.json();
                    DataScopePermission cached = (DataScopePermission) serializer.deserialize(serializer.serialize(restored));
                    assertNotNull(cached);
                    assertTrue(cached.getBranches().get(0).getPageConditions().containsKey(10L));
                    DataPermissionConditionSnapshot condition = cached.getBranches().get(0).getConditions(10L).get(0);
                    assertEquals("status", condition.getFieldCode());
                    assertEquals("EQ", condition.getOperator());
                    assertEquals("FIXED", condition.getValueType());
                    assertEquals("ENUM", condition.getDataType());
                    assertEquals(List.of("0"), condition.getValues());
                    user.setDataPermission(cached);
                    assertEquals(List.of(1L, 3L, 4L), selectList("all"));
                });
    }

    /**
     * 已校验主查询的缓存不能让其他会话绕过插件或查询存在性校验。
     */
    @Test
    void isolatesValidatedStatementsAcrossConfigurations() {
        DataPermissionSqlUtils.QueryExecutor executor = new DataPermissionSqlUtils.QueryExecutor();
        assertEquals(List.of(1L, 3L, 4L), executor.execute(configuration, QueryMapper.class, "all", null, null,
                Map.of(), () -> session.selectList("all")));
        Configuration missingPlugin = new Configuration();
        missingPlugin.addMappedStatement(configuration.getMappedStatement(QueryMapper.class.getName() + ".all"));
        assertThrows(RuntimeException.class, () -> executor.execute(missingPlugin, QueryMapper.class, "all", null, null,
                Map.of(), () -> fail("缺少权限插件不能执行查询")));
        Configuration missingStatement = new Configuration();
        missingStatement.addInterceptor(new DataPermissionSqlInterceptor());
        assertThrows(RuntimeException.class, () -> executor.execute(missingStatement, QueryMapper.class, "all", null, null,
                Map.of(), () -> fail("缺少目标主查询不能执行回调")));
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 异常规则只在受保护查询拒绝访问，不影响其他查询，且不能按未配置规则放行。
     */
    @Test
    void rejectsInvalidConfigurationOnlyForProtectedQueries() {
        LoginUser user = SecurityContextHolder.get(SecurityConstants.LOGIN_USER, LoginUser.class);
        user.getDataPermission().setBranches(List.of());
        user.getDataPermission().setConfigurationError("自定义数据权限未配置部门，请重新配置规则");
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("unmarked"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> selectList("all"));

        assertTrue(exception.getMessage().contains("自定义数据权限未配置部门"));
    }

    /**
     * 非分页查询同样过滤，并且会话缓存不能混淆两个用户的条件。
     */
    @Test
    void filtersNonPagedQueriesAndSeparatesCacheKeys() {
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertEquals(List.of(2L), selectList("all"));
    }

    /**
     * 同角色多条主规则独立取并集，不能被该角色的其他页面规则覆盖。
     */
    @Test
    void combinesIndependentRulesEvenWithinTheSameRole() {
        DataScopePermissionBranch fallback = branch(1L, null, true, false, List.of(), null);
        DataScopePermissionBranch specific = branch(1L, 10L, true, false, List.of(), "1");
        login(List.of(specific));
        assertEquals(List.of(2L), selectList("all"));
        login(List.of(fallback, specific));
        assertEquals(List.of(1L, 2L, 3L, 4L), selectList("all"));
        login(List.of(fallback, specific, branch(2L, null, true, false, List.of(), null)));
        assertEquals(List.of(1L, 2L, 3L, 4L), selectList("all"));
    }

    /**
     * 部门与字段必须在同一授权分支内组合，不能交叉扩权。
     */
    @Test
    void combinesDepartmentAndFieldWithinEachBranch() {
        selectPage(20L);
        login(List.of(branch(1L, 20L, false, false, List.of(10L), "0"),
                branch(2L, 20L, false, false, List.of(20L), "1")));
        assertEquals(List.of(1L, 3L), selectList("users"));
    }

    /**
     * 不同主查询按各自业务入口执行权限过滤，不限制查询表数量。
     */
    @Test
    void resolvesRulesFromCurrentPageContext() {
        DataScopePermissionBranch rule = branch(1L, 10L, true, false, List.of(), "0");
        rule.getPageConditions().putAll(branch(1L, 20L, true, false, List.of(), "1").getPageConditions());
        login(List.of(rule));

        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        selectPage(20L);
        assertEquals(List.of(2L, 3L), selectList("users"));
    }

    /**
     * 未标注的辅助表查询保持原样，多次标注的主查询均独立过滤。
     */
    @Test
    void filtersOnlyExplicitMainQueriesIncludingRepeatedCalls() {
        assertEquals(List.of(1L), session.selectList("helper"));
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("auxiliary"));
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        assertEquals(List.of(1L, 4L), selectList("users"));
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
    }

    /**
     * 存在过滤规则时，不支持的查询以及缺少投影映射的联表查询均拒绝执行。
     */
    @Test
    void rejectsUnsupportedSqlWithConfiguredFilters() {
        assertThrows(RuntimeException.class, () -> selectList("nested"));
        assertThrows(RuntimeException.class, () -> selectList("union"));
        assertThrows(RuntimeException.class, () -> selectList("joined"));
        assertThrows(RuntimeException.class, () -> selectList("mixed"));
    }

    /**
     * 登录用户与快照用户不一致时拒绝查询，避免复用其他账号的授权。
     */
    @Test
    void rejectsSnapshotForAnotherUser() {
        LoginUser user = new LoginUser();
        user.setUserid(99L);
        user.setUsername("alice");
        DataScopePermission snapshot = new DataScopePermission();
        snapshot.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        snapshot.setUserId(100L);
        snapshot.setBranches(List.of(branch(1L, 10L, true, false, List.of(), "0")));
        user.setDataPermission(snapshot);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
        assertThrows(RuntimeException.class, () -> selectList("all"));
    }

    /**
     * 条件值只作为参数，不能通过 SQL 字符串改变授权表达式。
     */
    @Test
    void bindsMaliciousValuesAndSupportsSelf() {
        login(List.of(branch(1L, 10L, true, false, List.of(), "0' OR 1=1 --")));
        assertTrue(selectList("all").isEmpty());
        login(List.of(branch(1L, 10L, false, true, List.of(), null)));
        assertEquals(List.of(1L, 3L), selectList("all"));
    }

    /**
     * 登录信息缺失时只有受控主查询失败，普通辅助查询不依赖权限上下文。
     */
    @Test
    void requiresIdentityOnlyForExplicitPermissionQueries() {
        SecurityContextHolder.remove();
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("auxiliary"));
        assertThrows(RuntimeException.class, () -> selectList("all"));
    }

    /**
     * 旧页面拆分快照不能按完整主规则解释，避免跨页面默认分支扩大授权。
     */
    @Test
    void rejectsLegacyPageSplitSnapshot() {
        LoginUser user = SecurityContextHolder.get(SecurityConstants.LOGIN_USER, LoginUser.class);
        user.getDataPermission().setFormatVersion(null);
        assertThrows(RuntimeException.class, () -> selectList("all"));
        user.getDataPermission().setFormatVersion(2);
        assertThrows(RuntimeException.class, () -> selectList("all"));
        user.getDataPermission().setFormatVersion(3);
        assertThrows(RuntimeException.class, () -> selectList("all"));
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("auxiliary"));
    }

    /**
     * 外部运算符编码转换后仍正确执行数值、集合、区间和空值过滤。
     */
    @Test
    void preservesOperatorCodesAndQueryResults() {
        selectPage(20L);
        Map<String, List<Long>> expected = Map.ofEntries(
                Map.entry("EQ", List.of(1L, 2L)),
                Map.entry("NE", List.of(3L, 4L)),
                Map.entry("GT", List.of(3L, 4L)),
                Map.entry("GE", List.of(1L, 2L, 3L, 4L)),
                Map.entry("LT", List.of()),
                Map.entry("LE", List.of(1L, 2L)),
                Map.entry("IN", List.of(1L, 2L)),
                Map.entry("NOT_IN", List.of(3L, 4L)),
                Map.entry("BETWEEN", List.of(1L, 2L)),
                Map.entry("IS_NULL", List.of()),
                Map.entry("IS_NOT_NULL", List.of(1L, 2L, 3L, 4L)));
        for (var entry : expected.entrySet()) {
            DataScopePermissionBranch branch = branch(1L, 20L, true, false, List.of(), "0");
            DataPermissionConditionSnapshot condition = firstCondition(branch);
            condition.setFieldCode("deptId");
            condition.setDataType("NUMBER");
            condition.setOperator(entry.getKey());
            condition.setValues(switch (entry.getKey()) {
                case "IN", "NOT_IN", "BETWEEN" -> List.of("10", "15");
                case "IS_NULL", "IS_NOT_NULL" -> List.of();
                default -> List.of("10");
            });
            login(List.of(branch));
            assertEquals(entry.getValue(), selectList("users"), entry.getKey());
        }
    }

    /**
     * 模糊匹配在转换枚举后仍通过参数绑定执行。
     */
    @Test
    void preservesLikeMatching() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        DataPermissionConditionSnapshot condition = firstCondition(branch);
        condition.setFieldCode("materialCode");
        condition.setDataType("STRING");
        condition.setOperator("LIKE");
        condition.setValues(List.of("A%"));
        login(List.of(branch));
        assertEquals(List.of(1L), selectList("all"));
    }

    /**
     * 空编码或未知编码不得绕过权限过滤执行原始查询。
     */
    @Test
    void rejectsInvalidOperatorCodes() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        DataPermissionConditionSnapshot condition = firstCondition(branch);
        login(List.of(branch));
        condition.setOperator(null);
        assertThrows(RuntimeException.class, () -> selectList("all"));
        condition.setOperator("");
        assertThrows(RuntimeException.class, () -> selectList("all"));
        condition.setOperator("EQ OR 1=1");
        assertThrows(RuntimeException.class, () -> selectList("all"));
    }

    /**
     * 同一张表在不同页面上的条件独立缓存和分页，不交叉合并。
     */
    @Test
    void isolatesConditionsForDifferentPagesOnTheSameTable() {
        DataScopePermissionBranch rule = branch(1L, 10L, true, false, List.of(), "0");
        rule.getPageConditions().putAll(branch(1L, 30L, true, false, List.of(), "1").getPageConditions());
        login(List.of(rule));
        PageHelper.startPage(1, 2);
        List<Long> first = selectList("all");
        assertEquals(List.of(1L, 3L), first);
        assertEquals(3L, new PageInfo<>(first).getTotal());

        selectPage(30L);
        PageHelper.startPage(1, 2);
        List<Long> second = selectList("all");
        assertEquals(List.of(2L), second);
        assertEquals(1L, new PageInfo<>(second).getTotal());
    }

    /**
     * 当前页面没有字段条件时，仍使用同一主规则的部门范围。
     */
    @Test
    void keepsDepartmentScopeWhenCurrentPageHasNoConditions() {
        login(List.of(branch(1L, 10L, false, false, List.of(10L), "1")));
        assertEquals(List.of(2L), selectList("users"));
        selectPage(30L);
        assertEquals(List.of(1L, 2L), selectList("users"));
    }

    /**
     * 全部范围只取消部门限制，当前页面字段条件仍生效。
     */
    @Test
    void allScopeSupportsFieldOnlyFiltering() {
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertEquals(List.of(2L), selectList("all"));
        selectPage(30L);
        assertEquals(List.of(1L, 2L, 3L, 4L), selectList("all"));
    }

    /**
     * 省略或伪造页面上下文不能回退默认范围扩大查询结果。
     */
    @Test
    void rejectsMissingOrUnauthorizedPageContext() {
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "");
        assertThrows(RuntimeException.class, () -> selectList("all"));
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:999:10");
        assertThrows(RuntimeException.class, () -> selectList("all"));
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:999");
        assertThrows(RuntimeException.class, () -> selectList("all"));
        selectPage(10L);
        assertEquals(List.of(2L), selectList("all"));
    }

    /**
     * 字段必须属于当前 SQL 的实际实体，不能拼接未知字段或 SQL 表达式。
     */
    @Test
    void rejectsFieldsMissingFromActualTableMapping() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        DataPermissionConditionSnapshot condition = firstCondition(branch);
        login(List.of(branch));
        condition.setFieldCode("missingStatus");
        assertThrows(RuntimeException.class, () -> selectList("all"));
        condition.setFieldCode("status) OR 1=1 --");
        assertThrows(RuntimeException.class, () -> selectList("all"));
        condition.setFieldCode("status");
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
    }

    /**
     * 联表和自关联均按实际输出列过滤，分页总数与结果一致。
     */
    @Test
    void filtersJoinedTablesAndSelfJoinsBeforePagination() {
        mapped("joinOutput", "select a.id, b.status from item a left join item b on a.id=b.id order by a.id", List.of());
        mapped("wildcard", "select a.* from item a join sys_user u on a.id=u.id order by a.id", List.of());
        PageHelper.startPage(1, 2);
        List<Long> rows = selectList("joinOutput");
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(3L, new PageInfo<>(rows).getTotal());
        assertEquals(List.of(1L, 3L, 4L), selectList("wildcard"));
    }

    /**
     * 结果映射可以将业务属性指向关联列，部门仍限制主表并保持角色分支配对。
     */
    @Test
    void resolvesResultMapFieldsWithoutCrossRoleEscalation() {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, QueryMapper.class.getName() + "." + "resultMapJoin",
                new StaticSqlSource(configuration, "select u.id as id, i.status as item_state "
                        + "from sys_user u join item i on u.id=i.id order by u.id"),
                SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "joinResult", Map.class, List.of(
                        new ResultMapping.Builder(configuration, "id", "id", Long.class).build(),
                        new ResultMapping.Builder(configuration, "status", "item_state", String.class).build())).build()))
                .build());
        login(List.of(branch(1L, 10L, false, false, List.of(10L), "0"),
                branch(2L, 10L, false, false, List.of(20L), "1")));
        List<Map<String, Object>> rows = selectList("resultMapJoin");
        assertEquals(1, rows.size());
        assertEquals(1L, rows.get(0).get("id"));
        assertEquals("0", rows.get(0).get("status"));
    }

    /**
     * 关联字段空值按结果行过滤，不把权限条件移动到 JOIN ON 中。
     */
    @Test
    void preservesLeftJoinNullSemantics() {
        mapped("leftNull", "select u.id, i.status from sys_user u left join item i "
                + "on u.id=i.id+1 order by u.id", List.of());
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        firstCondition(branch).setOperator("IS_NULL");
        firstCondition(branch).setValues(List.of());
        login(List.of(branch));
        assertEquals(List.of(1L), selectList("leftNull"));
    }

    /**
     * 计算投影中的原始参数被重复用于过滤时，绑定顺序和分页保持正确。
     */
    @Test
    void filtersComputedProjectionAndReordersRepeatedParameters() {
        mapped("computed", "select i.id, case when i.status=? then 'visible' else 'hidden' end as permissionStatus "
                        + "from item i where i.material_code<>? order by i.id",
                List.of(new ParameterMapping.Builder(configuration, "status", String.class).build(),
                        new ParameterMapping.Builder(configuration, "excluded", String.class).build()));
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "visible");
        firstCondition(branch).setFieldCode("permissionStatus");
        firstCondition(branch).setDataType("STRING");
        login(List.of(branch));
        PageHelper.startPage(1, 2);
        List<Long> rows = selectList("computed", Map.of("status", "0", "excluded", "D"));
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 重名投影、未限定来源的列和窗口结果必须明确映射或由业务处理。
     */
    @Test
    void rejectsAmbiguousProjectionAndWindowResults() {
        mapped("duplicate", "select i.id, i.status, u.status from item i join sys_user u on i.id=u.id", List.of());
        mapped("unqualified", "select i.id, status from item i join sys_user u on i.id=u.id", List.of());
        mapped("window", "select id, row_number() over(order by id) as rowNumber from item", List.of());
        assertThrows(RuntimeException.class, () -> selectList("duplicate"));
        assertThrows(RuntimeException.class, () -> selectList("unqualified"));
        assertThrows(RuntimeException.class, () -> selectList("window"));
    }

    /**
     * 聚合前限制部门，聚合后过滤输出值，同时保留原 HAVING 和分页总数。
     */
    @Test
    void filtersAggregateResultsAfterSharedDepartmentScope() {
        mapped("aggregate", "select u.dept_id, count(*) as total from sys_user u group by u.dept_id "
                        + "having count(*)>? order by u.dept_id",
                List.of(new ParameterMapping.Builder(configuration, "minimum", Integer.class).build()));
        DataScopePermissionBranch branch = branch(1L, 10L, false, false, List.of(10L), "2");
        firstCondition(branch).setFieldCode("total");
        firstCondition(branch).setDataType("NUMBER");
        login(List.of(branch));
        PageHelper.startPage(1, 1);
        List<Long> rows = selectList("aggregate", Map.of("minimum", 0));
        assertEquals(List.of(10L), rows);
        assertEquals(1L, new PageInfo<>(rows).getTotal());
        DataScopePermissionBranch other = branch(2L, 10L, false, false, List.of(20L), "2");
        firstCondition(other).setFieldCode("total");
        firstCondition(other).setDataType("NUMBER");
        login(List.of(branch, other));
        assertThrows(RuntimeException.class, () -> selectList("aggregate", Map.of("minimum", 0)));
    }

    /**
     * 业务工具支持派生表的显式字段映射，只去重当前查询，后续 SQL 仍然过滤。
     */
    @Test
    void manualSqlToolIsQueryLocalAndStillFiltersPageHelperCount() {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, QueryMapper.class.getName() + "." + "manual", parameter -> {
            BoundSql source = new BoundSql(configuration, "select q.id from "
                    + "(select id,status,create_by from item) q order by q.id", List.of(), parameter);
            return DataPermissionSqlUtils.rewrite(configuration, source, ItemRow.class, "q",
                    Map.of("status", "q.status"));
        }, SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "manualResult", Long.class, List.of()).build()))
                .build());
        PageHelper.startPage(1, 2);
        List<Long> rows = selectList("manual");
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(3L, new PageInfo<>(rows).getTotal());
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertEquals(List.of(2L), selectList("all"));
    }

    /**
     * 二次组装字段通过当前主查询的可信关联表达式过滤，部门和字段均在分页前生效。
     */
    @Test
    void mapsAssembledFieldsBackToMainQueryBeforePagination() {
        mapped("assembled", "select u.id from sys_user u order by u.id", List.of());
        DataScopePermissionBranch rule = branch(1L, 10L, false, false, List.of(10L), "0");
        firstCondition(rule).setFieldCode("derivedStatus");
        login(List.of(rule));
        Map<String, String> expressions = Map.of("derivedStatus",
                "(select i.status from item i where i.id = u.id)");
        PageHelper.startPage(1, 1);
        List<Long> rows = permissionService.selectMapped("assembled", UserRow.class, "u", expressions);
        assertEquals(List.of(1L), rows);
        assertEquals(1L, new PageInfo<>(rows).getTotal());
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("auxiliary"));
        assertEquals(List.of(1L, 2L), permissionService.selectMapped("assembled", UserRow.class, "u",
                Map.of("derivedStatus", "'0'")));
        assertEquals(List.of(1L), permissionService.selectMapped("assembled", UserRow.class, "u", expressions));
    }

    /**
     * 显式映射缺少当前规则字段时拒绝查询，不执行原始 SQL。
     */
    @Test
    void rejectsIncompleteAssembledFieldMapping() {
        mapped("assembled", "select u.id from sys_user u order by u.id", List.of());
        DataScopePermissionBranch rule = branch(1L, 10L, true, false, List.of(), "0");
        firstCondition(rule).setFieldCode("derivedStatus");
        login(List.of(rule));
        assertThrows(RuntimeException.class, () -> permissionService.selectMapped("assembled",
                UserRow.class, "u", Map.of("otherField", "u.status")));
    }

    /**
     * 继承的普通 Mapper 方法可以按指定查询标识显式启用权限。
     */
    @Test
    void filtersInheritedMapperStatementOnlyWhenExplicitlyRequested() {
        mapped("inherited", "select id from item order by id", List.of());
        assertEquals(List.of(1L, 3L, 4L), selectList("inherited"));
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("inherited"));
    }

    /**
     * 同一 Mapper 查询按本次业务调用决定是否过滤，普通调用的缓存不会覆盖权限查询。
     */
    @Test
    void sameMapperSupportsProtectedAndOrdinaryCalls() {
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("all"));
        assertEquals(List.of(1L, 3L, 4L), selectList("all"));
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("all"));
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 自动配置提供执行器，并注入公共基础类继承字段，无需业务重复声明权限 Bean。
     */
    @Test
    void autoConfigurationInjectsExecutorIntoBaseService() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(DataPermissionAutoConfiguration.class);
            context.registerBean(Validator.class, () -> Mockito.mock(Validator.class));
            context.registerBean("testMapper", QueryMapper.class, () -> Mockito.mock(QueryMapper.class));
            context.registerBean(PermissionService.class, PermissionService::new);
            context.refresh();
            assertEquals(List.of(1L, 3L, 4L), context.getBean(PermissionService.class)
                    .queryWithDataPermission(QueryMapper.class, "all", () -> session.selectList("all")));
        }
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 精确查询作用域不改写辅助 SQL，内层查询结束后恢复外层主查询。
     */
    @Test
    void restoresOuterQueryAfterNestedPermissionCalls() {
        List<Long> result = permissionService.queryWithDataPermission(QueryMapper.class, "all", () -> {
            assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("users"));
            assertEquals(List.of(1L, 4L), selectList("users"));
            assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("users"));
            assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
            return session.selectList("all");
        });
        assertEquals(List.of(1L, 3L, 4L), result);
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 异常不会泄漏查询作用域，主查询失败后普通调用仍保持原行为。
     */
    @Test
    void clearsScopeAfterFailureAndRestoresNestedFailure() {
        assertThrows(IllegalStateException.class, () -> permissionService.queryWithDataPermission(
                QueryMapper.class, "all", () -> {
                    selectList("users");
                    throw new IllegalStateException("业务查询失败");
                }));
        assertNull(DataPermissionContext.currentQuery());
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("all"));
        permissionService.queryWithDataPermission(QueryMapper.class, "all", () -> {
            assertThrows(RuntimeException.class, () -> permissionService.queryWithDataPermission(
                    QueryMapper.class, "users", () -> {
                        throw new IllegalStateException("内层失败");
                    }));
            return session.selectList("all");
        });
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 未注册执行器或插件时拒绝受控回调，不能静默执行原 SQL。
     */
    @Test
    void rejectsMissingPermissionInfrastructureBeforeQuery() {
        ReflectionTestUtils.setField(permissionService, "permissionQueryExecutor", null);
        PageHelper.startPage(1, 2);
        assertThrows(RuntimeException.class, () -> selectList("all"));
        assertNull(PageHelper.getLocalPage());
        assertThrows(RuntimeException.class, () -> new DataPermissionSqlUtils.QueryExecutor().execute(
                new Configuration(), QueryMapper.class, "all", null, null, Map.of(),
                () -> fail("不能执行未保护回调")));
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 错误目标或回调未执行主查询时拒绝返回数据，并清理分页状态。
     */
    @Test
    void rejectsWrongQueryTargetAndCleansPagination() {
        PageHelper.startPage(1, 2);
        assertThrows(RuntimeException.class, () -> selectList("missing"));
        assertNull(PageHelper.getLocalPage());
        assertThrows(RuntimeException.class, () -> permissionService.queryWithDataPermission(
                QueryMapper.class, "all", () -> session.selectList("users")));
        assertNull(DataPermissionContext.currentQuery());
    }

    /**
     * 显式映射只覆盖所提供字段，其余字段继续使用查询投影自动识别。
     */
    @Test
    void combinesExplicitMappingsWithAutomaticFields() {
        assertEquals(List.of(1L, 3L, 4L), permissionService.selectMapped("all", ItemRow.class, "item",
                Map.of("otherField", "item.material_code")));
        assertEquals(List.of(2L), permissionService.selectMapped("all", ItemRow.class, "item",
                Map.of("status", "case when item.status='1' then '0' else '1' end")));
    }

    /**
     * 业务工具生成的查询不能跨用户或页面复用。
     */
    @Test
    void rejectsReusingManualSqlAcrossAuthorizationContexts() {
        BoundSql source = new BoundSql(configuration, "select i.id from item i", List.of(), null);
        BoundSql filtered = DataPermissionSqlUtils.rewrite(configuration, source, ItemRow.class, "i",
                Map.of("status", "i.status"));
        assertSame(filtered, DataPermissionSqlUtils.rewrite(configuration, filtered, ItemRow.class, "i",
                Map.of("status", "i.status")));
        selectPage(30L);
        assertThrows(RuntimeException.class, () -> DataPermissionSqlUtils.rewrite(configuration, filtered, ItemRow.class, "i",
                Map.of("status", "i.status")));
        selectPage(10L);
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertThrows(RuntimeException.class, () -> DataPermissionSqlUtils.rewrite(configuration, filtered, ItemRow.class, "i",
                Map.of("status", "i.status")));
    }

    /**
     * 联表去重后分页仍以权限过滤后的结果计算总数。
     */
    @Test
    void filtersDistinctJoinResultsBeforeCount() {
        mapped("distinctJoin", "select distinct u.dept_id, i.status from sys_user u "
                + "join item i on u.id=i.id order by u.dept_id", List.of());
        PageHelper.startPage(1, 1);
        List<Long> rows = selectList("distinctJoin");
        assertEquals(List.of(10L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 不投影的主表部门字段仍用于范围控制，关联表同名字段不参与替换。
     */
    @Test
    void filtersMainDepartmentWhileReturningJoinedDepartment() {
        mapped("joinedDepartment", "select u.id, other.dept_id as relatedDept from sys_user u "
                + "join sys_user other on other.id=1 order by u.id", List.of());
        DataScopePermissionBranch branch = branch(1L, 10L, false, false, List.of(20L), "10");
        firstCondition(branch).setFieldCode("relatedDept");
        firstCondition(branch).setDataType("NUMBER");
        login(List.of(branch));
        assertEquals(List.of(3L, 4L), selectList("joinedDepartment"));
    }

    /**
     * 聚合字段允许按相同部门范围的多个角色合并，非分组字段明确拒绝。
     */
    @Test
    void validatesGroupedFieldsAndAcceptsEqualScopes() {
        mapped("sameScopeAggregate", "select u.dept_id, count(*) as total from sys_user u "
                + "group by u.dept_id order by u.dept_id", List.of());
        DataScopePermissionBranch first = branch(1L, 10L, false, false, List.of(10L), "1");
        DataScopePermissionBranch second = branch(2L, 10L, false, false, List.of(10L), "2");
        for (DataScopePermissionBranch branch : List.of(first, second)) {
            firstCondition(branch).setFieldCode("total");
            firstCondition(branch).setDataType("NUMBER");
        }
        login(List.of(first, second));
        assertEquals(List.of(10L), selectList("sameScopeAggregate"));
        mapped("invalidGroup", "select u.dept_id, u.status, count(*) as total from sys_user u group by u.dept_id", List.of());
        firstCondition(first).setFieldCode("status");
        firstCondition(first).setDataType("STRING");
        login(List.of(first));
        assertThrows(RuntimeException.class, () -> selectList("invalidGroup"));
    }

    /**
     * 窗口结果可由业务外层查询显式暴露，并在分页前使用同一权限生成器过滤。
     */
    @Test
    void manualToolFiltersWindowResultsInOuterQuery() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "2");
        firstCondition(branch).setFieldCode("rowNumber");
        firstCondition(branch).setDataType("NUMBER");
        firstCondition(branch).setOperator("LE");
        login(List.of(branch));
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, QueryMapper.class.getName() + "." + "manualWindow", parameter -> {
            BoundSql source = new BoundSql(configuration, "select q.id from "
                    + "(select id, row_number() over(order by id) as row_number from item) q order by q.id",
                    List.of(), parameter);
            return DataPermissionSqlUtils.rewrite(configuration, source, ItemRow.class, "q",
                    Map.of("rowNumber", "q.row_number"));
        }, SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "windowResult", Long.class, List.of()).build()))
                .build());
        PageHelper.startPage(1, 1);
        List<Long> rows = selectList("manualWindow");
        assertEquals(List.of(1L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 复制动态 SQL 额外参数，避免 foreach 生成的绑定值在改写后丢失。
     */
    @Test
    void preservesAdditionalParametersFromDynamicSql() {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, QueryMapper.class.getName() + "." + "additional", parameter -> {
            BoundSql source = new BoundSql(configuration, "select id from item where id in (?,?) order by id",
                    List.of(new ParameterMapping.Builder(configuration, "__frch_id_0", Long.class).build(),
                            new ParameterMapping.Builder(configuration, "__frch_id_1", Long.class).build()), parameter);
            source.setAdditionalParameter("__frch_id_0", 1L);
            source.setAdditionalParameter("__frch_id_1", 2L);
            return source;
        }, SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "additionalResult", Long.class, List.of()).build()))
                .build());
        assertEquals(List.of(1L), selectList("additional"));
    }

    /**
     * 注册简单测试查询。
     *
     * @param id         查询标识
     * @param sql        查询 SQL
     * @param parameters 原始参数
     */
    private void mapped(String id, String sql, List<ParameterMapping> parameters) {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, QueryMapper.class.getName() + "." + id,
                new StaticSqlSource(configuration, sql, parameters), SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, id + "Result", Long.class, List.of()).build()))
                .build());
    }

    /**
     * 通过业务基础方法执行无参数受控查询。
     *
     * @param id  主查询方法名
     * @param <R> 行结果类型
     * @return 查询结果
     */
    private <R> List<R> selectList(String id) {
        return selectList(id, null);
    }

    /**
     * 通过业务基础方法执行带参数受控查询。
     *
     * @param id        主查询方法名
     * @param parameter 查询参数
     * @param <R>       行结果类型
     * @return 查询结果
     */
    private <R> List<R> selectList(String id, Object parameter) {
        return permissionService.queryWithDataPermission(id,
                () -> session.selectList(id, parameter));
    }

    /**
     * 创建结构化分支。
     *
     * @param roleId      角色
     * @param pageId      页面标识
     * @param all         全部范围
     * @param self        本人范围
     * @param departments 部门集合
     * @param status      状态条件
     * @return 授权分支
     */
    private DataScopePermissionBranch branch(Long roleId, Long pageId, boolean all,
                                             boolean self, List<Long> departments, String status) {
        DataScopePermissionBranch branch = new DataScopePermissionBranch();
        branch.setRoleId(roleId);
        branch.setAllData(all);
        branch.setSelfData(self);
        branch.getDeptIds().addAll(departments);
        if (status != null) {
            DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
            condition.setFieldCode("status");
            condition.setDataType("ENUM");
            condition.setOperator("EQ");
            condition.setValueType("FIXED");
            condition.setValues(List.of(status));
            branch.getPageConditions().put(pageId, List.of(condition));
        }
        return branch;
    }

    /**
     * 取得测试分支的首条条件，便于针对不同页面构造字段映射场景。
     *
     * @param branch 测试授权分支
     * @return 第一条页面字段条件
     */
    private DataPermissionConditionSnapshot firstCondition(DataScopePermissionBranch branch) {
        return branch.getPageConditions().values().iterator().next().get(0);
    }

    /**
     * 为当前测试线程恢复可信登录快照。
     *
     * @param branches 授权分支
     */
    private void login(List<DataScopePermissionBranch> branches) {
        LoginUser user = new LoginUser();
        user.setUserid(99L);
        user.setUsername("alice");
        DataScopePermission snapshot = new DataScopePermission();
        snapshot.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        snapshot.setUserId(99L);
        snapshot.setBranches(branches);
        user.setDataPermission(snapshot);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
    }

    /**
     * 设置请求页面，同时提供已登录用户的完整页面授权。
     *
     * @param pageId 当前请求页面
     */
    private void selectPage(Long pageId) {
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:" + pageId);
        SecurityContextHolder.set(SecurityConstants.COLUMN_PERMISSION_SCOPES,
                Map.of("100:200:10", List.of("status"), "100:200:20", List.of("status"),
                        "100:200:30", List.of("status")));
    }

    /**
     * 普通主查询声明，与测试映射使用相同命名空间，不携带权限注解。
     *
     * @author hk
     * @date 2026-10-15 15:00:00
     */
    interface QueryMapper extends ParentQueryMapper, BatchMapper<ItemRow> {

        /**
         * 查询包含二次组装字段条件的主数据。
         */
        void assembled();

        /**
         * 执行 items 场景的受控主查询。
         */
        void items();

        /**
         * 执行 all 场景的受控主查询。
         */
        void all();

        /**
         * 执行 users 场景的受控主查询。
         */
        void users();

        /**
         * 执行 nested 场景的受控主查询。
         */
        void nested();

        /**
         * 执行 union 场景的受控主查询。
         */
        void union();

        /**
         * 执行 joined 场景的受控主查询。
         */
        void joined();

        /**
         * 执行 mixed 场景的受控主查询。
         */
        void mixed();

        /**
         * 执行 joinOutput 场景的受控主查询。
         */
        void joinOutput();

        /**
         * 执行 wildcard 场景的受控主查询。
         */
        void wildcard();

        /**
         * 执行 leftNull 场景的受控主查询。
         */
        void leftNull();

        /**
         * 执行 computed 场景的受控主查询。
         */
        void computed();

        /**
         * 执行 duplicate 场景的受控主查询。
         */
        void duplicate();

        /**
         * 执行 unqualified 场景的受控主查询。
         */
        void unqualified();

        /**
         * 执行 window 场景的受控主查询。
         */
        void window();

        /**
         * 执行 aggregate 场景的受控主查询。
         */
        void aggregate();

        /**
         * 执行 distinctJoin 场景的受控主查询。
         */
        void distinctJoin();

        /**
         * 执行 joinedDepartment 场景的受控主查询。
         */
        void joinedDepartment();

        /**
         * 执行 sameScopeAggregate 场景的受控主查询。
         */
        void sameScopeAggregate();

        /**
         * 执行 invalidGroup 场景的受控主查询。
         */
        void invalidGroup();

        /**
         * 执行 resultMapJoin 场景的受控主查询。
         */
        void resultMapJoin();

        /**
         * 执行 manual 场景的受控主查询。
         */
        void manual();

        /**
         * 执行 manualWindow 场景的受控主查询。
         */
        void manualWindow();

        /**
         * 执行 additional 场景的受控主查询。
         */
        void additional();
    }

    /**
     * 提供可继承的受控主查询声明。
     *
     * @author hk
     * @date 2026-10-15 15:00:00
     */
    interface ParentQueryMapper {

        /**
         * 查询需要权限过滤的主数据。
         */
        void inherited();
    }

    /**
     * 物料查询测试映射。
     *
     * @author hk
     * @date 2026-10-15 11:00:00
     */
    @TableName("item")
    static class ItemRow extends BaseEntity {

        /**
         * 物料编码。
         */
        private String materialCode;

        /**
         * 状态。
         */
        private String status;

        /**
         * 创建者。
         */
        private String createBy;
    }

    /**
     * 用户查询测试映射。
     *
     * @author hk
     * @date 2026-10-15 11:00:00
     */
    @TableName("sys_user")
    static class UserRow extends BaseEntity {

        /**
         * 部门标识。
         */
        private Long deptId;

        /**
         * 状态。
         */
        private String status;
    }

    /**
     * 验证真实业务基础类与安全组件的协作，测试会话不依赖 Spring 容器。
     *
     * @author hk
     * @date 2026-10-15 16:00:00
     */
    private class PermissionService extends BaseServiceImpl<QueryMapper, ItemRow, Void> {

        /**
         * 暴露后端权限开关入口以验证真实查询链。
         *
         * @param skipDataPermission 是否跳过当前查询权限
         * @param method 查询方法名
         * @param query 查询回调
         * @param <R> 查询结果类型
         * @return 查询结果
         */
        @Override
        public <R> R queryWithDataPermission(boolean skipDataPermission, String method, Supplier<R> query) {
            return super.queryWithDataPermission(skipDataPermission, method, query);
        }

        /**
         * 暴露自动解析当前 Mapper 的基础查询入口。
         *
         * @param method 查询方法名
         * @param query 查询回调
         * @param <R> 查询结果类型
         * @return 查询结果
         */
        @Override
        public <R> R queryWithDataPermission(String method, Supplier<R> query) {
            return super.queryWithDataPermission(method, query);
        }

        /**
         * 返回当前测试使用的会话工厂。
         *
         * @return 当前会话工厂
         */
        @Override
        protected SqlSessionFactory getSqlSessionFactory() {
            return new DefaultSqlSessionFactory(configuration);
        }

        /**
         * 暴露测试所需的公共基础方法，保持泛型返回值。
         *
         * @param mapperType Mapper 类型
         * @param method     查询方法名
         * @param query      查询回调
         * @param <R>        查询结果类型
         * @return 查询结果
         */
        @Override
        public <R> R queryWithDataPermission(Class<?> mapperType, String method, Supplier<R> query) {
            return super.queryWithDataPermission(mapperType, method, query);
        }

        /**
         * 使用本次调用指定的字段表达式执行查询。
         *
         * @param id          查询方法名
         * @param mainEntity  主表实体
         * @param alias       查询层别名
         * @param expressions 字段表达式
         * @param <R>         行结果类型
         * @return 查询结果
         */
        <R> List<R> selectMapped(String id, Class<?> mainEntity, String alias, Map<String, String> expressions) {
            return queryWithDataPermission(QueryMapper.class, id, mainEntity, alias, expressions,
                    () -> session.selectList(id));
        }
    }

}

