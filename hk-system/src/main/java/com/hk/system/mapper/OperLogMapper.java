package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.domain.OperLog;
import com.hk.system.api.domain.dto.OperLogDTO;

import java.util.List;

/**
 * 操作日志 数据层
 *
 * @author hk
 */
public interface OperLogMapper extends BatchMapper<OperLog> {
    /**
     * 查询系统操作日志集合
     *
     * @param query 操作日志查询条件
     * @return 操作日志集合
     */
    List<OperLog> selectOperLogList(OperLogDTO query);

    /**
     * 清空操作日志
     */
    void cleanOperLog();
}
