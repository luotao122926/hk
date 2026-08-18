package com.hk.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.domain.Column;

import java.util.List;

public interface IColumnService extends IService<Column> {
    List<Column> selectColumnList(Column query);

    List<Column> selectColumnAll();

    Column selectColumnById(Long columnId);

    int insertColumn(Column column);

    int batchInsert(List<Column> list);

    int updateColumn(Column column);

    int batchUpdate(List<Column> list);

    int deleteColumnByIds(Long[] columnIds);
}
