package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PlanParameterConvert;
import com.hk.basicdata.domain.PlanParameter;

import com.hk.basicdata.domain.PlanUnit;

import com.hk.basicdata.mapper.PlanUnitMapper;

import com.hk.basicdata.domain.excel.PlanParameterExcel;

import com.hk.basicdata.service.IPlanParameterService;
import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService.ValidationData;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 计划参数导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class PlanParameterExcelService extends AbstractExcelService<PlanParameterExcel, PlanParameter, IPlanParameterService, PlanUnit, PlanParameter, Void, Void> {

    @Resource
    private IPlanParameterService planParameterService;

    @Resource
    private PlanParameterConvert planParameterConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 计划参数业务服务
     */
    @Override
    protected IPlanParameterService getService() {
        return planParameterService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "planParameter";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "计划参数";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<PlanParameterExcel> getEntityClass() {
        return PlanParameterExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<PlanParameter> getPersistenceClass() {
        return PlanParameter.class;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<PlanParameter> selectPersistenceData(PlanParameter query) {
        return planParameterConvert.toEntityListFromVoList(
                planParameterService.selectPlanParameterList(planParameterConvert.toDto(query)));
    }

    /**
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected PlanParameter convertToPersistence(PlanParameterExcel source) {
        return ExcelModelMapper.map(source, PlanParameter.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected PlanParameterExcel convertToExcel(PlanParameter source) {
        return ExcelModelMapper.map(source, PlanParameterExcel.class);
    }

    /**
     * 分批预加载已有记录和关联数据，逐行校验不访问数据库。
     *
     * @param dataList 导入数据
     * @param updateSupport 是否支持更新
     * @param operName 操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<PlanParameter> dataList, boolean updateSupport, String operName,
                                     ValidationData<PlanUnit, PlanParameter, Void, Void> validationData) {
        Set<Long> unitIds = new LinkedHashSet<>();
        for (PlanParameter row : dataList) {
            if (row.getPlanUnitId() != null) {
                unitIds.add(row.getPlanUnitId());
            }
        }
        Map<Object, PlanUnit> units = validationData.getSources();
        Map<Object, PlanParameter> existing = validationData.getExisting();
        List<Long> codes = new ArrayList<>(unitIds);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanUnit row : planUnitMapper.selectList(Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getId, batch))) {
                units.put(row.getId(), row);
            }
            for (PlanParameter row : planParameterService.list(Wrappers.<PlanParameter>lambdaQuery()
                    .in(PlanParameter::getPlanUnitId, batch))) {
                existing.put(row.getPlanUnitId(), row);
            }
        }

    }

    /**
     * 校验字段长度、枚举、数量和跨字段规则。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(PlanParameter item, ImportValidationContext<PlanParameter, ValidationData<PlanUnit, PlanParameter, Void, Void>> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(planParameterConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item 导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(PlanParameter item, ImportValidationContext<PlanParameter, ValidationData<PlanUnit, PlanParameter, Void, Void>> context) {
        if (item == null) {
            return null;
        }
        return String.valueOf(item.getPlanUnitId());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "计划单元标识";
    }

    /**
     * 校验外键并按来源填充关联快照。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(PlanParameter item, ImportValidationContext<PlanParameter, ValidationData<PlanUnit, PlanParameter, Void, Void>> context, List<String> errors) {
        PlanUnit unit = context.validationData().getSources().get(item.getPlanUnitId());
        if (unit != null) {
            item.setPlanUnitId(unit.getId());
        } else {
            errors.add("计划单元标识不存在");
        }
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateUniqueness(PlanParameter item, ImportValidationContext<PlanParameter, ValidationData<PlanUnit, PlanParameter, Void, Void>> context, List<String> errors) {
        PlanParameter original = context.validationData().getExisting().get(item.getPlanUnitId());
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("计划单元标识已存在");
            }

        }
    }
}
