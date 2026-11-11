package com.hk.basicdata.calendar.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ResourceCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ResourceCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ResourceCalendarInstanceDTO;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;

import com.hk.basicdata.calendar.domain.excel.ResourceCalendarInstanceExcel;
import com.hk.basicdata.calendar.mapper.ResourceCalendarInstanceMapper;
import com.hk.basicdata.calendar.service.IResourceCalendarInstanceService;

import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 资源日历实例导入导出服务，按对象类型和业务编码解析关联。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Service
public class ResourceCalendarInstanceExcelService extends AbstractExcelService<ResourceCalendarInstanceExcel, ResourceCalendarInstance> {

    private final IResourceCalendarInstanceService businessService;

    private final ResourceCalendarInstanceConvert converter;

    private final ResourcePoolMapper pools;

    private final ResourceMapper resources;

    private final ResourceCalendarInstanceMapper mapper;

    /**
     * 注册日历实例导入导出策略。
     *
     * @param service 日历服务
     * @param converter 模型转换器
     * @param pools 资源池映射器
     * @param resources 资源映射器
     * @param mapper 日历实例映射器
     */
    public ResourceCalendarInstanceExcelService(IResourceCalendarInstanceService service, ResourceCalendarInstanceConvert converter,
            ResourcePoolMapper pools, ResourceMapper resources, ResourceCalendarInstanceMapper mapper) {
        super(service, "resourceCalendarInstance", "资源日历实例", converter::toDto);
        this.businessService = service;
        this.converter = converter;
        this.pools = pools;
        this.resources = resources;
        this.mapper = mapper;
    }

    /**
     * 查询应用页面权限的导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<ResourceCalendarInstance> selectPersistenceData(ResourceCalendarInstance query) {
        return converter.toEntityListFromVoList(businessService.selectResourceCalendarInstanceList(converter.toDto(query)));
    }

    /**
     * 按批次缓存关联对象，避免逐行访问数据库。
     *
     * @param context 导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ResourceCalendarInstance> context) {
        if (context.updateSupport()) {
            throw new ServiceException("资源日历实例仅支持新增导入");
        }
        var codes = context.dataList().stream().map(ResourceCalendarInstance::getObjectCode)
                .filter(Objects::nonNull).distinct().toList();
        Map<String, ResourcePool> poolCache = context.getCache("pools", ResourcePool.class);
        Map<String, com.hk.basicdata.resource.domain.Resource> resourceCache = context.getCache("resources", com.hk.basicdata.resource.domain.Resource.class);
        if (!codes.isEmpty()) {
            BatchQueryUtils.query(codes, batch -> pools.selectList(Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                    .forEach(row -> poolCache.put(row.getPoolCode(), row));
            BatchQueryUtils.query(codes, batch -> resources.selectList(Wrappers.<com.hk.basicdata.resource.domain.Resource>lambdaQuery()
                    .in(com.hk.basicdata.resource.domain.Resource::getResourceCode, batch)))
                    .forEach(row -> resourceCache.put(row.getResourceCode(), row));
            Map<String, String> existing = context.getCache(ImportValidationContext.EXISTING, String.class);
            BatchQueryUtils.query(codes, batch -> mapper.selectList(Wrappers.<ResourceCalendarInstance>lambdaQuery()
                    .in(ResourceCalendarInstance::getObjectCode, batch)))
                    .forEach(row -> existing.put(row.getObjectType() + "|" + row.getObjectCode() + "|" + row.getCalDate(), row.getId().toString()));
        }
        context.dataList().forEach(row -> {
            if (CalendarObjectType.RESOURCE_POOL.getCode().equals(row.getObjectType())) {
                var source = poolCache.get(row.getObjectCode());
                if (source != null) { row.setObjectId(source.getId()); row.setObjectName(source.getPoolName()); }
            } else if (CalendarObjectType.RESOURCE.getCode().equals(row.getObjectType())) {
                var source = resourceCache.get(row.getObjectCode());
                if (source != null) { row.setObjectId(source.getId()); row.setObjectName(source.getResourceName()); }
            }
        });
    }

    /**
     * 校验关联对象存在性。
     *
     * @param item 当前行
     * @param context 导入上下文
     * @param errors 行错误
     */
    @Override
    protected void validateForeignKey(ResourceCalendarInstance item, ImportValidationContext<ResourceCalendarInstance> context, List<String> errors) {
        if (item.getObjectId() == null) {
            errors.add("对象编码在指定对象类型中不存在");
        }
    }

    /**
     * 显式转换导入模型。
     *
     * @param source 导入行
     * @return 持久化对象
     */
    @Override
    protected ResourceCalendarInstance convertToPersistence(ResourceCalendarInstanceExcel source) {
        return converter.fromExcel(source);
    }

    /**
     * 显式转换导出模型。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    @Override
    protected ResourceCalendarInstanceExcel convertToExcel(ResourceCalendarInstance source) {
        return converter.toExcel(source);
    }

    /**
     * 导出查询使用独立查询对象，日期范围不进入导入模型。
     *
     * @return 查询对象类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ResourceCalendarInstanceDTO.class;
    }

    /**
     * 直接保留查询日期范围与对象标识，按页面权限导出。
     *
     * @param query 导出查询对象
     * @return 导出数据
     */
    @Override
    public List<ResourceCalendarInstanceExcel> selectExportDataByQuery(Object query) {
        return businessService.selectResourceCalendarInstanceList((ResourceCalendarInstanceDTO) query).stream()
                .map(converter::toEntityFromVo).map(converter::toExcel).toList();
    }

    /**
     * 对象类型、对象编码与日期组成导入唯一键。
     *
     * @param item 导入行
     * @param context 当前批次
     * @return 唯一键，必要字段缺失时不参与判重
     */
    @Override
    protected Object getBatchUniqueValue(ResourceCalendarInstance item,
            ImportValidationContext<ResourceCalendarInstance> context) {
        return item.getCalDate() == null || item.getObjectType() == null || item.getObjectCode() == null ? null
                : item.getObjectType() + "|" + item.getObjectCode() + "|" + item.getCalDate();
    }

    /**
     * 提供重复记录提示的业务名称。
     *
     * @return 业务唯一键名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "对象类型、对象编码与日期";
    }

    /**
     * 使用公共工具合并排序导入时间段，并根据合并结果回写小时数。
     *
     * @param item 当前导入行
     * @param context 导入批次
     * @param errors 行错误
     */
    @Override
    protected void validateFieldLegal(ResourceCalendarInstance item,
            ImportValidationContext<ResourceCalendarInstance> context, List<String> errors) {
        try {
            String merged = TimeRangeUtils.mergeTimeRanges(item.getGeneratedAt());
            item.setGeneratedAt(merged);
            item.setEffectiveAvailableHours(TimeRangeUtils.calculateAvailableTime(merged));
        } catch (ServiceException exception) {
            errors.add(exception.getMessage());
        }
        super.validateFieldLegal(item, context, errors);
    }
}
