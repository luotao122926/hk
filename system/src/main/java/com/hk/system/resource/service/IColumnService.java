package com.hk.system.resource.service;

import com.hk.system.resource.domain.dto.ColumnDTO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.system.resource.domain.Column;

import java.util.List;

/**
 * 页面列管理服务接口。
 *
 * @author hk
 * @date 2026-08-19 10:50:00
 */
public interface IColumnService extends IService<Column> {
    List<Column> selectColumnList(ColumnDTO query);

    List<Column> selectColumnAll();

    Column selectColumnById(Long columnId);

    int insertColumn(Column column);

    int batchInsert(List<Column> list);

    int updateColumn(Column column);

    int batchUpdate(List<Column> list);

    int deleteColumnByIds(Long[] columnIds);
}
