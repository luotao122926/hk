package com.hk.system.mapper;

import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.excel.importer.domain.ImportLogQuery;
import com.hk.common.core.excel.importer.domain.ImportLogVO;
import com.hk.common.core.excel.importer.mapper.ImportLogMapper;
import com.hk.common.core.excel.importer.service.impl.ImportLogServiceImpl;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.security.permission.DataPermissionSqlInterceptor;
import com.hk.common.security.permission.DataPermissionSqlUtils;
import com.hk.system.api.model.LoginUser;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 导入日志字段筛选、字段值权限和分页总数回归测试。
 *
 * @author hk
 * @date 2026-11-02 10:00:00
 */
class ImportLogQueryTest {

    /**
     * 验证字段值权限在分页前生效，并独立于列展示权限，同时保留筛选和完整日志字段。
     *
     * @throws Exception 建表或查询失败时抛出
     */
    @Test
    void retainsDatabasePaginationAndFiltersVisibleFields() throws Exception {
        UnpooledDataSource source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        try (Connection connection = source.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        create table sys_import_log (
                            id bigint primary key, business_type varchar(100), total_count int,
                            success_count int, error_count int, error_log varchar(2000),
                            create_by varchar(64), create_time timestamp, update_by varchar(64),
                            update_time timestamp, remark varchar(500))
                        """);
                statement.execute("""
                        insert into sys_import_log values
                        (1,'item',2,2,0,'','admin','2026-11-02 10:15:10','admin','2026-11-02 10:16:20','成功'),
                        (2,'item',2,0,2,'物料编码重复','operator','2026-11-02 10:15:40','reviewer','2026-11-02 10:16:50','待复核'),
                        (3,'bom',1,1,0,'','admin','2026-11-02 11:00:00','admin','2026-11-02 11:00:00','成功')
                        """);
            }
            MybatisConfiguration configuration = new MybatisConfiguration();
            configuration.setEnvironment(new Environment("import-log-test", new JdbcTransactionFactory(), source));
            configuration.addInterceptor(new PageInterceptor());
            configuration.addInterceptor(new DataPermissionSqlInterceptor());
            String resource = "mapper/importer/ImportLogMapper.xml";
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(resource)) {
                assertNotNull(input);
                BaseSql.register(configuration);
                new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
            }
            try (SqlSession session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
                ImportLogMapper mapper = session.getMapper(ImportLogMapper.class);
                ImportLogServiceImpl service = new ImportLogServiceImpl(mapper);
                ReflectionTestUtils.setField(service, "baseMapper", mapper);
                ReflectionTestUtils.setField(service, "permissionQueryExecutor", new DataPermissionSqlUtils.QueryExecutor());
                login(List.of());
                PageHelper.startPage(2, 1).setOrderBy("id asc");
                List<ImportLogVO> page = service.selectList(new ImportLogQuery());
                assertEquals(3, new PageInfo<>(page).getTotal());
                assertEquals(1, page.size());
                assertEquals(2L, page.get(0).getId());

                ImportLogQuery query = new ImportLogQuery();
                query.setBusinessType("ite");
                query.setTotalCount(2);
                query.setSuccessCount(0);
                query.setErrorCount(2);
                query.setErrorLog("编码");
                query.setCreateBy("oper");
                query.setUpdateBy("review");
                query.setRemark("复核");
                query.setCreateTimeStart(DateUtils.parseDate((Object) "2026-11-02 10:15:30"));
                query.setCreateTimeEnd(DateUtils.parseDate((Object) "2026-11-02 10:15:59"));
                query.setUpdateTimeStart(DateUtils.parseDate((Object) "2026-11-02 10:16:30"));
                query.setUpdateTimeEnd(DateUtils.parseDate((Object) "2026-11-02 10:16:59"));
                List<ImportLogVO> filtered = service.selectList(query);
                assertEquals(1, filtered.size());
                ImportLogVO log = filtered.get(0);
                assertEquals(2L, log.getId());
                assertEquals("物料编码重复", log.getErrorLog());
                assertEquals("operator", log.getCreateBy());
                assertEquals("reviewer", log.getUpdateBy());
                assertNotNull(log.getCreateTime());
                assertNotNull(log.getUpdateTime());
                query.setSuccessCount(1);
                assertTrue(service.selectList(query).isEmpty());

                login(List.of(branch("errorCount", "NUMBER", "GT", "0")));
                PageHelper.startPage(1, 1).setOrderBy("id asc");
                List<ImportLogVO> permitted = service.selectList(new ImportLogQuery());
                assertEquals(1, new PageInfo<>(permitted).getTotal());
                assertEquals(List.of(2L), permitted.stream().map(ImportLogVO::getId).toList());
                PageHelper.startPage(2, 1).setOrderBy("id asc");
                List<ImportLogVO> nextPage = service.selectList(new ImportLogQuery());
                assertTrue(nextPage.isEmpty());
                assertEquals(1, new PageInfo<>(nextPage).getTotal());

                login(List.of(branch("errorCount", "NUMBER", "GT", "0"),
                        branch("businessType", "STRING", "EQ", "bom")));
                PageHelper.startPage(1, 10).setOrderBy("id asc");
                assertEquals(List.of(2L, 3L), service.selectList(new ImportLogQuery()).stream()
                        .map(ImportLogVO::getId).toList());

                login(List.of(branch("missingField", "STRING", "EQ", "value")));
                PageHelper.startPage(1, 10);
                assertThrows(RuntimeException.class, () -> service.selectList(new ImportLogQuery()));
                assertNull(PageHelper.getLocalPage());

                login(List.of());
                assertEquals(3, service.selectList(new ImportLogQuery()).size());
            } finally {
                PageHelper.clearPage();
                SecurityContextHolder.remove();
            }
        }
    }

    /**
     * 创建当前页面的字段值授权分支。
     *
     * @param fieldCode 字段编码
     * @param dataType 字段类型
     * @param operator 比较运算符
     * @param value 允许的字段值
     * @return 允许全部部门范围并附加字段条件的角色分支
     */
    private DataScopePermissionBranch branch(String fieldCode, String dataType, String operator, String value) {
        DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
        condition.setPageId(10L);
        condition.setFieldCode(fieldCode);
        condition.setDataType(dataType);
        condition.setOperator(operator);
        condition.setValueType("FIXED");
        condition.setValues(List.of(value));
        DataScopePermissionBranch branch = new DataScopePermissionBranch();
        branch.setAllData(true);
        branch.getConditions().add(condition);
        return branch;
    }

    /**
     * 设置可信登录快照，仅授予业务类型列的展示权限以验证隐藏列仍参与字段值过滤。
     *
     * @param branches 用户的完整角色授权分支
     */
    private void login(List<DataScopePermissionBranch> branches) {
        LoginUser user = new LoginUser();
        user.setUserid(99L);
        user.setUsername("operator");
        DataScopePermission permission = new DataScopePermission();
        permission.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
        permission.setUserId(99L);
        permission.setBranches(branches);
        user.setDataPermission(permission);
        SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
        SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:10");
        SecurityContextHolder.set(SecurityConstants.COLUMN_PERMISSION_SCOPES,
                Map.of("100:200:10", List.of("businessType")));
    }
}
