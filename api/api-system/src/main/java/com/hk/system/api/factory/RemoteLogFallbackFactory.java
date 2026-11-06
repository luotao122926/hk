package com.hk.system.api.factory;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.RemoteLogService;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.dto.OperLogDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 日志服务降级处理
 *
 * @author hk
 */
@Component
public class RemoteLogFallbackFactory implements FallbackFactory<RemoteLogService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteLogFallbackFactory.class);

    @Override
    public RemoteLogService create(Throwable throwable) {
        log.error("日志服务调用失败:{}", throwable.getMessage());
        return new RemoteLogService() {
            @Override
            public AjaxResult<Boolean> saveLog(OperLogDTO sysOperLog, String source) {
                return AjaxResult.fail("保存操作日志失败:" + throwable.getMessage());
            }

            @Override
            public AjaxResult<Boolean> saveLoginInfo(LoginInfoDTO sysLoginInfo, String source) {
                return AjaxResult.fail("保存登录日志失败:" + throwable.getMessage());
            }
        };

    }
}
