package com.hk.auth.service;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.UserConstants;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.model.DataScopePermission;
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
import java.util.Objects;

/**
 * 登录校验服务。
 *
 * @author hk
 * @date 2026-11-06 10:46:19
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
     * 先查询基础账号并校验凭证，成功后再加载完整权限及租户上下文。
     *
     * @param username 用户名
     * @param password 登录密码
     * @return 登录用户信息
     * @throws ServiceException 账号或密码无效、上下文加载失败或账号在认证期间变更时抛出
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
        AjaxResult<UserVO> userResult = remoteUserService.getLoginAccount(username, SecurityConstants.INNER);
        long userInfoMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - userInfoStartNanos);
        if (userResult == null || AjaxResult.SUCCESS != userResult.getCode()) {
            if (userResult == null) {
                throw new ServiceException("认证账号查询失败，请重试");
            }
            throw new ServiceException(userResult.getMsg());
        }

        UserVO user = userResult.getData();
        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getPassword())) {
            throw new ServiceException("认证账号信息不完整，请重试");
        }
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
        long contextStartNanos = System.nanoTime();
        AjaxResult<LoginUser> contextResult = remoteUserService.getUserInfo(username, SecurityConstants.INNER);
        if (contextResult == null || AjaxResult.SUCCESS != contextResult.getCode()) {
            throw new ServiceException(contextResult == null ? "登录上下文加载失败，请重试" : contextResult.getMsg());
        }
        LoginUser userInfo = contextResult.getData();
        UserVO currentUser = userInfo == null ? null : userInfo.getSysUser();
        if (currentUser == null || !Objects.equals(user.getId(), currentUser.getId())
                || !Objects.equals(user.getPassword(), currentUser.getPassword())
                || UserStatus.DELETED.getCode().equals(currentUser.getDelFlag())
                || CommonStatus.DISABLED.getCode().equals(currentUser.getStatus())) {
            throw new ServiceException("登录账号信息已变更，请重新登录");
        }
        DataScopePermission dataPermission = userInfo.getDataPermission();
        if (userInfo.getRoles() == null || userInfo.getPermissionResource() == null
                || dataPermission == null || !Objects.equals(user.getId(), dataPermission.getUserId())
                || !Objects.equals(DataScopePermission.CURRENT_FORMAT_VERSION, dataPermission.getFormatVersion())
                || userInfo.getTenantDataSourceKeys() == null) {
            throw new ServiceException("登录权限或租户上下文不完整，请重试");
        }
        long contextMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - contextStartNanos);
        long asyncSubmitStartNanos = System.nanoTime();
        recordLogService.recordLoginInfo(username, Constants.LOGIN_SUCCESS, "登录成功", loginIp);
        recordLogService.recordUserLogin(user.getId(), loginIp, DateUtils.getNowDate());
        long asyncSubmitMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - asyncSubmitStartNanos);
        long totalMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - loginStartNanos);
        log.info("登录认证分段耗时，username={}，accountMs={}，passwordMs={}，contextMs={}，asyncSubmitMs={}，totalMs={}",
                username, userInfoMillis, passwordMillis, contextMillis, asyncSubmitMillis, totalMillis);
        return userInfo;
    }

    /**
     * 退出
     */
    public void logout(String loginName) {
        recordLogService.recordLoginInfo(loginName, Constants.LOGOUT, "退出成功", IpUtils.getIpAddr());
    }

    /**
     * 使用基础账号校验解锁密码，不重新加载权限和租户上下文。
     *
     * @param password 解锁密码
     * @throws ServiceException 账号查询失败或密码不匹配时抛出
     */
    public void unlock(String password) {
        String username = SecurityUtils.getUsername();
        if (StringUtils.isEmpty(password)) {
            throw new ServiceException("密码不能为空");
        }

        AjaxResult<UserVO> userResult = remoteUserService.getLoginAccount(username, SecurityConstants.INNER);
        if (userResult == null || AjaxResult.SUCCESS != userResult.getCode()) {
            throw new ServiceException(userResult == null ? "认证账号查询失败，请重试" : userResult.getMsg());
        }

        UserVO user = userResult.getData();
        if (user == null || !SecurityUtils.matchesPassword(password, user.getPassword())) {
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
