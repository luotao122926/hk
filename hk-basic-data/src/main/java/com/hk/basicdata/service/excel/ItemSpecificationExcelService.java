package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemSpecificationConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.excel.ItemSpecificationExcel;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.IItemSpecificationService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 物料规格 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ItemSpecificationExcelService
        extends AbstractExcelService<ItemSpecificationExcel, ItemSpecification> {

    @Resource
    private IItemSpecificationService itemSpecificationService;

    @Resource
    private ItemSpecificationConvert itemSpecificationConvert;

    @Resource
    private IItemService itemService;

    @Override
    protected IItemSpecificationService getService() {
        return itemSpecificationService;
    }

    @Override
    public String getBusinessType() {
        return "itemSpecification";
    }

    @Override
    public String getSheetName() {
        return "物料规格";
    }

    @Override
    public Class<ItemSpecificationExcel> getEntityClass() {
        return ItemSpecificationExcel.class;
    }

    @Override
    protected List<ItemSpecification> selectPersistenceData(ItemSpecification query) {
        return itemSpecificationConvert.toEntityListFromVoList(
                itemSpecificationService.selectItemSpecificationList(itemSpecificationConvert.toDto(query)));
    }

    @Override
    protected ItemSpecification convertToPersistence(ItemSpecificationExcel source) {
        return ExcelModelMapper.map(source, ItemSpecification.class);
    }

    @Override
    protected ItemSpecificationExcel convertToExcel(ItemSpecification source) {
        return ExcelModelMapper.map(source, ItemSpecificationExcel.class);
    }

    @Override
    protected Class<ItemSpecification> getPersistenceClass() {
        return ItemSpecification.class;
    }

    /**
     * 批量准备关联数据和唯一性校验索引，逐行校验时只读取本批次数据。
     *
     * @param dataList 导入实体集合
     * @param updateSupport 是否支持更新
     * @param operName 操作人
     * @return 本次导入独享的业务校验数据
     */
    @Override
    protected ImportValidationContext<ItemSpecification> prepareValidation(List<ItemSpecification> dataList, boolean updateSupport, String operName) {
        ImportValidationContext<ItemSpecification> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
        Map<String, String> itemIds = validationData.getCache(SOURCES, String.class);
        List<String> codes = dataList.stream().map(ItemSpecification::getItemCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            for (Item item : itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, codes))) {
                itemIds.put(item.getItemCode(), String.valueOf(item.getId()));
            }
        }
        return validationData;
    }

    /**
     * 使用本批次预加载数据校验关联关系。
     *
     * @param item 当前导入实体
     * @param context 当前批次校验上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(ItemSpecification item, ImportValidationContext<ItemSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        String itemId = context.getCache(SOURCES, String.class).get(item.getItemCode());
        if (itemId == null) {
            errors.add("物料代码不存在");
        } else {
            item.setItemId(Long.valueOf(itemId));
        }
    }

}
