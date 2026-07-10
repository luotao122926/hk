package com.hk.system.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.system.api.domain.SysOperLog;

/**
 * 操作日志 数据层
 *
 * @author hk
 */
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
    /**
     * 查询系统操作日志集合
     *
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    List<SysOperLog> selectOperLogList(SysOperLog operLog);

    /**
     * 清空操作日志
     */
    void cleanOperLog();
}
