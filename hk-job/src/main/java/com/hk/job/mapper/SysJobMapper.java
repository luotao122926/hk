package com.hk.job.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.domain.SysJob;

import java.util.List;

/**
 * 调度任务信息 数据层
 *
 * @author hk
 */
public interface SysJobMapper extends BatchMapper<SysJob> {
    List<SysJob> selectJobList(SysJob job);

    List<SysJob> selectJobAll();
}
