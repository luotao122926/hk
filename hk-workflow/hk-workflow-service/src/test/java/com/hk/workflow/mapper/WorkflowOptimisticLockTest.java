package com.hk.workflow.mapper;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.hk.common.datasource.config.MybatisPlusAutoConfiguration;
import com.hk.workflow.domain.WorkflowFormVersion;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证公共自动配置下表单版本更新的真实 SQL 参数绑定和并发冲突结果。
 *
 * @author hk
 * @date 2026-10-08 13:56:18
 */
class WorkflowOptimisticLockTest {

    /**
     * 验证原始版本参数可绑定，更新成功后版本递增，旧版本更新返回零行。
     *
     * @throws Exception 数据源模拟或 SQL 执行失败时抛出
     */
    @Test
    void shouldBindOriginalVersionAndReportStaleUpdate() throws Exception {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(connection.getAutoCommit()).thenReturn(true);
        when(statement.getUpdateCount()).thenReturn(1, 0);

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(MybatisPlusAutoConfiguration.class)) {
            MybatisConfiguration configuration = new MybatisConfiguration();
            configuration.setEnvironment(new Environment("optimistic-lock-test",
                    new JdbcTransactionFactory(), dataSource));
            configuration.addInterceptor(context.getBean(MybatisPlusInterceptor.class));
            configuration.addMapper(WorkflowFormVersionMapper.class);
            SqlSessionFactory factory = new MybatisSqlSessionFactoryBuilder().build(configuration);

            try (SqlSession session = factory.openSession(true)) {
                WorkflowFormVersionMapper mapper = session.getMapper(WorkflowFormVersionMapper.class);
                WorkflowFormVersion draft = new WorkflowFormVersion();
                draft.setId(101L);
                draft.setVersion(3);

                assertEquals(1, mapper.updateById(draft));
                assertEquals(4, draft.getVersion());

                WorkflowFormVersion staleDraft = new WorkflowFormVersion();
                staleDraft.setId(101L);
                staleDraft.setVersion(3);
                assertEquals(0, mapper.updateById(staleDraft));

                var mappedStatement = configuration.getMappedStatement(
                        WorkflowFormVersionMapper.class.getName() + ".updateById");
                var parameters = new HashMap<String, Object>();
                parameters.put("et", draft);
                parameters.put("MP_OPTLOCK_VERSION_ORIGINAL", 3);
                var boundSql = mappedStatement.getBoundSql(parameters);
                assertTrue(boundSql.getSql().matches("(?s).*version\\s*=\\s*\\?.*"));
                int versionParameterIndex = 0;
                for (int index = 0; index < boundSql.getParameterMappings().size(); index++) {
                    if ("MP_OPTLOCK_VERSION_ORIGINAL".equals(
                            boundSql.getParameterMappings().get(index).getProperty())) {
                        versionParameterIndex = index + 1;
                    }
                }
                assertTrue(versionParameterIndex > 0);
                verify(statement, times(2)).setInt(versionParameterIndex, 3);
            }
        }
    }
}
