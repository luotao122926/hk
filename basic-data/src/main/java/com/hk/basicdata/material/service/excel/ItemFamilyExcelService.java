package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ItemFamilyConvert;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.excel.ItemFamilyExcel;
import com.hk.basicdata.material.service.IItemFamilyService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;

/**
 * 物料组 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ItemFamilyExcelService extends AbstractExcelService<ItemFamilyExcel, ItemFamily> {

    @Resource
    private IItemFamilyService itemFamilyService;

    private final ItemFamilyConvert itemFamilyConvert;

    /**
     * 注册物料组数据导入导出业务。
     *
     * @param itemFamilyService 业务持久化服务
     * @param itemFamilyConvert 业务对象转换器
     */
    public ItemFamilyExcelService(IItemFamilyService itemFamilyService, ItemFamilyConvert itemFamilyConvert) {
        super(itemFamilyService, "itemFamily", "物料组数据", itemFamilyConvert::toDto);
        this.itemFamilyService = itemFamilyService;
        this.itemFamilyConvert = itemFamilyConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ItemFamily> selectPersistenceData(ItemFamily query) {
        return itemFamilyConvert.toEntityListFromVoList(
                itemFamilyService.selectItemFamilyList(itemFamilyConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ItemFamily> context) {
        List<ItemFamily> dataList = context.dataList();
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = dataList.stream().map(ItemFamily::getItemFamilyCode)
                .filter(v -> v != null && !v.isBlank()).distinct().toList();
        if (!codes.isEmpty()) {
            itemFamilyService.list(Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getItemFamilyCode, codes))
                    .forEach(row -> existing.put(row.getItemFamilyCode(), String.valueOf(row.getId())));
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
    protected Object getBatchUniqueValue(ItemFamily item, ImportValidationContext<ItemFamily> context) {
        if (item == null) {
            return null;
        }
        return item.getItemFamilyCode();
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料组编码";
    }

}
