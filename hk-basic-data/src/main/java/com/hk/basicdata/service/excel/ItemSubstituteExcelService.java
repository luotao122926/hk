package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemSubstituteConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSubstitute;
import com.hk.basicdata.domain.excel.ItemSubstituteExcel;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.IItemSubstituteService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 物料替代料 Excel 服务。
 *
 * @author hk
 * @date 2026-09-09 11:00:00
 */
@Service
public class ItemSubstituteExcelService
        extends AbstractExcelService<ItemSubstituteExcel, ItemSubstitute, IItemSubstituteService> {

    @Resource
    private IItemSubstituteService itemSubstituteService;

    @Resource
    private ItemSubstituteConvert itemSubstituteConvert;

    @Resource
    private IItemService itemService;

    @Override
    protected IItemSubstituteService getService() {
        return itemSubstituteService;
    }

    @Override
    public String getBusinessType() {
        return "itemSubstitute";
    }

    @Override
    public String getSheetName() {
        return "物料替代料";
    }

    @Override
    @SuppressWarnings("unchecked")
    public Class<ItemSubstituteExcel> getEntityClass() {
        return ItemSubstituteExcel.class;
    }

    @Override
    protected List<ItemSubstitute> selectPersistenceData(ItemSubstitute query) {
        return itemSubstituteConvert.toEntityListFromVoList(
                itemSubstituteService.selectItemSubstituteList(itemSubstituteConvert.toDto(query)));
    }

    @Override
    protected ItemSubstitute convertToPersistence(ItemSubstituteExcel source) {
        return ExcelModelMapper.map(source, ItemSubstitute.class);
    }

    @Override
    protected ItemSubstituteExcel convertToExcel(ItemSubstitute source) {
        return ExcelModelMapper.map(source, ItemSubstituteExcel.class);
    }

    @Override
    protected Class<ItemSubstitute> getPersistenceClass() {
        return ItemSubstitute.class;
    }

    @Override
    protected void prepareValidation(List<ItemSubstitute> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        List<String> codes = dataList.stream()
                .flatMap(row -> java.util.stream.Stream.of(row.getItemCode(), row.getSubstituteItemCode()))
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Item> items = new HashMap<>();
        if (!codes.isEmpty()) {
            itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getMaterialCode, codes))
                    .forEach(item -> items.put(item.getMaterialCode(), item));
        }
        Map<String, Long> existing = new HashMap<>();
        List<ItemSubstitute> rows = dataList;
        List<String> sourceCodes = rows.stream().map(ItemSubstitute::getItemCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        List<String> targetCodes = rows.stream().map(ItemSubstitute::getSubstituteItemCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        if (!sourceCodes.isEmpty() && !targetCodes.isEmpty()) {
            itemSubstituteService.list(Wrappers.<ItemSubstitute>lambdaQuery()
                            .in(ItemSubstitute::getItemCode, sourceCodes)
                            .in(ItemSubstitute::getSubstituteItemCode, targetCodes))
                    .forEach(row -> existing.put(key(row.getItemCode(), row.getSubstituteItemCode()), row.getId()));
        }
        attributes.put("items", items);
        attributes.put("existingRelations", existing);
    }

    @Override
    protected void validateForeignKey(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Item> items = (Map<String, Item>) context.getAttribute("items");
        Item source = items == null ? null : items.get(item.getItemCode());
        Item target = items == null ? null : items.get(item.getSubstituteItemCode());
        if (source == null) {
            errors.add("物料代码不存在");
        } else {
            item.setItemId(source.getId());
            item.setItemName(source.getMaterialName());
        }
        if (target == null) {
            errors.add("替代料编码不存在");
        } else {
            item.setSubstituteItemId(target.getId());
            item.setSubstituteItemName(target.getMaterialName());
        }
    }

    @Override
    protected void validateBatchUnique(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                       List<String> errors) {
        if (item != null) {
            validateBatchUnique("relation", key(item.getItemCode(), item.getSubstituteItemCode()),
                    "物料编码和替代料编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingRelations");
        Long id = existing == null ? null : existing.get(key(item.getItemCode(), item.getSubstituteItemCode()));
        if (id == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(id);
        } else {
            errors.add("物料编码和替代料编码已存在");
        }
    }

    /**
     * 组合替代料关系唯一键。
     *
     * @param source 原物料编码
     * @param target 替代料编码
     * @return 组合后的业务键
     */
    private String key(String source, String target) {
        return StringUtils.defaultString(source) + "\u0001" + StringUtils.defaultString(target);
    }
}
