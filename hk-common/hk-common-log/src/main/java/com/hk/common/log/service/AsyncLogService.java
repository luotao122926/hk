package com.hk.common.log.service;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.system.api.RemoteLogService;
import com.hk.system.api.convert.OperLogConvert;
import com.hk.system.api.domain.OperLog;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步调用日志服务
 *
 * @author hk
 */
@Service
public class AsyncLogService {
    @Resource
    private RemoteLogService remoteLogService;

    /**
     * 操作日志实体与 DTO 转换器。
     */
    @Resource
    private OperLogConvert operLogConvert;

    /**
     * 保存系统日志记录
     */
    @Async
    public void saveSysLog(OperLog sysOperLog) throws Exception {
        remoteLogService.saveLog(operLogConvert.toDto(sysOperLog), SecurityConstants.INNER);
    }
}

