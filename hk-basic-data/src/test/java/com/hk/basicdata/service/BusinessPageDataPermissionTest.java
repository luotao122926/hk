package com.hk.basicdata.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.security.permission.DataPermissionSqlInterceptor;
import com.hk.common.security.permission.DataPermissionSqlUtils;
import com.hk.system.api.model.LoginUser;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 使用实际业务服务、Mapper XML 和分页插件验证业务页面的数据权限接入。
 *
 * @author hk
 * @date 2026-10-16 11:23:00
 */
class BusinessPageDataPermissionTest {

    /**
     * 当前用例的隔离数据库会话。
     */
    private SqlSession session;

    /**
     * 当前用例调用的真实业务服务。
     */
    private Object service;

    /**
     * 当前用例的真实 Mapper。
     */
    private Object mapper;

    /**
     * 当前用例的查询条件。
     */
    private BaseDTO query;

    /**
     * 每次执行后释放会话和线程上下文。
     */
    @AfterEach
    void tearDown() {
        if (session != null) {
            session.close();
        }
        PageHelper.clearPage();
        SecurityContextHolder.remove();
    }

    /**
     * 验证全部业务主列表的字段过滤、分页、查询条件及多角色完整分支。
     *
     * @param entityName 实体名称
     * @throws Exception 测试数据库或业务查询初始化失败
     */
    @ParameterizedTest
    @ValueSource(strings = {"ProductionLine", "Organization", "Warehouse", "Customer", "ProductGroup", "Item",
            "ItemSubstitute", "ItemSpecification", "ProductGroupSpecification", "Equipment", "Tool", "Bom"})
    void filtersMainListsBeforePagination(String entityName) throws Exception {
        initialize(entityName);
        DataScopePermissionBranch branch = branch(true, "0");
        login(List.of(branch));
        String method = "select" + entityName + "List";

        PageHelper.startPage(1, 1, "id asc");
        List<?> first = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(first);
        assertEquals(List.of(1L), ids(first));
        assertEquals(2L, new PageInfo<>(first).getTotal());

        PageHelper.startPage(2, 1, "id asc");
        List<?> second = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(second);
        assertEquals(List.of(3L), ids(second));
        assertEquals(2L, new PageInfo<>(second).getTotal());

        query.setStatus("1");
        assertEquals(List.of(), ReflectionTestUtils.invokeMethod(service, method, query));
        query.setStatus(null);
        query.setRemark("MATCH");
        List<?> matching = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(matching);
        assertEquals(List.of(1L), ids(matching));
        query.setRemark(null);

        branch.setAllData(false);
        branch.setSelfData(true);
        List<?> self = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(self);
        assertEquals(List.of(1L), ids(self));

        login(List.of(branch(true, "0"), branch(false, "1")));
        List<?> combined = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(combined);
        assertEquals(List.of(1L, 2L, 3L), ids(combined).stream().sorted().toList());

        List<?> unfiltered = ReflectionTestUtils.invokeMethod(mapper, method, query);
        assertNotNull(unfiltered);
        assertEquals(4, unfiltered.size());

        login(List.of());
        List<?> noRules = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(noRules);
        assertEquals(4, noRules.size());
    }

    /**
     * 关联下拉不应使用来源页面的主数据字段规则。
     *
     * @param entityName 提供关联选项的实体名称
     * @throws Exception 测试数据库或业务查询初始化失败
     */
    @ParameterizedTest
    @ValueSource(strings = {"Organization", "ProductGroup", "Item"})
    void keepsAuxiliaryOptionsOutsidePageFilter(String entityName) throws Exception {
        initialize(entityName);
        DataScopePermissionBranch branch = branch(true, "0");
        branch.getConditions().get(0).setFieldCode("fieldFromAnotherPage");
        login(List.of(branch));

        List<?> options = ReflectionTestUtils.invokeMethod(service, "select" + entityName + "Options");

        assertNotNull(options);
        assertEquals(4, options.size());
    }

