package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.PoolConsumableConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.PoolConsumable;
import com.hk.basicdata.resource.domain.excel.PoolConsumableExcel;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IPoolConsumableService;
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

import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 资源池耗材消耗导入导出，按批次查询关联数据，导入仅新增。
 *
 * @author hk
 * @date 2026-10-30 18:00:00
 */
@Service
public class PoolConsumableExcelService extends AbstractExcelService<PoolConsumableExcel, PoolConsumable> {

    private final IPoolConsumableService businessService;

    private final PoolConsumableConvert converter;

    @Resource
    private ItemMapper itemMapper;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 注册独立导入导出模型及 DTO 字段校验。
     *
     * @param businessService 业务持久化服务
     * @param converter 业务转换器
     */
    public PoolConsumableExcelService(IPoolConsumableService businessService, PoolConsumableConvert converter) {
        super(businessService, "poolConsumable", "资源池耗材消耗", converter::toDto);
        this.businessService = businessService;
        this.converter = converter;
    }

    /**
     * 按主列表的页面数据权限导出。
     *
     * @param query 导出条件
     * @return 持久化模型集合
     */
    @Override
    protected List<PoolConsumable> selectPersistenceData(PoolConsumable query) {
        return converter.toEntityListFromVoList(businessService.selectPoolConsumableList(converter.toDto(query)));
    }

    /**
     * 合并双物料编码后批量查询物料和资源池，再填充所有关联快照。
     * 缓存归属于本次导入，逐行校验不访问数据库。
     *
     * @param context 当前导入上下文
     * @throws ServiceException 请求导入更新时抛出
     */
    @Override
    protected void prepareValidation(ImportValidationContext<PoolConsumable> context) {
        if (context.updateSupport()) {
            throw new ServiceException("资源池耗材消耗仅支持新增导入");
        }
        Set<String> poolCodes = new LinkedHashSet<>();
        Set<String> itemCodes = new LinkedHashSet<>();
        for (PoolConsumable row : context.dataList()) {
            if (row.getPoolCode() != null && !row.getPoolCode().isBlank()) {
                poolCodes.add(row.getPoolCode());
            }
            if (row.getOutputItemCode() != null && !row.getOutputItemCode().isBlank()) {
                itemCodes.add(row.getOutputItemCode());
            }
            if (row.getConsumableItemCode() != null && !row.getConsumableItemCode().isBlank()) {
                itemCodes.add(row.getConsumableItemCode());
            }
        }
        Map<String, ResourcePool> pools = context.getCache(SOURCES, ResourcePool.class);
        BatchQueryUtils.query(poolCodes, batch -> resourcePoolMapper.selectList(Wrappers.<ResourcePool>lambdaQuery()
                        .in(ResourcePool::getPoolCode, batch)))
                .forEach(pool -> pools.put(normalize(pool.getPoolCode()), pool));
        Map<String, Item> items = context.getCache(REFERENCES, Item.class);
        BatchQueryUtils.query(itemCodes, batch -> itemMapper.selectList(Wrappers.<Item>lambdaQuery()
                        .in(Item::getItemCode, batch)))
                .forEach(item -> items.put(normalize(item.getItemCode()), item));
        for (PoolConsumable row : context.dataList()) {
            ResourcePool pool = pools.get(normalize(row.getPoolCode()));
            row.setPoolId(pool == null ? null : pool.getId());
            row.setPoolName(pool == null ? null : pool.getPoolName());
            if (pool != null) {
                row.setPoolCode(pool.getPoolCode());
            }
            Item output = items.get(normalize(row.getOutputItemCode()));
            row.setOutputItemId(output == null ? null : output.getId());
            row.setOutputItemName(output == null ? null : output.getItemName());
            if (output != null) {
                row.setOutputItemCode(output.getItemCode());
            } else if (row.getOutputItemCode() == null || row.getOutputItemCode().isBlank()) {
                row.setOutputItemCode(null);
            }
            Item consumable = items.get(normalize(row.getConsumableItemCode()));
            row.setConsumableItemId(consumable == null ? null : consumable.getId());
            row.setConsumableItemName(consumable == null ? null : consumable.getItemName());
            if (consumable != null) {
                row.setConsumableItemCode(consumable.getItemCode());
            }
        }
    }

    /**
     * 使用本批次缓存校验必填关联及可选产出物料，逐行不查询数据库。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(PoolConsumable item, ImportValidationContext<PoolConsumable> context,
                                      List<String> errors) {
        if (!context.getCache(SOURCES, ResourcePool.class).containsKey(normalize(item.getPoolCode()))) {
            errors.add("资源池编码不存在");
        }
        Map<String, Item> items = context.getCache(REFERENCES, Item.class);
        if (!items.containsKey(normalize(item.getConsumableItemCode()))) {
            errors.add("耗材备件编码不存在");
        }
        if (item.getOutputItemCode() != null && !item.getOutputItemCode().isBlank()
                && !items.containsKey(normalize(item.getOutputItemCode()))) {
            errors.add("产出物料编码不存在");
        }
    }
}
