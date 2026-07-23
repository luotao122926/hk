package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.SysColumn;

import java.util.List;

public interface ISysColumnService extends IService<SysColumn> {
    List<SysColumn> selectColumnList(SysColumn query);

    List<SysColumn> selectColumnAll();

    SysColumn selectColumnById(Long columnId);

    int insertColumn(SysColumn column);

    int batchInsert(List<SysColumn> list);

    int updateColumn(SysColumn column);

    int batchUpdate(List<SysColumn> list);

    int deleteColumnByIds(Long[] columnIds);
}
