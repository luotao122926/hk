package com.hk.system.service.excel;

import com.hk.common.core.common.factory.CommonEnumFactory;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.domain.Column;
import com.hk.system.enums.ColumnDataType;
import com.hk.system.service.IColumnService;
import com.hk.system.service.support.ColumnDataSourceParamsValidator;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 页面列 Excel 导入导出服务。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
@Service
public class ColumnExcelService extends AbstractExcelService<Column, IColumnService> {

    private static final String COLUMN_INDEX_KEY = "columnIndex";
    @Resource
    private IColumnService columnService;
    @Resource
    private CommonEnumFactory commonEnumFactory;

    @Resource
    private ColumnDataSourceParamsValidator dataSourceParamsValidator;

    @Override
    protected IColumnService getService() {
        return columnService;
    }

    public String getBusinessType() {
        return "column";
    }

    /**
     * 获取列配置工作表名称。
     *
     * @return 列配置工作表名称
     */
    @Override
    public String getSheetName() {
        return "列配置";
    }

    public Class<Column> getEntityClass() {
        return Column.class;
    }

    public List<Column> selectExportData(Column query) {
        return getService().selectColumnList(query);
    }

    /**
     * 校验枚举类型的数据来源，并清理其他类型的无效来源。
     *
     * @param item    导入的页面列
     * @param context 导入校验上下文
     * @param errors  校验错误集合
     */
    @Override
    protected void validateFieldLegal(Column item, ImportValidationContext<Column> context,
                                      List<String> errors) {
        if (item.getParentId() == null) {
            item.setParentId(0L);
        }
        if (ColumnDataType.ENUM.name().equals(item.getDataType())) {
            if (StringUtils.isBlank(item.getDataSource())) {
                errors.add("枚举类型的数据来源不能为空");
            } else {
                String enumCacheKey = item.getDataSource().trim();
                if (!commonEnumFactory.getEnumTypes().contains(enumCacheKey)) {
                    errors.add("枚举数据来源不存在: " + enumCacheKey);
                } else {
                    item.setDataSource(enumCacheKey);
                    item.setDataSourceParams(null);
                }
            }
            return;
        }
        if (ColumnDataType.API.name().equals(item.getDataType())) {
            String apiPath = StringUtils.trim(item.getDataSource());
            if (StringUtils.isBlank(apiPath)) {
                errors.add("API 类型的数据来源不能为空");
            } else if (!apiPath.startsWith("/") || apiPath.startsWith("//")
                    || apiPath.contains("://") || apiPath.contains("..")) {
                errors.add("API 数据来源必须为网关相对路径，例如 /system/user/options");
            } else {
                item.setDataSource(apiPath);
                try {
                    item.setDataSourceParams(dataSourceParamsValidator.normalize(item.getDataSourceParams()));
                } catch (RuntimeException exception) {
                    errors.add(exception.getMessage());
                }
            }
            return;
        }
        item.setDataSource(null);
        item.setDataSourceParams(null);
    }

    /**
     * 校验导入列的父节点存在、同页且不会形成循环引用。
     *
     * @param item    导入的页面列
     * @param context 导入校验上下文
     * @param errors  校验错误集合
     */
    @Override
    protected void validateForeignKey(Column item, ImportValidationContext<Column> context,
                                      List<String> errors) {
        Map<Long, Column> columns = getColumnIndex(context);
        Long parentId = item.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (Objects.equals(item.getColumnId(), parentId)) {
            errors.add("父节点不能选择当前列");
            return;
        }
        Column parent = columns.get(parentId);
        if (parent == null) {
            errors.add("所选父节点不存在");
            return;
        }
        if (!Objects.equals(item.getPageId(), parent.getPageId())) {
            errors.add("父节点必须属于当前页面");
            return;
        }
        Set<Long> visited = new HashSet<>();
        Long currentId = parentId;
        while (currentId != null && currentId != 0L) {
            if (Objects.equals(item.getColumnId(), currentId) || !visited.add(currentId)) {
                errors.add("列父节点不能形成循环引用");
                return;
            }
            Column current = columns.get(currentId);
            if (current == null) {
                errors.add("列父节点链路不完整");
                return;
            }
            currentId = current.getParentId();
        }
    }

    /**
     * 获取导入上下文共享的页面列索引，避免逐行查询数据库。
     *
     * @param context 导入校验上下文
     * @return 页面列索引
     */
    @SuppressWarnings("unchecked")
    private Map<Long, Column> getColumnIndex(ImportValidationContext<Column> context) {
        Object cached = context.getAttribute(COLUMN_INDEX_KEY);
        if (cached instanceof Map<?, ?>) {
            return (Map<Long, Column>) cached;
        }
        Map<Long, Column> columns = new HashMap<>();
        for (Column column : getService().selectColumnAll()) {
            if (column.getColumnId() != null) {
                columns.put(column.getColumnId(), column);
            }
        }
        for (Column column : context.getDataList()) {
            if (column.getColumnId() != null) {
                columns.put(column.getColumnId(), column);
            }
        }
        context.setAttribute(COLUMN_INDEX_KEY, columns);
        return columns;
    }

}
