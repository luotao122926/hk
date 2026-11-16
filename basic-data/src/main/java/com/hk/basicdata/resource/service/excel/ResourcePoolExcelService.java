package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.ResourcePoolConvert;
import com.hk.basicdata.planning.domain.PlanLocation;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.excel.ResourcePoolExcel;
import com.hk.basicdata.planning.mapper.PlanLocationMapper;
import com.hk.basicdata.resource.service.IResourcePoolService;
import com.hk.common.core.enums.YesOrNo;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 资源池导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ResourcePoolExcelService extends AbstractExcelService<ResourcePoolExcel, ResourcePool> {

    @Resource
    private IResourcePoolService resourcePoolService;

    private final ResourcePoolConvert resourcePoolConvert;

    @Resource
    private PlanLocationMapper planLocationMapper;

    /**
     * 注册资源池导入导出业务。
     *
     * @param resourcePoolService 业务持久化服务
     * @param resourcePoolConvert 业务对象转换器
     */
    public ResourcePoolExcelService(IResourcePoolService resourcePoolService, ResourcePoolConvert resourcePoolConvert) {
        super(resourcePoolService, "resourcePool", "资源池", resourcePoolConvert::toDto);
        this.resourcePoolService = resourcePoolService;
        this.resourcePoolConvert = resourcePoolConvert;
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
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ResourcePool> context) {
        List<ResourcePool> dataList = context.dataList();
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
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = new ArrayList<>(locationCodes);
        BatchQueryUtils.query(codes, batch -> resourcePoolService.list(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(row -> existing.put(normalize(row.getPoolCode()), String.valueOf(row.getId())));
        Map<String, PlanLocation> planLocations = context.getCache(SOURCES, PlanLocation.class);
        codes = new ArrayList<>(planLocationCodes);
        BatchQueryUtils.query(codes, batch -> planLocationMapper.selectList(
                Wrappers.<PlanLocation>lambdaQuery().in(PlanLocation::getPlanLocationCode, batch)))
                .forEach(row -> planLocations.put(normalize(row.getPlanLocationCode()), row));
    }

    /**
     * 校验必填、长度和枚举值，填充默认启用状态。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(ResourcePool item, ImportValidationContext<ResourcePool> context,
                                      List<String> errors) {
        if (item.getCriticalResourceFlag() == null || item.getCriticalResourceFlag().isBlank()) {
            item.setCriticalResourceFlag(YesOrNo.NO.getValue());
        }
        item.setPlanLocationId(null);
        item.setPlanLocationName(null);
        PlanLocation planLocation = context.getCache(SOURCES, PlanLocation.class).get(normalize(item.getPlanLocationCode()));
        if (planLocation != null) {
            item.setPlanLocationId(planLocation.getId());
            item.setPlanLocationCode(planLocation.getPlanLocationCode());
            item.setPlanLocationName(planLocation.getLocationName());
        } else {
            errors.add("计划地点编码不存在");
        }
        super.validateFieldLegal(item, context, errors);
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(ResourcePool item, ImportValidationContext<ResourcePool> context) {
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

}
