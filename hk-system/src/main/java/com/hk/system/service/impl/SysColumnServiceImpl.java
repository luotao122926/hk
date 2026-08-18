package com.hk.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.domain.SysColumn;
import com.hk.system.enums.SysColumnDataType;
import com.hk.system.mapper.SysColumnMapper;
import com.hk.system.mapper.SysRoleColumnMapper;
import com.hk.system.service.ISysColumnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 页面列管理服务实现。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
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

    /**
     * 新增页面列。
     *
     * @param column 页面列
     * @return 新增数量
     */
    public int insertColumn(SysColumn column) {
        normalizeColumnMetadata(column);
        validateColumnHierarchy(column, loadColumnMap());
        return columnMapper.insertColumn(column);
    }

    /**
     * 修改页面列。
     *
     * @param column 页面列
     * @return 修改数量
     */
    public int updateColumn(SysColumn column) {
        normalizeColumnMetadata(column);
        Map<Long, SysColumn> columns = loadColumnMap();
        columns.put(column.getColumnId(), column);
        validateColumnHierarchy(columns);
        return columnMapper.updateColumn(column);
    }

    /**
     * 批量新增页面列。
     *
     * @param list 页面列集合
     * @return 新增数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<SysColumn> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        list.forEach(this::normalizeColumnMetadata);
        Map<Long, SysColumn> columns = loadColumnMap();
        validateColumnHierarchy(list, columns);
        return columnMapper.batchInsert(list);
    }

    /**
     * 批量修改页面列。
     *
     * @param list 页面列集合
     * @return 修改数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<SysColumn> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        list.forEach(this::normalizeColumnMetadata);
        Map<Long, SysColumn> columns = loadColumnMap();
        list.stream().filter(column -> column.getColumnId() != null)
                .forEach(column -> columns.put(column.getColumnId(), column));
        validateColumnHierarchy(columns);
        return columnMapper.batchUpdate(list);
    }

    @Transactional(rollbackFor = Exception.class)
    public int deleteColumnByIds(Long[] columnIds) {
        if (columnIds == null || columnIds.length == 0) {
            return 0;
        }
        columnMapper.clearParentByColumnIds(columnIds);
        roleColumnMapper.deleteByColumnIds(columnIds);
        return columnMapper.deleteColumnByIds(columnIds);
    }

    /**
     * 规范化并校验页面列数据类型，未填写时兼容为字符串类型。
     *
     * @param dataType 数据类型
     * @return 规范化后的数据类型
     * @throws ServiceException 数据类型不受支持时抛出
     */
    private String normalizeDataType(String dataType) {
        String normalized = StringUtils.isBlank(dataType)
                ? SysColumnDataType.STRING.name()
                : dataType.trim().toUpperCase(Locale.ROOT);
        try {
            return SysColumnDataType.valueOf(normalized).name();
        } catch (IllegalArgumentException exception) {
            throw new ServiceException("列数据类型仅支持 STRING、NUMBER、ENUM、BOOLEAN、DATE、DATETIME");
        }
    }

    /**
     * 规范化页面列类型及数据来源，枚举类型必须关联枚举对象。
     *
     * @param column 页面列
     * @throws ServiceException 枚举类型未配置数据来源时抛出
     */
    private void normalizeColumnMetadata(SysColumn column) {
        if (column.getParentId() == null) {
            column.setParentId(0L);
        } else if (column.getParentId() < 0L) {
            throw new ServiceException("父节点标识不能小于0");
        }
        String dataType = normalizeDataType(column.getDataType());
        column.setDataType(dataType);
        if (SysColumnDataType.ENUM.name().equals(dataType)) {
            if (StringUtils.isBlank(column.getDataSource())) {
                throw new ServiceException("枚举类型的数据来源不能为空");
            }
            column.setDataSource(column.getDataSource().trim());
            return;
        }
        column.setDataSource(null);
    }

    /**
     * 加载全部页面列并按列标识建立索引，供层级关系在内存中校验。
     *
     * @return 页面列索引
     */
    private Map<Long, SysColumn> loadColumnMap() {
        Map<Long, SysColumn> columns = new HashMap<>();
        for (SysColumn column : columnMapper.selectColumnAll()) {
            if (column.getColumnId() != null) {
                columns.put(column.getColumnId(), column);
            }
        }
        return columns;
    }

    /**
     * 校验一组新增页面列的父节点关系。
     *
     * @param list 新增页面列集合
     * @param columns 已存在页面列索引
     */
    private void validateColumnHierarchy(List<SysColumn> list, Map<Long, SysColumn> columns) {
        if (list == null) {
            return;
        }
        for (SysColumn column : list) {
            validateColumnHierarchy(column, columns);
        }
    }

    /**
     * 校验全部页面列不存在跨页面父节点或循环引用。
     *
     * @param columns 页面列索引
     */
    private void validateColumnHierarchy(Map<Long, SysColumn> columns) {
        for (SysColumn column : columns.values()) {
            validateColumnHierarchy(column, columns);
        }
    }

    /**
     * 校验单个页面列的父节点存在、同页且不会形成循环引用。
     *
     * @param column 页面列
     * @param columns 页面列索引
     * @throws ServiceException 父节点关系不合法时抛出
     */
    private void validateColumnHierarchy(SysColumn column, Map<Long, SysColumn> columns) {
        Long parentId = column.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (Objects.equals(column.getColumnId(), parentId)) {
            throw new ServiceException("父节点不能选择当前列");
        }
        SysColumn parent = columns.get(parentId);
        if (parent == null) {
            throw new ServiceException("所选父节点不存在");
        }
        if (!Objects.equals(column.getPageId(), parent.getPageId())) {
            throw new ServiceException("父节点必须属于当前页面");
        }
        Set<Long> visited = new HashSet<>();
        Long currentId = parentId;
        while (currentId != null && currentId != 0L) {
            if (Objects.equals(column.getColumnId(), currentId) || !visited.add(currentId)) {
                throw new ServiceException("列父节点不能形成循环引用");
            }
            SysColumn current = columns.get(currentId);
            if (current == null) {
                throw new ServiceException("列父节点链路不完整");
            }
            currentId = current.getParentId();
        }
    }
}
