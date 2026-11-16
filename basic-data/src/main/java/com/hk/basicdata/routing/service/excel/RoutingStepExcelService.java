package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.RoutingStepConvert;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.excel.RoutingStepExcel;
import com.hk.basicdata.routing.service.IRoutingStepService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 工艺路径导入导出，按路径编号与顺序号覆盖更新。
 *
 * @author hk
 * @date 2026-11-16 15:35:19
 */
@Service
public class RoutingStepExcelService extends AbstractExcelService<RoutingStepExcel, RoutingStep> {

    @Resource
    private RoutingMapper routingMapper;

    private final IRoutingStepService routingStepService;

    private final RoutingStepConvert routingStepConvert;

    /**
     * 注册工艺路径步骤导入导出策略。
     *
     * @param routingStepService 工艺路径步骤业务服务
     * @param routingStepConvert 模型转换器
     */
    public RoutingStepExcelService(IRoutingStepService routingStepService, RoutingStepConvert routingStepConvert) {
        super(routingStepService, "routingStep", "工艺路径", routingStepConvert::toDto);
        this.routingStepService = routingStepService;
        this.routingStepConvert = routingStepConvert;
    }

    /**
     * 批量预取路径位置及工序，当前批次内完成关联解析。
     *
     * @param context 当前导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<RoutingStep> context) {
        List<String> paths = context.dataList().stream().filter(Objects::nonNull).map(RoutingStep::getRoutingStepCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        BatchQueryUtils.query(paths, batch -> routingStepService.list(
                Wrappers.<RoutingStep>lambdaQuery().in(RoutingStep::getRoutingStepCode, batch)))
                .forEach(row -> existing.put(stepKey(row), String.valueOf(row.getId())));
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(RoutingStep::getRoutingCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var routingList = context.getCache("routingList", Routing.class);
        BatchQueryUtils.query(codes, batch -> routingMapper.selectList(
                Wrappers.<Routing>lambdaQuery().in(Routing::getRoutingCode, batch)))
                .forEach(row -> routingList.put(normalizeCode(row.getRoutingCode()), row));
        for (RoutingStep row : context.dataList()) {
            if (row == null) continue;
            Routing routing = routingList.get(normalizeCode(row.getRoutingCode()));
            row.setRoutingId(routing == null ? null : routing.getId());
            row.setRoutingName(routing == null ? null : routing.getRoutingName());
            if (routing != null) row.setRoutingCode(routing.getRoutingCode());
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
    private String stepKey(RoutingStep item) {
        return normalizeCode(item.getRoutingStepCode()) + ":" + item.getSeqNo();
    }

    /**
     * 提供批内唯一键，无效必填字段由字段校验报告。
     *
     * @param item 导入步骤
     * @param context 当前批次
     * @return 组合键，缺少必填值时为空
     */
    @Override
    protected Object getBatchUniqueValue(RoutingStep item, ImportValidationContext<RoutingStep> context) {
        return item == null || item.getRoutingStepCode() == null || item.getRoutingStepCode().isBlank()
                || item.getSeqNo() == null ? null : stepKey(item);
    }

    /**
     * 提供重复位置的提示名称。
     *
     * @return 唯一位置名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工艺路径编号与顺序号组合";
    }

    /**
     * 校验工序编码必须命中已有工序。
     *
     * @param item 导入步骤
     * @param context 当前批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(RoutingStep item, ImportValidationContext<RoutingStep> context, List<String> errors) {
        if (item.getRoutingId() == null) errors.add("工序编码不能为空且必须存在");
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 路径步骤实体列表
     */
    @Override
    protected List<RoutingStep> selectPersistenceData(RoutingStep query) {
        return routingStepConvert.toEntityListFromVoList(routingStepService.selectRoutingStepList(routingStepConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 路径步骤实体
     */
    @Override
    protected RoutingStep convertToPersistence(RoutingStepExcel source) {
        return routingStepConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 路径步骤实体
     * @return 导出行
     */
    @Override
    protected RoutingStepExcel convertToExcel(RoutingStep source) {
        return routingStepConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 路径步骤查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return RoutingStepDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 路径步骤查询对象
     * @return 导出行列表
     */
    @Override
    public List<RoutingStepExcel> selectExportDataByQuery(Object query) {
        return routingStepService.selectRoutingStepList((RoutingStepDTO) query).stream()
                .map(routingStepConvert::toEntityFromVo).map(routingStepConvert::toExcel).toList();
    }
}
