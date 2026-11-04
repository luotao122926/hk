package com.hk.basicdata.inventory.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.inventory.convert.InventoryBalanceConvert;
import com.hk.basicdata.inventory.domain.InventoryBalance;
import com.hk.basicdata.planning.domain.PlanUnit;
import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.inventory.domain.excel.InventoryBalanceExcel;
import com.hk.basicdata.planning.mapper.PlanUnitMapper;
import com.hk.basicdata.organization.mapper.WarehouseMapper;
import com.hk.basicdata.inventory.service.IInventoryBalanceService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;

/**
 * 库存余额导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class InventoryBalanceExcelService extends AbstractExcelService<InventoryBalanceExcel, InventoryBalance> {

    @Resource
    private IInventoryBalanceService inventoryBalanceService;

    private final InventoryBalanceConvert inventoryBalanceConvert;

    @Resource
    private PlanUnitMapper planUnitMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    /**
     * 注册库存余额导入导出业务。
     *
     * @param inventoryBalanceService 业务持久化服务
     * @param inventoryBalanceConvert 业务对象转换器
     */
    public InventoryBalanceExcelService(IInventoryBalanceService inventoryBalanceService, InventoryBalanceConvert inventoryBalanceConvert) {
        super(inventoryBalanceService, "inventoryBalance", "库存余额", inventoryBalanceConvert::toDto);
        this.inventoryBalanceService = inventoryBalanceService;
        this.inventoryBalanceConvert = inventoryBalanceConvert;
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
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<InventoryBalance> context) {
        List<InventoryBalance> dataList = context.dataList();
        Set<Long> unitIds = new LinkedHashSet<>();
        Set<String> warehouseCodes = new LinkedHashSet<>();
        for (InventoryBalance row : dataList) {
            if (row.getPlanUnitId() != null) {
                unitIds.add(row.getPlanUnitId());
            }
            if (row.getWarehouseCode() != null && !row.getWarehouseCode().isBlank()) {
                warehouseCodes.add(row.getWarehouseCode());
            }
        }
        Map<String, PlanUnit> units = context.getCache(SOURCES, PlanUnit.class);
        List<Long> codes = new ArrayList<>(unitIds);
        Map<String, InventoryBalance> existing = context.getCache(EXISTING, InventoryBalance.class);

        BatchQueryUtils.query(codes, batch -> planUnitMapper.selectList(
                Wrappers.<PlanUnit>lambdaQuery().in(PlanUnit::getId, batch)))
                .forEach(row -> units.put(String.valueOf(row.getId()), row));
        BatchQueryUtils.query(codes, batch -> inventoryBalanceService.list(
                Wrappers.<InventoryBalance>lambdaQuery().in(InventoryBalance::getPlanUnitId, batch)))
                .forEach(row -> existing.put(businessKey(row), row));

        Map<String, Warehouse> warehouses = context.getCache(REFERENCES, Warehouse.class);
        List<String> warehouseList = new ArrayList<>(warehouseCodes);
        BatchQueryUtils.query(warehouseList, batch -> warehouseMapper.selectList(
                Wrappers.<Warehouse>lambdaQuery().in(Warehouse::getWarehouseCode, batch)))
                .forEach(row -> warehouses.put(String.valueOf(row.getId()), row));

        for (InventoryBalance row : dataList) {
            PlanUnit unit = units.get(String.valueOf(row.getPlanUnitId()));
            if (unit != null) {
                row.setPlanUnitId(unit.getId());
                row.setItemId(unit.getItemId());
                row.setItemCode(unit.getItemCode());
                row.setItemName(unit.getItemName());
                row.setPlanLocationId(unit.getPlanLocationId());
                row.setPlanLocationCode(unit.getPlanLocationCode());
                row.setPlanLocationName(unit.getPlanLocationName());
            }
            String warehouseCode = normalize(row.getWarehouseCode());
            String orgCode = normalize(row.getOrgCode());
            List<Warehouse> matches = warehouses.values().stream()
                    .filter(warehouse -> warehouseCode.equals(normalize(warehouse.getWarehouseCode())))
                    .filter(warehouse -> row.getOrgCode() == null || row.getOrgCode().isBlank()
                            || orgCode.equals(normalize(warehouse.getOrgCode())))
                    .limit(2)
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
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(InventoryBalance item, ImportValidationContext<InventoryBalance> context) {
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
    protected void validateForeignKey(InventoryBalance item, ImportValidationContext<InventoryBalance> context, List<String> errors) {
        PlanUnit source = context.getCache(SOURCES, PlanUnit.class).get(String.valueOf(item.getPlanUnitId()));
        if (source == null) {
            errors.add("计划单元标识不存在");
        }
        List<Warehouse> matches = new ArrayList<>();
        for (Warehouse warehouse : context.getCache(REFERENCES, Warehouse.class).values()) {
            if (normalize(item.getWarehouseCode()).equals(normalize(warehouse.getWarehouseCode()))
                    && (item.getOrgCode() == null || item.getOrgCode().isBlank()
                    || normalize(item.getOrgCode()).equals(normalize(warehouse.getOrgCode())))) {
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
    protected void validateUniqueness(InventoryBalance item, ImportValidationContext<InventoryBalance> context, List<String> errors) {
        InventoryBalance original = context.getCache(EXISTING, InventoryBalance.class).get(businessKey(item));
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
        return item.getPlanUnitId() + "|" + normalize(item.getWarehouseCode()) + "|"
                + normalize(item.getOrgCode()) + "|" + normalize(item.getLotNo());
    }

}
