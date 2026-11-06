package com.hk.basicdata.planning.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.planning.convert.SupplyMethodConvert;
import com.hk.basicdata.material.domain.Bom;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.planning.domain.SupplyMethod;
import com.hk.basicdata.planning.domain.excel.SupplyMethodExcel;
import com.hk.basicdata.planning.enums.SupplyMethodType;
import com.hk.basicdata.material.mapper.BomMapper;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.planning.service.ISupplyMethodService;
import com.hk.common.core.enums.YesNoFlag;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 物料供应方法导入导出，关联数据按批次预加载，导入仅新增。
 *
 * @author hk
 * @date 2026-10-30 15:38:54
 */
@Service
public class SupplyMethodExcelService extends AbstractExcelService<SupplyMethodExcel, SupplyMethod> {

    /**
     * 当前批次物料缓存键。
     */
    private static final String ITEMS = "supply_items";

    /**
     * 当前批次地点缓存键。
     */
    private static final String LOCATIONS = "supply_locations";

    /**
     * 当前批次物料与BOM版本缓存键。
     */
    private static final String BOM_VERSIONS = "supply_bom_versions";

    /**
     * 数据库已存在默认方法的物料标识缓存键。
     */
    private static final String DEFAULT_ITEMS = "supply_default_items";

    @Resource
    private ISupplyMethodService businessService;

    @Resource
    private SupplyMethodConvert converter;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private PlanLocationMapper locationMapper;

    @Resource
    private BomMapper bomMapper;

    /**
     * 注册导入导出模型和字段校验。
     *
     * @param businessService 业务服务
     * @param converter 模型转换器
     */
    public SupplyMethodExcelService(ISupplyMethodService businessService, SupplyMethodConvert converter) {
        super(businessService, "supplyMethod", "物料供应方法", converter::toDto);
        this.businessService = businessService;
        this.converter = converter;
    }

    /**
     * 使用主列表的页面数据权限导出。
     *
     * @param query 导出条件
     * @return 持久化模型集合
     */
    @Override
    protected List<SupplyMethod> selectPersistenceData(SupplyMethod query) {
        return converter.toEntityListFromVoList(businessService.selectSupplyMethodList(converter.toDto(query)));
    }

    /**
     * 批量加载关联与默认方法标识并填充关联快照，禁止逐行查询。
     *
     * @param context 当前导入上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<SupplyMethod> context) {
        if (context.updateSupport()) {
            throw new ServiceException("物料供应方法仅支持新增导入");
        }
        Set<String> codes = new LinkedHashSet<>();
        Set<String> locationCodes = new LinkedHashSet<>();
        Set<String> manufacturingCodes = new LinkedHashSet<>();
        for (SupplyMethod row : context.dataList()) {
            if (row.getItemCode() != null && !row.getItemCode().isBlank()) {
                codes.add(row.getItemCode());
                if (SupplyMethodType.MANUFACTURE.getCode().equals(row.getMethodType())) {
                    manufacturingCodes.add(row.getItemCode());
                }
            }
            if (row.getPlanLocationCode() != null && !row.getPlanLocationCode().isBlank()) {
                locationCodes.add(row.getPlanLocationCode());
            }
        }
        Map<String, Item> items = context.getCache(ITEMS, Item.class);
        BatchQueryUtils.query(codes, batch -> itemMapper.selectList(Wrappers.<Item>lambdaQuery()
                        .in(Item::getItemCode, batch)))
                .forEach(item -> items.put(normalize(item.getItemCode()), item));
        Map<String, PlanLocation> locations = context.getCache(LOCATIONS, PlanLocation.class);
        BatchQueryUtils.query(locationCodes, batch -> locationMapper.selectList(Wrappers.<PlanLocation>lambdaQuery()
                        .in(PlanLocation::getPlanLocationCode, batch)))
                .forEach(location -> locations.put(normalize(location.getPlanLocationCode()), location));
        Map<String, String> versions = context.getCache(BOM_VERSIONS, String.class);
        BatchQueryUtils.query(manufacturingCodes, batch -> bomMapper.selectList(Wrappers.<Bom>lambdaQuery()
                        .in(Bom::getParentMaterialCode, batch)))
                .forEach(bom -> versions.put(normalize(bom.getParentMaterialCode()) + "\u0001"
                        + normalize(bom.getVersion()), String.valueOf(bom.getId())));
        Map<String, String> defaults = context.getCache(DEFAULT_ITEMS, String.class);
        BatchQueryUtils.query(codes, batch -> businessService.list(Wrappers.<SupplyMethod>lambdaQuery()
                        .in(SupplyMethod::getItemCode, batch)
                        .eq(SupplyMethod::getDefaultFlag, YesNoFlag.YES.getCode())))
                .forEach(row -> defaults.put(String.valueOf(row.getItemId()), String.valueOf(row.getId())));
        for (SupplyMethod row : context.dataList()) {
            Item item = items.get(normalize(row.getItemCode()));
            if (item != null) {
                row.setItemId(item.getId());
                row.setItemCode(item.getItemCode());
                row.setItemName(item.getItemName());
            }
            PlanLocation location = locations.get(normalize(row.getPlanLocationCode()));
            row.setPlanLocationId(location == null ? null : location.getId());
            row.setPlanLocationName(location == null ? null : location.getLocationName());
            if (location != null) {
                row.setPlanLocationCode(location.getPlanLocationCode());
            } else if (row.getPlanLocationCode() == null || row.getPlanLocationCode().isBlank()) {
                row.setPlanLocationCode(null);
            }
        }
    }

    /**
     * 使用批次缓存校验物料、地点与制造BOM配对。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(SupplyMethod item, ImportValidationContext<SupplyMethod> context,
                                      List<String> errors) {
        if (!context.getCache(ITEMS, Item.class).containsKey(normalize(item.getItemCode()))) {
            errors.add("物料编码不存在");
        }
        if (item.getPlanLocationCode() != null && !item.getPlanLocationCode().isBlank()
                && !context.getCache(LOCATIONS, PlanLocation.class).containsKey(normalize(item.getPlanLocationCode()))) {
            errors.add("计划地点编码不存在");
        }
        if (SupplyMethodType.MANUFACTURE.getCode().equals(item.getMethodType())
                && !context.getCache(BOM_VERSIONS, String.class).containsKey(
                normalize(item.getItemCode()) + "\u0001" + normalize(item.getBomVersion()))) {
            errors.add("物料与BOM版本未配对存在");
        }
    }

    /**
     * 仅默认项参与批内唯一性校验，允许同物料有多个非默认方法。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @return 默认项的物料标识，非默认项返回空
     */
    @Override
    protected Object getBatchUniqueValue(SupplyMethod item, ImportValidationContext<SupplyMethod> context) {
        return YesNoFlag.YES.getCode().equals(item.getDefaultFlag()) ? item.getItemId() : null;
    }

    /**
     * 获取默认供应方法的重复提示。
     *
     * @return 重复规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "同一物料的默认供应方法";
    }

    /**
     * 独立校验数据库中已有的默认方法，不将默认项当作更新定位键。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateUniqueness(SupplyMethod item, ImportValidationContext<SupplyMethod> context,
                                      List<String> errors) {
        if (YesNoFlag.YES.getCode().equals(item.getDefaultFlag())
                && context.getCache(DEFAULT_ITEMS, String.class).containsKey(String.valueOf(item.getItemId()))) {
            errors.add("同一物料最多只能设置一个默认供应方法");
        }
    }
}
