package com.hk.system.service.impl;

import com.hk.system.domain.SysColumn;
import com.hk.system.mapper.SysColumnMapper;
import com.hk.system.mapper.SysPageColumnMapper;
import com.hk.system.service.ISysColumnService;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SysColumnServiceImpl implements ISysColumnService {
    @Resource private SysColumnMapper columnMapper;
    @Resource private SysPageColumnMapper pageColumnMapper;
    public List<SysColumn> selectColumnList(SysColumn query) { return columnMapper.selectColumnList(query); }
    public List<SysColumn> selectColumnAll() { return columnMapper.selectColumnAll(); }
    public SysColumn selectColumnById(Long columnId) { return columnMapper.selectColumnById(columnId); }
    public int insertColumn(SysColumn column) { return columnMapper.insertColumn(column); }
    public int batchInsert(List<SysColumn> list) { return list == null || list.isEmpty() ? 0 : columnMapper.batchInsert(list); }
    public int updateColumn(SysColumn column) { return columnMapper.updateColumn(column); }
    public int batchUpdate(List<SysColumn> list) { return list == null || list.isEmpty() ? 0 : columnMapper.batchUpdate(list); }
    @Transactional(rollbackFor = Exception.class)
    public int deleteColumnByIds(Long[] columnIds) {
        if (columnIds == null || columnIds.length == 0) return 0;
        pageColumnMapper.deleteByColumnIds(columnIds);
        return columnMapper.deleteColumnByIds(columnIds);
    }
}
