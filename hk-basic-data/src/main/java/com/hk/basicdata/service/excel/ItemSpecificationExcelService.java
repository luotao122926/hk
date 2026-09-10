package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSpecification;
import com.hk.basicdata.domain.excel.ItemSpecificationExcel;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.IItemSpecificationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 物料规格 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ItemSpecificationExcelService
        extends AbstractExcelService<ItemSpecification, IItemSpecificationService> {

    @Resource
    private IItemSpecificationService itemSpecificationService;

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
    @SuppressWarnings("unchecked")
    public Class<ItemSpecification> getEntityClass() {
        return (Class<ItemSpecification>) (Class<?>) ItemSpecificationExcel.class;
    }

    @Override
    public List<ItemSpecification> selectExportData(ItemSpecification query) {
        return itemSpecificationService.selectItemSpecificationList(query);
    }

    @Override
    protected void prepareValidation(List<ItemSpecification> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Map<String, Long> itemIds = new HashMap<>();
        List<String> codes = dataList.stream().map(ItemSpecification::getItemCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            for (Item item : itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getMaterialCode, codes))) {
                itemIds.put(item.getMaterialCode(), item.getId());
            }
        }
        attributes.put("itemIds", itemIds);
    }

    @Override
    protected void validateForeignKey(ItemSpecification item, ImportValidationContext<ItemSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> itemIds = (Map<String, Long>) context.getAttribute("itemIds");
        Long itemId = itemIds == null ? null : itemIds.get(item.getItemCode());
        if (itemId == null) {
            errors.add("物料代码不存在");
        } else {
            item.setItemId(itemId);
        }
    }

}
