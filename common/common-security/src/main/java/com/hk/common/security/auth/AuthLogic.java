package com.hk.common.security.auth;

import com.hk.common.core.exception.auth.NotLoginException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.security.auth.service.TokenService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.security.auth.model.LoginIdentity;

/**
 * 令牌认证与会话有效期校验辅助类。
 *
 * @author hk
 * @date 2026-10-15 13:46:10
 */
public class AuthLogic {

    public TokenService tokenService = SpringUtils.getBean(TokenService.class);

    /**
     * 注销当前请求携带的令牌。
     */
    public void logout() {
        String token = SecurityUtils.getToken();
        if (token != null) {
            logoutByToken(token);
        }
    }

    /**
     * 删除指定令牌对应的登录缓存。
     *
     * @param token 访问令牌
     */
    public void logoutByToken(String token) {
        tokenService.delLoginUser(token);
    }

    /**
     * 校验当前请求是否已登录。
     *
     * @throws NotLoginException 令牌或登录上下文缺失时抛出
     */
    public void checkLogin() {
        getLoginUser();
    }

    /**
     * 获取并校验当前请求的登录用户。
     *
     * @return 当前登录用户
     * @throws NotLoginException 令牌或登录上下文缺失时抛出
     */
    public LoginIdentity getLoginUser() {
        String token = SecurityUtils.getToken();
        if (token == null) {
            throw new NotLoginException("No token was provided");
        }
        LoginIdentity loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new NotLoginException("Invalid token");
        }
        return loginUser;
    }

    /**
     * 根据令牌读取登录缓存。
     *
     * @param token 访问令牌
     * @return 登录用户，缓存不存在时返回空
     */
    public LoginIdentity getLoginUser(String token) {
        return tokenService.getLoginUser(token);
    }

    /**
     * 检查登录有效期并按现有阈值续期。
     *
     * @param loginUser 登录用户
     */
    public void verifyLoginUserExpire(LoginIdentity loginUser) {
        tokenService.verifyToken(loginUser);
    }
}
