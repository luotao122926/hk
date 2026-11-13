package com.hk.common.security.auth.service;

import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.security.auth.JwtUtils;
import com.hk.common.core.web.ServletUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.web.IpUtils;
import com.hk.common.core.utils.id.IdUtils;
import com.hk.common.redis.service.RedisService;
import com.hk.common.security.auth.utils.SecurityUtils;
import com.hk.common.security.auth.model.LoginIdentity;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 基于登录身份契约管理令牌和共享会话缓存。
 *
 * @author hk
 * @date 2026-11-13 16:00:00
 */
@Component
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class TokenService {

    /**
     * 每秒包含的毫秒数。
     */
    protected static final long MILLIS_SECOND = 1000;

    /**
     * 每分钟包含的毫秒数。
     */
    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    /**
     * 会话提前续期阈值，单位为毫秒。
     */
    private final static Long TOKEN_REFRESH_THRESHOLD_MINUTES = CacheConstants.REFRESH_TIME * MILLIS_MINUTE;

    /**
     * 令牌服务日志。
     */
    private static final Logger log = LoggerFactory.getLogger(TokenService.class);

    /**
     * 会话有效期，单位为分钟。
     */
    private final static long TOKEN_EXPIRE_TIME = CacheConstants.EXPIRATION;

    /**
     * 登录会话缓存键前缀。
     */
    private final static String ACCESS_TOKEN = CacheConstants.LOGIN_TOKEN_KEY;

    @Resource
    private RedisService redisService;

    /**
     * 创建令牌，并将调用方提供的具体登录对象写入缓存。
     *
     * @param loginUser 登录身份
     * @return 令牌、有效期和租户信息
     */
    public Map<String, Object> createToken(LoginIdentity loginUser) {
        String token = IdUtils.fastUUID();
        Long userId = loginUser.getSysUser().getId();
        String userName = loginUser.getSysUser().getUserName();
        loginUser.setToken(token);
        loginUser.setUserid(userId);
        loginUser.setUsername(userName);
        loginUser.setIpaddr(IpUtils.getIpAddr());
        refreshToken(loginUser);

        Map<String, Object> claimsMap = new HashMap<>();
        claimsMap.put(SecurityConstants.USER_KEY, token);
        claimsMap.put(SecurityConstants.DETAILS_USER_ID, userId);
        claimsMap.put(SecurityConstants.DETAILS_USERNAME, userName);

        Map<String, Object> rspMap = new HashMap<>();
        rspMap.put("access_token", JwtUtils.createToken(claimsMap));
        rspMap.put("expires_in", TOKEN_EXPIRE_TIME);
        rspMap.put("default_tenant_id", loginUser.getDefaultTenantId());
        rspMap.put("tenant_ids", loginUser.getTenantIds());
        return rspMap;
    }

    /**
     * 获取用户身份信息
     *
     * @return 用户信息
     */
    public LoginIdentity getLoginUser() {
        return getLoginUser(ServletUtils.getRequest());
    }

    /**
     * 刷新已分配会话标识的登录身份。
     *
     * @param loginUser 登录身份
     */
    public void setLoginUser(LoginIdentity loginUser) {
        if (StringUtils.isNotNull(loginUser) && StringUtils.isNotEmpty(loginUser.getToken())) {
            refreshToken(loginUser);
        }
    }

    /**
     * 获取用户身份信息
     *
     * @param request 当前请求
     * @return 用户信息
     */
    public LoginIdentity getLoginUser(HttpServletRequest request) {
        String token = SecurityUtils.getToken(request);
        return getLoginUser(token);
    }

    /**
     * 根据请求获取调用方指定类型的登录身份。
     *
     * @param request 当前请求
     * @param type 登录身份实现类型
     * @param <T> 登录身份类型
     * @return 登录身份，不存在时为空
     */
    public <T extends LoginIdentity> T getLoginUser(HttpServletRequest request, Class<T> type) {
        return type.cast(getLoginUser(request));
    }

    /**
     * 获取用户身份信息
     *
     * @param token 访问令牌
     * @return 用户信息
     */
    public LoginIdentity getLoginUser(String token) {
        LoginIdentity user = null;
        try {
            if (StringUtils.isNotEmpty(token)) {
                String userkey = JwtUtils.getUserKey(token);
                user = redisService.getCacheObject(getTokenKey(userkey));
                return user;
            }
        } catch (Exception e) {
            log.error("获取用户信息异常'{}'", e.getMessage());
        }
        return user;
    }

    /**
     * 删除令牌对应的登录缓存。
     *
     * @param token 访问令牌
     */
    public void delLoginUser(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String userkey = JwtUtils.getUserKey(token);
            redisService.deleteObject(getTokenKey(userkey));
        }
    }

    /**
     * 验证令牌有效期，相差不足120分钟，自动刷新缓存
     *
     * @param loginUser 登录用户
     */
    public void verifyToken(LoginIdentity loginUser) {
        long expireTime = loginUser.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= TOKEN_REFRESH_THRESHOLD_MINUTES) {
            refreshToken(loginUser);
        }
    }

    /**
     * 直接更新登录缓存及令牌有效期。
     *
     * @param loginUser 登录信息
     */
    public void refreshToken(LoginIdentity loginUser) {
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(loginUser.getLoginTime() + TOKEN_EXPIRE_TIME * MILLIS_MINUTE);
        String userKey = getTokenKey(loginUser.getToken());
        redisService.setCacheObject(userKey, loginUser, TOKEN_EXPIRE_TIME, TimeUnit.MINUTES);
    }

    /**
     * 构建登录会话的缓存键。
     *
     * @param token 会话标识
     * @return 登录缓存键
     */
    private String getTokenKey(String token) {
        return ACCESS_TOKEN + token;
    }
}
