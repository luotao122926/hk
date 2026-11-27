package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.RoutingStepConvert;
import com.hk.basicdata.routing.domain.Routing;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.domain.RoutingStep;
import com.hk.basicdata.routing.domain.dto.RoutingStepDTO;
import com.hk.basicdata.routing.domain.excel.RoutingStepExcel;
import com.hk.basicdata.routing.mapper.RoutingMapper;
import com.hk.basicdata.routing.mapper.OperationMapper;
import com.hk.basicdata.routing.service.IRoutingStepService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 工艺路径步骤导入导出，按路径编码和工序编码覆盖更新。
 *
 * @author hk
 * @date 2026-11-27 10:20:00
 */
@Service
public class RoutingStepExcelService extends AbstractExcelService<RoutingStepExcel, RoutingStep> {

    @Resource
    private RoutingMapper routingMapper;

    @Resource
    private OperationMapper operationMapper;

    @Resource
    private IRoutingStepService service;

    @Resource
    private RoutingStepConvert convert;

    /**
     * 依赖注入完成后注册工艺路径步骤导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("routingStep", "工艺路径步骤", convert::toDto);
    }

    /**
     * 批量预取路径、工序和已有路径位置，逐行校验不再访问数据库。
     *
     * @param context 当前导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<RoutingStep> context) {
        List<String> routingCodes = context.dataList().stream().filter(Objects::nonNull)
                .map(RoutingStep::getRoutingCode).filter(value -> value != null && !value.isBlank()).distinct().toList();
        var routingList = context.getCache("routingList", Routing.class);
        BatchQueryUtils.query(routingCodes, batch -> routingMapper.selectList(
                Wrappers.<Routing>lambdaQuery().in(Routing::getRoutingCode, batch)))
                .forEach(row -> routingList.put(normalizeCode(row.getRoutingCode()), row));
        List<String> operationCodes = context.dataList().stream().filter(Objects::nonNull)
                .map(RoutingStep::getOperationCode).filter(value -> value != null && !value.isBlank()).distinct().toList();
        var operations = context.getCache("operations", Operation.class);
        BatchQueryUtils.query(operationCodes, batch -> operationMapper.selectList(
                Wrappers.<Operation>lambdaQuery().in(Operation::getOperationCode, batch)))
                .forEach(row -> operations.put(normalizeCode(row.getOperationCode()), row));
        var routingCodesById = routingList.values().stream()
                .collect(Collectors.toMap(Routing::getId, Routing::getRoutingCode));
        var operationCodesById = operations.values().stream()
                .collect(Collectors.toMap(Operation::getId, Operation::getOperationCode));
        var ids = routingCodesById.keySet().stream().toList();
        var existing = context.getCache(EXISTING, String.class);
        var originals = context.getCache("originals", RoutingStep.class);
        var positions = context.getCache("positions", RoutingStep.class);
        BatchQueryUtils.query(ids, batch -> service.list(
                Wrappers.<RoutingStep>lambdaQuery().in(RoutingStep::getRoutingId, batch)))
                .forEach(row -> {
                    String key = associationKey(routingCodesById.get(row.getRoutingId()),
                            operationCodesById.getOrDefault(row.getOperationId(), row.getOperationCode()));
                    existing.put(key, String.valueOf(row.getId()));
                    originals.put(key, row);
                    positions.put(row.getRoutingId() + ":" + row.getSeqNo(), row);
                });
        var sequenceCounts = context.getCache("sequenceCounts", Integer.class);
        context.dataList().stream().filter(Objects::nonNull)
                .filter(row -> row.getRoutingCode() != null && !row.getRoutingCode().isBlank() && row.getSeqNo() != null)
                .forEach(row -> sequenceCounts.merge(normalizeCode(row.getRoutingCode()) + ":" + row.getSeqNo(), 1, Integer::sum));
        context.dataList().stream().filter(Objects::nonNull).forEach(row -> {
            Operation operation = operations.get(normalizeCode(row.getOperationCode()));
            row.setOperationId(operation == null ? null : operation.getId());
            row.setOperationName(operation == null ? null : operation.getOperationName());
            if (operation != null) row.setOperationCode(operation.getOperationCode());
            Routing routing = routingList.get(normalizeCode(row.getRoutingCode()));
            row.setRoutingId(routing == null ? null : routing.getId());
            row.setRoutingName(routing == null ? null : routing.getRoutingName());
            if (routing != null) row.setRoutingCode(routing.getRoutingCode());
        });
    }

    /**
     * 规范化来源编码，与数据库唯一编码比较规则保持一致。
     *
     * @param code 来源业务编码
     * @return 忽略大小写、重音和尾部空白的编码
     */
    private String normalizeCode(String code) {
        return code == null ? "" : Normalizer.normalize(code.stripTrailing(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /**
     * 生成无分隔符碰撞的路径编码与工序编码组合键。
     *
     * @param routingCode 工艺路径编码
     * @param operationCode 工序编码
     * @return 规范化组合键
     */
    private String associationKey(String routingCode, String operationCode) {
        String pathCode = normalizeCode(routingCode);
        return pathCode.length() + ":" + pathCode + normalizeCode(operationCode);
    }

    /**
     * 提供工艺路径编码与工序编码的批内唯一键，不依赖关联ID。
     *
     * @param item 当前导入步骤
     * @param context 当前批次上下文
     * @return 工序关联键，任一编码缺失时为空
     */
    @Override
    protected Object getBatchUniqueValue(RoutingStep item, ImportValidationContext<RoutingStep> context) {
        return item == null || item.getRoutingCode() == null || item.getRoutingCode().isBlank() || item.getOperationCode() == null || item.getOperationCode().isBlank()
                ? null : associationKey(item.getRoutingCode(), item.getOperationCode());
    }

    /**
     * 提供批内及库内重复提示名称。
     *
     * @return 路径位置名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工艺路径与工序编码组合";
    }

    /**
     * 校验来源编码，保持覆盖导入记录的原状态和备注。
     *
     * @param item 当前导入步骤
     * @param context 当前批次上下文
     * @param errors 当前行校验错误
     */
    @Override
    protected void validateFieldLegal(RoutingStep item, ImportValidationContext<RoutingStep> context, List<String> errors) {
        if (item.getRoutingCode() == null || item.getRoutingCode().isBlank()) errors.add("工艺路径编码不能为空");
        else if (item.getRoutingId() == null) errors.add("工艺路径编码不存在");
        if (item.getOperationCode() == null || item.getOperationCode().isBlank()) errors.add("工序编码不能为空");
        else if (item.getOperationId() == null) errors.add("工序编码不存在");
        Object key = getBatchUniqueValue(item, context);
        RoutingStep original = key == null ? null : context.getCache("originals", RoutingStep.class).get(String.valueOf(key));
        if (context.updateSupport() && original != null) {
            item.setStatus(original.getStatus());
            item.setRemark(original.getRemark());
        }
        if (item.getRoutingCode() != null && !item.getRoutingCode().isBlank() && item.getSeqNo() != null) {
            Integer count = context.getCache("sequenceCounts", Integer.class)
                    .get(normalizeCode(item.getRoutingCode()) + ":" + item.getSeqNo());
            if (count != null && count > 1) errors.add("同一批次的工艺路径顺序号重复");
        }
        if (item.getRoutingId() != null && item.getSeqNo() != null) {
            RoutingStep position = context.getCache("positions", RoutingStep.class).get(item.getRoutingId() + ":" + item.getSeqNo());
            if (position != null && (!context.updateSupport() || original == null || !Objects.equals(position.getId(), original.getId()))) {
                errors.add("同一工艺路径的顺序号已存在");
            }
        }
        super.validateFieldLegal(item, context, errors);
    }

    /**
     * 按数据权限查询导出实体。
     *
     * @param query 导出条件
     * @return 步骤实体列表
     */
    @Override
    protected List<RoutingStep> selectPersistenceData(RoutingStep query) {
        return convert.toEntityListFromVoList(service.selectRoutingStepList(convert.toDto(query)));
    }

    /**
     * 转换导入行。
     *
     * @param source 导入行
     * @return 持久化步骤
     */
    @Override
    protected RoutingStep convertToPersistence(RoutingStepExcel source) {
        return convert.fromExcel(source);
    }

    /**
     * 转换导出行。
     *
     * @param source 持久化步骤
     * @return 导出行
     */
    @Override
    protected RoutingStepExcel convertToExcel(RoutingStep source) {
        return convert.toExcel(source);
    }

    /**
     * 提供完整导出查询类型。
     *
     * @return 查询DTO类型
     */
    @Override
    public Class<?> getQueryClass() {
        return RoutingStepDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 步骤查询条件
     * @return 导出行列表
     */
    @Override
    public List<RoutingStepExcel> selectExportDataByQuery(Object query) {
        return service.selectRoutingStepList((RoutingStepDTO) query).stream()
                .map(convert::toEntityFromVo).map(convert::toExcel).toList();
    }
}