    /**
     * 装配真实业务类和 XML，用隔离内存库承接所有查询字段。
     *
     * @param entityName 实体名称
     * @throws Exception 映射加载、数据库创建或服务装配失败
     */
    private void initialize(String entityName) throws Exception {
        Class<?> entityType = Class.forName("com.hk.basicdata.domain." + entityName);
        Class<?> mapperType = Class.forName("com.hk.basicdata.mapper." + entityName + "Mapper");
        service = Class.forName("com.hk.basicdata.service.impl." + entityName + "ServiceImpl")
                .getDeclaredConstructor().newInstance();
        query = (BaseDTO) Class.forName("com.hk.basicdata.domain.dto." + entityName + "DTO")
                .getDeclaredConstructor().newInstance();
        UnpooledDataSource dataSource = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("business-page", new JdbcTransactionFactory(), dataSource));
        configuration.setMapUnderscoreToCamelCase(true);
        PageInterceptor page = new PageInterceptor();
        Properties properties = new Properties();
        properties.setProperty("helperDialect", "h2");
        page.setProperties(properties);
        configuration.addInterceptor(page);
        configuration.addInterceptor(new DataPermissionSqlInterceptor());
        String resource = "mapper/basicdata/" + entityName + "Mapper.xml";
        try (InputStream input = Resources.getResourceAsStream(resource)) {
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(mapperType);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        String mapperField = Character.toLowerCase(entityName.charAt(0)) + entityName.substring(1) + "Mapper";
        ReflectionTestUtils.setField(service, mapperField, mapper);
        ReflectionTestUtils.setField(service, "permissionQueryExecutor", new DataPermissionSqlUtils.QueryExecutor());

        TableInfo metadata = TableInfoHelper.getTableInfo(entityType);
        assertNotNull(metadata);
        String columns = metadata.getFieldList().stream()
                .map(field -> field.getColumn() + " varchar(255)").collect(Collectors.joining(", "));
        Connection connection = session.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute("create table " + metadata.getTableName() + " (id bigint, " + columns + ")");
            statement.execute("insert into " + metadata.getTableName() + " (id,status,create_by,remark) values "
                    + "(1,'0','alice','MATCH'),(2,'1','alice','MATCH'),"
                    + "(3,'0','bob','OTHER'),(4,'1','bob','OTHER')");
        }
    }

    /**
     * 创建包含字段条件的完整角色授权分支。
     *
     * @param allData 是否允许全部归属范围，否则仅本人
     * @param status  允许查询的状态
     * @return 角色授权分支
     */
    private DataScopePermissionBranch branch(boolean allData, String status) {
        DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
        condition.setPageId(10L);
        condition.setFieldCode("status");
        condition.setDataType("ENUM");
        condition.setOperator("EQ");
        condition.setValueType("FIXED");
        condition.setValues(List.of(status));
        DataScopePermissionBranch branch = new DataScopePermissionBranch();
        branch.setRoleId(allData ? 1L : 2L);
        branch.setAllData(allData);
        branch.setSelfData(!allData);
        branch.getConditions().add(condition);
        return branch;
    }

    /**
     * 设置可信登录快照及页面上下文，列展示权限为空也应执行字段值过滤。
     *
     * @param branches 当前登录用户的完整授权分支
     */
    private void login(List<DataScopePermissionBranch> branches) {
        LoginUser user = new LoginUser();
        user.setUserid(99L);
        user.setUsername("alice");
        DataScopePermission permission = new DataScopePermission();
        permission.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        permission.setUserId(99L);
        permission.setBranches(branches);
        user.setDataPermission(permission);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:10");
        SecurityContextHolder.set(SecurityConstants.COLUMN_PERMISSION_SCOPES, Map.of("100:200:10", List.of()));
    }

    /**
     * 提取业务 VO 主键以核对实际返回记录。
     *
     * @param rows 实际查询结果
     * @return 查询结果的主键集合
     */
    private List<Long> ids(List<?> rows) {
        return rows.stream().map(row -> (Long) new BeanWrapperImpl(row).getPropertyValue("id")).toList();
    }
}
