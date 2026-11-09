package com.hk.system.resource.service.impl;

import com.hk.system.resource.domain.dto.ColumnDTO;
import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.enums.DataType;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.resource.domain.Column;
import com.hk.system.resource.domain.vo.ColumnVO;
import com.hk.system.resource.mapper.ColumnMapper;
import com.hk.system.permission.mapper.RoleColumnMapper;
import com.hk.system.resource.service.IColumnService;
import com.hk.system.permission.service.IDataScopeService;
import com.hk.system.resource.service.support.ColumnDataSourceParamsValidator;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 页面列管理服务实现。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
@Service
public class ColumnServiceImpl extends BaseServiceImpl<ColumnMapper, Column, ColumnVO> implements IColumnService {

    /**
     * 静态数组允许配置的最大选项数量。
     */
    private static final int MAX_ARRAY_OPTION_COUNT = 100;
    /**
     * 静态数组选项允许出现的属性。
     */
    private static final Set<String> ARRAY_OPTION_FIELDS = Set.of("label", "value");
    @Resource
    private ColumnMapper columnMapper;

    @Resource
    private RoleColumnMapper roleColumnMapper;

    @Resource
    private IDataScopeService dataScopeService;

    @Resource
    private CommonEnumFactory commonEnumFactory;

    @Resource
    private ColumnDataSourceParamsValidator dataSourceParamsValidator;

    @Resource
    private ObjectMapper objectMapper;

    public List<Column> selectColumnList(ColumnDTO query) {
        return queryWithDataPermission(query != null && query.isSkipDataPermission(), "selectColumnList",
                () -> columnMapper.selectColumnList(query));
    }

    public List<Column> selectColumnAll() {
        return columnMapper.selectColumnAll();
    }

    public Column selectColumnById(Long columnId) {
        return columnMapper.selectById(columnId);
    }

    /**
     * 新增页面列。
     *
     * @param column 页面列
     * @return 新增数量
     */
    public int insertColumn(Column column) {
        normalizeColumnMetadata(column);
        validateColumnHierarchy(column, loadColumnMap());
        return columnMapper.insert(column);
    }

