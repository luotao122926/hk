package com.hk.common.security.permission;

import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

/**
 * 在 PageHelper 外层改写业务查询，COUNT 和分页共享已过滤的 SQL。
 *
 * @author hk
 * @date 2026-10-15 14:00:00
 */
@Intercepts({
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class}),
        @Signature(type = Executor.class, method = "query",
                args = {MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class})
})
public class DataPermissionSqlInterceptor implements Interceptor {

    /**
     * 查询 SQL 改写器。
     */
    private final DataPermissionSqlRewriter rewriter = new DataPermissionSqlRewriter();

    /**
     * 改写当前查询独有的 SQL 和缓存键，不修改共享映射声明。
     *
     * @param invocation 查询调用
     * @return 查询结果
     * @throws Throwable 查询异常
     */
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement statement = (MappedStatement) args[0];
        DataPermissionContext.QueryScope scope = DataPermissionContext.currentQuery();
        if (statement.getSqlCommandType() != SqlCommandType.SELECT
                || scope == null || scope.configuration != statement.getConfiguration()
                || !scope.statementId.equals(statement.getId())) {
            return invocation.proceed();
        }
        BoundSql original = args.length == 6 ? (BoundSql) args[5] : statement.getBoundSql(args[1]);
        BoundSql rewritten = rewriter.rewrite(statement.getConfiguration(), original, statement.getResultMaps(),
                scope.mainEntity, scope.mainAlias, scope.fieldMappings);
        scope.executed = true;
        if (rewritten == original) {
            return invocation.proceed();
        }
        MappedStatement.Builder builder = new MappedStatement
                .Builder(statement.getConfiguration(), statement.getId(), parameter -> rewritten, statement.getSqlCommandType())
                .resource(statement.getResource())
                .fetchSize(statement.getFetchSize())
                .timeout(statement.getTimeout())
                .statementType(statement.getStatementType())
                .resultSetType(statement.getResultSetType())
                .parameterMap(statement.getParameterMap())
                .resultMaps(statement.getResultMaps())
                .cache(statement.getCache())
                .flushCacheRequired(statement.isFlushCacheRequired())
                .useCache(statement.isUseCache())
                .resultOrdered(statement.isResultOrdered())
                .keyGenerator(statement.getKeyGenerator())
                .databaseId(statement.getDatabaseId())
                .lang(statement.getLang());
        args[0] = builder.build();
        if (args.length == 6) {
            args[5] = rewritten;
            args[4] = ((Executor) invocation.getTarget()).createCacheKey(
                    (MappedStatement) args[0], args[1], (RowBounds) args[2], rewritten);
        }
        return invocation.proceed();
    }

}
