package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.constant.ItemConstants;
import com.hk.basicdata.material.convert.ItemConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.mapper.ItemFamilyMapper;
import com.hk.basicdata.material.domain.excel.ItemExcel;
import com.hk.basicdata.material.service.IItemService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.excel.processor.ExcelProcessorType;
import com.hk.common.core.excel.annotation.UseExcelProcessor;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.datasource.utils.BatchQueryUtils;
import com.hk.system.api.dictionary.utils.DictUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 物料主数据 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
@UseExcelProcessor(ExcelProcessorType.EASY_EXCEL)
public class ItemExcelService extends AbstractExcelService<ItemExcel, Item> {

    @Resource
    private ItemFamilyMapper itemFamilyMapper;

    @Resource
    private IItemService itemService;

    @Resource
    private ItemConvert itemConvert;

    /**
     * 依赖注入完成后注册物料主数据导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("item", "物料主数据", itemConvert::toDto);
    }

    /**
     * 按当前页面的数据权限查询导出物料。
     *
     * @param query 查询条件
     * @return 待转换的物料集合
     */
    @Override
    protected List<Item> selectPersistenceData(Item query) {
        return itemConvert.toEntityListFromVoList(itemService.selectItemList(itemConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Item> context) {
        List<Item> dataList = context.dataList();
        Set<String> materialCodes = new HashSet<>();
        for (Item item : dataList) {
            if (item == null) {
                continue;
            }
            if (StringUtils.isNotBlank(item.getItemCode())) {
                materialCodes.add(item.getItemCode());
            }
        }

        Map<String, String> existingMaterialIds = context.getCache(EXISTING, String.class);
        List<String> codes = new ArrayList<>(materialCodes);
        BatchQueryUtils.query(codes, batch -> itemService.list(Wrappers.<Item>lambdaQuery()
                        .in(Item::getItemCode, batch)))
                .forEach(item -> {
                    existingMaterialIds.put(normalize(item.getItemCode()), String.valueOf(item.getId()));
                    context.getCache("originals", Item.class).put(normalize(item.getItemCode()), item);
                });
        Set<String> familyCodes = new HashSet<>();
        dataList.forEach(item -> {
            if (item != null && StringUtils.isNotBlank(item.getItemFamilyCode())) {
                familyCodes.add(item.getItemFamilyCode());
            }
        });
        BatchQueryUtils.query(new ArrayList<>(familyCodes), batch -> itemFamilyMapper.selectList(
                Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getItemFamilyCode, batch)))
                .forEach(family -> context.getCache("families", ItemFamily.class)
                        .put(normalize(family.getItemFamilyCode()), family));

        context.setDictionaryValues(DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Item item, ImportValidationContext<Item> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getItemCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料代码";
    }

    /**
     * 使用与新增、编辑相同的请求约束校验导入数据。
     *
     * @param item    物料数据
     * @param context 导入上下文
     * @param errors  当前行错误集合
     */
    @Override
    protected void validateFieldLegal(Item item, ImportValidationContext<Item> context, List<String> errors) {
        Item original = context.getCache("originals", Item.class).get(normalize(item.getItemCode()));
        if (context.updateSupport() && original != null) {
            item.setStatus(original.getStatus());
            item.setRemark(original.getRemark());
        }
        if (StringUtils.isBlank(item.getItemFamilyCode())) {
            errors.add("产品大类编码不能为空");
        }
        if (StringUtils.isNotBlank(item.getItemFamilyCode())) {
            ItemFamily family = context.getCache("families", ItemFamily.class)
                    .get(normalize(item.getItemFamilyCode()));
            if (family == null) {
                errors.add("产品大类编码不存在");
            } else {
                item.setItemFamilyId(String.valueOf(family.getId()));
                item.setItemFamilyCode(family.getItemFamilyCode());
                item.setItemFamilyName(family.getItemFamilyName());
            }
        }
        Set<String> uomValues = context.getDictionaryValues();
        if (uomValues == null || !uomValues.contains(item.getUom())) {
            errors.add("计量单位不在启用的数据字典中");
        }
        super.validateFieldLegal(item, context, errors);
    }

    /**
     * 转换导入行。
     *
     * @param source 导入行
     * @return 物料实体
     */
    @Override
    protected Item convertToPersistence(ItemExcel source) {
        return itemConvert.fromExcel(source);
    }

    /**
     * 转换导出行。
     *
     * @param source 物料实体
     * @return 导出行
     */
    @Override
    protected ItemExcel convertToExcel(Item source) {
        return itemConvert.toExcel(source);
    }
}
