package com.hk.system.service.impl;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.system.domain.OperLog;
import com.hk.system.api.domain.dto.OperLogDTO;
import com.hk.system.mapper.OperLogMapper;
import com.hk.system.service.IOperLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志 服务层处理
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class OperLogServiceImpl extends BatchServiceImpl<OperLogMapper, OperLog> implements IOperLogService {

    @Resource
    private OperLogMapper operLogMapper;

    /**
     * 查询系统操作日志集合
     *
     * @param query 操作日志查询条件
     * @return 操作日志集合
     */
    @Override
    public List<OperLog> selectOperLogList(OperLogDTO query) {
        return operLogMapper.selectOperLogList(query);
    }

    /**
     * 清空操作日志
     */
    @Override
    public void cleanOperLog() {
        operLogMapper.cleanOperLog();
    }
}

