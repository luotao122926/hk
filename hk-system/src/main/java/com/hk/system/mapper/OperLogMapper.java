package com.hk.system.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.system.api.domain.OperLog;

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
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    List<OperLog> selectOperLogList(OperLog operLog);

    /**
     * 清空操作日志
     */
    void cleanOperLog();
}
