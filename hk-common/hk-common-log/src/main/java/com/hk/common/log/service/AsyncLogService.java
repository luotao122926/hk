package com.hk.common.log.service;

import com.hk.common.log.domain.OperLog;
import com.hk.common.log.mapper.OperLogMapper;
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
    private OperLogMapper operLogMapper;

    /**
     * 异步发送系统操作日志。
     *
     * @param operLog 操作日志数据传输对象
     * @throws Exception 远程调用失败时抛出
     */
    @Async
    public void saveSysLog(OperLogDTO operLog) throws Exception {
        if (operLog == null) {
            return;
        }
        OperLog entity = new OperLog();
        entity.setTitle(operLog.getTitle());
        entity.setBusinessType(operLog.getBusinessType());
        entity.setMethod(operLog.getMethod());
        entity.setRequestMethod(operLog.getRequestMethod());
        entity.setOperatorType(operLog.getOperatorType());
        entity.setOperName(operLog.getOperName());
        entity.setDeptName(operLog.getDeptName());
        entity.setOperUrl(operLog.getOperUrl());
        entity.setOperIp(operLog.getOperIp());
        entity.setOperParam(operLog.getOperParam());
        entity.setJsonResult(operLog.getJsonResult());
        entity.setStatus(parseInteger(operLog.getStatus()));
        entity.setErrorMsg(operLog.getErrorMsg());
        entity.setOperTime(operLog.getOperTime());
        entity.setCostTime(operLog.getCostTime());
        entity.setCreateBy(operLog.getOperName());
        entity.setUpdateBy(operLog.getOperName());
        operLogMapper.insert(entity);
    }

    /**
     * 将字符串数值转换为整型日志字段。
     *
     * @param value 字符串数值
     * @return 整型值
     */
    private Integer parseInteger(String value) {
        return value == null || value.isBlank() ? null : Integer.valueOf(value);
    }
}

