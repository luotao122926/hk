package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.StandardRoutingConvert;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.domain.dto.StandardRoutingDTO;
import com.hk.basicdata.routing.domain.excel.StandardRoutingExcel;
import com.hk.basicdata.routing.service.IStandardRoutingService;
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
 * 标准工序导入导出，编码唯一性按批次预取，支持按编码更新。
 *
 * @author hk
 * @date 2026-11-16 18:00:00
 */
@Service
public class StandardRoutingExcelService extends AbstractExcelService<StandardRoutingExcel, StandardRouting> {

    private final IStandardRoutingService standardRoutingService;

    private final StandardRoutingConvert standardRoutingConvert;

    /**
     * 注册标准工序导入导出策略。
     *
     * @param standardRoutingService 标准工序业务服务
     * @param standardRoutingConvert 模型转换器
     */
    public StandardRoutingExcelService(IStandardRoutingService standardRoutingService, StandardRoutingConvert standardRoutingConvert) {
        super(standardRoutingService, "standardRouting", "标准工序", standardRoutingConvert::toDto);
        this.standardRoutingService = standardRoutingService;
        this.standardRoutingConvert = standardRoutingConvert;
    }

    /**
     * 预加载当前批次编码对应的主键。
     *
     * @param context 批次校验上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<StandardRouting> context) {
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(StandardRouting::getStandardRoutingCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(codes, batch -> standardRoutingService.list(
                Wrappers.<StandardRouting>lambdaQuery().in(StandardRouting::getStandardRoutingCode, batch)))
                .forEach(row -> existing.put(codeKey(row.getStandardRoutingCode()), String.valueOf(row.getId())));
    }

    /**
     * 规范化不区分大小写和重音的编码，兼容数据库唯一索引。
     *
     * @param code 标准工序编码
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
    protected Object getBatchUniqueValue(StandardRouting item, ImportValidationContext<StandardRouting> context) {
        return item == null || item.getStandardRoutingCode() == null || item.getStandardRoutingCode().isBlank()
                ? null : codeKey(item.getStandardRoutingCode());
    }

    /**
     * 提供重复编码提示字段。
     *
     * @return 字段中文名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "标准工序编码";
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 标准工序实体列表
     */
    @Override
    protected List<StandardRouting> selectPersistenceData(StandardRouting query) {
        return standardRoutingConvert.toEntityListFromVoList(standardRoutingService.selectStandardRoutingList(standardRoutingConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 标准工序实体
     */
    @Override
    protected StandardRouting convertToPersistence(StandardRoutingExcel source) {
        return standardRoutingConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 标准工序实体
     * @return 导出行
     */
    @Override
    protected StandardRoutingExcel convertToExcel(StandardRouting source) {
        return standardRoutingConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 标准工序查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return StandardRoutingDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 标准工序查询对象
     * @return 导出行列表
     */
    @Override
    public List<StandardRoutingExcel> selectExportDataByQuery(Object query) {
        return standardRoutingService.selectStandardRoutingList((StandardRoutingDTO) query).stream()
                .map(standardRoutingConvert::toEntityFromVo).map(standardRoutingConvert::toExcel).toList();
    }
}
