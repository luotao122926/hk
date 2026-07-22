package com.hk.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.job.domain.SysJobLog;

import java.util.List;

/**
 * 调度任务日志信息 数据层
 *
 * @author hk
 */
public interface SysJobLogMapper extends BaseMapper<SysJobLog> {
    List<SysJobLog> selectJobLogList(SysJobLog jobLog);

    List<SysJobLog> selectJobLogAll();

    void cleanJobLog();
}
