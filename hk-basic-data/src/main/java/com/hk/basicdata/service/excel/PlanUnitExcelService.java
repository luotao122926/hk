package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PlanUnitConvert;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.PlanLocationMapper;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.hk.basicdata.domain.excel.PlanUnitExcel;

import com.hk.basicdata.service.IPlanUnitService;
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
 * 计划单元导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class PlanUnitExcelService extends AbstractExcelService<PlanUnitExcel, PlanUnit, IPlanUnitService> {

    /**
     * 批次已有数据缓存键。
     */
    private static final String EXISTING = "existing";

    /**
     * 批次来源数据缓存键。
     */
    private static final String SOURCES = "sources";

    /**
     * 批次地点数据缓存键。
     */
    private static final String LOCATIONS = "locations";

    @Resource
    private IPlanUnitService planUnitService;

    @Resource
    private PlanUnitConvert planUnitConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper planLocationMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 计划单元业务服务
     */
    @Override
    protected IPlanUnitService getService() {
        return planUnitService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "planUnit";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "计划单元";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<PlanUnitExcel> getEntityClass() {
        return PlanUnitExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<PlanUnit> getPersistenceClass() {
        return PlanUnit.class;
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
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected PlanUnit convertToPersistence(PlanUnitExcel source) {
        return ExcelModelMapper.map(source, PlanUnit.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected PlanUnitExcel convertToExcel(PlanUnit source) {
        return ExcelModelMapper.map(source, PlanUnitExcel.class);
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
    protected void prepareValidation(List<PlanUnit> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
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
        Map<String, Item> items = new HashMap<>();
        Map<String, PlanUnit> existing = new HashMap<>();
        List<String> codes = new ArrayList<>(itemCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Item row : itemMapper.selectList(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch))) {
                items.put(normalize(row.getItemCode()), row);
            }
            for (PlanUnit row : planUnitService.list(Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getItemCode, batch))) {
                existing.put(key(row), row);
            }
        }
        Map<String, PlanLocation> locations = new HashMap<>();
        codes = new ArrayList<>(locationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanLocation row : planLocationMapper.selectList(Wrappers.<PlanLocation>lambdaQuery()
                    .in(PlanLocation::getPlanLocationCode, batch))) {
                locations.put(normalize(row.getPlanLocationCode()), row);
            }
        }
        attributes.put(EXISTING, existing);
        attributes.put(SOURCES, items);
        attributes.put(LOCATIONS, locations);
    }

    /**
     * 校验字段长度、枚举、数量和跨字段规则。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(PlanUnit item, ImportValidationContext<PlanUnit> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(planUnitConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 独立校验导入批次唯一性。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateBatchUnique(PlanUnit item, ImportValidationContext<PlanUnit> context, List<String> errors) {
        validateBatchUnique("itemLocation", key(item), "物料与计划地点组合", context, errors);
    }

    /**
     * 校验外键并按来源填充关联快照。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateForeignKey(PlanUnit item, ImportValidationContext<PlanUnit> context, List<String> errors) {
        Map<?, ?> sources = (Map<?, ?>) context.getAttribute(SOURCES);
        Map<?, ?> locations = (Map<?, ?>) context.getAttribute(LOCATIONS);
        Object source = sources.get(normalize(item.getItemCode()));
        if (source instanceof Item material) {
            item.setItemId(material.getId());
            item.setItemCode(material.getItemCode());
            item.setItemName(material.getItemName());
        } else {
            errors.add("物料编码不存在");
        }
        Object locationSource = locations.get(normalize(item.getPlanLocationCode()));
        if (locationSource instanceof PlanLocation location) {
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
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateUniqueness(PlanUnit item, ImportValidationContext<PlanUnit> context, List<String> errors) {
        Map<?, ?> existing = (Map<?, ?>) context.getAttribute(EXISTING);
        Object source = existing.get(key(item));
        if (source instanceof PlanUnit original) {
            if (context.isUpdateSupport()) {
                item.setId(original.getId());
                item.setPlanUnitId(original.getPlanUnitId());
            } else {
                errors.add("物料与计划地点组合已存在");
            }
        } else {
            item.setPlanUnitId(PlanUnit.NUMBER_PREFIX + IdWorker.getIdStr());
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

