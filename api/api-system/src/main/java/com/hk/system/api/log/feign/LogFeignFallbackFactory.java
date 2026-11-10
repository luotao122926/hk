package com.hk.system.api.log.feign;

import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.dto.OperLogDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * 日志 Feign 调用失败处理。
 *
 * @author hk
 * @date 2026-11-10 15:00:00
 */
@Component
public class LogFeignFallbackFactory implements FallbackFactory<LogFeign> {
    private static final Logger log = LoggerFactory.getLogger(LogFeignFallbackFactory.class);

    @Override
    public LogFeign create(Throwable throwable) {
        log.error("日志服务调用失败:{}", throwable.getMessage());
        return new LogFeign() {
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
