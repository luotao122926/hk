package com.hk.job.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;

import java.util.List;

/**
 * 调度任务日志信息 数据层
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
public interface SysJobLogMapper extends BatchMapper<SysJobLog> {

    /**
     * 根据查询条件查询调度日志列表。
     *
     * @param query 查询条件
     * @return 调度日志列表
     */
    List<SysJobLog> selectJobLogList(SysJobLogDTO query);

    /**
     * 查询全部调度日志。
     *
     * @return 调度日志列表
     */
    List<SysJobLog> selectJobLogAll();

    /**
     * 清空调度日志。
     */
    void cleanJobLog();
}
