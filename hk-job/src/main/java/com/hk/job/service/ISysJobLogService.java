package com.hk.job.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.job.domain.SysJobLog;

/**
 * 定时任务调度日志信息 服务层
 *
 * @author hk
 */
public interface ISysJobLogService extends IService<SysJobLog> {
    List<SysJobLog> selectJobLogList(SysJobLog jobLog);

    int deleteJobLogByIds(Long[] logIds);

    void cleanJobLog();
}
