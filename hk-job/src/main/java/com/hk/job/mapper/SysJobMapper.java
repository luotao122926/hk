package com.hk.job.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.job.domain.SysJob;

/**
 * 调度任务信息 数据层
 *
 * @author hk
 */
public interface SysJobMapper extends BaseMapper<SysJob> {
    List<SysJob> selectJobList(SysJob job);

    List<SysJob> selectJobAll();
}
