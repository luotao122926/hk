package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.StandardRoutingStepConvert;
import com.hk.basicdata.routing.domain.StandardRoutingStep;
import com.hk.basicdata.routing.domain.dto.StandardRoutingStepDTO;
import com.hk.basicdata.routing.domain.excel.StandardRoutingStepExcel;
import com.hk.basicdata.routing.service.IStandardRoutingStepService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.hk.basicdata.routing.domain.StandardRouting;
import com.hk.basicdata.routing.mapper.StandardRoutingMapper;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 标准工艺路径导入导出，按路径编号与顺序号覆盖更新。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Service
public class StandardRoutingStepExcelService extends AbstractExcelService<StandardRoutingStepExcel, StandardRoutingStep> {

    @Resource
    private StandardRoutingMapper standardRoutingMapper;

    private final IStandardRoutingStepService standardRoutingStepService;

    private final StandardRoutingStepConvert standardRoutingStepConvert;

    /**
     * 注册标准工艺路径步骤导入导出策略。
     *
     * @param standardRoutingStepService 标准工艺路径步骤业务服务
     * @param standardRoutingStepConvert 模型转换器
     */
    public StandardRoutingStepExcelService(IStandardRoutingStepService standardRoutingStepService, StandardRoutingStepConvert standardRoutingStepConvert) {
        super(standardRoutingStepService, "standardRoutingStep", "标准工艺路径", standardRoutingStepConvert::toDto);
        this.standardRoutingStepService = standardRoutingStepService;
        this.standardRoutingStepConvert = standardRoutingStepConvert;
    }

    /**
     * 批量预取路径位置及标准工序，当前批次内完成关联解析。
     *
     * @param context 当前导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<StandardRoutingStep> context) {
        List<String> paths = context.dataList().stream().filter(Objects::nonNull).map(StandardRoutingStep::getStandardRoutingStepCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(paths, batch -> standardRoutingStepService.list(
                Wrappers.<StandardRoutingStep>lambdaQuery().in(StandardRoutingStep::getStandardRoutingStepCode, batch)))
                .forEach(row -> existing.put(stepKey(row), String.valueOf(row.getId())));
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(StandardRoutingStep::getStandardRoutingCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var standardRoutingList = context.getCache("standardRoutingList", StandardRouting.class);
        BatchQueryUtils.query(codes, batch -> standardRoutingMapper.selectList(
                Wrappers.<StandardRouting>lambdaQuery().in(StandardRouting::getStandardRoutingCode, batch)))
                .forEach(row -> standardRoutingList.put(normalizeCode(row.getStandardRoutingCode()), row));
        for (StandardRoutingStep row : context.dataList()) {
            if (row == null) continue;
            StandardRouting standardRouting = standardRoutingList.get(normalizeCode(row.getStandardRoutingCode()));
            row.setStandardRoutingId(standardRouting == null ? null : standardRouting.getId());
            row.setStandardRoutingName(standardRouting == null ? null : standardRouting.getStandardRoutingName());
            if (standardRouting != null) row.setStandardRoutingCode(standardRouting.getStandardRoutingCode());
        }
    }

    /**
     * 规范化数据库不区分大小写及重音的编码。
     *
     * @param value 编码
     * @return 比较键，空值返回空字符串
     */
    private String normalizeCode(String value) {
        return value == null ? "" : Normalizer.normalize(value.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 构造路径与顺序号的组合键。
     *
     * @param item 路径步骤
     * @return 组合键
     */
    private String stepKey(StandardRoutingStep item) {
        return normalizeCode(item.getStandardRoutingStepCode()) + ":" + item.getSeqNo();
    }

    /**
     * 提供批内唯一键，无效必填字段由字段校验报告。
     *
     * @param item 导入步骤
     * @param context 当前批次
     * @return 组合键，缺少必填值时为空
     */
    @Override
    protected Object getBatchUniqueValue(StandardRoutingStep item, ImportValidationContext<StandardRoutingStep> context) {
        return item == null || item.getStandardRoutingStepCode() == null || item.getStandardRoutingStepCode().isBlank()
                || item.getSeqNo() == null ? null : stepKey(item);
    }

    /**
     * 提供重复位置的提示名称。
     *
     * @return 唯一位置名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "标准工艺路径编号与顺序号组合";
    }

    /**
     * 校验标准工序编码必须命中已有标准工序。
     *
     * @param item 导入步骤
     * @param context 当前批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(StandardRoutingStep item, ImportValidationContext<StandardRoutingStep> context, List<String> errors) {
        if (item.getStandardRoutingId() == null) errors.add("标准工序编码不能为空且必须存在");
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 路径步骤实体列表
     */
    @Override
    protected List<StandardRoutingStep> selectPersistenceData(StandardRoutingStep query) {
        return standardRoutingStepConvert.toEntityListFromVoList(standardRoutingStepService.selectStandardRoutingStepList(standardRoutingStepConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 路径步骤实体
     */
    @Override
    protected StandardRoutingStep convertToPersistence(StandardRoutingStepExcel source) {
        return standardRoutingStepConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 路径步骤实体
     * @return 导出行
     */
    @Override
    protected StandardRoutingStepExcel convertToExcel(StandardRoutingStep source) {
        return standardRoutingStepConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 路径步骤查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return StandardRoutingStepDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 路径步骤查询对象
     * @return 导出行列表
     */
    @Override
    public List<StandardRoutingStepExcel> selectExportDataByQuery(Object query) {
        return standardRoutingStepService.selectStandardRoutingStepList((StandardRoutingStepDTO) query).stream()
                .map(standardRoutingStepConvert::toEntityFromVo).map(standardRoutingStepConvert::toExcel).toList();
    }
}
