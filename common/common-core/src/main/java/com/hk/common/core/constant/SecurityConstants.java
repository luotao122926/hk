package com.hk.common.core.constant;

/**
 * 权限相关通用常量
 *
 * @author hk
 */
public class SecurityConstants {
    /**
     * 用户ID字段
     */
    public static final String DETAILS_USER_ID = "user_id";

    /**
     * 用户名字段
     */
    public static final String DETAILS_USERNAME = "username";

    /**
     * 授权信息字段
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";

    /**
     * 请求来源
     */
    public static final String FROM_SOURCE = "from-source";

    /**
     * 内部请求
     */
    public static final String INNER = "inner";

    /**
     * 用户标识
     */
    public static final String USER_KEY = "user_key";

    /**
     * 登录用户
     */
    public static final String LOGIN_USER = "login_user";

    /**
     * 当前请求的完整权限资源树。
     */
    public static final String PERMISSION_RESOURCE = "permission_resource";

    /**
     * 按系统、菜单和页面标识分组的列权限。
     */
    public static final String COLUMN_PERMISSION_SCOPES = "column_permission_scopes";

    /**
     * 当前请求的系统、菜单、页面组合键，用于从登录快照取得数据权限。
     */
    public static final String REQUEST_PERMISSION_SCOPE = "request_permission_scope";

    /**
     * 角色权限
     */
    public static final String ROLE_PERMISSION = "role_permission";

}
