package com.hk.basicdata.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.convert.ResourceConvert;
import com.hk.basicdata.domain.Resource;
import com.hk.basicdata.domain.ResourcePool;
import com.hk.basicdata.domain.excel.ResourceExcel;
import com.hk.basicdata.mapper.ResourcePoolMapper;
import com.hk.basicdata.service.IResourceService;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 资源导入导出服务。
 *
 * @author hk
 * @date 2026-10-28 10:30:00
 */
@Service
public class ResourceExcelService extends AbstractExcelService<ResourceExcel, Resource, IResourceService, ResourcePool, Long, Void, Void> {

    @Autowired
    private IResourceService resourceService;

    @Autowired
    private ResourceConvert resourceConvert;

    @Autowired
    private ResourcePoolMapper poolMapper;

    /**
     * 获取持久化业务服务。
     *
     * @return 资源业务服务
     */
    @Override
    protected IResourceService getService() {
        return resourceService;
    }

    /**
     * 获取导入导出业务编码。
     *
     * @return 业务编码
     */
    @Override
    public String getBusinessType() {
        return "resource";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "资源";
    }

    /**
     * 获取独立导入导出模型。
     *
     * @return 模型类型
     */
    @Override
    public Class<ResourceExcel> getEntityClass() {
        return ResourceExcel.class;
    }

    /**
     * 获取持久化实体类型。
     *
     * @return 实体类型
     */
    @Override
    protected Class<Resource> getPersistenceClass() {
        return Resource.class;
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
     * 转换独立导入模型。
     *
     * @param source 导入模型
     * @return 数据库实体
     */
    @Override
    protected Resource convertToPersistence(ResourceExcel source) {
        return ExcelModelMapper.map(source, Resource.class);
    }

    /**
     * 转换独立导出模型。
     *
     * @param source 数据库实体
     * @return 导出模型
     */
    @Override
    protected ResourceExcel convertToExcel(Resource source) {
        return ExcelModelMapper.map(source, ResourceExcel.class);
    }

    /**
     * 分批预加载已有资源及资源池，逐行校验不访问数据库。
     *
     * @param dataList       导入数据
     * @param updateSupport  是否支持更新
     * @param operName       操作人员
     * @param validationData 本次导入独享的强类型校验数据
     */
    @Override
    protected void prepareValidation(List<Resource> dataList, boolean updateSupport, String operName,
                                     ValidationData<ResourcePool, Long, Void, Void> validationData) {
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
        Map<Object, Long> existing = validationData.getExisting();
        List<String> codes = new ArrayList<>(locationCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (Resource row : resourceService.list(Wrappers.<Resource>lambdaQuery()
                    .in(Resource::getResourceCode, batch))) {
                existing.put(normalize(row.getResourceCode()), row.getId());
            }
        }
        Map<Object, ResourcePool> pools = validationData.getSources();
        codes = new ArrayList<>(poolCodes);
        for (int offset = 0; offset < codes.size(); offset += BatchMapper.DEFAULT_BATCH_SIZE) {
            List<String> batch = codes.subList(offset, Math.min(offset + BatchMapper.DEFAULT_BATCH_SIZE, codes.size()));
            for (ResourcePool row : poolMapper.selectList(Wrappers.<ResourcePool>lambdaQuery()
                    .in(ResourcePool::getPoolCode, batch))) {
                pools.put(normalize(row.getPoolCode()), row);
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
    protected void validateFieldLegal(Resource item, ImportValidationContext<Resource, ValidationData<ResourcePool, Long, Void, Void>> context,
                                      List<String> errors) {
        item.setPoolId(null);
        item.setPoolName(null);
        ResourcePool pool = context.validationData().getSources().get(normalize(item.getPoolCode()));
        if (pool != null) {
            item.setPoolId(pool.getId());
            item.setPoolCode(pool.getPoolCode());
            item.setPoolName(pool.getPoolName());
        } else {
            errors.add("资源池编码不存在");
        }
        if (item.getStatus() == null || item.getStatus().isBlank()) {
            item.setStatus(CommonStatus.ENABLED.getCode());
        }
        validator.validate(resourceConvert.toDto(item)).forEach(error -> errors.add(error.getMessage()));
    }

    /**
     * 获取当前业务的批内唯一性校验值，组合键沿用业务编码规范。
     *
     * @param item    导入实体
     * @param context 当前批次上下文
     * @return 唯一性校验值，不参与校验时返回空
     */
    @Override
    protected Object getBatchUniqueValue(Resource item, ImportValidationContext<Resource, ValidationData<ResourcePool, Long, Void, Void>> context) {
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

    /**
     * 独立校验数据库唯一性，允许更新时回填已有主键。
     *
     * @param item    导入实体
     * @param context 校验上下文
     * @param errors  当前行错误
     */
    @Override
    protected void validateUniqueness(Resource item, ImportValidationContext<Resource, ValidationData<ResourcePool, Long, Void, Void>> context,
                                      List<String> errors) {
        Long existingId = context.validationData().getExisting().get(normalize(item.getResourceCode()));
        if (existingId != null) {
            if (context.updateSupport()) {
                item.setId(existingId);
            } else {
                errors.add("资源编码已存在");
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
