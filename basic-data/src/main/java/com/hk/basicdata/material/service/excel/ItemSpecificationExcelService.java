package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ItemSpecificationConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.ItemSpecification;
import com.hk.basicdata.material.domain.excel.ItemSpecificationExcel;
import com.hk.basicdata.material.service.IItemService;
import com.hk.basicdata.material.service.IItemSpecificationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 物料规格 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ItemSpecificationExcelService
        extends AbstractExcelService<ItemSpecificationExcel, ItemSpecification> {

    @Resource
    private IItemSpecificationService itemSpecificationService;

    private final ItemSpecificationConvert itemSpecificationConvert;

    @Resource
    private IItemService itemService;

    /**
     * 注册物料规格导入导出业务。
     *
     * @param itemSpecificationService 业务持久化服务
     * @param itemSpecificationConvert 业务对象转换器
     */
    public ItemSpecificationExcelService(IItemSpecificationService itemSpecificationService, ItemSpecificationConvert itemSpecificationConvert) {
        super(itemSpecificationService, "itemSpecification", "物料规格", itemSpecificationConvert::toDto);
        this.itemSpecificationService = itemSpecificationService;
        this.itemSpecificationConvert = itemSpecificationConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ItemSpecification> selectPersistenceData(ItemSpecification query) {
        return itemSpecificationConvert.toEntityListFromVoList(
                itemSpecificationService.selectItemSpecificationList(itemSpecificationConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ItemSpecification> context) {
        List<ItemSpecification> dataList = context.dataList();
        Map<String, String> itemIds = context.getCache(SOURCES, String.class);
        List<String> codes = dataList.stream().map(ItemSpecification::getItemCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            for (Item item : itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, codes))) {
                itemIds.put(item.getItemCode(), String.valueOf(item.getId()));
            }
        }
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
