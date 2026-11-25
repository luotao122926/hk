package com.hk.mps.tool.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.mps.tool.convert.ToolConvert;
import com.hk.mps.tool.domain.Tool;
import com.hk.mps.tool.domain.dto.ToolDTO;
import com.hk.mps.tool.domain.excel.ToolExcel;
import com.hk.mps.tool.service.IToolService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 模具工装导入导出，编码唯一性按批次预取，支持按编码更新。
 *
 * @author hk
 * @date 2026-11-24 16:00:00
 */
@Service
public class ToolExcelService extends AbstractExcelService<ToolExcel, Tool> {

    private final IToolService toolService;

    private final ToolConvert toolConvert;

    /**
     * 注册模具工装导入导出策略。
     *
     * @param toolService 模具工装业务服务
     * @param toolConvert 模型转换器
     */
    public ToolExcelService(IToolService toolService, ToolConvert toolConvert) {
        super(toolService, "tool", "模具工装", toolConvert::toDto);
        this.toolService = toolService;
        this.toolConvert = toolConvert;
    }

    /**
     * 预加载当前批次编码对应的主键。
     *
     * @param context 批次校验上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Tool> context) {
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(Tool::getToolCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(codes, batch -> toolService.list(
                Wrappers.<Tool>lambdaQuery().in(Tool::getToolCode, batch)))
                .forEach(row -> existing.put(codeKey(row.getToolCode()), String.valueOf(row.getId())));
    }

    /**
     * 规范化不区分大小写和重音的编码，兼容数据库唯一索引。
     *
     * @param code 模具工装编码
     * @return 唯一性比较键
     */
    private String codeKey(String code) {
        return Normalizer.normalize(code.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 获取当前行的批内唯一键。
     *
     * @param item 导入实体
     * @param context 批次上下文
     * @return 规范化编码，空编码返回空
     */
    @Override
    protected Object getBatchUniqueValue(Tool item, ImportValidationContext<Tool> context) {
        return item == null || item.getToolCode() == null || item.getToolCode().isBlank()
                ? null : codeKey(item.getToolCode());
    }

    /**
     * 提供重复编码提示字段。
     *
     * @return 字段中文名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "模具工装编码";
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 模具工装实体列表
     */
    @Override
    protected List<Tool> selectPersistenceData(Tool query) {
        return toolConvert.toEntityListFromVoList(toolService.selectToolList(toolConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 模具工装实体
     */
    @Override
    protected Tool convertToPersistence(ToolExcel source) {
        return toolConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 模具工装实体
     * @return 导出行
     */
    @Override
    protected ToolExcel convertToExcel(Tool source) {
        return toolConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 模具工装查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ToolDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 模具工装查询对象
     * @return 导出行列表
     */
    @Override
    public List<ToolExcel> selectExportDataByQuery(Object query) {
        return toolService.selectToolList((ToolDTO) query).stream()
                .map(toolConvert::toEntityFromVo).map(toolConvert::toExcel).toList();
    }
}
