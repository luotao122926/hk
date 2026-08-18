package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.common.core.importer.model.ImportValidationContext;
import com.hk.common.core.utils.StringUtils;
import com.hk.system.domain.SysColumn;
import com.hk.system.enums.SysColumnDataType;
import com.hk.system.service.ISysColumnService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 页面列 Excel 导入导出服务。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
@Service
public class SysColumnExcelService extends AbstractExcelService<SysColumn, ISysColumnService> {

    /**
     * 导入上下文中的页面列索引键。
     */
    private static final String COLUMN_INDEX_KEY = "columnIndex";

    public String getBusinessType() {
        return "column";
    }

    public Class<SysColumn> getEntityClass() {
        return SysColumn.class;
    }

    public List<SysColumn> selectExportData(SysColumn query) {
        return service.selectColumnList(query);
    }

    /**
     * 校验枚举类型的数据来源，并清理其他类型的无效来源。
     *
     * @param item 导入的页面列
     * @param context 导入校验上下文
     * @param errors 校验错误集合
     */
    @Override
    protected void validateFieldLegal(SysColumn item, ImportValidationContext<SysColumn> context,
                                      List<String> errors) {
        if (item.getParentId() == null) {
            item.setParentId(0L);
        }
        if (SysColumnDataType.ENUM.name().equals(item.getDataType())) {
            if (StringUtils.isBlank(item.getDataSource())) {
                errors.add("枚举类型的数据来源不能为空");
            } else {
                item.setDataSource(item.getDataSource().trim());
            }
            return;
        }
        item.setDataSource(null);
    }

    /**
     * 校验导入列的父节点存在、同页且不会形成循环引用。
     *
     * @param item 导入的页面列
     * @param context 导入校验上下文
     * @param errors 校验错误集合
     */
    @Override
    protected void validateForeignKey(SysColumn item, ImportValidationContext<SysColumn> context,
                                      List<String> errors) {
        Map<Long, SysColumn> columns = getColumnIndex(context);
        Long parentId = item.getParentId();
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (Objects.equals(item.getColumnId(), parentId)) {
            errors.add("父节点不能选择当前列");
            return;
        }
        SysColumn parent = columns.get(parentId);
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
            SysColumn current = columns.get(currentId);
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
    private Map<Long, SysColumn> getColumnIndex(ImportValidationContext<SysColumn> context) {
        Object cached = context.getAttribute(COLUMN_INDEX_KEY);
        if (cached instanceof Map<?, ?>) {
            return (Map<Long, SysColumn>) cached;
        }
        Map<Long, SysColumn> columns = new HashMap<>();
        for (SysColumn column : service.selectColumnAll()) {
            if (column.getColumnId() != null) {
                columns.put(column.getColumnId(), column);
            }
        }
        for (SysColumn column : context.getDataList()) {
            if (column.getColumnId() != null) {
                columns.put(column.getColumnId(), column);
            }
        }
        context.setAttribute(COLUMN_INDEX_KEY, columns);
        return columns;
    }

}
