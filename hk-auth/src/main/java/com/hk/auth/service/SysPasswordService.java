package com.hk.auth.service;

import com.hk.common.core.constant.CacheConstants;
import com.hk.common.core.constant.Constants;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.redis.service.RedisService;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.domain.vo.SysUserVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 登录密码校验服务。
 *
 * @author hk
 * @date 2026-08-14 16:39:55
 */
@Component
public class SysPasswordService {

    private final int maxRetryCount = CacheConstants.PASSWORD_MAX_RETRY_COUNT;
    private final Long lockTime = CacheConstants.PASSWORD_LOCK_TIME;

    @Resource
    private RedisService redisService;

    @Resource
    private SysRecordLogService recordLogService;

    /**
     * 登录账户密码错误次数缓存键名
     *
     * @param username 用户名
     * @return 缓存键 key
     */
    private String getCacheKey(String username) {
        return CacheConstants.PWD_ERR_CNT_KEY + username;
    }

    /**
     * 校验用户密码及密码错误次数。
     *
     * @param user     登录用户
     * @param password 待校验密码
     * @param loginIp  登录地址
     */
    public void validate(SysUserVO user, String password, String loginIp) {
        String username = user.getUserName();
        Integer retryCount = redisService.getCacheObject(getCacheKey(username));
        if (retryCount == null) {
            retryCount = 0;
        }

        if (retryCount >= maxRetryCount) {
            String errMsg = String.format("密码输入错误%s次，账户锁定%s分钟", maxRetryCount, lockTime);
            recordLogService.recordLoginInfor(username, Constants.LOGIN_FAIL, errMsg, loginIp);
            throw new ServiceException(errMsg);
        }

        if (!matches(user, password)) {
            retryCount = retryCount + 1;
            recordLogService.recordLoginInfor(
                    username,
                    Constants.LOGIN_FAIL,
                    String.format("密码输入错误%s次", retryCount),
                    loginIp
            );
            redisService.setCacheObject(getCacheKey(username), retryCount, lockTime, TimeUnit.MINUTES);
            throw new ServiceException("用户不存在或密码错误");
        }

        clearLoginRecordCache(username);
    }

    public boolean matches(SysUserVO user, String rawPassword) {
        return SecurityUtils.matchesPassword(rawPassword, user.getPassword());
    }

    public void clearLoginRecordCache(String loginName) {
        if (redisService.hasKey(getCacheKey(loginName))) {
            redisService.deleteObject(getCacheKey(loginName));
        }
    }
}
