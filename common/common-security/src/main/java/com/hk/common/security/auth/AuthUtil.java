package com.hk.common.security.auth;

import com.hk.common.security.auth.model.LoginIdentity;

/**
 * 令牌认证工具类。
 *
 * @author hk
 * @date 2026-10-15 13:46:10
 */
public class AuthUtil {

    /**
     * 共享的令牌认证处理器。
     */
    public static AuthLogic authLogic = new AuthLogic();

    /**
     * 注销当前请求携带的令牌。
     */
    public static void logout() {
        authLogic.logout();
    }

    /**
     * 删除指定令牌对应的登录缓存。
     *
     * @param token 访问令牌
     */
    public static void logoutByToken(String token) {
        authLogic.logoutByToken(token);
    }

    /**
     * 校验当前请求的登录状态。
     */
    public static void checkLogin() {
        authLogic.checkLogin();
    }

    /**
     * 根据令牌获取登录用户。
     *
     * @param token 访问令牌
     * @return 登录用户，缓存不存在时返回空
     */
    public static LoginIdentity getLoginUser(String token) {
        return authLogic.getLoginUser(token);
    }

    /**
     * 检查登录有效期并按现有阈值续期。
     *
     * @param loginUser 登录用户
     */
    public static void verifyLoginUserExpire(LoginIdentity loginUser) {
        authLogic.verifyLoginUserExpire(loginUser);
    }
}
