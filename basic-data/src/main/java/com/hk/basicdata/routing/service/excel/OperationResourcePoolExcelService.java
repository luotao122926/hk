package com.hk.basicdata.routing.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.routing.convert.OperationResourcePoolConvert;
import com.hk.basicdata.routing.domain.OperationResourcePool;
import com.hk.basicdata.routing.domain.dto.OperationResourcePoolDTO;
import com.hk.basicdata.routing.domain.excel.OperationResourcePoolExcel;
import com.hk.basicdata.routing.service.IOperationResourcePoolService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import com.hk.basicdata.routing.domain.Operation;
import com.hk.basicdata.routing.mapper.OperationMapper;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 工序资源池导入导出，按工序与资源池组合覆盖更新。
 *
 * @author hk
 * @date 2026-11-16 15:54:45
 */
@Service
public class OperationResourcePoolExcelService extends AbstractExcelService<OperationResourcePoolExcel, OperationResourcePool> {

    @Resource
    private OperationMapper operationMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    @Resource
    private IOperationResourcePoolService operationResourcePoolService;

    @Resource
    private OperationResourcePoolConvert operationResourcePoolConvert;

    /**
     * 依赖注入完成后注册工序资源池导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("operationResourcePool", "工序资源池", operationResourcePoolConvert::toDto);
    }

    /**
     * 批量预取唯一关联、资源池及工序，当前批次内完成关联解析。
     *
     * @param context 当前导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<OperationResourcePool> context) {
        List<String> poolCodes = context.dataList().stream().filter(Objects::nonNull).map(OperationResourcePool::getPoolCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var existing = context.getCache(EXISTING, String.class);
        var originals = context.getCache("originals", OperationResourcePool.class);
        BatchQueryUtils.query(poolCodes, batch -> operationResourcePoolService.list(
                Wrappers.<OperationResourcePool>lambdaQuery().in(OperationResourcePool::getPoolCode, batch)))
                .forEach(row -> {
                    String key = associationKey(row);
                    existing.put(key, String.valueOf(row.getId()));
                    originals.put(key, row);
                });
        var pools = context.getCache("pools", ResourcePool.class);
        BatchQueryUtils.query(poolCodes, batch -> resourcePoolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(row -> pools.put(normalizeCode(row.getPoolCode()), row));
        List<String> codes = context.dataList().stream().filter(Objects::nonNull).map(OperationResourcePool::getOperationCode)
                .filter(value -> value != null && !value.isBlank()).distinct().toList();
        var operationList = context.getCache("operationList", Operation.class);
        BatchQueryUtils.query(codes, batch -> operationMapper.selectList(Wrappers.<Operation>lambdaQuery().in(Operation::getOperationCode, batch)))
                .forEach(row -> operationList.put(normalizeCode(row.getOperationCode()), row));
        for (OperationResourcePool row : context.dataList()) {
            if (row == null) continue;
            Operation operation = operationList.get(normalizeCode(row.getOperationCode()));
            row.setOperationId(operation == null ? null : operation.getId());
            row.setOperationName(operation == null ? null : operation.getOperationName());
            if (operation != null) row.setOperationCode(operation.getOperationCode());
            ResourcePool pool = pools.get(normalizeCode(row.getPoolCode()));
            row.setPoolId(pool == null ? null : pool.getId());
            row.setPoolName(pool == null ? null : pool.getPoolName());
            if (pool != null) row.setPoolCode(pool.getPoolCode());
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
     * 构造工序与资源池的组合键。
     *
     * @param item 关联
     * @return 组合键
     */
    private String associationKey(OperationResourcePool item) {
        String operationCode = normalizeCode(item.getOperationCode());
        return operationCode.length() + ":" + operationCode + normalizeCode(item.getPoolCode());
    }

    /**
     * 提供批内唯一键，无效必填字段由字段校验报告。
     *
     * @param item 导入关联
     * @param context 当前批次
     * @return 组合键，缺少必填值时为空
     */
    @Override
    protected Object getBatchUniqueValue(OperationResourcePool item, ImportValidationContext<OperationResourcePool> context) {
        return item == null || item.getOperationCode() == null || item.getOperationCode().isBlank() || item.getPoolCode() == null || item.getPoolCode().isBlank()
                ? null : associationKey(item);
    }

    /**
     * 提供重复关联的提示名称。
     *
     * @return 唯一关联名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "工序与资源池组合";
    }

    /**
     * 校验工序及资源池编码必须命中有效记录。
     *
     * @param item 导入关联
     * @param context 当前批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(OperationResourcePool item, ImportValidationContext<OperationResourcePool> context, List<String> errors) {
        if (item.getOperationId() == null) errors.add("工序编码不能为空且必须存在");
        if (item.getPoolId() == null) errors.add("资源池编码不能为空且必须存在");
    }

    /**
     * 覆盖导入时保留仅导出的状态与备注。
     *
     * @param item 当前关联
     * @param context 当前批次上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(OperationResourcePool item, ImportValidationContext<OperationResourcePool> context, List<String> errors) {
        OperationResourcePool original = context.getCache("originals", OperationResourcePool.class).get(associationKey(item));
        if (context.updateSupport() && original != null) {
            item.setStatus(original.getStatus());
            item.setRemark(original.getRemark());
        }
        super.validateFieldLegal(item, context, errors);
    }

    /**
     * 按权限查询导出所需持久化数据。
     *
     * @param query 查询条件
     * @return 关联实体列表
     */
    @Override
    protected List<OperationResourcePool> selectPersistenceData(OperationResourcePool query) {
        return operationResourcePoolConvert.toEntityListFromVoList(operationResourcePoolService.selectOperationResourcePoolList(operationResourcePoolConvert.toDto(query)));
    }

    /**
     * 将导入行显式转换为实体。
     *
     * @param source 导入行
     * @return 关联实体
     */
    @Override
    protected OperationResourcePool convertToPersistence(OperationResourcePoolExcel source) {
        return operationResourcePoolConvert.fromExcel(source);
    }

    /**
     * 将实体显式转换为导出行。
     *
     * @param source 关联实体
     * @return 导出行
     */
    @Override
    protected OperationResourcePoolExcel convertToExcel(OperationResourcePool source) {
        return operationResourcePoolConvert.toExcel(source);
    }

    /**
     * 提供完整查询对象类型，保留审计范围和主键集合条件。
     *
     * @return 关联查询类型
     */
    @Override
    public Class<?> getQueryClass() {
        return OperationResourcePoolDTO.class;
    }

    /**
     * 按完整查询条件和数据权限导出。
     *
     * @param query 关联查询对象
     * @return 导出行列表
     */
    @Override
    public List<OperationResourcePoolExcel> selectExportDataByQuery(Object query) {
        return operationResourcePoolService.selectOperationResourcePoolList((OperationResourcePoolDTO) query).stream()
                .map(operationResourcePoolConvert::toEntityFromVo).map(operationResourcePoolConvert::toExcel).toList();
    }
}
