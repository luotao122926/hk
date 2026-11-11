package com.hk.basicdata.calendar.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ShiftGroupCalendarInstanceConvert;
import com.hk.basicdata.calendar.domain.ShiftGroupCalendarInstance;
import com.hk.basicdata.calendar.domain.dto.ShiftGroupCalendarInstanceDTO;
import com.hk.basicdata.calendar.domain.dto.ShiftRuleDTO;
import com.hk.basicdata.calendar.domain.vo.ShiftRuleVO;
import com.hk.basicdata.calendar.domain.excel.ShiftGroupCalendarInstanceExcel;
import com.hk.basicdata.calendar.mapper.ShiftGroupCalendarInstanceMapper;
import com.hk.basicdata.calendar.service.IShiftGroupCalendarInstanceService;
import com.hk.basicdata.calendar.service.IShiftRuleService;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 班组日历实例导入导出服务，规则通过可读描述匹配，歧义时拒绝导入。
 *
 * @author hk
 * @date 2026-11-11 09:41:51
 */
@Service
public class ShiftGroupCalendarInstanceExcelService extends AbstractExcelService<ShiftGroupCalendarInstanceExcel, ShiftGroupCalendarInstance> {

    private final IShiftGroupCalendarInstanceService businessService;

    private final ShiftGroupCalendarInstanceConvert converter;

    private final IShiftRuleService shiftRules;

    private final ShiftGroupCalendarInstanceMapper mapper;

    /**
     * 注册日历实例导入导出策略。
     *
     * @param service 日历服务
     * @param converter 模型转换器
     * @param shiftRules 班次规则服务
     * @param mapper 日历实例映射器
     */
    public ShiftGroupCalendarInstanceExcelService(IShiftGroupCalendarInstanceService service, ShiftGroupCalendarInstanceConvert converter,
            IShiftRuleService shiftRules, ShiftGroupCalendarInstanceMapper mapper) {
        super(service, "shiftGroupCalendarInstance", "班组日历实例", converter::toDto);
        this.businessService = service;
        this.converter = converter;
        this.shiftRules = shiftRules;
        this.mapper = mapper;
    }

    /**
     * 查询应用页面权限的导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<ShiftGroupCalendarInstance> selectPersistenceData(ShiftGroupCalendarInstance query) {
        return converter.toEntityListFromVoList(businessService.selectShiftGroupCalendarInstanceList(converter.toDto(query)));
    }

    /**
     * 按批次缓存已授权规则，避免逐行访问数据库。
     *
     * @param context 导入批次
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ShiftGroupCalendarInstance> context) {
        if (context.updateSupport()) {
            throw new ServiceException("班组日历实例仅支持新增导入");
        }
        Map<String, ShiftRuleVO> shifts = context.getCache("shifts", ShiftRuleVO.class);
        shiftRules.selectShiftRuleList(new ShiftRuleDTO()).forEach(row ->
                shifts.put(normalize(row.getShiftCode()), row));
        context.dataList().forEach(row -> {
            ShiftRuleVO rule = shifts.get(normalize(row.getShiftRuleCode()));
            if (rule != null) {
                row.setShiftRuleId(rule.getId());
                row.setShiftRuleCode(rule.getShiftCode());
                row.setShiftRuleName(rule.getShiftName());
            }
        });
        List<Long> ruleIds = context.dataList().stream().map(ShiftGroupCalendarInstance::getShiftRuleId)
                .filter(id -> id != null && id > 0).distinct().toList();
        var dates = context.dataList().stream().map(ShiftGroupCalendarInstance::getCalDate)
                .filter(Objects::nonNull).toList();
        if (!ruleIds.isEmpty() && !dates.isEmpty()) {
            var first = dates.stream().min(LocalDate::compareTo).orElseThrow();
            var last = dates.stream().max(LocalDate::compareTo).orElseThrow();
            Map<String, String> existing = context.getCache(ImportValidationContext.EXISTING, String.class);
            BatchQueryUtils.query(ruleIds, batch -> mapper.selectList(Wrappers.<ShiftGroupCalendarInstance>lambdaQuery()
                    .in(ShiftGroupCalendarInstance::getShiftRuleId, batch)
                    .between(ShiftGroupCalendarInstance::getCalDate, first, last)))
                    .forEach(row -> existing.put(row.getCalDate() + "|" + row.getShiftRuleId(), row.getId().toString()));
        }
    }

    /**
     * 校验关联规则的存在性和描述唯一性。
     *
     * @param item 当前行
     * @param context 导入上下文
     * @param errors 行错误
     */
    @Override
    protected void validateForeignKey(ShiftGroupCalendarInstance item, ImportValidationContext<ShiftGroupCalendarInstance> context, List<String> errors) {
        if (!context.getCache("shifts", ShiftRuleVO.class).containsKey(normalize(item.getShiftRuleCode()))) {
            errors.add("班次规则编码不存在或无权访问");
        }
    }

    /**
     * 显式转换导入模型。
     *
     * @param source 导入行
     * @return 持久化对象
     */
    @Override
    protected ShiftGroupCalendarInstance convertToPersistence(ShiftGroupCalendarInstanceExcel source) {
        return converter.fromExcel(source);
    }

    /**
     * 显式转换导出模型。
     *
     * @param source 持久化对象
     * @return 导出行
     */
    @Override
    protected ShiftGroupCalendarInstanceExcel convertToExcel(ShiftGroupCalendarInstance source) {
        return converter.toExcel(source);
    }

    /**
     * 导出查询使用独立查询对象，日期范围不进入导入模型。
     *
     * @return 查询对象类型
     */
    @Override
    public Class<?> getQueryClass() {
        return ShiftGroupCalendarInstanceDTO.class;
    }

    /**
     * 直接保留查询日期范围与规则标识，按页面权限导出。
     *
     * @param query 导出查询对象
     * @return 导出数据
     */
    @Override
    public List<ShiftGroupCalendarInstanceExcel> selectExportDataByQuery(Object query) {
        return businessService.selectShiftGroupCalendarInstanceList((ShiftGroupCalendarInstanceDTO) query).stream()
                .map(converter::toEntityFromVo).map(converter::toExcel).toList();
    }

    /**
     * 日期与班次规则组成导入唯一键。
     *
     * @param item 导入行
     * @param context 当前批次
     * @return 唯一键，必要字段缺失时不参与判重
     */
    @Override
    protected Object getBatchUniqueValue(ShiftGroupCalendarInstance item,
            ImportValidationContext<ShiftGroupCalendarInstance> context) {
        return item.getCalDate() == null || item.getShiftRuleId() == null ? null
                : item.getCalDate() + "|" + item.getShiftRuleId();
    }

    /**
     * 提供重复记录提示的业务名称。
     *
     * @return 业务唯一键名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "日期与班次规则";
    }

    /**
     * 导入与新增修改使用相同的时间段计算口径，忽略外部填写的小时数。
     *
     * @param item 当前导入行
     * @param context 导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateFieldLegal(ShiftGroupCalendarInstance item,
            ImportValidationContext<ShiftGroupCalendarInstance> context, List<String> errors) {
        try {
            businessService.normalizeAvailableTime(item);
        } catch (ServiceException exception) {
            errors.add(exception.getMessage());
        }
        super.validateFieldLegal(item, context, errors);
    }
}
