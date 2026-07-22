package com.hk.auth.service;

import com.hk.common.core.constant.Constants;
import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.core.utils.ip.IpUtils;
import com.hk.system.api.RemoteLogService;
import com.hk.system.api.domain.SysLogininfor;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 记录日志方法
 *
 * @author hk
 */
@Component
public class SysRecordLogService {

    @Resource
    private RemoteLogService remoteLogService;

    /**
     * 记录登录信息
     *
     * @param username 用户名
     * @param status   状态
     * @param message  消息内容
     * @return
     */
    public void recordLoginInfor(String username, String status, String message) {
        SysLogininfor loginInfor = new SysLogininfor();
        loginInfor.setUserName(username);
        loginInfor.setIpaddr(IpUtils.getIpAddr());
        loginInfor.setMsg(message);
        // 日志状态
        if (StringUtils.equalsAny(status, Constants.LOGIN_SUCCESS, Constants.LOGOUT, Constants.REGISTER)) {
            loginInfor.setStatus(Constants.LOGIN_SUCCESS_STATUS);
        } else if (Constants.LOGIN_FAIL.equals(status)) {
            loginInfor.setStatus(Constants.LOGIN_FAIL_STATUS);
        }
        remoteLogService.saveLogininfor(loginInfor, SecurityConstants.INNER);
    }
}

