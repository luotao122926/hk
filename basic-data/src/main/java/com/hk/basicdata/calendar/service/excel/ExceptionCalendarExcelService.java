package com.hk.basicdata.calendar.service.excel;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hk.basicdata.calendar.convert.ExceptionCalendarConvert;
import com.hk.basicdata.calendar.domain.ExceptionCalendar;
import com.hk.basicdata.resource.domain.Resource;
import com.hk.basicdata.calendar.domain.excel.ExceptionCalendarExcel;
import com.hk.basicdata.resource.mapper.ResourceMapper;
import com.hk.basicdata.calendar.service.IExceptionCalendarService;
import com.hk.common.core.exception.ServiceException;
import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.datasource.utils.BatchQueryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.hk.common.core.excel.importer.model.ImportValidationContext.SOURCES;

/**
 * 异常日历导入导出服务，仅支持新增导入。
 *
 * @author hk
 * @date 2026-10-30 15:00:00
 */
@Service
public class ExceptionCalendarExcelService extends AbstractExcelService<ExceptionCalendarExcel, ExceptionCalendar> {

    private final IExceptionCalendarService businessService;

    private final ExceptionCalendarConvert converter;

    @Autowired
    private ResourceMapper relatedMapper;

    /**
     * 注册导入导出模型和字段校验转换。
     *
     * @param businessService 业务持久化服务
     * @param converter 业务对象转换器
     */
    public ExceptionCalendarExcelService(IExceptionCalendarService businessService, ExceptionCalendarConvert converter) {
        super(businessService, "exceptionCalendar", "异常日历", converter::toDto);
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
    protected List<ExceptionCalendar> selectPersistenceData(ExceptionCalendar query) {
        return converter.toEntityListFromVoList(businessService.selectExceptionCalendarList(converter.toDto(query)));
    }

    /**
     * 批量查询当前批次的关联对象，不在逐行校验中访问数据库。
     *
     * @param context 当前导入批次上下文
     * @throws ServiceException 请求启用导入更新时抛出
     */
    @Override
    protected void prepareValidation(ImportValidationContext<ExceptionCalendar> context) {
        if (context.updateSupport()) {
            throw new ServiceException("异常日历仅支持新增导入");
        }
        List<String> codes = context.dataList().stream().map(ExceptionCalendar::getResourceCode)
                .filter(code -> code != null && !code.isBlank()).distinct().toList();
        Map<String, Resource> sources = context.getCache(SOURCES, Resource.class);
        BatchQueryUtils.query(codes, batch -> relatedMapper.selectList(
                        Wrappers.<Resource>lambdaQuery().in(Resource::getResourceCode, batch)))
                .forEach(related -> sources.put(normalize(related.getResourceCode()), related));
        for (ExceptionCalendar row : context.dataList()) {
            Resource related = sources.get(normalize(row.getResourceCode()));
            if (related != null) {
                row.setResourceId(related.getId());
                row.setResourceCode(related.getResourceCode());
                row.setResourceName(related.getResourceName());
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
    protected void validateForeignKey(ExceptionCalendar item, ImportValidationContext<ExceptionCalendar> context, List<String> errors) {
        if (!context.getCache(SOURCES, Resource.class).containsKey(normalize(item.getResourceCode()))) {
            errors.add("资源编码不存在");
        }
    }
}
