package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ToolConvert;
import com.hk.basicdata.domain.Tool;
import com.hk.basicdata.domain.excel.ToolExcel;
import com.hk.basicdata.service.IToolService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工具信息 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ToolExcelService extends AbstractExcelService<ToolExcel, Tool, IToolService> {

    @Resource
    private IToolService toolService;

    @Resource
    private ToolConvert toolConvert;

    @Override
    protected IToolService getService() {
        return toolService;
    }

    @Override
    public String getBusinessType() {
        return "tool";
    }

    @Override
    public String getSheetName() {
        return "工具数据";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<ToolExcel> getEntityClass() {
        return ToolExcel.class;
    }

    @Override
    protected List<Tool> selectPersistenceData(Tool query) {
        return toolConvert.toEntityListFromVoList(toolService.selectToolList(toolConvert.toDto(query)));
    }

    @Override
    protected Tool convertToPersistence(ToolExcel source) {
        return ExcelModelMapper.map(source, Tool.class);
    }

    @Override
    protected ToolExcel convertToExcel(Tool source) {
        return ExcelModelMapper.map(source, ToolExcel.class);
    }

    @Override
    protected Class<Tool> getPersistenceClass() {
        return Tool.class;
    }

    @Override
    protected void prepareValidation(List<Tool> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> existing = new HashMap<>();
        List<String> codes = dataList.stream().map(Tool::getToolCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            toolService.list(Wrappers.<Tool>lambdaQuery().in(Tool::getToolCode, codes))
                    .forEach(row -> existing.put(row.getToolCode(), row.getId()));
        }
        attributes.put("existingToolCodes", existing);
    }

    @Override
    protected void validateBatchUnique(Tool item, ImportValidationContext<Tool> context, List<String> errors) {
        if (item != null) {
            validateBatchUnique("toolCode", item.getToolCode(), "工具编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(Tool item, ImportValidationContext<Tool> context, List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingToolCodes");
        Long id = existing == null ? null : existing.get(item.getToolCode());
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else if (!id.equals(item.getId())) {
            errors.add("工具编码已存在");
        }
    }
}
