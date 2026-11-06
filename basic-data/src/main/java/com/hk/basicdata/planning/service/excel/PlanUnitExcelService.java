package com.hk.basicdata.planning.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.PlanUnitConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.planning.domain.excel.PlanUnitExcel;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.planning.service.IPlanUnitService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 计划单元导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class PlanUnitExcelService extends AbstractExcelService<PlanUnitExcel, PlanUnit> {

    @Resource
    private IPlanUnitService planUnitService;

    private final PlanUnitConvert planUnitConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper planLocationMapper;

    /**
     * 注册计划单元导入导出业务。
     *
     * @param planUnitService 业务持久化服务
     * @param planUnitConvert 业务对象转换器
     */
    public PlanUnitExcelService(IPlanUnitService planUnitService, PlanUnitConvert planUnitConvert) {
        super(planUnitService, "planUnit", "计划单元", planUnitConvert::toDto);
        this.planUnitService = planUnitService;
        this.planUnitConvert = planUnitConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<PlanUnit> selectPersistenceData(PlanUnit query) {
        return planUnitConvert.toEntityListFromVoList(
                planUnitService.selectPlanUnitList(planUnitConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<PlanUnit> context) {
        List<PlanUnit> dataList = context.dataList();
        Set<String> itemCodes = new LinkedHashSet<>();
        Set<String> locationCodes = new LinkedHashSet<>();
        for (PlanUnit row : dataList) {
            if (row.getItemCode() != null && !row.getItemCode().isBlank()) {
                itemCodes.add(row.getItemCode());
            }
            if (row.getPlanLocationCode() != null && !row.getPlanLocationCode().isBlank()) {
                locationCodes.add(row.getPlanLocationCode());
            }
        }
        Map<String, Item> items = context.getCache(SOURCES, Item.class);
        Map<String, PlanUnit> existing = context.getCache(EXISTING, PlanUnit.class);
        List<String> codes = new ArrayList<>(itemCodes);
        BatchQueryUtils.query(codes, batch -> itemMapper.selectList(
                Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch)))
                .forEach(row -> items.put(normalize(row.getItemCode()), row));
        BatchQueryUtils.query(codes, batch -> planUnitService.list(
                Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getItemCode, batch)))
                .forEach(row -> existing.put(key(row), row));
        Map<String, PlanLocation> locations = context.getCache(REFERENCES, PlanLocation.class);
        codes = new ArrayList<>(locationCodes);
        BatchQueryUtils.query(codes, batch -> planLocationMapper.selectList(
                Wrappers.<PlanLocation>lambdaQuery().in(PlanLocation::getPlanLocationCode, batch)))
                .forEach(row -> locations.put(normalize(row.getPlanLocationCode()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(PlanUnit item, ImportValidationContext<PlanUnit> context) {
        if (item == null) {
            return null;
        }
        return key(item);
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料与计划地点组合";
    }

    /**
     * 校验外键并按来源填充关联快照。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateForeignKey(PlanUnit item, ImportValidationContext<PlanUnit> context, List<String> errors) {
        Item material = context.getCache(SOURCES, Item.class).get(normalize(item.getItemCode()));
        if (material != null) {
            item.setItemId(material.getId());
            item.setItemCode(material.getItemCode());
            item.setItemName(material.getItemName());
        } else {
            errors.add("物料编码不存在");
        }
        PlanLocation location = context.getCache(REFERENCES, PlanLocation.class).get(normalize(item.getPlanLocationCode()));
        if (location != null) {
            item.setPlanLocationId(location.getId());
            item.setPlanLocationCode(location.getPlanLocationCode());
            item.setPlanLocationName(location.getLocationName());
        } else {
            errors.add("计划地点代码不存在");
        }
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(PlanUnit item, ImportValidationContext<PlanUnit> context, List<String> errors) {
        PlanUnit original = context.getCache(EXISTING, PlanUnit.class).get(key(item));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("物料与计划地点组合已存在");
            }
        }
    }

    /**
     * 构建物料与地点组合唯一键。
     *
     * @param item 计划单元
     * @return 唯一键
     */
    private String key(PlanUnit item) {
        return normalize(item.getItemCode()) + "\u0001" + normalize(item.getPlanLocationCode());
    }

}
