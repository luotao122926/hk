package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ProductGroup;
import com.hk.basicdata.domain.excel.ItemExcel;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.IProductGroupService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 物料主数据 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ItemExcelService extends AbstractExcelService<ItemExcel, Item, IItemService> {

    @Resource
    private IItemService itemService;

    @Resource
    private ItemConvert itemConvert;

    @Resource
    private IProductGroupService productGroupService;

    @Override
    protected IItemService getService() {
        return itemService;
    }

    @Override
    public String getBusinessType() {
        return "item";
    }

    @Override
    public String getSheetName() {
        return "物料主数据";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<ItemExcel> getEntityClass() {
        return ItemExcel.class;
    }

    @Override
    protected List<Item> selectPersistenceData(Item query) {
        return itemConvert.toEntityListFromVoList(itemService.selectItemList(itemConvert.toDto(query)));
    }

    @Override
    protected Item convertToPersistence(ItemExcel source) {
        return ExcelModelMapper.map(source, Item.class);
    }

    @Override
    protected ItemExcel convertToExcel(Item source) {
        return ExcelModelMapper.map(source, ItemExcel.class);
    }

    @Override
    protected Class<Item> getPersistenceClass() {
        return Item.class;
    }

    /**
     * 一次性加载物料代码和产品组外键校验所需的数据。
     *
     * @param dataList      导入数据集合
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @param attributes    批次共享属性
     */
    @Override
    protected void prepareValidation(List<Item> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Set<String> materialCodes = new HashSet<>();
        Set<Long> productGroupIds = new HashSet<>();
        for (Item item : dataList) {
            if (item == null) {
                continue;
            }
            if (StringUtils.isNotBlank(item.getMaterialCode())) {
                materialCodes.add(item.getMaterialCode());
            }
            if (item.getProductGroupId() != null) {
                productGroupIds.add(item.getProductGroupId());
            }
        }

        Map<String, Long> existingMaterialIds = new HashMap<>();
        if (!materialCodes.isEmpty()) {
            itemService.list(Wrappers.<Item>lambdaQuery()
                            .select(Item::getId, Item::getMaterialCode)
                            .in(Item::getMaterialCode, materialCodes))
                    .forEach(item -> existingMaterialIds.put(item.getMaterialCode(), item.getId()));
        }
        Set<Long> existingProductGroupIds = new HashSet<>();
        if (!productGroupIds.isEmpty()) {
            for (ProductGroup productGroup : productGroupService.listByIds(productGroupIds)) {
                existingProductGroupIds.add(productGroup.getId());
            }
        }
        attributes.put("itemExistingMaterialIds", existingMaterialIds);
        attributes.put("itemExistingProductGroupIds", existingProductGroupIds);
    }

    /**
     * 校验导入物料引用的产品组是否存在。
     *
     * @param item    待校验的物料数据
     * @param context 导入校验上下文
     * @param errors  当前行错误集合
     */
    @Override
    protected void validateForeignKey(Item item, ImportValidationContext<Item> context, List<String> errors) {
        if (item == null || item.getProductGroupId() == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Set<Long> productGroupIds = (Set<Long>) context.getAttribute("itemExistingProductGroupIds");
        if (productGroupIds == null || !productGroupIds.contains(item.getProductGroupId())) {
            errors.add("产品组不存在");
        }
    }

    /**
     * 校验当前导入批次内的物料代码是否重复。
     *
     * @param item    待校验的物料数据
     * @param context 导入校验上下文
     * @param errors  当前行错误集合
     */
    @Override
    protected void validateBatchUnique(Item item, ImportValidationContext<Item> context, List<String> errors) {
        if (item == null || StringUtils.isBlank(item.getMaterialCode())) {
            return;
        }
        validateBatchUnique("materialCode", item.getMaterialCode(), "物料代码", context, errors);
    }

    /**
     * 校验导入物料代码在数据库中的唯一性。
     *
     * @param item    待校验的物料数据
     * @param context 导入校验上下文
     * @param errors  当前行错误集合
     */
    @Override
    protected void validateUniqueness(Item item, ImportValidationContext<Item> context, List<String> errors) {
        if (item == null || StringUtils.isBlank(item.getMaterialCode())) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existingMaterialIds =
                (Map<String, Long>) context.getAttribute("itemExistingMaterialIds");
        Long existingId = existingMaterialIds == null ? null : existingMaterialIds.get(item.getMaterialCode());
        if (existingId == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(existingId);
            return;
        }
        if (!existingId.equals(item.getId())) {
            errors.add("物料代码已存在");
        }
    }
}
