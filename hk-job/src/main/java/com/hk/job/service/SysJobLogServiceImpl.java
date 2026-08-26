package com.hk.job.service;

import com.hk.common.core.mybatis.service.BatchServiceImpl;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;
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
public class SysJobLogServiceImpl extends BatchServiceImpl<SysJobLogMapper, SysJobLog> implements ISysJobLogService {
    @Resource
    private SysJobLogMapper jobLogMapper;

    @Override
    public List<SysJobLog> selectJobLogList(SysJobLogDTO query) {
        return jobLogMapper.selectJobLogList(query);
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
