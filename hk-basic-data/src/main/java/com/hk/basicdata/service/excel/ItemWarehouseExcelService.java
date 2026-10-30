package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemWarehouseConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemWarehouse;
import com.hk.basicdata.domain.Warehouse;
import com.hk.basicdata.domain.excel.ItemWarehouseExcel;
import com.hk.basicdata.mapper.ItemMapper;
import com.hk.basicdata.mapper.WarehouseMapper;
import com.hk.basicdata.service.IItemWarehouseService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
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
 * @date 2026-10-28 00:00:00
 */
@Service
public class ItemWarehouseExcelService
        extends AbstractExcelService<ItemWarehouseExcel, ItemWarehouse> {

    @Resource
    private IItemWarehouseService itemWarehouseService;

    @Resource
    private ItemWarehouseConvert itemWarehouseConvert;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private WarehouseMapper warehouseMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 持久化业务服务
     */
    @Override
    protected IItemWarehouseService getService() {
        return itemWarehouseService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "itemWarehouse";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "物料仓库关系";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 导入导出模型类型
     */
    @Override
    public Class<ItemWarehouseExcel> getEntityClass() {
        return ItemWarehouseExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 持久化实体类型
     */
    @Override
    protected Class<ItemWarehouse> getPersistenceClass() {
        return ItemWarehouse.class;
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
     * 将独立 Excel 模型转换为持久化实体。
     *
     * @param source 导入数据
     * @return 持久化实体
     */
    @Override
    protected ItemWarehouse convertToPersistence(ItemWarehouseExcel source) {
        return ExcelModelMapper.map(source, ItemWarehouse.class);
    }

    /**
     * 将持久化实体转换为独立 Excel 模型。
     *
     * @param source 持久化实体
     * @return 导出数据
     */
    @Override
    protected ItemWarehouseExcel convertToExcel(ItemWarehouse source) {
        return ExcelModelMapper.map(source, ItemWarehouseExcel.class);
    }

    /**
     * 汇总预加载物料、仓库及已有关系，逐行校验阶段不访问数据库。
     *
     * @param dataList       当前导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @return 本次导入独享的业务校验数据
     */
    @Override
    protected ImportValidationContext<ItemWarehouse> prepareValidation(List<ItemWarehouse> dataList, boolean updateSupport, String operName) {
        ImportValidationContext<ItemWarehouse> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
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
        Map<String, Item> items = validationData.getCache(SOURCES, Item.class);
        Map<String, String> existing = validationData.getCache(EXISTING, String.class);
        List<String> codes = new ArrayList<>(itemCodes);
        BatchQueryUtils.query(codes, batch -> itemMapper.selectList(
                Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch)))
                .forEach(row -> items.put(normalize(row.getItemCode()), row));
        BatchQueryUtils.query(codes, batch -> itemWarehouseService.list(
                Wrappers.<ItemWarehouse>lambdaQuery().in(ItemWarehouse::getItemCode, batch)))
                .forEach(row -> existing.put(normalize(row.getItemCode()) + ":" + row.getWarehouseId(), String.valueOf(row.getId())));
        Map<String, Warehouse> warehouses = validationData.getCache(REFERENCES, Warehouse.class);
        codes = new ArrayList<>(warehouseCodes);
        BatchQueryUtils.query(codes, batch -> warehouseMapper.selectList(
                Wrappers.<Warehouse>lambdaQuery().in(Warehouse::getWarehouseCode, batch)))
                .forEach(row -> warehouses.put(String.valueOf(row.getId()), row));
        return validationData;
    }

    /**
     * 校验必填、长度和状态取值。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(ItemWarehouse item, ImportValidationContext<ItemWarehouse> context,
                                      List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(itemWarehouseConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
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

    /**
     * 规范化业务编码，保持批次比较的大小写及尾部空格语义。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }

}
