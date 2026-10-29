package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ItemSubstituteConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.ItemSubstitute;
import com.hk.basicdata.domain.excel.ItemSubstituteExcel;
import com.hk.basicdata.service.IItemService;
import com.hk.basicdata.service.IItemSubstituteService;
import com.hk.common.core.enums.CommonStatus;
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
        extends AbstractExcelService<ItemSubstituteExcel, ItemSubstitute, IItemSubstituteService, Item, Long, Void, Void> {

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
    protected void validateFieldLegal(ItemSubstitute item, ImportValidationContext<ItemSubstitute, ValidationData<Item, Long, Void, Void>> context,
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
                                     ValidationData<Item, Long, Void, Void> validationData) {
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
        Map<Object, Item> items = validationData.getSources();
        if (!codes.isEmpty()) {
            itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, codes))
                    .forEach(item -> items.put(item.getItemCode(), item));
        }
        Map<Object, Long> existing = validationData.getExisting();
        if (!sourceCodes.isEmpty() && !targetCodes.isEmpty()) {
            itemSubstituteService.list(Wrappers.<ItemSubstitute>lambdaQuery()
                            .in(ItemSubstitute::getPrimaryItemCode, sourceCodes)
                            .in(ItemSubstitute::getSubstituteItemCode, targetCodes))
                    .forEach(row -> existing.put(key(row.getPrimaryItemCode(), row.getSubstituteItemCode()), row.getId()));
        }

    }

    @Override
    protected void validateForeignKey(ItemSubstitute item, ImportValidationContext<ItemSubstitute, ValidationData<Item, Long, Void, Void>> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        Item source = context.validationData().getSources().get(item.getPrimaryItemCode());
        Item target = context.validationData().getSources().get(item.getSubstituteItemCode());
        if (source == null) {
            errors.add("物料代码不存在");
        }
        if (target == null) {
            errors.add("替代料编码不存在");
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
    protected Object getBatchUniqueValue(ItemSubstitute item, ImportValidationContext<ItemSubstitute, ValidationData<Item, Long, Void, Void>> context) {
        if (item == null) {
            return null;
        }
        return key(item.getPrimaryItemCode(), item.getSubstituteItemCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料编码和替代料编码";
    }

    @Override
    protected void validateUniqueness(ItemSubstitute item, ImportValidationContext<ItemSubstitute, ValidationData<Item, Long, Void, Void>> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        Long id = context.validationData().getExisting().get(key(item.getPrimaryItemCode(), item.getSubstituteItemCode()));
        if (id == null) {
            return;
        }
        if (context.updateSupport()) {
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
