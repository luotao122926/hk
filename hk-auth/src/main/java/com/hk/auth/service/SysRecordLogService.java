package com.hk.auth.service;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.api.RemoteLogService;
import com.hk.system.api.RemoteUserService;
import com.hk.system.api.domain.dto.LogininforDTO;
import com.hk.system.api.domain.dto.UserDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 异步记录认证审计信息。
 *
 * @author hk
 * @date 2026-08-14 16:39:55
 */
@Slf4j
@Component
public class SysRecordLogService {

    @Resource
    private RemoteLogService remoteLogService;

    @Resource
    private RemoteUserService remoteUserService;

    /**
     * 记录登录信息
     *
     * @param username 用户名
     * @param status   状态
     * @param message  消息内容
     * @param loginIp  登录地址
     */
    @Async
    public void recordLoginInfor(String username, String status, String message, String loginIp) {
        LogininforDTO loginInfor = new LogininforDTO();
        loginInfor.setUserName(username);
        loginInfor.setIpaddr(loginIp);
        loginInfor.setMsg(message);
        if (StringUtils.equalsAny(status, Constants.LOGIN_SUCCESS, Constants.LOGOUT, Constants.REGISTER)) {
            loginInfor.setStatus(Constants.LOGIN_SUCCESS_STATUS);
        } else if (Constants.LOGIN_FAIL.equals(status)) {
            loginInfor.setStatus(Constants.LOGIN_FAIL_STATUS);
        }
        try {
            AjaxResult<Boolean> result = remoteLogService.saveLogininfor(loginInfor, SecurityConstants.INNER);
            if (result == null || AjaxResult.FAIL == result.getCode()) {
                log.error("异步保存登录日志失败，username={}，status={}，message={}",
                        username, status, result == null ? "远程调用未返回结果" : result.getMsg());
            }
        } catch (Exception exception) {
            log.error("异步保存登录日志失败，username={}，status={}", username, status, exception);
        }
    }

    /**
     * 异步更新用户最后登录信息。
     *
     * @param userId    用户标识
     * @param loginIp   登录地址
     * @param loginDate 登录时间
     */
    @Async
    public void recordUserLogin(Long userId, String loginIp, Date loginDate) {
        UserDTO sysUser = new UserDTO();
        sysUser.setUserId(userId);
        sysUser.setLoginIp(loginIp);
        sysUser.setLoginDate(loginDate);
        try {
            AjaxResult<Boolean> result = remoteUserService.recordUserLogin(sysUser, SecurityConstants.INNER);
            if (result == null || AjaxResult.FAIL == result.getCode()) {
                log.error("异步更新用户最后登录信息失败，userId={}，message={}",
                        userId, result == null ? "远程调用未返回结果" : result.getMsg());
            }
        } catch (Exception exception) {
            log.error("异步更新用户最后登录信息失败，userId={}", userId, exception);
        }
    }
}

