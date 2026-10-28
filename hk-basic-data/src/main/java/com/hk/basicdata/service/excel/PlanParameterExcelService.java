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
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 计划参数导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class PlanParameterExcelService extends AbstractExcelService<PlanParameterExcel, PlanParameter, IPlanParameterService> {

    /**
     * 批次已有数据缓存键。
     */
    private static final String EXISTING = "existing";

    /**
     * 批次来源数据缓存键。
     */
    private static final String SOURCES = "sources";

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
     * @param attributes 批次缓存
     */
    @Override
    protected void prepareValidation(List<PlanParameter> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Set<String> unitCodes = new LinkedHashSet<>();
        for (PlanParameter row : dataList) {
            if (row.getPlanUnitId() != null && !row.getPlanUnitId().isBlank()) {
                unitCodes.add(row.getPlanUnitId());
            }
        }
        Map<String, PlanUnit> units = new HashMap<>();
        Map<String, PlanParameter> existing = new HashMap<>();
        List<String> codes = new ArrayList<>(unitCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanUnit row : planUnitMapper.selectList(Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getPlanUnitId, batch))) {
                units.put(normalize(row.getPlanUnitId()), row);
            }
            for (PlanParameter row : planParameterService.list(Wrappers.<PlanParameter>lambdaQuery()
                    .in(PlanParameter::getPlanUnitId, batch))) {
                existing.put(normalize(row.getPlanUnitId()), row);
            }
        }
        attributes.put(EXISTING, existing);
        attributes.put(SOURCES, units);
    }

    /**
     * 校验字段长度、枚举、数量和跨字段规则。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(PlanParameter item, ImportValidationContext<PlanParameter> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(planParameterConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 独立校验导入批次唯一性。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateBatchUnique(PlanParameter item, ImportValidationContext<PlanParameter> context, List<String> errors) {
        validateBatchUnique("planUnitId", normalize(item.getPlanUnitId()), "计划单元编号", context, errors);
    }

    /**
     * 校验外键并按来源填充关联快照。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(PlanParameter item, ImportValidationContext<PlanParameter> context, List<String> errors) {
        Map<?, ?> sources = (Map<?, ?>) context.getAttribute(SOURCES);
        Object source = sources.get(normalize(item.getPlanUnitId()));
        if (source instanceof PlanUnit unit) {
            item.setPlanUnitRecordId(unit.getId());
            item.setPlanUnitId(unit.getPlanUnitId());
        } else {
            errors.add("计划单元编号不存在");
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
    protected void validateUniqueness(PlanParameter item, ImportValidationContext<PlanParameter> context, List<String> errors) {
        Map<?, ?> existing = (Map<?, ?>) context.getAttribute(EXISTING);
        Object source = existing.get(normalize(item.getPlanUnitId()));
        if (source instanceof PlanParameter original) {
            if (context.isUpdateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("计划单元编号已存在");
            }

        }
    }

    /**
     * 统一业务编码大小写及尾部空格。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }
}