    /**
     * 修改页面列。
     *
     * @param column 页面列
     * @return 修改数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateColumn(Column column) {
        normalizeColumnMetadata(column);
        Map<Long, Column> columns = loadColumnMap();
        columns.put(column.getId(), column);
        validateColumnHierarchy(columns);
        int rows = columnMapper.updateById(column);
        dataScopeService.synchronizeMetadata(Set.of(), Set.of(column.getId()));
        return rows;
    }

    /**
     * 批量新增页面列。
     *
     * @param list 页面列集合
     * @return 新增数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchInsert(List<Column> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        list.forEach(this::normalizeColumnMetadata);
        Map<Long, Column> columns = loadColumnMap();
        for (Column column : list) {
            validateColumnHierarchy(column, columns);
        }
        return columnMapper.batchInsert(list);
    }

    /**
     * 批量修改页面列。
     *
     * @param list 页面列集合
     * @return 修改数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int batchUpdate(List<Column> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        list.forEach(this::normalizeColumnMetadata);
        Map<Long, Column> columns = loadColumnMap();
        list.stream().filter(column -> column.getId() != null)
                .forEach(column -> columns.put(column.getId(), column));
        validateColumnHierarchy(columns);
        int rows = columnMapper.batchUpdate(list);
        dataScopeService.synchronizeMetadata(Set.of(), list.stream().map(Column::getId).collect(Collectors.toSet()));
        return rows;
    }

    @Transactional(rollbackFor = Exception.class)
    public int deleteColumnByIds(Long[] columnIds) {
        if (columnIds == null || columnIds.length == 0) {
            return 0;
        }
        columnMapper.clearParentByColumnIds(columnIds);
        roleColumnMapper.deleteByColumnIds(columnIds);
        dataScopeService.removeColumnReferences(columnIds);
        return columnMapper.deleteByIds(Arrays.asList(columnIds));
    }

    /**
     * 规范化页面列类型及数据来源，枚举类型必须关联枚举对象。
     *
     * @param column 页面列
     * @throws ServiceException 枚举类型未配置数据来源时抛出
     */
    private void normalizeColumnMetadata(Column column) {
        if (column.getParentId() == null) {
            column.setParentId(0L);
        } else if (column.getParentId() < 0L) {
            throw new ServiceException("父节点标识不能小于0");
        }
        String dataType = StringUtils.isBlank(column.getDataType())
                ? DataType.STRING.name()
                : column.getDataType().trim().toUpperCase(Locale.ROOT);
        try {
            dataType = DataType.valueOf(dataType).name();
        } catch (IllegalArgumentException exception) {
            throw new ServiceException(
                    "列数据类型仅支持：" + Arrays.toString(DataType.values()));
        }
        column.setDataType(dataType);
        if (DataType.ENUM.name().equals(dataType)) {
            if (StringUtils.isBlank(column.getDataSource())) {
                throw new ServiceException("枚举类型的数据来源不能为空");
            }
            String enumCacheKey = column.getDataSource().trim();
            if (!commonEnumFactory.getEnumTypes().contains(enumCacheKey)) {
                throw new ServiceException("枚举数据来源不存在: " + enumCacheKey);
            }
            column.setDataSource(enumCacheKey);
            column.setDataSourceParams(null);
            return;
        }
        if (DataType.API.name().equals(dataType)) {
            String apiPath = StringUtils.trim(column.getDataSource());
            if (StringUtils.isBlank(apiPath)) {
                throw new ServiceException("API 类型的数据来源不能为空");
            }
            if (!apiPath.startsWith("/") || apiPath.startsWith("//")
                    || apiPath.contains("://") || apiPath.contains("..")) {
                throw new ServiceException("API 数据来源必须为网关相对路径，例如 /system/user/options");
            }
            column.setDataSource(apiPath);
            column.setDataSourceParams(dataSourceParamsValidator.normalize(column.getDataSourceParams()));
            return;
        }
        if (DataType.ARRAY.name().equals(dataType)) {
            String dataSource = column.getDataSource();
            if (StringUtils.isBlank(dataSource)) {
                throw new ServiceException("ARRAY 类型的数据来源不能为空");
            }
            try {
                JsonNode root = objectMapper.readTree(dataSource);
                if (!(root instanceof ArrayNode arrayNode) || arrayNode.size() == 0) {
                    throw new ServiceException("ARRAY 数据来源必须为非空 JSON 数组");
                }
                if (arrayNode.size() > MAX_ARRAY_OPTION_COUNT) {
                    throw new ServiceException("ARRAY 数据来源最多允许配置100项");
                }
                Set<String> values = new HashSet<>();
                for (int index = 0; index < arrayNode.size(); index++) {
                    JsonNode node = arrayNode.get(index);
                    int displayIndex = index + 1;
                    if (!(node instanceof ObjectNode objectNode)) {
                        throw new ServiceException("第" + displayIndex + "项 ARRAY 配置必须为 JSON 对象");
                    }
                    for (String field : objectNode.propertyNames()) {
                        if (!ARRAY_OPTION_FIELDS.contains(field)) {
                            throw new ServiceException("第" + displayIndex + "项 ARRAY 配置包含未知属性: " + field);
                        }
                    }
                    JsonNode labelNode = objectNode.get("label");
                    if (labelNode == null || !labelNode.isTextual() || StringUtils.isBlank(labelNode.asText())) {
                        throw new ServiceException("第" + displayIndex + "项 ARRAY 配置的显示文本不能为空");
                    }
                    String label = labelNode.asText().trim();
                    if (label.length() > 100) {
                        throw new ServiceException("第" + displayIndex + "项 ARRAY 配置的显示文本不能超过100个字符");
                    }
                    objectNode.put("label", label);
                    JsonNode valueNode = objectNode.get("value");
                    if (valueNode == null || (!valueNode.isTextual() && !valueNode.isNumber())) {
                        throw new ServiceException("第" + displayIndex + "项 ARRAY 配置的选项值仅支持字符串或数字");
                    }
                    if (valueNode.isTextual()) {
                        String value = valueNode.asText().trim();
                        if (StringUtils.isBlank(value)) {
                            throw new ServiceException("第" + displayIndex + "项 ARRAY 配置的选项值不能为空");
                        }
                        objectNode.put("value", value);
                    }
                    String valueKey = (valueNode.isNumber() ? DataType.NUMBER : DataType.STRING).name() + ":" + valueNode.asText().trim();
                    if (!values.add(valueKey)) {
                        throw new ServiceException("ARRAY 配置的选项值不能重复: " + valueNode.asText());
                    }
                }
                column.setDataSource(objectMapper.writeValueAsString(root));
            } catch (JacksonException exception) {
                throw new ServiceException("ARRAY 数据来源不是有效的 JSON");
            }
            column.setDataSourceParams(null);
            return;
        }
        column.setDataSource(null);
        column.setDataSourceParams(null);
    }

    /**
     * 加载全部页面列并按列标识建立索引，供层级关系在内存中校验。
     *
     * @return 页面列索引
     */
    private Map<Long, Column> loadColumnMap() {
        Map<Long, Column> columns = new HashMap<>();
        for (Column column : columnMapper.selectColumnAll()) {
            if (column.getId() != null) {
                columns.put(column.getId(), column);
            }
        }
        return columns;
    }

    /**
     * 校验全部页面列不存在跨页面父节点或循环引用。
     *
     * @param columns 页面列索引
     */
    private void validateColumnHierarchy(Map<Long, Column> columns) {
        for (Column column : columns.values()) {
            validateColumnHierarchy(column, columns);
        }
    }

    /**
     * 校验单个页面列的父节点存在、同页且不会形成循环引用。
     *
     * @param column  页面列
     * @param columns 页面列索引
     * @throws ServiceException 父节点关系不合法时抛出
     */
    private void validateColumnHierarchy(Column column, Map<Long, Column> columns) {
        Long parentId = column.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (Objects.equals(column.getId(), parentId)) {
            throw new ServiceException("父节点不能选择当前列");
        }
        Column parent = columns.get(parentId);
        if (parent == null) {
            throw new ServiceException("所选父节点不存在");
        }
        if (!Objects.equals(column.getPageId(), parent.getPageId())) {
            throw new ServiceException("父节点必须属于当前页面");
        }
        Set<Long> visited = new HashSet<>();
        Long currentId = parentId;
        while (currentId != null && currentId != 0L) {
            if (Objects.equals(column.getId(), currentId) || !visited.add(currentId)) {
                throw new ServiceException("列父节点不能形成循环引用");
            }
            Column current = columns.get(currentId);
            if (current == null) {
                throw new ServiceException("列父节点链路不完整");
            }
            currentId = current.getParentId();
        }
    }


}
