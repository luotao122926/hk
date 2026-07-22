package com.hk.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.job.domain.SysJob;

import java.util.List;

/**
 * 调度任务信息 数据层
 *
 * @author hk
 */
public interface SysJobMapper extends BaseMapper<SysJob> {
    List<SysJob> selectJobList(SysJob job);

    List<SysJob> selectJobAll();
}
