package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.PoolItemMatrixConvert;
import com.hk.basicdata.material.domain.Item;
import com.hk.basicdata.resource.domain.PoolItemMatrix;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.excel.PoolItemMatrixExcel;
import com.hk.basicdata.material.mapper.ItemMapper;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IPoolItemMatrixService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.REFERENCES;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 消耗矩阵导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class PoolItemMatrixExcelService extends AbstractExcelService<PoolItemMatrixExcel, PoolItemMatrix> {

    @Resource
    private IPoolItemMatrixService poolItemMatrixService;

    private final PoolItemMatrixConvert poolItemMatrixConvert;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    @Resource
    private ItemMapper itemMapper;

    /**
     * 注册消耗矩阵导入导出业务。
     *
     * @param poolItemMatrixService 业务持久化服务
     * @param poolItemMatrixConvert 业务对象转换器
     */
    public PoolItemMatrixExcelService(IPoolItemMatrixService poolItemMatrixService, PoolItemMatrixConvert poolItemMatrixConvert) {
        super(poolItemMatrixService, "poolItemMatrix", "消耗矩阵", poolItemMatrixConvert::toDto);
        this.poolItemMatrixService = poolItemMatrixService;
        this.poolItemMatrixConvert = poolItemMatrixConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<PoolItemMatrix> selectPersistenceData(PoolItemMatrix query) {
        return poolItemMatrixConvert.toEntityListFromVoList(
                poolItemMatrixService.selectPoolItemMatrixList(poolItemMatrixConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<PoolItemMatrix> context) {
        List<PoolItemMatrix> dataList = context.dataList();
        Set<String> poolCodes = new LinkedHashSet<>();
        Set<String> itemCodes = new LinkedHashSet<>();
        for (PoolItemMatrix row : dataList) {
            if (row.getPoolCode() != null && !row.getPoolCode().isBlank()) {
                poolCodes.add(row.getPoolCode());
            }
            if (row.getItemCode() != null && !row.getItemCode().isBlank()) {
                itemCodes.add(row.getItemCode());
            }
        }
        Map<String, ResourcePool> pools = context.getCache(SOURCES, ResourcePool.class);
        Map<String, PoolItemMatrix> existing = context.getCache(EXISTING, PoolItemMatrix.class);
        List<String> codes = new ArrayList<>(poolCodes);
        BatchQueryUtils.query(codes, batch -> resourcePoolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(pool -> pools.put(normalize(pool.getPoolCode()), pool));
        BatchQueryUtils.query(codes, batch -> poolItemMatrixService.list(
                Wrappers.<PoolItemMatrix>lambdaQuery().in(PoolItemMatrix::getPoolCode, batch)))
                .forEach(row -> existing.put(businessKey(row), row));

        Map<String, Item> items = context.getCache(REFERENCES, Item.class);
        codes = new ArrayList<>(itemCodes);
        BatchQueryUtils.query(codes, batch -> itemMapper.selectList(
                Wrappers.<Item>lambdaQuery().in(Item::getItemCode, batch)))
                .forEach(item -> items.put(normalize(item.getItemCode()), item));

        for (PoolItemMatrix row : dataList) {
            ResourcePool pool = context.getCache(SOURCES, ResourcePool.class).get(normalize(row.getPoolCode()));
            if (pool != null) {
                row.setPoolId(pool.getId());
                row.setPoolCode(pool.getPoolCode());
                row.setPoolName(pool.getPoolName());
            }
            Item item = context.getCache(REFERENCES, Item.class).get(normalize(row.getItemCode()));
            if (item != null) {
                row.setItemId(item.getId());
                row.setItemCode(item.getItemCode());
                row.setItemName(item.getItemName());
            }
        }
    }

    /**
     * 校验关联编码，使用预加载缓存。
     *
     * @param item    当前行
     * @param context 校验上下文
     * @param errors  错误集合
     */
    @Override
    protected void validateForeignKey(PoolItemMatrix item, ImportValidationContext<PoolItemMatrix> context, List<String> errors) {
        if (context.getCache(SOURCES, ResourcePool.class).get(normalize(item.getPoolCode())) == null) {
            errors.add("资源池编码不存在");
        }
        if (context.getCache(REFERENCES, Item.class).get(normalize(item.getItemCode())) == null) {
            errors.add("物料编码不存在");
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
    protected Object getBatchUniqueValue(PoolItemMatrix item, ImportValidationContext<PoolItemMatrix> context) {
        if (item == null) {
            return null;
        }
        return businessKey(item);
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "消耗矩阵组合";
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item    当前行
     * @param context 校验上下文
     * @param errors  错误集合
     */
    @Override
    protected void validateUniqueness(PoolItemMatrix item, ImportValidationContext<PoolItemMatrix> context, List<String> errors) {
        PoolItemMatrix original = context.getCache(EXISTING, PoolItemMatrix.class).get(businessKey(item));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("消耗矩阵组合已存在");
            }
        }
    }

    /**
     * 构造组合唯一键。
     *
     * @param item 当前行
     * @return 唯一键
     */
    private String businessKey(PoolItemMatrix item) {
        return normalize(item.getPoolCode()) + "\u0001" + normalize(item.getItemCode());
    }

}
