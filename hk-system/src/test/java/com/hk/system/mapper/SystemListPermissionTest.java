package com.hk.system.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.PageInterceptor;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.context.SecurityContextHolder;
import com.hk.common.core.model.DataPermissionConditionSnapshot;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.model.DataScopePermissionBranch;
import com.hk.common.core.mybatis.mapper.BaseSql;
import com.hk.common.file.log.FileOperationLog;
import com.hk.common.file.log.FileOperationLogQuery;
import com.hk.common.file.log.FileOperationLogService;
import com.hk.common.file.mapper.FileOperationLogMapper;
import com.hk.common.security.permission.DataPermissionSqlInterceptor;
import com.hk.common.security.permission.DataPermissionSqlUtils;
import com.hk.system.api.model.LoginUser;
import com.hk.system.domain.Post;
import com.hk.system.domain.dto.PostDTO;
import com.hk.system.service.impl.PostServiceImpl;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 系统列表列值权限与辅助查询隔离回归测试。
 */
class SystemListPermissionTest {

    /**
     * 验证文件日志转换视图后仍保留数据库权限过滤后的分页总数。
     */
    @Test
    void preservesFileLogPaginationDuringViewConversion() {
        FileOperationLogMapper mapper = mock(FileOperationLogMapper.class);
        Page<FileOperationLog> source = new Page<>(2, 1);
        source.setTotal(5);
        FileOperationLog row = new FileOperationLog();
        row.setId(2L);
        source.add(row);
        FileOperationLogQuery query = new FileOperationLogQuery();
        when(mapper.selectFileOperationLogList(query)).thenReturn(source);
        StaticListableBeanFactory factory = new StaticListableBeanFactory(Map.of("mapper", mapper));
        FileOperationLogService service = new FileOperationLogService(factory.getBeanProvider(FileOperationLogMapper.class));
        var result = service.selectList(query);
        assertEquals(5, new PageInfo<>(result).getTotal());
        assertEquals(2, new PageInfo<>(result).getPageNum());
        assertEquals(2L, result.get(0).getId());
    }

    /**
     * 验证隐藏列仍参与过滤、分页总数受控，辅助下拉查询不继承主查询作用域。
     *
     * @throws Exception 映射加载或数据库执行失败时抛出
     */
    @Test
    void filtersMainListBeforePaginationWithoutFilteringOptions() throws Exception {
        var source = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL", "sa", "");
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("permission-test", new JdbcTransactionFactory(), source));
        configuration.addInterceptor(new PageInterceptor());
        configuration.addInterceptor(new DataPermissionSqlInterceptor());
        BaseSql.register(configuration);
        String resource = "mapper/system/PostMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }
        try (var session = new MybatisSqlSessionFactoryBuilder().build(configuration).openSession()) {
            try (var statement = session.getConnection().createStatement()) {
                statement.execute("""
                        create table sys_post (id bigint primary key, post_code varchar(30),
                        post_name varchar(30), post_sort int, status varchar(1), create_by varchar(64),
                        create_time timestamp, update_by varchar(64), update_time timestamp, remark varchar(500))
                        """);
                statement.execute("insert into sys_post(id,post_code,post_name,status) values (1,'A','岗位A','0'),(2,'B','岗位B','1')");
            }
            PostMapper mapper = session.getMapper(PostMapper.class);
            PostServiceImpl service = new PostServiceImpl();
            ReflectionTestUtils.setField(service, "baseMapper", mapper);
            ReflectionTestUtils.setField(service, "postMapper", mapper);
            ReflectionTestUtils.setField(service, "permissionQueryExecutor", new DataPermissionSqlUtils.QueryExecutor());
            DataPermissionConditionSnapshot condition = new DataPermissionConditionSnapshot();
            condition.setPageId(10L);
            condition.setFieldCode("status");
            condition.setDataType("STRING");
            condition.setOperator("EQ");
            condition.setValueType("FIXED");
            condition.setValues(List.of("0"));
            DataScopePermissionBranch branch = new DataScopePermissionBranch();
            branch.setAllData(true);
            branch.getConditions().add(condition);
            DataScopePermission permission = new DataScopePermission();
            permission.setFormatVersion(DataScopePermission.CURRENT_FORMAT_VERSION);
            permission.setUserId(99L);
            permission.setBranches(List.of(branch));
            LoginUser user = new LoginUser();
            user.setUserid(99L);
            user.setDataPermission(permission);
            SecurityContextHolder.set(SecurityConstants.LOGIN_USER, user);
            SecurityContextHolder.set(SecurityConstants.REQUEST_PERMISSION_SCOPE, "100:200:10");
            SecurityContextHolder.set(SecurityConstants.COLUMN_PERMISSION_SCOPES,
                    Map.of("100:200:10", List.of("postName")));
            PageHelper.startPage(1, 1);
            List<Post> rows = service.selectPostList(new PostDTO());
            assertEquals(List.of(1L), rows.stream().map(Post::getId).toList());
            assertEquals(1, new PageInfo<>(rows).getTotal());
            assertEquals(2, service.selectPostAll().size());
            permission.setBranches(List.of());
            assertEquals(2, service.selectPostList(new PostDTO()).size());
            Post single = new Post();
            single.setPostCode("C");
            single.setPostName("代码主键单条");
            assertTrue(service.save(single));
            assertNotNull(single.getId());
            assertEquals("C", mapper.selectById(single.getId()).getPostCode());
            Post batch = new Post();
            batch.setPostCode("D");
            batch.setPostName("代码主键批量");
            assertTrue(service.saveBatch(List.of(batch)));
            assertNotNull(batch.getId());
            assertNotEquals(single.getId(), batch.getId());
            assertEquals("D", mapper.selectById(batch.getId()).getPostCode());
            batch.setPostName("批量更新");
            assertTrue(service.updateBatchById(List.of(batch)));
            assertEquals("批量更新", mapper.selectById(batch.getId()).getPostName());
            assertEquals(1, mapper.deleteById(batch.getId()));
            assertNull(mapper.selectById(batch.getId()));
        } finally {
            PageHelper.clearPage();
            SecurityContextHolder.remove();
        }
    }
}
