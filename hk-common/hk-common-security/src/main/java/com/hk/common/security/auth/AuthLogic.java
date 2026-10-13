package com.hk.common.security.auth;

import com.hk.common.core.exception.auth.NotLoginException;
import com.hk.common.core.exception.auth.NotRoleException;
import com.hk.common.core.utils.SpringUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.annotation.Logical;
import com.hk.common.security.annotation.RequiresRoles;
import com.hk.common.security.service.TokenService;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.model.LoginUser;
import org.springframework.util.PatternMatchUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * 令牌认证与角色校验辅助类。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
public class AuthLogic {
    private static final String SUPER_ADMIN = "admin";
    public TokenService tokenService = SpringUtils.getBean(TokenService.class);

    public void logout() {
        String token = SecurityUtils.getToken();
        if (token != null) {
            logoutByToken(token);
        }
    }

    public void logoutByToken(String token) {
        tokenService.delLoginUser(token);
    }

    public void checkLogin() {
        getLoginUser();
    }

    public LoginUser getLoginUser() {
        String token = SecurityUtils.getToken();
        if (token == null) {
            throw new NotLoginException("No token was provided");
        }
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new NotLoginException("Invalid token");
        }
        return loginUser;
    }

    public LoginUser getLoginUser(String token) {
        return tokenService.getLoginUser(token);
    }

    public void verifyLoginUserExpire(LoginUser loginUser) {
        tokenService.verifyToken(loginUser);
    }

    public boolean hasRole(String role) {
        return hasRole(getRoleList(), role);
    }

    public void checkRole(String role) {
        if (!hasRole(role)) {
            throw new NotRoleException(role);
        }
    }

    public void checkRole(RequiresRoles annotation) {
        if (annotation.logical() == Logical.AND) {
            checkRoleAnd(annotation.value());
        }
        else {
            checkRoleOr(annotation.value());
        }
    }

    public void checkRoleAnd(String... roles) {
        Set<String> roleList = getRoleList();
        for (String role : roles) {
            if (!hasRole(roleList, role)) {
                throw new NotRoleException(role);
            }
        }
    }

    public void checkRoleOr(String... roles) {
        Set<String> roleList = getRoleList();
        for (String role : roles) {
            if (hasRole(roleList, role)) {
                return;
            }
        }
        if (roles.length > 0) {
            throw new NotRoleException(roles);
        }
    }

    public Set<String> getRoleList() {
        try {
            return getLoginUser().getRoles();
        } catch (Exception e) {
            return new HashSet<>();
        }
    }

    public boolean hasRole(Collection<String> roles, String role) {
        return roles.stream().filter(StringUtils::hasText)
                .anyMatch(value -> SUPER_ADMIN.equals(value) || PatternMatchUtils.simpleMatch(value, role));
    }
}
