package com.hk.common.security.permission;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.core.exception.ServiceException;
import org.apache.ibatis.session.Configuration;

import java.util.Map;

/**
 * 从用户上下文取得当前查询的页面权限，不维护接口级 SQL 启用状态。
 *
 * @author hk
 * @date 2026-10-14 13:30:00
 */
public final class DataPermissionContext {

    /**
     * 当前线程正在执行的明确主查询，不向异步任务自动传播。
     */
    private static final ThreadLocal<QueryScope> QUERY_SCOPE = new ThreadLocal<>();

    /**
     * 禁止实例化线程上下文工具。
     */
    private DataPermissionContext() {
    }

    /**
     * 读取当前查询作用域，仅由权限执行器和拦截器使用。
     *
     * @return 当前作用域，未启用时为空
     */
    static QueryScope currentQuery() {
        return QUERY_SCOPE.get();
    }

    /**
     * 设置或恢复指定查询作用域，空值时移除线程状态。
     *
     * @param scope 当前作用域，空值表示清理
     */
    static void setQuery(QueryScope scope) {
        if (scope == null) {
            QUERY_SCOPE.remove();
        } else {
            QUERY_SCOPE.set(scope);
        }
    }

    /**
     * 从当前请求上下文取得已授权页面，系统、菜单和页面必须完整匹配登录权限。
     *
     * @return 页面标识，未指定页面时返回空
     * @throws ServiceException 请求指定的页面不在登录权限中时抛出
     */
    public static Long getPageId() {
        String scopeKey = SecurityContextHolder.get(SecurityConstants.REQUEST_PERMISSION_SCOPE);
        if (scopeKey.isBlank()) {
            return null;
        }
        Map<?, ?> scopes = SecurityContextHolder.get(SecurityConstants.COLUMN_PERMISSION_SCOPES, Map.class);
        if (scopes == null || !scopes.containsKey(scopeKey)) {
            throw new ServiceException("当前请求没有对应的系统、菜单、页面权限");
        }
        String[] scopeIds = scopeKey.split(":");
        try {
            if (scopeIds.length == 3) {
                long pageId = Long.parseLong(scopeIds[2]);
                if (pageId > 0) {
                    return pageId;
                }
            }
        } catch (NumberFormatException ex) {
            throw new ServiceException("页面权限上下文不合法");
        }
        throw new ServiceException("页面权限上下文不完整");
    }

    /**
     * 单次主查询的定位及可信字段映射；外层作用域由调用方在 finally 中恢复。
     *
     * @author hk
     * @date 2026-10-15 16:00:00
     */
    static final class QueryScope {

        /**
         * 主查询所属会话配置。
         */
        final Configuration configuration;

        /**
         * 完整主查询标识。
         */
        final String statementId;

        /**
         * 显式指定的主实体。
         */
        final Class<?> mainEntity;

        /**
         * 显式指定的查询层别名。
         */
        final String mainAlias;

        /**
         * 本次调用的只读字段映射。
         */
        final Map<String, String> fieldMappings;

        /**
         * 回调是否实际执行过目标查询，仅用于发现回调配置错误，不用于跳过后续过滤。
         */
        boolean executed;

        /**
         * 创建只在当前同步回调内有效的主查询作用域。
         *
         * @param configuration 所属会话配置
         * @param statementId   完整主查询标识
         * @param mainEntity    显式主实体
         * @param mainAlias     显式查询层别名
         * @param fieldMappings 后端字段表达式映射
         */
        QueryScope(Configuration configuration, String statementId, Class<?> mainEntity,
                   String mainAlias, Map<String, String> fieldMappings) {
            this.configuration = configuration;
            this.statementId = statementId;
            this.mainEntity = mainEntity;
            this.mainAlias = mainAlias;
            this.fieldMappings = fieldMappings;
        }
    }

}
