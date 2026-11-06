package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.ToolConvert;
import com.hk.basicdata.resource.domain.Tool;
import com.hk.basicdata.resource.domain.excel.ToolExcel;
import com.hk.basicdata.resource.service.IToolService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 工具信息 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ToolExcelService extends AbstractExcelService<ToolExcel, Tool> {

    @Resource
    private IToolService toolService;

    private final ToolConvert toolConvert;

    /**
     * 注册工具数据导入导出业务。
     *
     * @param toolService 业务持久化服务
     * @param toolConvert 业务对象转换器
     */
    public ToolExcelService(IToolService toolService, ToolConvert toolConvert) {
        super(toolService, "tool", "工具数据", toolConvert::toDto);
        this.toolService = toolService;
        this.toolConvert = toolConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<Tool> selectPersistenceData(Tool query) {
        return toolConvert.toEntityListFromVoList(toolService.selectToolList(toolConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Tool> context) {
        List<Tool> dataList = context.dataList();
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = dataList.stream().map(Tool::getToolCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            toolService.list(Wrappers.<Tool>lambdaQuery().in(Tool::getToolCode, codes))
                    .forEach(row -> existing.put(row.getToolCode(), String.valueOf(row.getId())));
        }
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Tool item, ImportValidationContext<Tool> context) {
        if (item == null) {
            return null;
        }
        return item.getToolCode();
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工具编码";
    }

}
