package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ItemWarehouseConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.ItemWarehouse;
import com.hk.basicdata.organization.domain.Warehouse;
import com.hk.basicdata.material.domain.excel.ItemWarehouseExcel;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.organization.mapper.WarehouseMapper;
import com.hk.basicdata.material.service.IItemWarehouseService;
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
 * 物料仓库关系导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ItemWarehouseExcelService
        extends AbstractExcelService<ItemWarehouseExcel, ItemWarehouse> {

    @Resource
    private IItemWarehouseService itemWarehouseService;

    private final ItemWarehouseConvert itemWarehouseConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    /**
     * 注册物料仓库关系导入导出业务。
     *
     * @param itemWarehouseService 业务持久化服务
     * @param itemWarehouseConvert 业务对象转换器
     */
    public ItemWarehouseExcelService(IItemWarehouseService itemWarehouseService, ItemWarehouseConvert itemWarehouseConvert) {
        super(itemWarehouseService, "itemWarehouse", "物料仓库关系", itemWarehouseConvert::toDto);
        this.itemWarehouseService = itemWarehouseService;
        this.itemWarehouseConvert = itemWarehouseConvert;
    }

    /**
     * 按当前页面权限查询导出数据。
     *
     * @param query 导出条件
     * @return 持久化数据
     */
    @Override
    protected List<ItemWarehouse> selectPersistenceData(ItemWarehouse query) {
        return itemWarehouseConvert.toEntityListFromVoList(
                itemWarehouseService.selectItemWarehouseList(itemWarehouseConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ItemWarehouse> context) {
        List<ItemWarehouse> dataList = context.dataList();
        Set<String> itemCodes = new LinkedHashSet<>();
        Set<String> warehouseCodes = new LinkedHashSet<>();
        for (ItemWarehouse row : dataList) {
            if (row != null) {
                if (row.getItemCode() != null && !row.getItemCode().isBlank()) {
                    itemCodes.add(row.getItemCode());
                }
                if (row.getWarehouseCode() != null && !row.getWarehouseCode().isBlank()) {
                    warehouseCodes.add(row.getWarehouseCode());
                }
            }
        }
        Map<String, Item> items = context.getCache(SOURCES, Item.class);
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = new ArrayList<>(itemCodes);
        BatchQueryUtils.query(codes, batch -> itemMapper.selectList(
                Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch)))
                .forEach(row -> items.put(normalize(row.getItemCode()), row));
        BatchQueryUtils.query(codes, batch -> itemWarehouseService.list(
                Wrappers.<ItemWarehouse>lambdaQuery().in(ItemWarehouse::getItemCode, batch)))
                .forEach(row -> existing.put(normalize(row.getItemCode()) + ":" + row.getWarehouseId(), String.valueOf(row.getId())));
        Map<String, Warehouse> warehouses = context.getCache(REFERENCES, Warehouse.class);
        codes = new ArrayList<>(warehouseCodes);
        BatchQueryUtils.query(codes, batch -> warehouseMapper.selectList(
                Wrappers.<Warehouse>lambdaQuery().in(Warehouse::getWarehouseCode, batch)))
                .forEach(row -> warehouses.put(String.valueOf(row.getId()), row));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(ItemWarehouse item, ImportValidationContext<ItemWarehouse> context) {
        if (item == null) {
            return null;
        }
        List<Warehouse> warehouses = matchingWarehouses(item, context);
        if (warehouses.size() != 1) {
            return null;
        }
        return normalize(item.getItemCode()) + ":" + warehouses.get(0).getId();
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料和仓库关系";
    }

    /**
     * 从批次缓存校验关联并填充来源信息，同编码仓库通过组织编码区分。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateForeignKey(ItemWarehouse item, ImportValidationContext<ItemWarehouse> context,
                                      List<String> errors) {
        Item material = context.getCache(SOURCES, Item.class).get(normalize(item.getItemCode()));
        if (material != null) {
            item.setItemId(material.getId());
            item.setItemCode(material.getItemCode());
            item.setItemName(material.getItemName());
        } else {
            errors.add("物料编码不存在");
        }
        List<Warehouse> matches = matchingWarehouses(item, context);
        if (matches.size() != 1) {
            errors.add(matches.isEmpty() ? "仓库编码或所属组织不存在" : "仓库编码对应多个组织，请填写组织编码");
        } else {
            Warehouse warehouse = matches.get(0);
            item.setWarehouseId(warehouse.getId());
            item.setWarehouseCode(warehouse.getWarehouseCode());
            item.setWarehouseName(warehouse.getWarehouseName());
            item.setOrgId(warehouse.getOrgId());
            item.setOrgCode(warehouse.getOrgCode());
            item.setOrgName(warehouse.getOrgName());
        }
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填原关系主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(ItemWarehouse item, ImportValidationContext<ItemWarehouse> context,
                                      List<String> errors) {
        String existingId = context.getCache(EXISTING, String.class).get(normalize(item.getItemCode()) + ":" + item.getWarehouseId());
        if (existingId != null) {
            if (context.updateSupport()) {
                item.setId(Long.valueOf(existingId));
            } else {
                errors.add("物料和仓库关系已存在");
            }
        }
    }

    /**
     * 从批次缓存定位具体仓库，不访问数据库。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @return 匹配仓库
     */
    private List<Warehouse> matchingWarehouses(ItemWarehouse item, ImportValidationContext<ItemWarehouse> context) {
        List<Warehouse> matches = new ArrayList<>();
        for (Warehouse warehouse : context.getCache(REFERENCES, Warehouse.class).values()) {
            if (normalize(item.getWarehouseCode()).equals(normalize(warehouse.getWarehouseCode()))
                    && (normalize(item.getOrgCode()).isEmpty()
                    || normalize(item.getOrgCode()).equals(normalize(warehouse.getOrgCode())))) {
                matches.add(warehouse);
            }
        }
        return matches;
    }

}
