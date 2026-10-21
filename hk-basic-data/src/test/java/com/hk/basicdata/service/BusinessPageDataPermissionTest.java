package com.hk.basicdata.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.basicdata.domain.dto.BomDTO;
import com.hk.basicdata.domain.vo.BomVO;
import com.hk.basicdata.service.impl.BomServiceImpl;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.security.permission.DataPermissionSqlInterceptor;
import com.hk.common.security.permission.DataPermissionSqlUtils;
import com.hk.system.api.model.LoginUser;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.ReflectionUtils;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
     * 验证物料与父件均经过权限查询，原分页总数和未授权关联的空值保持正确。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void filtersBomAssociationsWithoutChangingMainPagination() throws Exception {
        initialize("Bom");
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("update bom set material_code = 'CHILD', parent_material_code = 'PARENT'");
            statement.execute("insert into item (id,material_code,material_name,status,create_by) values "
                    + "(10,'CHILD','子件','0','alice'),(11,'PARENT','父件','1','alice'),"
                    + "(12,'UNRELATED','其他物料','0','alice')");
        }
        login(List.of(branch(true, "0")));

        PageHelper.startPage(2, 1, "id asc");
        List<BomVO> rows = ((BomServiceImpl) service).selectBomList((BomDTO) query);

        assertEquals(List.of(3L), ids(rows));
        assertEquals(2L, new PageInfo<>(rows).getTotal());
        assertEquals("CHILD", rows.get(0).getMaterial().getMaterialCode());
        assertNull(rows.get(0).getParentMaterial());

        assertSame(rows, ReflectionTestUtils.invokeMethod(service, "invoke", rows, false));
        assertEquals("PARENT", rows.get(0).getParentMaterial().getMaterialCode());
        assertEquals(List.of(3L), ids(rows));
        assertEquals(2L, new PageInfo<>(rows).getTotal());
        ReflectionTestUtils.invokeMethod(service, "invoke", rows, true);
        assertNull(rows.get(0).getParentMaterial());

        login(List.of());
        List<BomVO> unrestricted = ((BomServiceImpl) service).selectBomList((BomDTO) query);
        assertEquals(4, unrestricted.size());
        assertEquals("PARENT", unrestricted.get(0).getParentMaterial().getMaterialCode());
    }

    /**
     * 主记录允许访问时，关联物料仍需独立满足本人范围与字段条件。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void appliesOwnerScopeToBomAssociatedItems() throws Exception {
        initialize("Bom");
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("update bom set material_code = 'CHILD', parent_material_code = 'PARENT'");
            statement.execute("insert into item (id,material_code,status,create_by) values "
                    + "(10,'CHILD','0','bob'),(11,'PARENT','0','alice')");
        }
        login(List.of(branch(false, "0")));

        List<BomVO> rows = ((BomServiceImpl) service).selectBomList((BomDTO) query);

        assertEquals(List.of(1L), ids(rows));
        assertNull(rows.get(0).getMaterial());
        assertEquals("PARENT", rows.get(0).getParentMaterial().getMaterialCode());
    }

    /**
     * 关联查询缺少页面权限字段映射时拒绝执行，不能悄悄改为未过滤查询。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void rejectsUnmappedPermissionFieldsInBomAssociations() throws Exception {
        initialize("Bom");
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("update bom set material_code = 'CHILD', version = 'V1'");
        }
        DataScopePermissionBranch branch = branch(true, "V1");
        branch.getConditions().get(0).setFieldCode("version");
        branch.getConditions().get(0).setDataType("STRING");
        login(List.of(branch));

        PersistenceException exception = assertThrows(PersistenceException.class,
                () -> ((BomServiceImpl) service).selectBomList((BomDTO) query));
        assertInstanceOf(ServiceException.class, exception.getCause());
        assertEquals("查询表不支持数据权限字段：version", exception.getCause().getMessage());
        assertNull(PageHelper.getLocalPage());
    }

    /**
     * 验证版本查询精确匹配并返回全部对应关系，不混入相似版本。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void selectsAllBomsByExactVersion() throws Exception {
        initialize("Bom");
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("update bom set version = case when id in (1,3) then 'V1' else 'V10' end");
        }
        BomServiceImpl bomService = (BomServiceImpl) service;

        assertEquals(List.of(1L, 3L), ids(bomService.selectBomListByVersion("V1")).stream().sorted().toList());
        assertEquals(List.of(2L, 4L), ids(bomService.selectBomListByVersion("V10")).stream().sorted().toList());
        assertEquals(List.of(), bomService.selectBomListByVersion("MISSING"));
    }

    /**
     * 验证全部层级展开、版本隔离、共享子件、循环引用以及父件编码的精确匹配。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void expandsAllBomLevelsWithinEachVersion() throws Exception {
        initialize("Bom");
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("delete from bom");
            statement.execute("insert into bom (id,parent_material_code,material_code,version) values "
                    + "(10,'ROOT','A','V1'),(11,'ROOT','B','V1'),"
                    + "(12,'A','C','V1'),(13,'B','C','V1'),(14,'C','ROOT','V1'),"
                    + "(15,'ROOT','X','V2'),(16,'X','Y','V2'),"
                    + "(17,'A','OTHER_VERSION','V2'),(18,'ROOT-OTHER','OTHER','V1'),"
                    + "(19,'C','OTHER_VERSION','V2')");
        }

        List<BomVO> rows = ((BomServiceImpl) service).selectBomListByParentMaterialCode("ROOT");

        assertEquals(List.of(10L, 11L, 12L, 13L, 14L, 15L, 16L), ids(rows).stream().sorted().toList());
        assertEquals(7, rows.size());
        assertEquals(List.of(), ((BomServiceImpl) service).selectBomListByParentMaterialCode("MISSING"));
    }

    /**
     * 验证单层父件超过默认批大小时，下一层关系仍能完整展开。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void expandsWideBomLevelsInBatches() throws Exception {
        initialize("Bom");
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("delete from bom");
        }
        try (PreparedStatement statement = session.getConnection().prepareStatement(
                "insert into bom (id,parent_material_code,material_code,version) values (?,?,?,'V1')")) {
            for (int index = 0; index < 501; index++) {
                statement.setLong(1, index + 10L);
                statement.setString(2, "ROOT");
                statement.setString(3, "CHILD-" + index);
                statement.addBatch();
                statement.setLong(1, index + 1000L);
                statement.setString(2, "CHILD-" + index);
                statement.setString(3, "LEAF-" + index);
                statement.addBatch();
            }
            statement.executeBatch();
        }

        List<BomVO> rows = ((BomServiceImpl) service).selectBomListByParentMaterialCode("ROOT");

        assertEquals(1002, rows.size());
        assertEquals(1002L, ids(rows).stream().distinct().count());
    }

    /**
     * 验证空查询条件直接拒绝，避免退化为无条件全表查询。
     *
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @Test
    void rejectsBlankBomLookupConditions() throws Exception {
        initialize("Bom");
        BomServiceImpl bomService = (BomServiceImpl) service;

        assertThrows(ServiceException.class, () -> bomService.selectBomListByVersion(null));
        assertThrows(ServiceException.class, () -> bomService.selectBomListByVersion(" "));
        assertThrows(ServiceException.class, () -> bomService.selectBomListByParentMaterialCode(null));
        assertThrows(ServiceException.class, () -> bomService.selectBomListByParentMaterialCode(" "));
    }

    /**
     * 验证各页面的关联对象分别经过字段与本人范围过滤，且不改变主列表分页。
     *
     * @param entityName 页面主实体名称
     * @param relatedName 关联实体名称
     * @param foreignKey 外键属性名称
     * @param relation 关联对象属性名称
     * @throws Exception 隔离数据库初始化或业务查询失败
     */
    @ParameterizedTest
    @CsvSource({
            "Item,ProductGroup,productGroupId,productGroup",
            "ItemSpecification,Item,itemId,item",
            "ItemSubstitute,Item,itemId,item",
            "ItemSubstitute,Item,substituteItemId,substituteItem",
            "ProductGroupSpecification,ProductGroup,productGroupId,productGroup",
            "ProductionLine,Organization,orgId,organization",
            "Warehouse,Organization,orgId,organization",
            "Organization,Organization,parentId,parent"
    })
    void filtersPageAssociationsBeforeAssembly(String entityName, String relatedName,
                                               String foreignKey, String relation) throws Exception {
        initialize(entityName);
        TableInfo main = TableInfoHelper.getTableInfo(Class.forName("com.hk.basicdata.domain." + entityName));
        TableInfo related = TableInfoHelper.getTableInfo(Class.forName("com.hk.basicdata.domain." + relatedName));
        String foreignColumn = main.getFieldList().stream().filter(field -> foreignKey.equals(field.getProperty()))
                .findFirst().orElseThrow().getColumn();
        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("update " + main.getTableName() + " set " + foreignColumn
                    + " = case when id = 1 then 10 when id = 3 then 11 end, remark = 'MAIN'");
            statement.execute("insert into " + related.getTableName() + " (id,status,create_by,remark) values "
                    + "(10,'0','alice','RELATED'),(11,'1','alice','RELATED')");
        }
        query.setRemark("MAIN");
        login(List.of(branch(true, "0")));
        String method = "select" + entityName + "List";

        PageHelper.startPage(1, 1, "id asc");
        List<?> first = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(first);
        assertEquals(List.of(1L), ids(first));
        assertEquals(2L, new PageInfo<>(first).getTotal());
        Object visible = new BeanWrapperImpl(first.get(0)).getPropertyValue(relation);
        assertNotNull(visible);
        assertEquals(10L, new BeanWrapperImpl(visible).getPropertyValue("id"));

        PageHelper.startPage(2, 1, "id asc");
        List<?> second = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(second);
        assertEquals(List.of(3L), ids(second));
        assertEquals(2L, new PageInfo<>(second).getTotal());
        assertNull(new BeanWrapperImpl(second.get(0)).getPropertyValue(relation));

        assertSame(second, ReflectionTestUtils.invokeMethod(service, "invoke", second, false));
        Object unfilteredRelation = new BeanWrapperImpl(second.get(0)).getPropertyValue(relation);
        assertNotNull(unfilteredRelation);
        assertEquals(11L, new BeanWrapperImpl(unfilteredRelation).getPropertyValue("id"));
        assertEquals(List.of(3L), ids(second));
        assertEquals(2L, new PageInfo<>(second).getTotal());
        ReflectionTestUtils.invokeMethod(service, "invoke", second, true);
        assertNull(new BeanWrapperImpl(second.get(0)).getPropertyValue(relation));

        try (Statement statement = session.getConnection().createStatement()) {
            statement.execute("update " + related.getTableName() + " set create_by = 'bob' where id = 10");
        }
        session.clearCache();
        login(List.of(branch(false, "0")));
        List<?> owned = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(owned);
        assertEquals(List.of(1L), ids(owned));
        assertNull(new BeanWrapperImpl(owned.get(0)).getPropertyValue(relation));

        login(List.of());
        List<?> unrestricted = ReflectionTestUtils.invokeMethod(service, method, query);
        assertNotNull(unrestricted);
        assertEquals(4, unrestricted.size());
        Object restored = unrestricted.stream()
                .filter(row -> Long.valueOf(3L).equals(new BeanWrapperImpl(row).getPropertyValue("id")))
                .findFirst().orElseThrow();
        assertNotNull(new BeanWrapperImpl(restored).getPropertyValue(relation));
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
        var entities = new LinkedHashSet<>(List.of(entityName, "Item", "ProductGroup", "Organization"));
        for (String name : entities) {
            String resource = "mapper/basicdata/" + name + "Mapper.xml";
            try (InputStream input = Resources.getResourceAsStream(resource)) {
                new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
            }
        }
        session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession();
        mapper = session.getMapper(mapperType);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        String mapperField = Character.toLowerCase(entityName.charAt(0)) + entityName.substring(1) + "Mapper";
        ReflectionTestUtils.setField(service, mapperField, mapper);
        ReflectionTestUtils.setField(service, "permissionQueryExecutor", new DataPermissionSqlUtils.QueryExecutor());
        for (String name : entities) {
            Class<?> currentEntity = Class.forName("com.hk.basicdata.domain." + name);
            TableInfo currentMetadata = TableInfoHelper.getTableInfo(currentEntity);
            assertNotNull(currentMetadata);
            String columns = currentMetadata.getFieldList().stream()
                    .map(field -> field.getColumn() + " varchar(255)").collect(Collectors.joining(", "));
            try (Statement statement = session.getConnection().createStatement()) {
                statement.execute("create table " + currentMetadata.getTableName() + " (id bigint, " + columns + ")");
            }
            String prefix = Character.toLowerCase(name.charAt(0)) + name.substring(1);
            String dependencyMapper = prefix + "Mapper";
            if (ReflectionUtils.findField(service.getClass(), dependencyMapper) != null) {
                Class<?> dependencyType = Class.forName("com.hk.basicdata.mapper." + name + "Mapper");
                ReflectionTestUtils.setField(service, dependencyMapper, session.getMapper(dependencyType));
            }
            String dependencyConvert = prefix + "Convert";
            if (ReflectionUtils.findField(service.getClass(), dependencyConvert) != null) {
                Class<?> convertType = Class.forName("com.hk.basicdata.convert." + name + "Convert");
                ReflectionTestUtils.setField(service, dependencyConvert, Mappers.getMapper(convertType));
            }
        }

        TableInfo metadata = TableInfoHelper.getTableInfo(entityType);
        assertNotNull(metadata);
        Connection connection = session.getConnection();
        try (Statement statement = connection.createStatement()) {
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
