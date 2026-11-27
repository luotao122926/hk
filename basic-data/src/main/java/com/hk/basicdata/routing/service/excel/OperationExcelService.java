package com.hk.basicdata.routing.service.excel;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.OperationConvert;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.domain.dto.OperationDTO;
import com.hk.basicdata.routing.domain.excel.OperationExcel;
import com.hk.basicdata.routing.service.IOperationService;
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
 * 工序导入导出，编码唯一性按批次预取，支持按编码更新。
 *
 * @author hk
 * @date 2026-11-27 11:15:00
 */
@Service
public class OperationExcelService extends AbstractExcelService<OperationExcel, Operation> {

    @Resource
    private IOperationService operationService;

    @Resource
    private OperationConvert operationConvert;

    /**
     * 依赖注入完成后注册工序导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("operation", "工序", operationConvert::toDto);
    }

    /**
     * 预加载当前批次编码对应的主键及仅导出字段。
     *
     * @param context 批次校验上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Operation> context) {
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(Operation::getOperationCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        var originals = context.getCache(ImportValidationContext.SOURCES, Operation.class);
        BatchQueryUtils.query(codes, batch -> operationService.list(
                Wrappers.<Operation>lambdaQuery().in(Operation::getOperationCode, batch)))
                .forEach(row -> {
                    String key = codeKey(row.getOperationCode());
                    existing.put(key, String.valueOf(row.getId()));
                    originals.put(key, row);
                });
    }

    /**
     * 覆盖导入时保留原有状态和备注，仅校验可导入业务字段。
     *
     * @param item 导入实体
     * @param context 批次校验上下文
     * @param errors 当前行校验错误
     */
    @Override
    protected void validateFieldLegal(Operation item, ImportValidationContext<Operation> context, List<String> errors) {
        if (context.updateSupport() && item.getOperationCode() != null && !item.getOperationCode().isBlank()) {
            Operation original = context.getCache(ImportValidationContext.SOURCES, Operation.class)
                    .get(codeKey(item.getOperationCode()));
            if (original != null) {
                item.setStatus(original.getStatus());
                item.setRemark(original.getRemark());
            }
        }
        super.validateFieldLegal(item, context, errors);
    }
    /**
     * 规范化不区分大小写和重音的编码，兼容数据库唯一索引。
     *
     * @param code 工序编码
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
    protected Object getBatchUniqueValue(Operation item, ImportValidationContext<Operation> context) {
        return item == null || item.getOperationCode() == null || item.getOperationCode().isBlank()
                ? null : codeKey(item.getOperationCode());
    }

    /**
     * 提供重复编码提示字段。
     *
     * @return 字段中文名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工序编码";
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 工序实体列表
     */
    @Override
    protected List<Operation> selectPersistenceData(Operation query) {
        return operationConvert.toEntityListFromVoList(operationService.selectOperationList(operationConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 工序实体
     */
    @Override
    protected Operation convertToPersistence(OperationExcel source) {
        return operationConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 工序实体
     * @return 导出行
     */
    @Override
    protected OperationExcel convertToExcel(Operation source) {
        return operationConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 工序查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return OperationDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 工序查询对象
     * @return 导出行列表
     */
    @Override
    public List<OperationExcel> selectExportDataByQuery(Object query) {
        return operationService.selectOperationList((OperationDTO) query).stream()
                .map(operationConvert::toEntityFromVo).map(operationConvert::toExcel).toList();
    }
}
