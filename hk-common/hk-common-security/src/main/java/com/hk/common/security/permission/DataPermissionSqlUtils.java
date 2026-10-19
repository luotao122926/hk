package com.hk.common.security.permission;

import com.github.pagehelper.PageHelper;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopePermission;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.session.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * 为自定义查询提供与自动拦截一致的权限拼接能力，仅标记本次生成的查询。
 *
 * @author hk
 * @date 2026-10-15 14:00:00
 */
public final class DataPermissionSqlUtils {

    /**
     * 禁止实例化 SQL 工具。
     */
    private DataPermissionSqlUtils() {
    }

    /**
     * 精确使用当前查询的业务映射，没有显式映射时按查询投影及结果映射解析字段。
     *
     * @param statement 当前主查询
     * @param source    原始查询
     * @param rewriter  当前拦截器复用的改写器
     * @return 当前查询对应的权限 SQL
     */
    static BoundSql rewrite(MappedStatement statement, BoundSql source, DataPermissionSqlRewriter rewriter) {
        if (isFiltered(source)) {
            return source;
        }
        DataPermissionContext.QueryScope scope = DataPermissionContext.currentQuery();
        if (scope == null || scope.configuration != statement.getConfiguration()
                || !scope.statementId.equals(statement.getId())) {
            return source;
        }
        return rewriter.rewrite(statement.getConfiguration(), source, statement.getResultMaps(),
                scope.mainEntity, scope.mainAlias, scope.fieldMappings);
    }

    /**
     * 将权限拼接到业务指定的查询层；用于自定义 SqlSource，在 PageHelper 前调用。
     * 字段表达式必须由后端静态定义，不能来自请求参数。派生表需要暴露主表归属字段，
     * 且业务应在聚合、限制行数前完成部门范围过滤，不得用本方法过滤已经分页的数据。
     *
     * @param configuration    当前会话配置
     * @param source           待过滤的业务查询
     * @param mainEntity       已注册的主表实体，提供部门与本人字段映射
     * @param mainAlias        当前查询层的主表或派生表别名
     * @param fieldExpressions 后端定义的业务属性与当前查询层表达式映射
     * @return 带参数的权限查询，拦截器不会重复过滤这一实例
     * @throws ServiceException 映射不完整或无法安全生成条件时抛出
     */
    public static BoundSql rewrite(Configuration configuration, BoundSql source, Class<?> mainEntity,
                                   String mainAlias, Map<String, String> fieldExpressions) {
        if (mainEntity == null || fieldExpressions == null) {
            throw new ServiceException("业务 SQL 权限工具必须指定主表实体和字段映射");
        }
        if (isFiltered(source)) {
            return source;
        }
        BoundSql filtered = new DataPermissionSqlRewriter().rewrite(configuration, source, List.of(),
                mainEntity, mainAlias, Map.copyOf(fieldExpressions));
        return new FilteredBoundSql(configuration, filtered);
    }

    /**
     * 只认可本工具创建的查询实例，不接受请求头、参数或接口级跳过标志。
     *
     * @param source 当前查询
     * @return 当前用户和页面已过滤此查询时返回真
     */
    static boolean isFiltered(BoundSql source) {
        if (!(source instanceof FilteredBoundSql filtered)) {
            return false;
        }
        if (filtered.permission != DataPermissionSqlRewriter.currentUser().getDataPermission()
                || !Objects.equals(filtered.pageId, DataPermissionContext.getPageId())) {
            throw new ServiceException("业务权限 SQL 不允许跨用户或页面复用");
        }
        return true;
    }

    /**
     * 核心基础服务的权限查询执行实现，不另建业务服务或全局查询映射注册表。
     *
     * @author hk
     * @date 2026-10-15 16:00:00
     */
    public static final class QueryExecutor implements BaseServiceImpl.PermissionQueryExecutor {

        /**
         * 校验主查询、插件和身份后执行回调；成功、异常及嵌套调用均恢复原作用域。
         *
         * @param configuration 主查询所属会话配置
         * @param mapperType    主查询所属 Mapper 类型
         * @param queryMethod   主查询方法名
         * @param mainEntity    显式主表实体
         * @param mainAlias     显式查询层别名
         * @param fieldMappings 当前调用可信字段映射
         * @param query         主查询回调
         * @param <R>           查询结果类型
         * @return 原查询结果
         */
        @Override
        public <R> R execute(Configuration configuration, Class<?> mapperType, String queryMethod,
                             Class<?> mainEntity, String mainAlias, Map<String, String> fieldMappings,
                             Supplier<R> query) {
            DataPermissionContext.QueryScope previous = DataPermissionContext.currentQuery();
            try {
                if (configuration == null || mapperType == null || !mapperType.isInterface()
                        || queryMethod == null || query == null || fieldMappings == null) {
                    throw new ServiceException("数据权限查询必须指定 Mapper、方法和查询回调");
                }
                DataPermissionMetadata.validateProperty(queryMethod);
                String statementId = mapperType.getName() + "." + queryMethod;
                if (!configuration.hasStatement(statementId)
                        || configuration.getMappedStatement(statementId).getSqlCommandType() != SqlCommandType.SELECT) {
                    throw new ServiceException("数据权限目标查询不存在或不是 SELECT：" + statementId);
                }
                if (configuration.getInterceptors().stream().noneMatch(DataPermissionSqlInterceptor.class::isInstance)) {
                    throw new ServiceException("当前会话工厂未注册数据权限拦截器");
                }
                if ((mainEntity == null) != (mainAlias == null)) {
                    throw new ServiceException("显式主表实体与别名必须同时指定");
                }
                if (mainAlias != null) {
                    DataPermissionMetadata.validateProperty(mainAlias);
                }
                fieldMappings.forEach((field, expression) -> {
                    DataPermissionMetadata.validateProperty(field);
                    if (expression == null || expression.isBlank()) {
                        throw new ServiceException("业务权限字段表达式不能为空：" + field);
                    }
                });
                DataPermissionSqlRewriter.currentUser();
                DataPermissionContext.QueryScope scope = new DataPermissionContext.QueryScope(configuration, statementId,
                        mainEntity, mainAlias, Map.copyOf(fieldMappings));
                DataPermissionContext.setQuery(scope);
                R result = query.get();
                if (!scope.executed) {
                    throw new ServiceException("权限查询回调没有执行指定主查询：" + statementId);
                }
                return result;
            } catch (RuntimeException | Error exception) {
                PageHelper.clearPage();
                throw exception;
            } finally {
                DataPermissionContext.setQuery(previous);
            }
        }
    }

    /**
     * 绑定可信快照与页面的单次查询，不在请求上下文保存全局已过滤状态。
     *
     * @author hk
     * @date 2026-10-15 14:00:00
     */
    private static final class FilteredBoundSql extends BoundSql {

        /**
         * 生成查询时使用的权限快照。
         */
        private final DataScopePermission permission;

        /**
         * 生成查询时使用的页面。
         */
        private final Long pageId;

        /**
         * 复制过滤结果及参数，并记录本次查询的可信身份。
         *
         * @param configuration 当前会话配置
         * @param source        已过滤查询
         */
        private FilteredBoundSql(Configuration configuration, BoundSql source) {
            super(configuration, source.getSql(), source.getParameterMappings(), source.getParameterObject());
            source.getAdditionalParameters().forEach(this::setAdditionalParameter);
            permission = DataPermissionSqlRewriter.currentUser().getDataPermission();
            pageId = DataPermissionContext.getPageId();
        }
    }
}
