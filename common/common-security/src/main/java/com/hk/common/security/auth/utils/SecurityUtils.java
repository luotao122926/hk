package com.hk.common.security.auth.utils;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.TokenConstants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.security.context.SecurityContextHolder;
import com.hk.common.core.web.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.auth.model.LoginIdentity;
import com.hk.common.security.permission.model.PermissionResource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 权限获取工具类
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
public class SecurityUtils {
    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return SecurityContextHolder.getUserId();
    }

    /**
     * 获取用户名称
     */
    public static String getUsername() {
        return SecurityContextHolder.getUserName();
    }

    /**
     * 获取用户key
     */
    public static String getUserKey() {
        return SecurityContextHolder.getUserKey();
    }

    /**
     * 获取当前安全契约表示的登录身份。
     *
     * @return 登录身份，不存在时为空
     */
    public static LoginIdentity getLoginUser() {
        return SecurityContextHolder.get(SecurityConstants.LOGIN_USER, LoginIdentity.class);
    }

    /**
     * 获取调用方明确指定的登录实现，安全组件不依赖业务用户类型。
     *
     * @param type 登录身份实现类型
     * @param <T> 登录身份类型
     * @return 当前登录身份，不存在时为空
     */
    public static <T extends LoginIdentity> T getLoginUser(Class<T> type) {
        return type.cast(getLoginUser());
    }

    /**
     * 获取从当前用户 Redis 会话恢复的权限资源树。
     *
     * @return 登录会话权限资源树
     */
    public static PermissionResource getPermissionResource() {
        return SecurityContextHolder.get(SecurityConstants.PERMISSION_RESOURCE, PermissionResource.class);
    }

    /**
     * 获取请求token
     */
    public static String getToken() {
        return getToken(ServletUtils.getRequest());
    }

    /**
     * 根据request获取请求token
     */
    public static String getToken(HttpServletRequest request) {
        // 从header获取token标识
        String token = request.getHeader(SecurityConstants.AUTHORIZATION_HEADER);
        return replaceTokenPrefix(token);
    }

    /**
     * 裁剪token前缀
     */
    public static String replaceTokenPrefix(String token) {
        // 如果前端设置了令牌前缀，则裁剪掉前缀
        if (StringUtils.isNotEmpty(token) && token.startsWith(TokenConstants.PREFIX)) {
            token = token.replaceFirst(TokenConstants.PREFIX, "");
        }
        return token;
    }

    /**
     * 是否为管理员
     *
     * @return 结果
     */
    public static boolean isAdmin() {
        return isAdmin(getUserId());
    }

    /**
     * 是否为管理员
     *
     * @param userId 用户ID
     * @return 结果
     */
    public static boolean isAdmin(Long userId) {
        return UserConstants.isAdmin(userId);
    }

    /**
     * 生成BCryptPasswordEncoder密码
     *
     * @param password 密码
     * @return 加密字符串
     */
    public static String encryptPassword(String password) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.encode(password);
    }

    /**
     * 判断密码是否相同
     *
     * @param rawPassword     真实密码
     * @param encodedPassword 加密后字符
     * @return 结果
     */
    public static boolean matchesPassword(String rawPassword, String encodedPassword) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
