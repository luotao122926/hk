package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.InventoryBalanceConvert;
import com.hk.basicdata.domain.InventoryBalance;
import com.hk.basicdata.domain.PlanUnit;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.excel.InventoryBalanceExcel;
import com.hk.basicdata.mapper.PlanUnitMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IInventoryBalanceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.security.utils.DictUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 库存余额导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Service
public class InventoryBalanceExcelService extends AbstractExcelService<InventoryBalanceExcel, InventoryBalance, IInventoryBalanceService, PlanUnit, InventoryBalance, Void, Warehouse> {

    @Resource
    private IInventoryBalanceService inventoryBalanceService;

    @Resource
    private InventoryBalanceConvert inventoryBalanceConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 库存余额业务服务
     */
    @Override
    protected IInventoryBalanceService getService() {
        return inventoryBalanceService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "inventoryBalance";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "库存余额";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<InventoryBalanceExcel> getEntityClass() {
        return InventoryBalanceExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<InventoryBalance> getPersistenceClass() {
        return InventoryBalance.class;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<InventoryBalance> selectPersistenceData(InventoryBalance query) {
        return inventoryBalanceConvert.toEntityListFromVoList(
                inventoryBalanceService.selectInventoryBalanceList(inventoryBalanceConvert.toDto(query)));
    }

    /**
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected InventoryBalance convertToPersistence(InventoryBalanceExcel source) {
        return ExcelModelMapper.map(source, InventoryBalance.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected InventoryBalanceExcel convertToExcel(InventoryBalance source) {
        return ExcelModelMapper.map(source, InventoryBalanceExcel.class);
    }

    /**
     * 分批预加载已有记录和关联数据，逐行校验不访问数据库。
     *
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<InventoryBalance> dataList, boolean updateSupport, String operName,
                                     ValidationData<PlanUnit, InventoryBalance, Void, Warehouse> validationData) {
        Set<Long> unitIds = new LinkedHashSet<>();
        for (InventoryBalance row : dataList) {
            if (row.getPlanUnitId() != null) {
                unitIds.add(row.getPlanUnitId());
            }
        }
        Map<Object, PlanUnit> units = validationData.getSources();
        List<Long> codes = new ArrayList<>(unitIds);
        Map<Object, InventoryBalance> existing = validationData.getExisting();

        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<Long> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanUnit row : planUnitMapper.selectList(Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getId, batch))) {
                units.put(row.getId(), row);
            }
            for (InventoryBalance row : inventoryBalanceService.list(Wrappers.<InventoryBalance>lambdaQuery()
                    .in(InventoryBalance::getPlanUnitId, batch))) {
                existing.put(businessKey(row), row);
            }
        }

        for (InventoryBalance row : dataList) {
            PlanUnit unit = units.get(row.getPlanUnitId());
            if (unit != null) {
                row.setPlanUnitId(unit.getId());
                row.setItemId(unit.getItemId());
                row.setItemCode(unit.getItemCode());
                row.setItemName(unit.getItemName());
                row.setPlanLocationId(unit.getPlanLocationId());
                row.setPlanLocationCode(unit.getPlanLocationCode());
                row.setPlanLocationName(unit.getPlanLocationName());
            }
        }
        validationData.setDictionaryValues(DictUtils.getRequiredDictValues(InventoryBalance.INVENTORY_TYPE_DICT));
        Set<String> warehouseCodes = new LinkedHashSet<>();
        for (InventoryBalance row : dataList) {
            if (row.getWarehouseCode() != null && !row.getWarehouseCode().isBlank()) {
                warehouseCodes.add(row.getWarehouseCode());
            }
        }
        Map<Object, List<Warehouse>> warehouses = validationData.getSourceGroups();
        List<String> warehouseList = new ArrayList<>(warehouseCodes);
        for (int offset = 0; offset < warehouseList.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = warehouseList.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, warehouseList.size()));
            for (Warehouse row : warehouseMapper.selectList(Wrappers.<Warehouse>lambdaQuery().in(Warehouse::getWarehouseCode, batch))) {
                warehouses.computeIfAbsent(normalize(row.getWarehouseCode()), ignored -> new ArrayList<>()).add(row);
            }
        }

        for (InventoryBalance row : dataList) {
            List<Warehouse> matches = warehouses.getOrDefault(normalize(row.getWarehouseCode()), List.of()).stream()
                    .filter(warehouse -> row.getOrgCode() == null || row.getOrgCode().isBlank()
                            || normalize(row.getOrgCode()).equals(normalize(warehouse.getOrgCode())))
                    .toList();
            if (matches.size() == 1) {
                Warehouse warehouse = matches.get(0);
                row.setWarehouseId(warehouse.getId());
                row.setWarehouseCode(warehouse.getWarehouseCode());
                row.setWarehouseName(warehouse.getWarehouseName());
                row.setOrgId(warehouse.getOrgId());
                row.setOrgCode(warehouse.getOrgCode());
                row.setOrgName(warehouse.getOrgName());
            }
            row.setLotNo(row.getLotNo() == null ? "" : row.getLotNo().strip());
        }
    }

    /**
     * 校验字段长度、枚举、数量和跨字段规则。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(InventoryBalance item, ImportValidationContext<InventoryBalance, ValidationData<PlanUnit, InventoryBalance, Void, Warehouse>> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        Set<String> values = context.validationData().getDictionaryValues();
        if (!values.contains(item.getInventoryType())) {
            errors.add("库存类型不在启用的数据字典中");
        }
        validator.validate(inventoryBalanceConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(InventoryBalance item, ImportValidationContext<InventoryBalance, ValidationData<PlanUnit, InventoryBalance, Void, Warehouse>> context) {
        if (item == null) {
            return null;
        }
        return businessKey(item);
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "计划单元、仓库和批次";
    }

    /**
     * 校验外键并按来源填充关联快照。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateForeignKey(InventoryBalance item, ImportValidationContext<InventoryBalance, ValidationData<PlanUnit, InventoryBalance, Void, Warehouse>> context, List<String> errors) {
        PlanUnit source = context.validationData().getSources().get(item.getPlanUnitId());
        if (source == null) {
            errors.add("计划单元标识不存在");
        }
        List<Warehouse> matches = new ArrayList<>();
        for (Warehouse warehouse : context.validationData().getSourceGroups().getOrDefault(normalize(item.getWarehouseCode()), List.of())) {
            if (item.getOrgCode() == null || item.getOrgCode().isBlank()
                    || normalize(item.getOrgCode()).equals(normalize(warehouse.getOrgCode()))) {
                matches.add(warehouse);
            }
        }
        if (matches.size() != 1) {
            errors.add("仓库不存在或编码重复，请填写所属组织编码");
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
    protected void validateUniqueness(InventoryBalance item, ImportValidationContext<InventoryBalance, ValidationData<PlanUnit, InventoryBalance, Void, Warehouse>> context, List<String> errors) {
        InventoryBalance original = context.validationData().getExisting().get(businessKey(item));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("同计划单元、仓库和批次的库存余额已存在");
            }
        }
    }

    /**
     * 构造库存自然业务键。
     *
     * @param item 库存记录
     * @return 计划单元、仓库及批次组合键
     */
    private String businessKey(InventoryBalance item) {
        return String.valueOf(item.getPlanUnitId()) + "|" + normalize(item.getWarehouseCode()) + "|"
                + normalize(item.getOrgCode()) + "|" + normalize(item.getLotNo());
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
