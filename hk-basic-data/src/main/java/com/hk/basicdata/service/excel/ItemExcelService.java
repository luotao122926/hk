package com.hk.basicdata.service.excel;

import com.hk.common.core.enums.CommonStatus;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.constant.ItemConstants;
import com.hk.basicdata.convert.ItemConvert;
import com.hk.basicdata.domain.Item;
import com.hk.basicdata.domain.excel.ItemExcel;
import com.hk.basicdata.service.IItemService;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.excel.processor.ExcelProcessorType;
import com.hk.common.core.excel.processor.UseExcelProcessor;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.core.utils.StringUtils;
import com.hk.common.security.utils.DictUtils;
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
@UseExcelProcessor(ExcelProcessorType.EASY_EXCEL)
public class ItemExcelService extends AbstractExcelService<ItemExcel, Item, IItemService> {

    @Resource
    private IItemService itemService;

    @Resource
    private ItemConvert itemConvert;

    /**
     * 获取物料持久化服务。
     *
     * @return 物料服务
     */
    @Override
    protected IItemService getService() {
        return itemService;
    }

    /**
     * 获取公共导入导出使用的业务类型。
     *
     * @return 物料业务类型
     */
    @Override
    public String getBusinessType() {
        return "item";
    }

    /**
     * 获取物料工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "物料主数据";
    }

    /**
     * 获取独立的导入导出模型。
     *
     * @return 物料 Excel 模型类型
     */
    @Override
    public Class<ItemExcel> getEntityClass() {
        return ItemExcel.class;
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
     * 将导入模型转换为物料实体。
     *
     * @param source 导入模型
     * @return 物料实体
     */
    @Override
    protected Item convertToPersistence(ItemExcel source) {
        return ExcelModelMapper.map(source, Item.class);
    }

    /**
     * 将物料实体转换为导出模型。
     *
     * @param source 物料实体
     * @return 导出模型
     */
    @Override
    protected ItemExcel convertToExcel(Item source) {
        return ExcelModelMapper.map(source, ItemExcel.class);
    }

    /**
     * 获取物料持久化实体类型。
     *
     * @return 物料实体类型
     */
    @Override
    protected Class<Item> getPersistenceClass() {
        return Item.class;
    }

    /**
     * 批量加载物料代码校验数据，并从共享缓存读取一次计量单位字典。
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
        for (Item item : dataList) {
            if (item == null) {
                continue;
            }
            if (StringUtils.isNotBlank(item.getItemCode())) {
                materialCodes.add(item.getItemCode());
            }
        }

        Map<String, Long> existingMaterialIds = new HashMap<>();
        List<String> codes = new ArrayList<>(materialCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            itemService.list(Wrappers.<Item>lambdaQuery()
                            .select(Item::getId, Item::getItemCode).in(Item::getItemCode, batch))
                    .forEach(item -> existingMaterialIds.put(normalizeCode(item.getItemCode()), item.getId()));
        }
        attributes.put("itemExistingMaterialIds", existingMaterialIds);
        attributes.put("itemUomValues", DictUtils.getRequiredDictValues(ItemConstants.UOM_DICT_TYPE));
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
        if (item == null || StringUtils.isBlank(item.getItemCode())) {
            return;
        }
        validateBatchUnique("itemCode", normalizeCode(item.getItemCode()), "物料代码", context, errors);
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
        if (item == null || StringUtils.isBlank(item.getItemCode())) {
            return;
        }
        Map<String, Long> existingMaterialIds =
                (Map<String, Long>) context.getAttribute("itemExistingMaterialIds");
        Long existingId = existingMaterialIds == null ? null : existingMaterialIds.get(normalizeCode(item.getItemCode()));
        if (existingId == null) {
            return;
        }
        if (context.isUpdateSupport()) {
            item.setId(existingId);
            return;
        }
        errors.add("物料代码已存在");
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
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(itemConvert.toDto(item)).forEach(violation -> errors.add(violation.getMessage()));
        Set<String> uomValues = (Set<String>) context.getAttribute("itemUomValues");
        if (uomValues == null || !uomValues.contains(item.getUom())) {
            errors.add("计量单位不在启用的数据字典中");
        }
    }

    /**
     * 规范化编码比较值，避免大小写或尾部空格规避批次唯一性校验。
     *
     * @param code 原始编码
     * @return 唯一性比较值
     */
    private String normalizeCode(String code) {
        return code.stripTrailing().toLowerCase(Locale.ROOT);
    }
}
