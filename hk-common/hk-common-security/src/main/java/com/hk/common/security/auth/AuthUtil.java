package com.hk.common.security.auth;

import com.hk.common.security.annotation.RequiresRoles;
import com.hk.system.api.model.LoginUser;

/**
 * 令牌认证工具类。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
public class AuthUtil {
    public static AuthLogic authLogic = new AuthLogic();

    public static void logout() {
        authLogic.logout();
    }

    public static void logoutByToken(String token) {
        authLogic.logoutByToken(token);
    }

    public static void checkLogin() {
        authLogic.checkLogin();
    }

    public static LoginUser getLoginUser(String token) {
        return authLogic.getLoginUser(token);
    }

    public static void verifyLoginUserExpire(LoginUser loginUser) {
        authLogic.verifyLoginUserExpire(loginUser);
    }

    public static boolean hasRole(String role) {
        return authLogic.hasRole(role);
    }

    public static void checkRole(String role) {
        authLogic.checkRole(role);
    }

    public static void checkRole(RequiresRoles roles) {
        authLogic.checkRole(roles);
    }

    public static void checkRoleAnd(String... roles) {
        authLogic.checkRoleAnd(roles);
    }

    public static void checkRoleOr(String... roles) {
        authLogic.checkRoleOr(roles);
    }
}
