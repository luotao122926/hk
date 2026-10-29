package com.hk.basicdata.service.excel;

import com.hk.common.core.enums.CommonStatus;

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
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.*;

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

    @Resource
    private Validator fieldValidator;

    /**
     * 复用请求字段校验，并拒绝主料与替代料相同、失效早于生效的记录。
     *
     * @param item    替代关系
     * @param context 导入上下文
     * @param errors  错误集合
     */
    @Override
    protected void validateFieldLegal(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                      List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        fieldValidator.validate(itemSubstituteConvert.toDto(item))
                .forEach(violation -> errors.add(violation.getMessage()));
    }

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
        List<String> sourceCodes = new ArrayList<>();
        List<String> targetCodes = new ArrayList<>();
        Set<String> codes = new LinkedHashSet<>();
        for (ItemSubstitute row : dataList) {
            String sourceCode = row.getPrimaryItemCode();
            String targetCode = row.getSubstituteItemCode();
            sourceCodes.add(sourceCode);
            targetCodes.add(targetCode);
            if (sourceCode != null && !sourceCode.isBlank()) {
                codes.add(sourceCode);
            }
            if (targetCode != null && !targetCode.isBlank()) {
                codes.add(targetCode);
            }
        }
        Map<String, Item> items = new HashMap<>();
        if (!codes.isEmpty()) {
            itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, codes))
                    .forEach(item -> items.put(item.getItemCode(), item));
        }
        Map<String, Long> existing = new HashMap<>();
        if (!sourceCodes.isEmpty() && !targetCodes.isEmpty()) {
            itemSubstituteService.list(Wrappers.<ItemSubstitute>lambdaQuery()
                            .in(ItemSubstitute::getPrimaryItemCode, sourceCodes)
                            .in(ItemSubstitute::getSubstituteItemCode, targetCodes))
                    .forEach(row -> existing.put(key(row.getPrimaryItemCode(), row.getSubstituteItemCode()), row.getId()));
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
        Map<String, Item> items = (Map<String, Item>) context.getAttribute("items");
        Item source = items == null ? null : items.get(item.getPrimaryItemCode());
        Item target = items == null ? null : items.get(item.getSubstituteItemCode());
        if (source == null) {
            errors.add("物料代码不存在");
        }
        if (target == null) {
            errors.add("替代料编码不存在");
        }
    }

    @Override
    protected void validateBatchUnique(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                       List<String> errors) {
        if (item != null) {
            validateBatchUnique("relation", key(item.getPrimaryItemCode(), item.getSubstituteItemCode()),
                    "物料编码和替代料编码", context, errors);
        }
    }

    @Override
    protected void validateUniqueness(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        Map<String, Long> existing = (Map<String, Long>) context.getAttribute("existingRelations");
        Long id = existing == null ? null : existing.get(key(item.getPrimaryItemCode(), item.getSubstituteItemCode()));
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
