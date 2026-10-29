package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ResourcePoolConvert;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.excel.ResourcePoolExcel;
import com.hk.basicdata.mapper.PlanLocationMapper;
import com.hk.basicdata.service.IResourcePoolService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 资源池导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class ResourcePoolExcelService extends AbstractExcelService<ResourcePoolExcel, ResourcePool, IResourcePoolService> {

    /**
     * 已有资源池编码缓存键。
     */
    private static final String EXISTING = "existingPoolCodes";

    /**
     * 计划地点来源缓存键。
     */
    private static final String REFERENCES = "resourcePoolPlanLocations";

    @Resource
    private IResourcePoolService resourcePoolService;

    @Resource
    private ResourcePoolConvert resourcePoolConvert;

    @Resource
    private PlanLocationMapper planLocationMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 资源池业务服务
     */
    @Override
    protected IResourcePoolService getService() {
        return resourcePoolService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "resourcePool";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "资源池";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<ResourcePoolExcel> getEntityClass() {
        return ResourcePoolExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<ResourcePool> getPersistenceClass() {
        return ResourcePool.class;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<ResourcePool> selectPersistenceData(ResourcePool query) {
        return resourcePoolConvert.toEntityListFromVoList(
                resourcePoolService.selectResourcePoolList(resourcePoolConvert.toDto(query)));
    }

    /**
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected ResourcePool convertToPersistence(ResourcePoolExcel source) {
        return ExcelModelMapper.map(source, ResourcePool.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected ResourcePoolExcel convertToExcel(ResourcePool source) {
        return ExcelModelMapper.map(source, ResourcePoolExcel.class);
    }

    /**
     * 分批预加载已有资源池及计划地点，逐行校验不访问数据库。
     *
     * @param dataList 导入数据
     * @param updateSupport 是否支持更新
     * @param operName 操作人员
     * @param attributes 批次共享属性
     */
    @Override
    protected void prepareValidation(List<ResourcePool> dataList, boolean updateSupport, String operName,
                                     Map<String, Object> attributes) {
        Set<String> locationCodes = new LinkedHashSet<>();
        Set<String> planLocationCodes = new LinkedHashSet<>();
        for (ResourcePool row : dataList) {
            if (row != null) {
                if (row.getPoolCode() != null && !row.getPoolCode().isBlank()) {
                    locationCodes.add(row.getPoolCode());
                }
                if (row.getPlanLocationCode() != null && !row.getPlanLocationCode().isBlank()) {
                    planLocationCodes.add(row.getPlanLocationCode());
                }
            }
        }
        Map<String, Long> existing = new HashMap<>();
        List<String> codes = new ArrayList<>(locationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (ResourcePool row : resourcePoolService.list(Wrappers.<ResourcePool>lambdaQuery()
                    .in(ResourcePool::getPoolCode, batch))) {
                existing.put(normalize(row.getPoolCode()), row.getId());
            }
        }
        Map<String, PlanLocation> planLocations = new HashMap<>();
        codes = new ArrayList<>(planLocationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanLocation row : planLocationMapper.selectList(Wrappers.<PlanLocation>lambdaQuery()
                    .in(PlanLocation::getPlanLocationCode, batch))) {
                planLocations.put(normalize(row.getPlanLocationCode()), row);
            }
        }
        attributes.put(EXISTING, existing);
        attributes.put(REFERENCES, planLocations);
    }

    /**
     * 校验必填、长度和枚举值，填充默认启用状态。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(ResourcePool item, ImportValidationContext<ResourcePool> context,
                                      List<String> errors) {
        if (item.getCriticalResourceFlag() == null || item.getCriticalResourceFlag().isBlank()) {
            item.setCriticalResourceFlag(YesOrNo.NO.getValue());
        }
        item.setPlanLocationId(null);
        item.setPlanLocationName(null);
        Map<?, ?> planLocations = (Map<?, ?>) context.getAttribute(REFERENCES);
        Object source = planLocations.get(normalize(item.getPlanLocationCode()));
        if (source instanceof PlanLocation planLocation) {
            item.setPlanLocationId(planLocation.getId());
            item.setPlanLocationCode(planLocation.getPlanLocationCode());
            item.setPlanLocationName(planLocation.getLocationName());
        } else {
            errors.add("计划地点编码不存在");
        }
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(resourcePoolConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 先独立校验当前导入批次的资源池编码。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateBatchUnique(ResourcePool item, ImportValidationContext<ResourcePool> context,
                                       List<String> errors) {
        validateBatchUnique("poolCode", normalize(item.getPoolCode()), "资源池编码", context, errors);
    }

    /**
     * 独立校验数据库唯一性，允许更新时回填已有主键。
     *
     * @param item 导入实体
     * @param context 校验上下文
     * @param errors 当前行错误
     */
    @Override
    protected void validateUniqueness(ResourcePool item, ImportValidationContext<ResourcePool> context,
                                      List<String> errors) {
        Map<?, ?> existing = (Map<?, ?>) context.getAttribute(EXISTING);
        Object id = existing.get(normalize(item.getPoolCode()));
        if (id instanceof Long existingId) {
            if (context.isUpdateSupport()) {
                item.setId(existingId);
            } else {
                errors.add("资源池编码已存在");
            }
        }
    }

    /**
     * 统一业务编码的大小写与尾部空格比较。
     *
     * @param value 原始编码
     * @return 规范化编码
     */
    private String normalize(String value) {
        return value == null ? "" : value.stripTrailing().toLowerCase(Locale.ROOT);
    }
}
