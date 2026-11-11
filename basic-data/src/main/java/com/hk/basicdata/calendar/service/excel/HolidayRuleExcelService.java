package com.hk.basicdata.calendar.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.HolidayRuleConvert;
import com.hk.basicdata.calendar.domain.HolidayRule;
import com.hk.basicdata.organization.domain.Organization;
import com.hk.basicdata.calendar.domain.excel.HolidayRuleExcel;
import com.hk.basicdata.organization.mapper.OrganizationMapper;
import com.hk.basicdata.calendar.service.IHolidayRuleService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.hk.basicdata.calendar.domain.dto.HolidayRuleDTO;
import com.hk.basicdata.calendar.mapper.HolidayRuleMapper;
import com.hk.basicdata.calendar.utils.TimeRangeUtils;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 假日规则导入导出服务，仅支持新增导入。
 *
 * @author hk
 * @date 2026-11-11 15:27:37
 */
@Service
public class HolidayRuleExcelService extends AbstractExcelService<HolidayRuleExcel, HolidayRule> {

    private final IHolidayRuleService businessService;

    private final HolidayRuleConvert converter;

    @Resource
    private OrganizationMapper relatedMapper;

    @Resource
    private HolidayRuleMapper mapper;

    /**
     * 注册导入导出模型和字段校验转换。
     *
     * @param businessService 业务持久化服务
     * @param converter 业务对象转换器
     */
    public HolidayRuleExcelService(IHolidayRuleService businessService, HolidayRuleConvert converter) {
        super(businessService, "holidayRule", "假日规则", converter::toDto);
        this.businessService = businessService;
        this.converter = converter;
    }

    /**
     * 按页面数据权限查询导出数据。
     *
     * @param query 查询条件
     * @return 导出实体
     */
    @Override
    protected List<HolidayRule> selectPersistenceData(HolidayRule query) {
        return converter.toEntityListFromVoList(businessService.selectHolidayRuleList(converter.toDto(query)));
    }

    /**
     * 批量查询当前批次的关联对象，不在逐行校验中访问数据库。
     *
     * @param context 当前导入批次上下文
     * @throws ServiceException 请求启用导入更新时抛出
     */
    @Override
    protected void prepareValidation(ImportValidationContext<HolidayRule> context) {
        List<String> codes = context.dataList().stream().map(HolidayRule::getOrgCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Organization> sources = context.getCache(SOURCES, Organization.class);
        BatchQueryUtils.query(codes, batch -> relatedMapper.selectList(
                        Wrappers.<Organization>lambdaQuery().in(Organization::getOrgCode, batch)))
                .forEach(related -> sources.put(normalize(related.getOrgCode()), related));
        List<String> ruleCodes = context.dataList().stream().map(HolidayRule::getRuleCode)
                .filter(Objects::nonNull).distinct().toList();
        Map<String, String> existing = context.getCache(ImportValidationContext.EXISTING, String.class);
        BatchQueryUtils.query(ruleCodes, batch -> mapper.selectList(
                        Wrappers.<HolidayRule>lambdaQuery().in(HolidayRule::getRuleCode, batch)))
                .forEach(row -> existing.put(normalize(row.getRuleCode()), row.getId().toString()));
        for (HolidayRule row : context.dataList()) {
            Organization related = sources.get(normalize(row.getOrgCode()));
            if (related != null) {
                row.setOrgId(related.getId());
                row.setOrgCode(related.getOrgCode());
                row.setOrgName(related.getOrgName());
            }
        }
    }

    /**
     * 使用批次缓存校验关联有效性。
     *
     * @param item 当前行
     * @param context 当前导入上下文
     * @param errors 当前行错误集合
     */
    @Override
    protected void validateForeignKey(HolidayRule item, ImportValidationContext<HolidayRule> context, List<String> errors) {
        if (!context.getCache(SOURCES, Organization.class).containsKey(normalize(item.getOrgCode()))) {
            errors.add("组织编码不存在");
        }
    }

    /**
     * 显式转换导入行。
     *
     * @param source 导入模型
     * @return 持久化对象
     */
    @Override
    protected HolidayRule convertToPersistence(HolidayRuleExcel source) {
        return converter.fromExcel(source);
    }

    /**
     * 显式转换导出行。
     *
     * @param source 持久化对象
     * @return 导出模型
     */
    @Override
    protected HolidayRuleExcel convertToExcel(HolidayRule source) {
        return converter.toExcel(source);
    }

    /**
     * 导出保留查询 DTO 中的日期范围。
     *
     * @return 查询对象类型
     */
    @Override
    public Class<?> getQueryClass() {
        return HolidayRuleDTO.class;
    }

    /**
     * 按页面数据权限导出结构化假日规则。
     *
     * @param query 查询条件
     * @return 导出行
     */
    @Override
    public List<HolidayRuleExcel> selectExportDataByQuery(Object query) {
        return businessService.selectHolidayRuleList((HolidayRuleDTO) query).stream()
                .map(converter::toEntityFromVo).map(converter::toExcel).toList();
    }

    /**
     * 使用规则编码参与公共批内唯一性校验。
     *
     * @param item 当前行
     * @param context 导入批次
     * @return 规范化规则编码
     */
    @Override
    protected Object getBatchUniqueValue(HolidayRule item, ImportValidationContext<HolidayRule> context) {
        return normalize(item.getRuleCode());
    }

    /**
     * 提供唯一性错误中的业务字段名称。
     *
     * @return 唯一键名称
     */
    @Override
    protected String getBatchUniqueLabel() {
        return "规则编码";
    }

    /**
     * 合并并排序放假时间段，再执行公共字段校验。
     *
     * @param item 当前导入行
     * @param context 导入批次
     * @param errors 当前行错误
     */
    @Override
    protected void validateFieldLegal(HolidayRule item, ImportValidationContext<HolidayRule> context, List<String> errors) {
        try {
            item.setTimeRanges(TimeRangeUtils.mergeTimeRanges(item.getTimeRanges()));
        } catch (ServiceException exception) {
            errors.add(exception.getMessage());
        }
        super.validateFieldLegal(item, context, errors);
    }
}
