package com.hk.job.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.domain.SysJobLog;

import java.util.List;

/**
 * 调度任务日志信息 数据层
 *
 * @author hk
 */
public interface SysJobLogMapper extends BatchMapper<SysJobLog> {
    List<SysJobLog> selectJobLogList(SysJobLog jobLog);

    List<SysJobLog> selectJobLogAll();

    void cleanJobLog();
}
