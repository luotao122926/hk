package com.hk.basicdata.calendar.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.calendar.domain.dto.ExceptionCalendarDTO;
import com.hk.basicdata.resource.domain.ResourcePool;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.resource.mapper.ResourcePoolMapper;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.calendar.enums.CalendarObjectType;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;
import com.hk.basicdata.calendar.utils.CalendarObjectSelectionUtils;
import java.util.ArrayList;
import java.util.Arrays;

import com.hk.basicdata.calendar.domain.excel.ExceptionCalendarExcel;
import com.hk.basicdata.calendar.mapper.ExceptionCalendarMapper;
import com.hk.basicdata.calendar.service.IExceptionCalendarService;

import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 异常日历导入导出服务，按对象类型和业务编码解析关联。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Service
public class ExceptionCalendarExcelService extends AbstractExcelService<ExceptionCalendarExcel, ExceptionCalendar> {

    private final IExceptionCalendarService businessService;

    private final ExceptionCalendarConvert converter;

    private final ResourcePoolMapper pools;

    private final ResourceMapper resources;

    private final ExceptionCalendarMapper mapper;

    /**
     * 注册日历实例导入导出策略。
     *
     * @param service 日历服务
     * @param converter 模型转换器
     * @param pools 资源池映射器
     * @param resources 资源映射器
     * @param mapper 异常规则映射器
     */
    public ExceptionCalendarExcelService(IExceptionCalendarService service, ExceptionCalendarConvert converter,
            ResourcePoolMapper pools, ResourceMapper resources, ExceptionCalendarMapper mapper) {
        super(service, "exceptionCalendar", "异常日历", converter::toDto);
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
    protected List<ExceptionCalendar> selectPersistenceData(ExceptionCalendar query) {
        return converter.toEntityListFromVoList(businessService.selectExceptionCalendarList(converter.toDto(query)));
    }

    /**
     * 按批次缓存关联对象，避免逐行访问数据库。
     *
     * @param context 导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ExceptionCalendar> context) {
        var codes = context.dataList().stream().map(ExceptionCalendar::getObjectCode)
                .filter(Objects::nonNull).flatMap(value -> Arrays.stream(value.split(",")))
                .map(String::trim).filter(code -> !code.isEmpty() && !"*".equals(code)).distinct().toList();
        Map<String, ResourcePool> poolCache = context.getCache("pools", ResourcePool.class);
        Map<String, Resource> resourceCache = context.getCache("resources", Resource.class);
        if (!codes.isEmpty()) {
            BatchQueryUtils.query(codes, batch -> pools.selectList(Wrappers.<ResourcePool>lambdaQuery().in(ResourcePool::getPoolCode, batch)))
                    .forEach(row -> poolCache.put(normalize(row.getPoolCode()), row));
            BatchQueryUtils.query(codes, batch -> resources.selectList(Wrappers.<Resource>lambdaQuery()
                    .in(Resource::getResourceCode, batch)))
                    .forEach(row -> resourceCache.put(normalize(row.getResourceCode()), row));
        }
        var ruleCodes = context.dataList().stream().map(ExceptionCalendar::getRuleCode).filter(Objects::nonNull).distinct().toList();
        Map<String, String> existing = context.getCache(ImportValidationContext.EXISTING, String.class);
        BatchQueryUtils.query(ruleCodes, batch -> mapper.selectList(Wrappers.<ExceptionCalendar>lambdaQuery().in(ExceptionCalendar::getRuleCode, batch)))
                .forEach(row -> existing.put(normalize(row.getRuleCode()), row.getId().toString()));
        context.dataList().forEach(row -> {
            if ("*".equals(row.getObjectCode())) {
                row.setObjectId("*");
                row.setObjectName(CalendarObjectType.RESOURCE_POOL.getCode().equals(row.getObjectType())
                        ? "全部资源池" : "全部资源");
                return;
            }
            try {
                var selectedCodes = CalendarObjectSelectionUtils.split(row.getObjectCode());
                var ids = new ArrayList<String>();
                var names = new ArrayList<String>();
                var canonicalCodes = new ArrayList<String>();
                for (String code : selectedCodes) {
                    if (CalendarObjectType.RESOURCE_POOL.getCode().equals(row.getObjectType())) {
                        var source = poolCache.get(normalize(code));
                        if (source == null) { row.setObjectId(null); return; }
                        ids.add(source.getId().toString());
                        names.add(source.getPoolName());
                        canonicalCodes.add(source.getPoolCode());
                    } else {
                        var source = resourceCache.get(normalize(code));
                        if (source == null) { row.setObjectId(null); return; }
                        ids.add(source.getId().toString());
                        names.add(source.getResourceName());
                        canonicalCodes.add(source.getResourceCode());
                    }
                }
                row.setObjectId(String.join(",", ids));
                row.setObjectCode(String.join(",", canonicalCodes));
                row.setObjectName(String.join(",", names));
            } catch (ServiceException exception) {
                row.setObjectId(null);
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
    protected void validateForeignKey(ExceptionCalendar item, ImportValidationContext<ExceptionCalendar> context, List<String> errors) {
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
    protected ExceptionCalendar convertToPersistence(ExceptionCalendarExcel source) {
        return converter.fromExcel(source);
    }

    /**
     * 显式转换导出模型。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    @Override
    protected ExceptionCalendarExcel convertToExcel(ExceptionCalendar source) {
        return converter.toExcel(source);
    }

    /**
     * 导出查询使用独立查询对象，日期范围不进入导入模型。
     *
     * @return 查询对象类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ExceptionCalendarDTO.class;
    }

    /**
     * 直接保留查询日期范围与对象标识，按页面权限导出。
     *
     * @param query 导出查询对象
     * @return 导出数据
     */
    @Override
    public List<ExceptionCalendarExcel> selectExportDataByQuery(Object query) {
        return businessService.selectExceptionCalendarList((ExceptionCalendarDTO) query).stream()
                .map(converter::toEntityFromVo).map(converter::toExcel).toList();
    }

    /**
     * 规则编码组成导入唯一键。
     *
     * @param item 导入行
     * @param context 当前批次
     * @return 唯一键，必要字段缺失时不参与判重
     */
    @Override
    protected Object getBatchUniqueValue(ExceptionCalendar item,
            ImportValidationContext<ExceptionCalendar> context) {
        return normalize(item.getRuleCode());
    }

    /**
     * 提供重复记录提示的业务名称。
     *
     * @return 业务唯一键名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "规则编码";
    }

    /**
     * 使用公共工具合并排序导入异常时间段。
     *
     * @param item 当前导入行
     * @param context 导入批次
     * @param errors 行错误
     */
    @Override
    protected void validateFieldLegal(ExceptionCalendar item,
            ImportValidationContext<ExceptionCalendar> context, List<String> errors) {
        try {
            item.setTimeRanges(TimeRangeUtils.mergeTimeRanges(item.getTimeRanges()));
        } catch (ServiceException exception) {
            errors.add(exception.getMessage());
        }
        super.validateFieldLegal(item, context, errors);
    }
}
