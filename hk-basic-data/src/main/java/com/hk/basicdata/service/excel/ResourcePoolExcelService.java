package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ResourcePoolConvert;
import com.hk.basicdata.domain.PlanLocation;
import com.hk.basicdata.domain.ResourcePool;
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

import java.util.*;

/**
 * 资源池导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class ResourcePoolExcelService extends AbstractExcelService<ResourcePoolExcel, ResourcePool, IResourcePoolService, PlanLocation, Long, Void, Void> {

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
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<ResourcePool> dataList, boolean updateSupport, String operName,
                                     ValidationData<PlanLocation, Long, Void, Void> validationData) {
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
        Map<Object, Long> existing = validationData.getExisting();
        List<String> codes = new ArrayList<>(locationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (ResourcePool row : resourcePoolService.list(Wrappers.<ResourcePool>lambdaQuery()
                    .in(ResourcePool::getPoolCode, batch))) {
                existing.put(normalize(row.getPoolCode()), row.getId());
            }
        }
        Map<Object, PlanLocation> planLocations = validationData.getSources();
        codes = new ArrayList<>(planLocationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (PlanLocation row : planLocationMapper.selectList(Wrappers.<PlanLocation>lambdaQuery()
                    .in(PlanLocation::getPlanLocationCode, batch))) {
                planLocations.put(normalize(row.getPlanLocationCode()), row);
            }
        }

    }

    /**
     * 校验必填、长度和枚举值，填充默认启用状态。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(ResourcePool item, ImportValidationContext<ResourcePool, ValidationData<PlanLocation, Long, Void, Void>> context,
                                      List<String> errors) {
        if (item.getCriticalResourceFlag() == null || item.getCriticalResourceFlag().isBlank()) {
            item.setCriticalResourceFlag(YesOrNo.NO.getValue());
        }
        item.setPlanLocationId(null);
        item.setPlanLocationName(null);
        PlanLocation planLocation = context.validationData().getSources().get(normalize(item.getPlanLocationCode()));
        if (planLocation != null) {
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
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(ResourcePool item, ImportValidationContext<ResourcePool, ValidationData<PlanLocation, Long, Void, Void>> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getPoolCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "资源池编码";
    }

    /**
     * 独立校验数据库唯一性，允许更新时回填已有主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(ResourcePool item, ImportValidationContext<ResourcePool, ValidationData<PlanLocation, Long, Void, Void>> context,
                                      List<String> errors) {
        Long existingId = context.validationData().getExisting().get(normalize(item.getPoolCode()));
        if (existingId != null) {
            if (context.updateSupport()) {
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
