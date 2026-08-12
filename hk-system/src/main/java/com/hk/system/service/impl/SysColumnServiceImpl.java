package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.system.domain.SysColumn;
import com.hk.system.mapper.SysColumnMapper;
import com.hk.system.mapper.SysRoleColumnMapper;
import com.hk.system.service.ISysColumnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysColumnServiceImpl extends ServiceImpl<SysColumnMapper, SysColumn> implements ISysColumnService {
    @Resource
    private SysColumnMapper columnMapper;

    @Resource
    private SysRoleColumnMapper roleColumnMapper;

    public List<SysColumn> selectColumnList(SysColumn query) {
        return columnMapper.selectColumnList(query);
    }

    public List<SysColumn> selectColumnAll() {
        return columnMapper.selectColumnAll();
    }

    public SysColumn selectColumnById(Long columnId) {
        return columnMapper.selectColumnById(columnId);
    }

    public int insertColumn(SysColumn column) {
        return columnMapper.insertColumn(column);
    }

    public int updateColumn(SysColumn column) {
        return columnMapper.updateColumn(column);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<SysColumn> list) {
        return list == null || list.isEmpty() ? 0 : columnMapper.batchInsert(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<SysColumn> list) {
        return list == null || list.isEmpty() ? 0 : columnMapper.batchUpdate(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int deleteColumnByIds(Long[] columnIds) {
        if (columnIds == null || columnIds.length == 0) {
            return 0;
        }
        roleColumnMapper.deleteByColumnIds(columnIds);
        return columnMapper.deleteColumnByIds(columnIds);
    }
}
