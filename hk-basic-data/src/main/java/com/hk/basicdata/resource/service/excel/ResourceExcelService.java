package com.hk.basicdata.resource.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.resource.convert.ResourceConvert;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.excel.ResourceExcel;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.service.IResourceService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.EXISTING;
import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 资源导入导出服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class ResourceExcelService extends AbstractExcelService<ResourceExcel, Resource> {

    @jakarta.annotation.Resource
    private IResourceService resourceService;

    @jakarta.annotation.Resource
    private ResourceConvert resourceConvert;

    @jakarta.annotation.Resource
    private ResourcePoolMapper poolMapper;

    /**
     * 注册资源导入导出业务。
     *
     * @param resourceService 业务持久化服务
     * @param resourceConvert 业务对象转换器
     */
    public ResourceExcelService(IResourceService resourceService, ResourceConvert resourceConvert) {
        super(resourceService, "resource", "资源", resourceConvert::toDto);
        this.resourceService = resourceService;
        this.resourceConvert = resourceConvert;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<Resource> selectPersistenceData(Resource query) {
        return resourceConvert.toEntityListFromVoList(
                resourceService.selectResourceList(resourceConvert.toDto(query)));
    }

    /**
     * 批量预加载当前导入所需的唯一性和关联数据，逐行校验仅读取本批次缓存。
     *
     * @param context 父类创建的当前导入批次上下文
     */
    @Override
    protected void prepareValidation(ImportValidationContext<Resource> context) {
        List<Resource> dataList = context.dataList();
        Set<String> locationCodes = new LinkedHashSet<>();
        Set<String> poolCodes = new LinkedHashSet<>();
        for (Resource row : dataList) {
            if (row != null) {
                if (row.getResourceCode() != null && !row.getResourceCode().isBlank()) {
                    locationCodes.add(row.getResourceCode());
                }
                if (row.getPoolCode() != null && !row.getPoolCode().isBlank()) {
                    poolCodes.add(row.getPoolCode());
                }
            }
        }
        Map<String, String> existing = context.getCache(EXISTING, String.class);
        List<String> codes = new ArrayList<>(locationCodes);
        BatchQueryUtils.query(codes, batch -> resourceService.list(
                Wrappers.<Resource>lambdaQuery().in(Resource::getResourceCode, batch)))
                .forEach(row -> existing.put(normalize(row.getResourceCode()), String.valueOf(row.getId())));
        Map<String, ResourcePool> pools = context.getCache(SOURCES, ResourcePool.class);
        codes = new ArrayList<>(poolCodes);
        BatchQueryUtils.query(codes, batch -> poolMapper.selectList(
                Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                .forEach(row -> pools.put(normalize(row.getPoolCode()), row));
    }

    /**
     * 校验必填、长度和枚举值，填充默认启用状态。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateFieldLegal(Resource item, ImportValidationContext<Resource> context,
                                      List<String> errors) {
        item.setPoolId(null);
        item.setPoolName(null);
        ResourcePool pool = context.getCache(SOURCES, ResourcePool.class).get(normalize(item.getPoolCode()));
        if (pool != null) {
            item.setPoolId(pool.getId());
            item.setPoolCode(pool.getPoolCode());
            item.setPoolName(pool.getPoolName());
        } else {
            errors.add("资源池编码不存在");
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
    protected Object getBatchUniqueValue(Resource item, ImportValidationContext<Resource> context) {
        if (item == null) {
            return null;
        }
        return normalize(item.getResourceCode());
    }

    /**
     * 获取重复数据提示中的业务字段名称。
     *
     * @return 唯一性规则名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "资源编码";
    }

}
