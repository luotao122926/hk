package com.hk.job.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.job.domain.SysJobLog;
import com.hk.job.mapper.SysJobLogMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 定时任务调度日志信息 服务层
 *
 * @author hk
 */
@Service
public class SysJobLogServiceImpl extends ServiceImpl<SysJobLogMapper, SysJobLog> implements ISysJobLogService {
    @Resource
    private SysJobLogMapper jobLogMapper;

    @Override
    public List<SysJobLog> selectJobLogList(SysJobLog jobLog) {
        return jobLogMapper.selectJobLogList(jobLog);
    }

    @Override
    public int deleteJobLogByIds(Long[] logIds) {
        return removeBatchByIds(Arrays.asList(logIds)) ? logIds.length : 0;
    }

    @Override
    public void cleanJobLog() {
        jobLogMapper.cleanJobLog();
    }
}
