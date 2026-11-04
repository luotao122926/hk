package com.hk.auth.service;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.ip.IpUtils;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.redis.service.RedisService;
import com.hk.common.security.utils.SecurityUtils;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.user.domain.dto.UserDTO;
import com.hk.system.api.user.domain.vo.UserVO;
import com.hk.system.api.user.enums.UserStatus;
import com.hk.system.api.model.LoginUser;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 登录校验服务。
 *
 * @author hk
 * @date 2026-08-14 16:39:55
 */
@Slf4j
@Component
public class SysLoginService {

    @Resource
    private RemoteUserService remoteUserService;

    @Resource
    private SysPasswordService passwordService;

    @Resource
    private SysRecordLogService recordLogService;

    @Resource
    private RedisService redisService;

    /**
     * 校验登录凭证并加载登录用户信息。
     *
     * @param username 用户名
     * @param password 登录密码
     * @return 登录用户信息
     */
    public LoginUser login(String username, String password) {
        long loginStartNanos = System.nanoTime();
        String loginIp = IpUtils.getIpAddr();
        if (StringUtils.isAnyBlank(username, password)) {
            recordLogService.recordLoginInfo(username, Constants.LOGIN_FAIL, "用户/密码必须填写", loginIp);
            throw new ServiceException("用户/密码必须填写");
        }
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH) {
            recordLogService.recordLoginInfo(username, Constants.LOGIN_FAIL, "用户密码不在指定范围", loginIp);
            throw new ServiceException("用户密码不在指定范围");
        }
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH) {
            recordLogService.recordLoginInfo(username, Constants.LOGIN_FAIL, "用户名不在指定范围内", loginIp);
            throw new ServiceException("用户名不在指定范围内");
        }

        long userInfoStartNanos = System.nanoTime();
        AjaxResult<LoginUser> userResult = remoteUserService.getUserInfo(username, SecurityConstants.INNER);
        long userInfoMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - userInfoStartNanos);
        if (AjaxResult.FAIL == userResult.getCode()) {
            throw new ServiceException(userResult.getMsg());
        }

        LoginUser userInfo = userResult.getData();
        UserVO user = userInfo.getSysUser();
        if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            recordLogService.recordLoginInfo(username, Constants.LOGIN_FAIL, "对不起，您的账号已被删除", loginIp);
            throw new ServiceException("对不起，您的账号：" + username + " 已被删除");
        }
        if (CommonStatus.DISABLED.getCode().equals(user.getStatus())) {
            recordLogService.recordLoginInfo(username, Constants.LOGIN_FAIL, "用户已停用，请联系管理员", loginIp);
            throw new ServiceException("对不起，您的账号：" + username + " 已停用");
        }

        long passwordStartNanos = System.nanoTime();
        passwordService.validate(user, password, loginIp);
        long passwordMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - passwordStartNanos);
        long asyncSubmitStartNanos = System.nanoTime();
        recordLogService.recordLoginInfo(username, Constants.LOGIN_SUCCESS, "登录成功", loginIp);
        recordLogService.recordUserLogin(user.getId(), loginIp, DateUtils.getNowDate());
        long asyncSubmitMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - asyncSubmitStartNanos);
        long totalMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - loginStartNanos);
        log.info("登录认证分段耗时，username={}，userInfoMs={}，passwordMs={}，asyncSubmitMs={}，totalMs={}",
                username, userInfoMillis, passwordMillis, asyncSubmitMillis, totalMillis);
        return userInfo;
    }

    /**
     * 退出
     */
    public void logout(String loginName) {
        recordLogService.recordLoginInfo(loginName, Constants.LOGOUT, "退出成功", IpUtils.getIpAddr());
    }

    /**
     * 解锁
     */
    public void unlock(String password) {
        String username = SecurityUtils.getUsername();
        if (StringUtils.isEmpty(password)) {
            throw new ServiceException("密码不能为空");
        }

        AjaxResult<LoginUser> userResult = remoteUserService.getUserInfo(username, SecurityConstants.INNER);
        if (AjaxResult.FAIL == userResult.getCode()) {
            throw new ServiceException(userResult.getMsg());
        }

        UserVO user = userResult.getData().getSysUser();
        if (!SecurityUtils.matchesPassword(password, user.getPassword())) {
            throw new ServiceException("密码错误，请重新输入");
        }
    }

    /**
     * 注册
     */
    public void register(String username, String password) {
        if (StringUtils.isAnyBlank(username, password)) {
            throw new ServiceException("用户/密码必须填写");
        }
        if (username.length() < UserConstants.USERNAME_MIN_LENGTH
                || username.length() > UserConstants.USERNAME_MAX_LENGTH) {
            throw new ServiceException("账户长度必须在2到20个字符之间");
        }
        if (password.length() < UserConstants.PASSWORD_MIN_LENGTH
                || password.length() > UserConstants.PASSWORD_MAX_LENGTH) {
            throw new ServiceException("密码长度必须在5到20个字符之间");
        }

        UserDTO sysUser = new UserDTO();
        sysUser.setUserName(username);
        sysUser.setNickName(username);
        sysUser.setPwdUpdateDate(DateUtils.getNowDate());
        sysUser.setPassword(SecurityUtils.encryptPassword(password));
        AjaxResult<Boolean> registerResult = remoteUserService.registerUserInfo(sysUser, SecurityConstants.INNER);
        if (AjaxResult.FAIL == registerResult.getCode()) {
            throw new ServiceException(registerResult.getMsg());
        }
        recordLogService.recordLoginInfo(username, Constants.REGISTER, "注册成功", IpUtils.getIpAddr());
    }
}
