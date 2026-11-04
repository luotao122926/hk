package com.hk.basicdata.planning.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.PlanParameterConvert;
import com.hk.basicdata.planning.domain.PlanParameter;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.excel.PlanParameterExcel;
import com.hk.basicdata.planning.mapper.PlanUnitMapper;
import com.hk.basicdata.planning.service.IPlanParameterService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 计划参数导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class PlanParameterExcelService extends AbstractExcelService<PlanParameterExcel, PlanParameter> {

    @Resource
    private IPlanParameterService planParameterService;

    private final PlanParameterConvert planParameterConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    /**
     * 注册计划参数导入导出业务。
     *
     * @param planParameterService 业务持久化服务
     * @param planParameterConvert 业务对象转换器
     */
    public PlanParameterExcelService(IPlanParameterService planParameterService, PlanParameterConvert planParameterConvert) {
        super(planParameterService, "planParameter", "计划参数", planParameterConvert::toDto);
        this.planParameterService = planParameterService;
        this.planParameterConvert = planParameterConvert;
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
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<PlanParameter> context) {
        List<PlanParameter> dataList = context.dataList();
        Set<Long> unitIds = new LinkedHashSet<>();
        for (PlanParameter row : dataList) {
            if (row.getPlanUnitId() != null) {
                unitIds.add(row.getPlanUnitId());
            }
        }
        Map<String, PlanUnit> units = context.getCache(SOURCES, PlanUnit.class);
        Map<String, PlanParameter> existing = context.getCache(EXISTING, PlanParameter.class);
        List<Long> codes = new ArrayList<>(unitIds);
        BatchQueryUtils.query(codes, batch -> planUnitMapper.selectList(
                Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getId, batch)))
                .forEach(row -> units.put(String.valueOf(row.getId()), row));
        BatchQueryUtils.query(codes, batch -> planParameterService.list(
                Wrappers.<PlanParameter>lambdaQuery().in(PlanParameter::getPlanUnitId, batch)))
                .forEach(row -> existing.put(String.valueOf(row.getPlanUnitId()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item 导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(PlanParameter item, ImportValidationContext<PlanParameter> context) {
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
    protected void validateForeignKey(PlanParameter item, ImportValidationContext<PlanParameter> context, List<String> errors) {
        PlanUnit unit = context.getCache(SOURCES, PlanUnit.class).get(String.valueOf(item.getPlanUnitId()));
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
    protected void validateUniqueness(PlanParameter item, ImportValidationContext<PlanParameter> context, List<String> errors) {
        PlanParameter original = context.getCache(EXISTING, PlanParameter.class).get(String.valueOf(item.getPlanUnitId()));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("计划单元标识已存在");
            }

        }
    }

}
