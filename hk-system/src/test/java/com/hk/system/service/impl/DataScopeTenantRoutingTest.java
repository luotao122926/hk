package com.hk.system.service.impl;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.aop.DynamicDataSourceAnnotationAdvisor;
import com.baomidou.dynamic.datasource.aop.DynamicDataSourceAnnotationInterceptor;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.hk.system.domain.User;
import com.hk.system.mapper.RoleMapper;
import com.hk.system.mapper.UserMapper;
import com.hk.system.mapper.UserRoleMapper;
import com.hk.system.service.IDataScopeService;
import org.apache.ibatis.datasource.unpooled.UnpooledDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证租户请求中的权限快照读取使用主库真实关联表，完成后恢复业务数据源。
 *
 * @author hk
 * @date 2026-10-15 16:34:00
 */
class DataScopeTenantRoutingTest {

    /**
     * 使用真实 MyBatis-Plus 查询和数据源切面，覆盖成功与异常后的路由恢复。
     *
     * @throws Exception 测试数据库初始化失败
     */
    @Test
    void loadsUserRolesFromPrimaryAndRestoresTenant() throws Exception {
        String databaseId = UUID.randomUUID().toString();
        UnpooledDataSource primary = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:primary_" + databaseId + ";DB_CLOSE_DELAY=-1", "sa", "");
        UnpooledDataSource tenant = new UnpooledDataSource("org.h2.Driver",
                "jdbc:h2:mem:tenant_" + databaseId + ";DB_CLOSE_DELAY=-1", "sa", "");
        try (Connection connection = primary.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table sys_user_role(user_id bigint, role_id bigint)");
            statement.execute("insert into sys_user_role values(99,2)");
        }
        DynamicRoutingDataSource routing = new DynamicRoutingDataSource(List.of());
        routing.setPrimary("primary");
        routing.setStrict(true);
        routing.addDataSource("primary", primary);
        routing.addDataSource("tenant:7", tenant);
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setEnvironment(new Environment("permission-primary", new JdbcTransactionFactory(), routing));
        configuration.addMapper(UserRoleMapper.class);
        SqlSessionFactory factory = new MybatisSqlSessionFactoryBuilder().build(configuration);
        UserMapper userMapper = mock(UserMapper.class);
        User user = new User(99L);
        when(userMapper.selectById(99L)).thenAnswer(invocation -> {
            assertEquals("", DynamicDataSourceContextHolder.peek());
            return user;
        });
        RoleMapper roleMapper = mock(RoleMapper.class);
        when(roleMapper.selectList(any())).thenReturn(List.of());
        DataScopeServiceImpl target = new DataScopeServiceImpl();
        ReflectionTestUtils.setField(target, "userMapper", userMapper);
        ReflectionTestUtils.setField(target, "userRoleMapper", new SqlSessionTemplate(factory).getMapper(UserRoleMapper.class));
        ReflectionTestUtils.setField(target, "roleMapper", roleMapper);
        ProxyFactory proxyFactory = new ProxyFactory(target);
        proxyFactory.addAdvisor(new DynamicDataSourceAnnotationAdvisor(
                new DynamicDataSourceAnnotationInterceptor(true, null), DS.class));
        IDataScopeService service = (IDataScopeService) proxyFactory.getProxy();

        DynamicDataSourceContextHolder.push("tenant:7");
        try {
            assertTrue(service.getDataScope(99L).getBranches().isEmpty());
            assertEquals("tenant:7", DynamicDataSourceContextHolder.peek());
            when(roleMapper.selectList(any())).thenThrow(new IllegalStateException("权限读取失败"));
            assertThrows(IllegalStateException.class, () -> service.getDataScope(99L));
            assertEquals("tenant:7", DynamicDataSourceContextHolder.peek());
        } finally {
            DynamicDataSourceContextHolder.clear();
            routing.destroy();
        }
    }
}
