package com.hk.common.log.service;

import com.hk.common.core.constant.SecurityConstants;
import com.hk.system.api.RemoteLogService;
import com.hk.system.api.domain.dto.OperLogDTO;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异步调用日志服务
 *
 * @author hk
 * @date 2026-08-25 16:10:00
 */
@Service
public class AsyncLogService {

    @Resource
    private RemoteLogService remoteLogService;

    /**
     * 异步发送系统操作日志。
     *
     * @param operLog 操作日志数据传输对象
     * @throws Exception 远程调用失败时抛出
     */
    @Async
    public void saveSysLog(OperLogDTO operLog) throws Exception {
        remoteLogService.saveLog(operLog, SecurityConstants.INNER);
    }
}

