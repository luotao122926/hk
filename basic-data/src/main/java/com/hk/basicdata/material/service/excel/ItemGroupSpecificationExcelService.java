package com.hk.basicdata.material.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.material.convert.ItemGroupSpecificationConvert;
import com.hk.basicdata.material.domain.ItemFamily;
import com.hk.basicdata.material.domain.ItemGroupSpecification;
import com.hk.basicdata.material.domain.excel.ItemGroupSpecificationExcel;
import com.hk.basicdata.material.service.IItemFamilyService;
import com.hk.basicdata.material.service.IItemGroupSpecificationService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 物料组规格 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ItemGroupSpecificationExcelService
        extends AbstractExcelService<ItemGroupSpecificationExcel, ItemGroupSpecification> {

    @Resource
    private IItemGroupSpecificationService itemGroupSpecificationService;

    private final ItemGroupSpecificationConvert itemGroupSpecificationConvert;

    @Resource
    private IItemFamilyService itemFamilyService;

    /**
     * 注册物料组规格导入导出业务。
     *
     * @param itemGroupSpecificationService 业务持久化服务
     * @param itemGroupSpecificationConvert 业务对象转换器
     */
    public ItemGroupSpecificationExcelService(IItemGroupSpecificationService itemGroupSpecificationService, ItemGroupSpecificationConvert itemGroupSpecificationConvert) {
        super(itemGroupSpecificationService, "itemGroupSpecification", "物料组规格", itemGroupSpecificationConvert::toDto);
        this.itemGroupSpecificationService = itemGroupSpecificationService;
        this.itemGroupSpecificationConvert = itemGroupSpecificationConvert;
    }

    /**
     * 按业务查询及数据权限获取待导出的数据。
     *
     * @param query 导出查询条件
     * @return 待导出的持久化数据集合
     */
    @Override
    protected List<ItemGroupSpecification> selectPersistenceData(ItemGroupSpecification query) {
        return itemGroupSpecificationConvert.toEntityListFromVoList(
                itemGroupSpecificationService.selectItemGroupSpecificationList(
                        itemGroupSpecificationConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ItemGroupSpecification> context) {
        List<ItemGroupSpecification> dataList = context.dataList();
        List<String> codes = dataList.stream().map(ItemGroupSpecification::getItemGroupCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, String> groups = context.getCache(SOURCES, String.class);
        if (!codes.isEmpty()) {
            itemFamilyService.list(Wrappers.<ItemFamily>lambdaQuery().in(ItemFamily::getItemFamilyCode, codes))
                    .forEach(group -> groups.put(group.getItemFamilyCode(), String.valueOf(group.getId())));
        }
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        if (!codes.isEmpty()) {
            itemGroupSpecificationService.list(Wrappers.<ItemGroupSpecification>lambdaQuery()
                            .in(ItemGroupSpecification::getItemGroupCode, codes))
                    .forEach(row -> existing.put(key(row.getItemGroupCode(), row.getSpecification()), String.valueOf(row.getId())));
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
    protected void validateForeignKey(ItemGroupSpecification item,
                                      ImportValidationContext<ItemGroupSpecification> context,
                                      List<String> errors) {
        if (item == null) {
            return;
        }
        String id = context.getCache(SOURCES, String.class).get(item.getItemGroupCode());
        if (id == null) {
            errors.add("物料组编码不存在");
        } else {
            item.setItemGroupId(Long.valueOf(id));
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
    protected Object getBatchUniqueValue(ItemGroupSpecification item,
                                         ImportValidationContext<ItemGroupSpecification> context) {
        if (item == null) {
            return null;
        }
        return key(item.getItemGroupCode(), item.getSpecification());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "物料组编码和规格";
    }

    /**
     * 组合物料组规格唯一键。
     *
     * @param code          物料组编码
     * @param specification 规格
     * @return 组合后的业务键
     */
    private String key(String code, String specification) {
        return (code == null ? "" : code) + "\u0001" + (specification == null ? "" : specification);
    }

}
