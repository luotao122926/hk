package com.hk.system.api;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.common.core.constant.ServiceNameConstants;
import com.hk.common.core.web.domain.AjaxResult;
import com.hk.system.api.log.domain.dto.LoginInfoDTO;
import com.hk.system.api.log.domain.dto.OperLogDTO;
import com.hk.system.api.factory.RemoteLogFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * 日志服务
 *
 * @author hk
 */
@FeignClient(contextId = "remoteLogService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteLogFallbackFactory.class)
public interface RemoteLogService {
    /**
     * 保存系统日志
     *
     * @param sysOperLog 日志实体
     * @param source     请求来源
     * @return 结果
     */
    @PostMapping("/operlog")
    AjaxResult<Boolean> saveLog(@RequestBody OperLogDTO sysOperLog, @RequestHeader(SecurityConstants.FROM_SOURCE) String source) throws Exception;

    /**
     * 保存访问记录
     *
     * @param sysLoginInfo 访问实体
     * @param source        请求来源
     * @return 结果
     */
    @PostMapping("/loginInfo/add")
    AjaxResult<Boolean> saveLoginInfo(@RequestBody LoginInfoDTO sysLoginInfo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
