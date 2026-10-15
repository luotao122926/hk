package com.hk.common.security.permission;

import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopePermission;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Objects;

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
     * 将权限拼接到业务指定的查询层；用于自定义 SqlSource，在 PageHelper 前调用。
     * 字段表达式必须由后端静态定义，不能来自请求参数。派生表需要暴露主表归属字段，
     * 且业务应在聚合、限制行数前完成部门范围过滤，不得用本方法过滤已经分页的数据。
     *
     * @param configuration 当前会话配置
     * @param source 待过滤的业务查询
     * @param mainEntity 已注册的主表实体，提供部门与本人字段映射
     * @param mainAlias 当前查询层的主表或派生表别名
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
         * @param source 已过滤查询
         */
        private FilteredBoundSql(Configuration configuration, BoundSql source) {
            super(configuration, source.getSql(), source.getParameterMappings(), source.getParameterObject());
            source.getAdditionalParameters().forEach(this::setAdditionalParameter);
            permission = DataPermissionSqlRewriter.currentUser().getDataPermission();
            pageId = DataPermissionContext.getPageId();
        }
    }
}
