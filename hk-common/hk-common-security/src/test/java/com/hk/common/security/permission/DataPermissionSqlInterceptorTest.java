package com.hk.common.security.permission;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.system.api.model.LoginUser;
import org.apache.ibatis.builder.StaticSqlSource;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ResultMapping;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.mapping.ResultMap;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.defaults.DefaultSqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 数据权限与真实 MyBatis/PageHelper 查询链的集成校验。
 *
 * @author hk
 * @date 2026-10-14 14:30:00
 */
class DataPermissionSqlInterceptorTest {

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
     * 隔离的内存数据库会话。
     */
    private SqlSession session;

    /**
     * 测试配置。
     */
    private Configuration configuration;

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
            statement.execute("create table sys_user(user_id bigint, dept_id bigint, status varchar(10))");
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
        mapped("users", "select user_id from sys_user order by user_id", List.of());
        mapped("helper", "select 1", List.of());
        mapped("nested", "select id from item where id in (select id from item)", List.of());
        mapped("union", "select id from item union all select id from item", List.of());
        mapped("joined", "select a.id from item a left join item b on a.id=b.id", List.of());
        mapped("mixed", "select item.id from item join sys_user on item.id=sys_user.user_id", List.of());
        session = new DefaultSqlSessionFactory(configuration).openSession();
        login(List.of(branch(1L, 10L, true, false, List.of(), "0")));
        selectPage(10L);
    }

    /**
     * 清理线程上下文及分页状态。
     */
    @AfterEach
    void tearDown() {
        session.close();
        while (DataPermissionContext.isActive()) {
            DataPermissionContext.pop();
        }
        PageHelper.clearPage();
        SecurityContextHolder.remove();
    }

    /**
     * COUNT 与行数据均被过滤，原有 OR 条件及绑定参数保持语义。
     */
    @Test
    void filtersBeforePageHelperCountAndRows() {
        DataPermissionContext.push();
        PageHelper.startPage(1, 2);
        List<Long> rows = session.selectList("items", Map.of("left", "B", "right", "NONE"));
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(3L, new PageInfo<>(rows).getTotal());
        assertTrue(DataPermissionContext.isActive());
    }

    /**
     * 未标记查询不启用权限过滤。
     */
    @Test
    void leavesUnmarkedQueriesUnchanged() {
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("all"));
        assertFalse(DataPermissionContext.isActive());
    }

    /**
     * 非分页查询同样过滤，并且会话缓存不能混淆两个用户的条件。
     */
    @Test
    void filtersNonPagedQueriesAndSeparatesCacheKeys() {
        DataPermissionContext.push();
        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertEquals(List.of(2L), session.selectList("all"));
    }

    /**
     * 同角色具体规则覆盖默认范围，其他角色默认分支仍独立合并。
     */
    @Test
    void appliesDefaultsPerRole() {
        DataScopePermissionBranch fallback = branch(1L, null, true, false, List.of(), null);
        DataScopePermissionBranch specific = branch(1L, 10L, true, false, List.of(), "1");
        login(List.of(fallback, specific));
        DataPermissionContext.push();
        assertEquals(List.of(2L), session.selectList("all"));
        login(List.of(fallback, specific, branch(2L, null, true, false, List.of(), null)));
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("all"));
    }

    /**
     * 部门与字段必须在同一授权分支内组合，不能交叉扩权。
     */
    @Test
    void combinesDepartmentAndFieldWithinEachBranch() {
        selectPage(20L);
        login(List.of(branch(1L, 20L, false, false, List.of(10L), "0"),
                branch(2L, 20L, false, false, List.of(20L), "1")));
        DataPermissionContext.push();
        assertEquals(List.of(1L, 3L), session.selectList("users"));
    }

    /**
     * 同一标记范围内不同业务表独立匹配各自授权，不依赖注解参数。
     */
    @Test
    void resolvesRulesFromCurrentPageContext() {
        login(List.of(branch(1L, 10L, true, false, List.of(), "0"),
                branch(2L, 20L, true, false, List.of(), "1")));
        DataPermissionContext.push();

        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
        selectPage(20L);
        assertEquals(List.of(2L, 3L), session.selectList("users"));
        assertTrue(DataPermissionContext.isActive());
    }

    /**
     * 辅助查询不影响后续过滤，前一次资源查询成功也不能绕过后一次授权检查。
     */
    @Test
    void checksEveryQueryInTheActiveScope() {
        DataPermissionContext.push();
        assertEquals(List.of(1L), session.selectList("helper"));
        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
        assertEquals(List.of(1L, 4L), session.selectList("users"));
        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
        DataPermissionContext.push();
        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
        DataPermissionContext.pop();
        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
    }

    /**
     * 缺失授权、不支持的查询以及缺少投影映射的联表查询均拒绝执行。
     */
    @Test
    void rejectsUnsupportedSqlAndMissingAuthorization() {
        DataPermissionContext.push();
        assertThrows(RuntimeException.class, () -> session.selectList("nested"));
        assertThrows(RuntimeException.class, () -> session.selectList("union"));
        assertThrows(RuntimeException.class, () -> session.selectList("joined"));
        assertThrows(RuntimeException.class, () -> session.selectList("mixed"));
        login(List.of());
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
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
        snapshot.setUserId(100L);
        snapshot.setBranches(List.of(branch(1L, 10L, true, false, List.of(), "0")));
        user.setDataPermission(snapshot);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
        DataPermissionContext.push();
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
    }

    /**
     * 条件值只作为参数，不能通过 SQL 字符串改变授权表达式。
     */
    @Test
    void bindsMaliciousValuesAndSupportsSelf() {
        login(List.of(branch(1L, 10L, true, false, List.of(), "0' OR 1=1 --")));
        DataPermissionContext.push();
        assertTrue(session.selectList("all").isEmpty());
        login(List.of(branch(1L, 10L, false, true, List.of(), null)));
        assertEquals(List.of(1L, 3L), session.selectList("all"));
    }

    /**
     * 同资源嵌套调用恢复外层状态，退出后不会污染线程。
     */
    @Test
    void restoresNestedContext() {
        DataPermissionContext.push();
        DataPermissionContext.push();
        DataPermissionContext.pop();
        assertTrue(DataPermissionContext.isActive());
        DataPermissionContext.pop();
        assertFalse(DataPermissionContext.isActive());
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
        DataPermissionContext.push();
        for (var entry : expected.entrySet()) {
            DataScopePermissionBranch branch = branch(1L, 20L, true, false, List.of(), "0");
            DataPermissionConditionSnapshot condition = branch.getConditions().get(0);
            condition.setFieldCode("deptId");
            condition.setDataType("NUMBER");
            condition.setOperator(entry.getKey());
            condition.setValues(switch (entry.getKey()) {
                case "IN", "NOT_IN", "BETWEEN" -> List.of("10", "15");
                case "IS_NULL", "IS_NOT_NULL" -> List.of();
                default -> List.of("10");
            });
            login(List.of(branch));
            assertEquals(entry.getValue(), session.selectList("users"), entry.getKey());
        }
    }

    /**
     * 模糊匹配在转换枚举后仍通过参数绑定执行。
     */
    @Test
    void preservesLikeMatching() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        DataPermissionConditionSnapshot condition = branch.getConditions().get(0);
        condition.setFieldCode("materialCode");
        condition.setDataType("STRING");
        condition.setOperator("LIKE");
        condition.setValues(List.of("A%"));
        login(List.of(branch));
        DataPermissionContext.push();
        assertEquals(List.of(1L), session.selectList("all"));
    }

    /**
     * 空编码或未知编码不得绕过权限过滤执行原始查询。
     */
    @Test
    void rejectsInvalidOperatorCodes() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        DataPermissionConditionSnapshot condition = branch.getConditions().get(0);
        login(List.of(branch));
        DataPermissionContext.push();
        condition.setOperator(null);
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        condition.setOperator("");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        condition.setOperator("EQ OR 1=1");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
    }

    /**
     * 同一张表在不同页面上的条件独立缓存和分页，不交叉合并。
     */
    @Test
    void isolatesConditionsForDifferentPagesOnTheSameTable() {
        login(List.of(branch(1L, 10L, true, false, List.of(), "0"),
                branch(1L, 30L, true, false, List.of(), "1")));
        DataPermissionContext.push();
        PageHelper.startPage(1, 2);
        List<Long> first = session.selectList("all");
        assertEquals(List.of(1L, 3L), first);
        assertEquals(3L, new PageInfo<>(first).getTotal());

        selectPage(30L);
        PageHelper.startPage(1, 2);
        List<Long> second = session.selectList("all");
        assertEquals(List.of(2L), second);
        assertEquals(1L, new PageInfo<>(second).getTotal());
    }

    /**
     * 具体页面覆盖本角色默认范围，其他页面使用默认范围。
     */
    @Test
    void appliesRoleDefaultOnlyWhenCurrentPageHasNoSpecificRule() {
        login(List.of(branch(1L, null, true, false, List.of(), null),
                branch(1L, 10L, true, false, List.of(), "1")));
        DataPermissionContext.push();
        assertEquals(List.of(2L), session.selectList("all"));
        selectPage(30L);
        assertEquals(List.of(1L, 2L, 3L, 4L), session.selectList("all"));
    }

    /**
     * 省略或伪造页面上下文不能回退默认范围扩大查询结果。
     */
    @Test
    void rejectsMissingOrUnauthorizedPageContext() {
        login(List.of(branch(1L, null, true, false, List.of(), null),
                branch(1L, 10L, true, false, List.of(), "1")));
        DataPermissionContext.push();
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:999:10");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:999");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        selectPage(10L);
        assertEquals(List.of(2L), session.selectList("all"));
    }

    /**
     * 字段必须属于当前 SQL 的实际实体，不能拼接未知字段或 SQL 表达式。
     */
    @Test
    void rejectsFieldsMissingFromActualTableMapping() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        DataPermissionConditionSnapshot condition = branch.getConditions().get(0);
        login(List.of(branch));
        DataPermissionContext.push();
        condition.setFieldCode("missingStatus");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        condition.setFieldCode("status) OR 1=1 --");
        assertThrows(RuntimeException.class, () -> session.selectList("all"));
        condition.setFieldCode("status");
        assertEquals(List.of(1L, 3L, 4L), session.selectList("all"));
    }

    /**
     * 联表和自关联均按实际输出列过滤，分页总数与结果一致。
     */
    @Test
    void filtersJoinedTablesAndSelfJoinsBeforePagination() {
        mapped("joinOutput", "select a.id, b.status from item a left join item b on a.id=b.id order by a.id", List.of());
        mapped("wildcard", "select a.* from item a join sys_user u on a.id=u.user_id order by a.id", List.of());
        DataPermissionContext.push();
        PageHelper.startPage(1, 2);
        List<Long> rows = session.selectList("joinOutput");
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(3L, new PageInfo<>(rows).getTotal());
        assertEquals(List.of(1L, 3L, 4L), session.selectList("wildcard"));
    }

    /**
     * 结果映射可以将业务属性指向关联列，部门仍限制主表并保持角色分支配对。
     */
    @Test
    void resolvesResultMapFieldsWithoutCrossRoleEscalation() {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, "resultMapJoin",
                new StaticSqlSource(configuration, "select u.user_id as id, i.status as item_state "
                        + "from sys_user u join item i on u.user_id=i.id order by u.user_id"),
                SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "joinResult", Map.class, List.of(
                        new ResultMapping.Builder(configuration, "id", "id", Long.class).build(),
                        new ResultMapping.Builder(configuration, "status", "item_state", String.class).build())).build()))
                .build());
        login(List.of(branch(1L, 10L, false, false, List.of(10L), "0"),
                branch(2L, 10L, false, false, List.of(20L), "1")));
        DataPermissionContext.push();
        List<Map<String, Object>> rows = session.selectList("resultMapJoin");
        assertEquals(1, rows.size());
        assertEquals(1L, rows.get(0).get("id"));
        assertEquals("0", rows.get(0).get("status"));
    }

    /**
     * 关联字段空值按结果行过滤，不把权限条件移动到 JOIN ON 中。
     */
    @Test
    void preservesLeftJoinNullSemantics() {
        mapped("leftNull", "select u.user_id, i.status from sys_user u left join item i "
                + "on u.user_id=i.id+1 order by u.user_id", List.of());
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "0");
        branch.getConditions().get(0).setOperator("IS_NULL");
        branch.getConditions().get(0).setValues(List.of());
        login(List.of(branch));
        DataPermissionContext.push();
        assertEquals(List.of(1L), session.selectList("leftNull"));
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
        branch.getConditions().get(0).setFieldCode("permissionStatus");
        branch.getConditions().get(0).setDataType("STRING");
        login(List.of(branch));
        DataPermissionContext.push();
        PageHelper.startPage(1, 2);
        List<Long> rows = session.selectList("computed", Map.of("status", "0", "excluded", "D"));
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 重名投影、未限定来源的列和窗口结果必须明确映射或由业务处理。
     */
    @Test
    void rejectsAmbiguousProjectionAndWindowResults() {
        mapped("duplicate", "select i.id, i.status, u.status from item i join sys_user u on i.id=u.user_id", List.of());
        mapped("unqualified", "select i.id, status from item i join sys_user u on i.id=u.user_id", List.of());
        mapped("window", "select id, row_number() over(order by id) as rowNumber from item", List.of());
        DataPermissionContext.push();
        assertThrows(RuntimeException.class, () -> session.selectList("duplicate"));
        assertThrows(RuntimeException.class, () -> session.selectList("unqualified"));
        assertThrows(RuntimeException.class, () -> session.selectList("window"));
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
        branch.getConditions().get(0).setFieldCode("total");
        branch.getConditions().get(0).setDataType("NUMBER");
        login(List.of(branch));
        DataPermissionContext.push();
        PageHelper.startPage(1, 1);
        List<Long> rows = session.selectList("aggregate", Map.of("minimum", 0));
        assertEquals(List.of(10L), rows);
        assertEquals(1L, new PageInfo<>(rows).getTotal());
        DataScopePermissionBranch other = branch(2L, 10L, false, false, List.of(20L), "2");
        other.getConditions().get(0).setFieldCode("total");
        other.getConditions().get(0).setDataType("NUMBER");
        login(List.of(branch, other));
        assertThrows(RuntimeException.class, () -> session.selectList("aggregate", Map.of("minimum", 0)));
    }

    /**
     * 业务工具支持派生表的显式字段映射，只去重当前查询，后续 SQL 仍然过滤。
     */
    @Test
    void manualSqlToolIsQueryLocalAndStillFiltersPageHelperCount() {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, "manual", parameter -> {
            BoundSql source = new BoundSql(configuration, "select q.id from "
                    + "(select id,status,create_by from item) q order by q.id", List.of(), parameter);
            return DataPermissionSqlUtils.rewrite(configuration, source, ItemRow.class, "q",
                    Map.of("status", "q.status"));
        }, SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "manualResult", Long.class, List.of()).build()))
                .build());
        DataPermissionContext.push();
        PageHelper.startPage(1, 2);
        List<Long> rows = session.selectList("manual");
        assertEquals(List.of(1L, 3L), rows);
        assertEquals(3L, new PageInfo<>(rows).getTotal());
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertEquals(List.of(2L), session.selectList("all"));
    }

    /**
     * 业务工具生成的查询不能跨用户或页面复用。
     */
    @Test
    void rejectsReusingManualSqlAcrossAuthorizationContexts() {
        BoundSql source = new BoundSql(configuration, "select i.id from item i", List.of(), null);
        BoundSql filtered = DataPermissionSqlUtils.rewrite(configuration, source, ItemRow.class, "i",
                Map.of("status", "i.status"));
        DataPermissionSqlRewriter rewriter = new DataPermissionSqlRewriter();
        assertSame(filtered, rewriter.rewrite(configuration, filtered));
        selectPage(30L);
        assertThrows(RuntimeException.class, () -> rewriter.rewrite(configuration, filtered));
        selectPage(10L);
        login(List.of(branch(1L, 10L, true, false, List.of(), "1")));
        assertThrows(RuntimeException.class, () -> rewriter.rewrite(configuration, filtered));
    }

    /**
     * 联表去重后分页仍以权限过滤后的结果计算总数。
     */
    @Test
    void filtersDistinctJoinResultsBeforeCount() {
        mapped("distinctJoin", "select distinct u.dept_id, i.status from sys_user u "
                + "join item i on u.user_id=i.id order by u.dept_id", List.of());
        DataPermissionContext.push();
        PageHelper.startPage(1, 1);
        List<Long> rows = session.selectList("distinctJoin");
        assertEquals(List.of(10L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 不投影的主表部门字段仍用于范围控制，关联表同名字段不参与替换。
     */
    @Test
    void filtersMainDepartmentWhileReturningJoinedDepartment() {
        mapped("joinedDepartment", "select u.user_id, other.dept_id as relatedDept from sys_user u "
                + "join sys_user other on other.user_id=1 order by u.user_id", List.of());
        DataScopePermissionBranch branch = branch(1L, 10L, false, false, List.of(20L), "10");
        branch.getConditions().get(0).setFieldCode("relatedDept");
        branch.getConditions().get(0).setDataType("NUMBER");
        login(List.of(branch));
        DataPermissionContext.push();
        assertEquals(List.of(3L, 4L), session.selectList("joinedDepartment"));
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
            branch.getConditions().get(0).setFieldCode("total");
            branch.getConditions().get(0).setDataType("NUMBER");
        }
        login(List.of(first, second));
        DataPermissionContext.push();
        assertEquals(List.of(10L), session.selectList("sameScopeAggregate"));
        mapped("invalidGroup", "select u.dept_id, u.status, count(*) as total from sys_user u group by u.dept_id", List.of());
        first.getConditions().get(0).setFieldCode("status");
        first.getConditions().get(0).setDataType("STRING");
        login(List.of(first));
        assertThrows(RuntimeException.class, () -> session.selectList("invalidGroup"));
    }

    /**
     * 窗口结果可由业务外层查询显式暴露，并在分页前使用同一权限生成器过滤。
     */
    @Test
    void manualToolFiltersWindowResultsInOuterQuery() {
        DataScopePermissionBranch branch = branch(1L, 10L, true, false, List.of(), "2");
        branch.getConditions().get(0).setFieldCode("rowNumber");
        branch.getConditions().get(0).setDataType("NUMBER");
        branch.getConditions().get(0).setOperator("LE");
        login(List.of(branch));
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, "manualWindow", parameter -> {
            BoundSql source = new BoundSql(configuration, "select q.id from "
                    + "(select id, row_number() over(order by id) as row_number from item) q order by q.id",
                    List.of(), parameter);
            return DataPermissionSqlUtils.rewrite(configuration, source, ItemRow.class, "q",
                    Map.of("rowNumber", "q.row_number"));
        }, SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "windowResult", Long.class, List.of()).build()))
                .build());
        DataPermissionContext.push();
        PageHelper.startPage(1, 1);
        List<Long> rows = session.selectList("manualWindow");
        assertEquals(List.of(1L), rows);
        assertEquals(2L, new PageInfo<>(rows).getTotal());
    }

    /**
     * 复制动态 SQL 额外参数，避免 foreach 生成的绑定值在改写后丢失。
     */
    @Test
    void preservesAdditionalParametersFromDynamicSql() {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, "additional", parameter -> {
            BoundSql source = new BoundSql(configuration, "select id from item where id in (?,?) order by id",
                    List.of(new ParameterMapping.Builder(configuration, "__frch_id_0", Long.class).build(),
                            new ParameterMapping.Builder(configuration, "__frch_id_1", Long.class).build()), parameter);
            source.setAdditionalParameter("__frch_id_0", 1L);
            source.setAdditionalParameter("__frch_id_1", 2L);
            return source;
        }, SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, "additionalResult", Long.class, List.of()).build()))
                .build());
        DataPermissionContext.push();
        assertEquals(List.of(1L), session.selectList("additional"));
    }

    /**
     * 注册简单测试查询。
     *
     * @param id 查询标识
     * @param sql 查询 SQL
     * @param parameters 原始参数
     */
    private void mapped(String id, String sql, List<ParameterMapping> parameters) {
        configuration.addMappedStatement(new MappedStatement.Builder(configuration, id,
                new StaticSqlSource(configuration, sql, parameters), SqlCommandType.SELECT)
                .resultMaps(List.of(new ResultMap.Builder(configuration, id + "Result", Long.class, List.of()).build()))
                .build());
    }

    /**
     * 创建结构化分支。
     *
     * @param roleId 角色
     * @param pageId 页面标识
     * @param all 全部范围
     * @param self 本人范围
     * @param departments 部门集合
     * @param status 状态条件
     * @return 授权分支
     */
    private DataScopePermissionBranch branch(Long roleId, Long pageId, boolean all,
                                             boolean self, List<Long> departments, String status) {
        DataScopePermissionBranch branch = new DataScopePermissionBranch();
        branch.setRoleId(roleId);
        branch.setPageId(pageId);
        branch.setAllData(all);
        branch.setSelfData(self);
        branch.getDeptIds().addAll(departments);
        if (status != null) {
            DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
            condition.setPageId(pageId);
            condition.setFieldCode("status");
            condition.setDataType("ENUM");
            condition.setOperator("EQ");
            condition.setValueType("FIXED");
            condition.setValues(List.of(status));
            branch.getConditions().add(condition);
        }
        return branch;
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
     * 物料查询测试映射。
     *
     * @author hk
     * @date 2026-10-15 11:00:00
     */
    @TableName("item")
    static class ItemRow {

        /**
         * 记录标识。
         */
        @TableId
        private Long id;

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
    static class UserRow {

        /**
         * 用户标识。
         */
        @TableId
        private Long userId;

        /**
         * 部门标识。
         */
        private Long deptId;

        /**
         * 状态。
         */
        private String status;
    }

}

