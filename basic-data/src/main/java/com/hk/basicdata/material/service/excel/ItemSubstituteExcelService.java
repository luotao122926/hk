package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ItemSubstituteConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.material.domain.ItemSubstitute;
import com.hk.basicdata.material.domain.excel.ItemSubstituteExcel;
import com.hk.basicdata.material.service.IItemService;
import com.hk.basicdata.material.service.IItemSubstituteService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.utils.StringUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 物料替代料 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ItemSubstituteExcelService
        extends AbstractExcelService<ItemSubstituteExcel, ItemSubstitute> {

    @Resource
    private IItemSubstituteService itemSubstituteService;

    private final ItemSubstituteConvert itemSubstituteConvert;

    @Resource
    private IItemService itemService;

    /**
     * 注册物料替代料导入导出业务。
     *
     * @param itemSubstituteService 业务持久化服务
     * @param itemSubstituteConvert 业务对象转换器
     */
    public ItemSubstituteExcelService(IItemSubstituteService itemSubstituteService, ItemSubstituteConvert itemSubstituteConvert) {
        super(itemSubstituteService, "itemSubstitute", "物料替代料", itemSubstituteConvert::toDto);
        this.itemSubstituteService = itemSubstituteService;
        this.itemSubstituteConvert = itemSubstituteConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ItemSubstitute> selectPersistenceData(ItemSubstitute query) {
        return itemSubstituteConvert.toEntityListFromVoList(
                itemSubstituteService.selectItemSubstituteList(itemSubstituteConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ItemSubstitute> context) {
        List<ItemSubstitute> dataList = context.dataList();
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
        Map<String, Item> items = context.getCache(SOURCES, Item.class);
        if (!codes.isEmpty()) {
            itemService.list(Wrappers.<Item>lambdaQuery().in(Item::getItemCode, codes))
                    .forEach(item -> items.put(item.getItemCode(), item));
        }
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        if (!sourceCodes.isEmpty() && !targetCodes.isEmpty()) {
            itemSubstituteService.list(Wrappers.<ItemSubstitute>lambdaQuery()
                            .in(ItemSubstitute::getPrimaryItemCode, sourceCodes)
                            .in(ItemSubstitute::getSubstituteItemCode, targetCodes))
                    .forEach(row -> existing.put(key(row.getPrimaryItemCode(), row.getSubstituteItemCode()), String.valueOf(row.getId())));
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
    protected void validateForeignKey(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        Item source = context.getCache(SOURCES, Item.class).get(item.getPrimaryItemCode());
        Item target = context.getCache(SOURCES, Item.class).get(item.getSubstituteItemCode());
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
    protected Object getBatchUniqueValue(ItemSubstitute item, ImportValidationContext<ItemSubstitute> context) {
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
