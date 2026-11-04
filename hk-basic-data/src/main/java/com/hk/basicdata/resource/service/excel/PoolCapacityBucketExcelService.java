package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.PoolCapacityBucketConvert;
import com.hk.basicdata.resource.domain.PoolCapacityBucket;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.excel.PoolCapacityBucketExcel;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IPoolCapacityBucketService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 池产能桶导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class PoolCapacityBucketExcelService extends AbstractExcelService<PoolCapacityBucketExcel, PoolCapacityBucket> {

    @Resource
    private IPoolCapacityBucketService poolCapacityBucketService;

    private final PoolCapacityBucketConvert poolCapacityBucketConvert;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 注册池产能桶导入导出业务。
     *
     * @param poolCapacityBucketService 业务持久化服务
     * @param poolCapacityBucketConvert 业务对象转换器
     */
    public PoolCapacityBucketExcelService(IPoolCapacityBucketService poolCapacityBucketService, PoolCapacityBucketConvert poolCapacityBucketConvert) {
        super(poolCapacityBucketService, "poolCapacityBucket", "池产能桶", poolCapacityBucketConvert::toDto);
        this.poolCapacityBucketService = poolCapacityBucketService;
        this.poolCapacityBucketConvert = poolCapacityBucketConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<PoolCapacityBucket> selectPersistenceData(PoolCapacityBucket query) {
        return poolCapacityBucketConvert.toEntityListFromVoList(
                poolCapacityBucketService.selectPoolCapacityBucketList(poolCapacityBucketConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<PoolCapacityBucket> context) {
        List<PoolCapacityBucket> dataList = context.dataList();
        Set<String> poolCodes = new LinkedHashSet<>();
        for (PoolCapacityBucket row : dataList) {
            if (row.getPoolCode() != null && !row.getPoolCode().isBlank()) {
                poolCodes.add(row.getPoolCode());
            }
        }
        Map<String, ResourcePool> pools = context.getCache(SOURCES, ResourcePool.class);
        Map<String, PoolCapacityBucket> existing = context.getCache(EXISTING, PoolCapacityBucket.class);
        List<String> codes = new ArrayList<>(poolCodes);
        BatchQueryUtils.query(codes, batch -> resourcePoolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(pool -> pools.put(normalize(pool.getPoolCode()), pool));
        BatchQueryUtils.query(codes, batch -> poolCapacityBucketService.list(
                Wrappers.<PoolCapacityBucket>lambdaQuery().in(PoolCapacityBucket::getPoolCode, batch)))
                .forEach(row -> existing.put(businessKey(row), row));

        for (PoolCapacityBucket row : dataList) {
            ResourcePool pool = context.getCache(SOURCES, ResourcePool.class).get(normalize(row.getPoolCode()));
            if (pool != null) {
                row.setPoolId(pool.getId());
                row.setPoolCode(pool.getPoolCode());
                row.setPoolName(pool.getPoolName());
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
    protected void validateForeignKey(PoolCapacityBucket item, ImportValidationContext<PoolCapacityBucket> context, List<String> errors) {
        if (context.getCache(SOURCES, ResourcePool.class).get(normalize(item.getPoolCode())) == null) {
            errors.add("资源池编码不存在");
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
    protected Object getBatchUniqueValue(PoolCapacityBucket item, ImportValidationContext<PoolCapacityBucket> context) {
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
        return "池产能桶组合";
    }

    /**
     * 独立校验数据库唯一性，支持更新时回填主键。
     *
     * @param item    当前行
     * @param context 校验上下文
     * @param errors  错误集合
     */
    @Override
    protected void validateUniqueness(PoolCapacityBucket item, ImportValidationContext<PoolCapacityBucket> context, List<String> errors) {
        PoolCapacityBucket original = context.getCache(EXISTING, PoolCapacityBucket.class).get(businessKey(item));
        if (original != null) {
            if (context.updateSupport()) {
                item.setId(original.getId());
            } else {
                errors.add("池产能桶组合已存在");
            }
        }
    }

    /**
     * 构造组合唯一键。
     *
     * @param item 当前行
     * @return 唯一键
     */
    private String businessKey(PoolCapacityBucket item) {
        return normalize(item.getPoolCode()) + "\u0001" + item.getBucketStartDate() + "\u0001" + item.getBucketGranularity();
    }

}
