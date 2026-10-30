package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.PoolCapacityBucketConvert;
import com.hk.basicdata.domain.PoolCapacityBucket;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.excel.PoolCapacityBucketExcel;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IPoolCapacityBucketService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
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
 * @date 2026-10-29 10:00:00
 */
@Service
public class PoolCapacityBucketExcelService extends AbstractExcelService<PoolCapacityBucketExcel, PoolCapacityBucket> {

    @Resource
    private IPoolCapacityBucketService poolCapacityBucketService;

    @Resource
    private PoolCapacityBucketConvert poolCapacityBucketConvert;

    @Resource
    private ResourcePoolMapper resourcePoolMapper;

    /**
     * 获取持久化服务。
     *
     * @return 业务服务
     */
    @Override
    protected IPoolCapacityBucketService getService() {
        return poolCapacityBucketService;
    }

    /**
     * 获取业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "poolCapacityBucket";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "池产能桶";
    }

    /**
     * 获取导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<PoolCapacityBucketExcel> getEntityClass() {
        return PoolCapacityBucketExcel.class;
    }

    /**
     * 获取持久化模型。
     *
     * @return 模型类型
     */
    @Override
    protected Class<PoolCapacityBucket> getPersistenceClass() {
        return PoolCapacityBucket.class;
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
     * 转换导入模型。
     *
     * @param source 导入数据
     * @return 数据库实体
     */
    @Override
    protected PoolCapacityBucket convertToPersistence(PoolCapacityBucketExcel source) {
        return ExcelModelMapper.map(source, PoolCapacityBucket.class);
    }

    /**
     * 转换导出模型。
     *
     * @param source 数据库实体
     * @return 导出数据
     */
    @Override
    protected PoolCapacityBucketExcel convertToExcel(PoolCapacityBucket source) {
        return ExcelModelMapper.map(source, PoolCapacityBucketExcel.class);
    }

    /**
     * 分片预加载关联数据和已有记录，逐行校验不访问数据库。
     *
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @return 本次导入独享的业务校验数据
     */
    @Override
    protected ImportValidationContext<PoolCapacityBucket> prepareValidation(List<PoolCapacityBucket> dataList, boolean updateSupport, String operName) {
        ImportValidationContext<PoolCapacityBucket> validationData = new ImportValidationContext<>(0, updateSupport, operName, dataList);
        Set<String> poolCodes = new LinkedHashSet<>();
        for (PoolCapacityBucket row : dataList) {
            if (row.getPoolCode() != null && !row.getPoolCode().isBlank()) {
                poolCodes.add(row.getPoolCode());
            }
        }
        Map<String, ResourcePool> pools = validationData.getCache(SOURCES, ResourcePool.class);
        Map<String, PoolCapacityBucket> existing = validationData.getCache(EXISTING, PoolCapacityBucket.class);
        List<String> codes = new ArrayList<>(poolCodes);
        BatchQueryUtils.query(codes, batch -> resourcePoolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(pool -> pools.put(normalize(pool.getPoolCode()), pool));
        BatchQueryUtils.query(codes, batch -> poolCapacityBucketService.list(
                Wrappers.<PoolCapacityBucket>lambdaQuery().in(PoolCapacityBucket::getPoolCode, batch)))
                .forEach(row -> existing.put(businessKey(row), row));

        for (PoolCapacityBucket row : dataList) {
            ResourcePool pool = validationData.getCache(SOURCES, ResourcePool.class).get(normalize(row.getPoolCode()));
            if (pool != null) {
                row.setPoolId(pool.getId());
                row.setPoolCode(pool.getPoolCode());
                row.setPoolName(pool.getPoolName());
            }
        }
        return validationData;
    }

    /**
     * 校验基础字段及枚举、数值范围。
     *
     * @param item    当前行
     * @param context 校验上下文
     * @param errors  错误集合
     */
    @Override
    protected void validateFieldLegal(PoolCapacityBucket item, ImportValidationContext<PoolCapacityBucket> context, List<String> errors) {
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(poolCapacityBucketConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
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

    /**
     * 统一编码大小写与尾部空格。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }

}
